package com.gal.afiliaciones.application.service.affiliate.impl;

import com.gal.afiliaciones.application.service.affiliate.ScheduleInterviewWebService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.DateInterviewWeb;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.AffiliationCancellationTimer;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationCancellationTimerRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateMercantileSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliationEmployerDomesticServiceIndependentSpecifications;
import com.gal.afiliaciones.infrastructure.dto.affiliate.DateInterviewWebDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.TemplateSendEmailsDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j;
import lombok.extern.slf4j.Slf4j;
import org.jfree.util.Log;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@AllArgsConstructor
@Slf4j
public class ScheduledTimersAffiliationsServiceImpl {

    private final SendEmails sendEmails;
    private final AffiliateRepository iAffiliateRepository;
    private final ScheduleInterviewWebService scheduleInterviewWebService;
    private final IAffiliationCancellationTimerRepository timerRepository;
    private final AffiliateMercantileRepository affiliateMercantileRepository;
    private final IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;

    @Scheduled(cron = "0 0 0 * * *")
    public void timers(){

        List<AffiliationCancellationTimer> listTimer = timerRepository.findAll();


        for(AffiliationCancellationTimer timer : listTimer){

            try {

                if(!calculateTime(timer.getDateStart().toLocalTime()) || calculateDate(timer.getDateStart().toLocalDate())){

                    Optional<Affiliation> affiliateOptional = findAffiliateByNumberAndTypeIdentification(timer.getNumberDocument(), timer.getTypeDocument());
                    Optional<AffiliateMercantile> affiliateMercantileOptional = findAffiliateMercantileByNumberAndTypeIdentification(timer.getNumberDocument(), timer.getTypeDocument());


                    if(affiliateOptional.isPresent()){

                        deleteAffiliation(affiliateOptional);
                        timerRepository.delete(timer);
                        continue;
                    }

                    if(affiliateMercantileOptional.isPresent()){

                        deleteAffiliationMercantile(affiliateMercantileOptional);
                        timerRepository.delete(timer);
                    }

                }

            }catch (Exception e){
                log.error("Log timer affiliation: " + e.getMessage());
            }
        }
    }

    @Scheduled(cron = "0 */10 9-16 * * MON-FRI")
    public void timmersInterviewWeb(){

        List<DateInterviewWeb> listInterviewWeb = scheduleInterviewWebService.listScheduleInterviewWeb();

        listInterviewWeb.forEach(interview -> {

            if(calculateTimeInterview(interview.getHourStart())){
                //envia correo recordatorio
                sendEmail(interview.getIdAffiliate());
            }

        });

    }

    @Scheduled(cron = "0 0,15,30,45 9-17 * * 1-5")
    public void sendNotifications() {

    }

    private boolean calculateTime(LocalTime dateLastAttempt){
        return Duration.between(dateLastAttempt, LocalTime.now()).toHours() <= 24;
    }

    private boolean calculateDate(LocalDate date){
        return ChronoUnit.DAYS.between(date, LocalDate.now()) > 7;
    }

    private Optional<Affiliation> findAffiliateByNumberAndTypeIdentification(String numberDocument, String typeDocument){

        Specification<Affiliation> specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.hasDocumentTypeNumber(numberDocument, typeDocument);
        return repositoryAffiliation.findOne(specAffiliation);
    }

    private Optional<AffiliateMercantile> findAffiliateMercantileByNumberAndTypeIdentification(String numberDocument, String typeDocument){

        Specification<AffiliateMercantile> spc = AffiliateMercantileSpecification.findByNumberAndTypeDocument(numberDocument, typeDocument);
        return affiliateMercantileRepository.findOne(spc);
    }

    private Optional<Affiliate> findByIdTypeAffiliate (Long idTypeAffiliate){
        Specification<Affiliate> spectAffiliate = AffiliateSpecification.hasIdTypeAffiliate(idTypeAffiliate);
        return iAffiliateRepository.findOne(spectAffiliate);
    }


    private boolean calculateTimeInterview(LocalTime timeStartInterview){

        try {

            long minutesDifference = Duration.between(LocalTime.now(), timeStartInterview).toMinutes();

            return minutesDifference >= 0 && minutesDifference <= 10;

        }catch (DateTimeParseException e) {
            throw new AffiliationError("Formato de hora no válido: " + e.getMessage());

        } catch (Exception e) {
            throw new AffiliationError("Ocurrió un error al calcular la diferencia de tiempo: " + e.getMessage());
        }
    }

    private void sendEmail(String idAffiliation){

        AffiliateMercantile affiliateMercantile = affiliateMercantileRepository.findById(Long.parseLong(idAffiliation))
                .orElseThrow(() -> new AffiliationError(Constant.USER_NOT_FOUND_IN_DATA_BASE));
        TemplateSendEmailsDTO templateSendEmailsDTO = new TemplateSendEmailsDTO();
        BeanUtils.copyProperties(affiliateMercantile, templateSendEmailsDTO);

        sendEmails.reminderInterviewWeb(templateSendEmailsDTO);
    }

    private void deleteAffiliation(Optional<Affiliation> affiliateOptional){

        Affiliation affiliation = affiliateOptional.get();
        repositoryAffiliation.save(affiliation);

        Optional<Affiliate> optionalAffiliate = findByIdTypeAffiliate(affiliation.getId());

        if(optionalAffiliate.isEmpty()){
            log.error("Log timer affiliation: " + Constant.AFFILIATE_NOT_FOUND);
        }else{
            Affiliate affiliate = optionalAffiliate.get();
            affiliate.setAffiliationCancelled(true);
            affiliate.setDateAffiliateSuspend(LocalDateTime.now());
            iAffiliateRepository.save(affiliate);

        }

    }

    private void deleteAffiliationMercantile(Optional<AffiliateMercantile> affiliateMercantileOptional){

        AffiliateMercantile affiliateMercantile = affiliateMercantileOptional.get();
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantileRepository.save(affiliateMercantile);

        Optional<Affiliate> optionalAffiliate = findByIdTypeAffiliate(affiliateMercantile.getId());

        if(optionalAffiliate.isEmpty()){
            log.error("Log timer affiliationMercantile: " + Constant.AFFILIATE_NOT_FOUND);
        }else{
            Affiliate affiliate = optionalAffiliate.get();
            affiliate.setAffiliationCancelled(true);
            affiliate.setDateAffiliateSuspend(LocalDateTime.now());
            iAffiliateRepository.save(affiliate);

        }

    }
}
