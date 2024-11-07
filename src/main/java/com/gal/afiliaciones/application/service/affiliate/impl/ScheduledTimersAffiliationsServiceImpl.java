package com.gal.afiliaciones.application.service.affiliate.impl;

import com.gal.afiliaciones.application.service.affiliate.ScheduleInterviewWebService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.domain.model.DateInterviewWeb;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.AffiliationCancellationTimer;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationCancellationTimerRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateMercantileSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliationEmployerDomesticServiceIndependentSpecifications;
import com.gal.afiliaciones.infrastructure.dto.affiliate.TemplateSendEmailsDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
@Slf4j
public class ScheduledTimersAffiliationsServiceImpl {

    private final SendEmails sendEmails;
    private final SimpMessagingTemplate messagingTemplate;
    private final AffiliateRepository iAffiliateRepository;
    private final IUserPreRegisterRepository iUserPreRegisterRepository;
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

                        deleteAffiliation(affiliateOptional.get());
                        timerRepository.delete(timer);
                        continue;
                    }

                    if(affiliateMercantileOptional.isPresent()){

                        deleteAffiliationMercantile(affiliateMercantileOptional.get());
                        timerRepository.delete(timer);
                    }

                }

            }catch (Exception e){
                log.error("Log timer notification: " + e.getMessage());
            }
        }

        deleteRequestAffiliation();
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

    @Scheduled(cron = "${cron.notifications.interview.web}")
    public void sendNotifications() {

        List<DateInterviewWeb> listInterviewWeb = scheduleInterviewWebService.listScheduleInterviewWeb();

        try {

            listInterviewWeb.forEach(interview ->{

                if(sendNotification(LocalDateTime.of(interview.getDay(), interview.getHourStart()))){

                        String message ="Tienes una reunion en el horario: "
                                .concat(LocalDateTime.of(interview.getDay(), interview.getHourStart()).toString())
                                .concat(" por favor, ingresa a la hora mencionada anteriormente al siguiente enlace ")
                                .concat(interview.getTokenInterview());

                        messagingTemplate.convertAndSend("/notificationInterviewWeb/" + interview.getIdAffiliate(), message);

                }

            });

        }catch (Exception e){
            log.error("Log timer affiliation: " + e);
        }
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

    private void deleteAffiliation(Affiliation affiliation){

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

    private void deleteAffiliationMercantile(AffiliateMercantile affiliateMercantile){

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

    private boolean sendNotification(LocalDateTime dateNow){
        LocalDateTime now = LocalDateTime.now();
        return (dateNow.isAfter(now) && Duration.between(now, dateNow).toMinutes() <= 10);
    }

    public void deleteRequestAffiliation(){

        Specification<Affiliation> specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.findByNullFiledNumber();
        Specification<AffiliateMercantile> specMercantile =  AffiliateMercantileSpecification.findByFiledNumberNull();

        repositoryAffiliation.findAll(specAffiliation).forEach(affiliation -> {

            LocalDate date = LocalDateTime.parse(affiliation.getDateRequest(), DateTimeFormatter.ISO_LOCAL_DATE_TIME).toLocalDate();
            if(calculateDate(date)){
                repositoryAffiliation.delete(affiliation);
            }
        });

        affiliateMercantileRepository.findAll(specMercantile).forEach(affiliation -> {

            if(calculateDate(affiliation.getDateCreateAffiliate())){
                affiliateMercantileRepository.delete(affiliation);
            }
        });


    }
}
