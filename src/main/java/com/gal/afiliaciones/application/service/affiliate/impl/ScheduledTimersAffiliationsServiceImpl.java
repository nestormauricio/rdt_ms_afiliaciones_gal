package com.gal.afiliaciones.application.service.affiliate.impl;

import com.gal.afiliaciones.application.service.affiliate.ScheduleInterviewWebService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.domain.model.AffiliationTerminations;
import com.gal.afiliaciones.domain.model.DateInterviewWeb;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationdependent.WorkerRetirement;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.AffiliationCancellationTimer;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationCancellationTimerRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.WorkerRetirementRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.retirementreason.AffiliationTerminationsRepository;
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
    private final ScheduleInterviewWebService scheduleInterviewWebService;
    private final IAffiliationCancellationTimerRepository timerRepository;
    private final AffiliateMercantileRepository affiliateMercantileRepository;
    private final AffiliationTerminationsRepository iAffiliationCancellationTimerRepository;
    private final IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;
    private final WorkerRetirementRepository workerRetirementRepository;
    private final FiledService filedService;

    @Scheduled(cron = "0 0 0 * * *")
    public void timers(){

        List<AffiliationCancellationTimer> listTimer = timerRepository.findAll();


        for(AffiliationCancellationTimer timer : listTimer){

            try {

                if(!calculateTime(timer.getDateStart().toLocalTime()) || calculateDate(timer.getDateStart().toLocalDate())){

                    findAffiliateByNumberAndTypeIdentification(timer.getNumberDocument(), timer.getTypeDocument()).forEach(affiliate -> {
                        deleteAffiliation(affiliate);
                        timerRepository.delete(timer);
                    });

                    findAffiliateMercantileByNumberAndTypeIdentification(timer.getNumberDocument(), timer.getTypeDocument()).forEach( affiliate -> {
                            deleteAffiliationMercantile(affiliate);
                            timerRepository.delete(timer);
                    });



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

    @Scheduled(cron = "0 0 0 * * *")
    public void inactiveAffiliations() {
        List<AffiliationTerminations> affiliationTerminations = iAffiliationCancellationTimerRepository.findAll();

        LocalDate today = LocalDate.now();

        affiliationTerminations.stream()
                .filter(affiliation -> today.equals(affiliation.getDateTermination()))
                .forEach(affiliation -> {

                    Affiliate affiliateToRetired =  iAffiliateRepository.findByIdAffiliate(affiliation.getIdAfiliation())
                            .orElseThrow(() -> new AffiliateNotFoundException("Not found affiliate"));
                    Optional<Affiliation> affiliationDetail =  repositoryAffiliation.findById(affiliation.getIdAfiliation());

                    affiliateToRetired.setAffiliationStatus(Constant.AFFILIATION_STATUS_INACTIVE);
                    affiliateToRetired.setNoveltyType(Constant.NOVELTY_TYPE_RETIREMENT);
                    if(affiliationDetail.isPresent()) {
                        affiliationDetail.get().setStageManagement(Constant.RETIRED);
                        repositoryAffiliation.save(affiliationDetail.get());
                        retirementWorker(affiliateToRetired, affiliationDetail.get());
                    }
                    iAffiliateRepository.save(affiliateToRetired);

                });
    }

    private Affiliate retirementWorker(Affiliate affiliate, Affiliation affiliation){
        if(affiliate.getAffiliationType().equals(Constant.TYPE_AFFILLATE_INDEPENDENT)) {
            affiliate.setIdPolicy(null);
            affiliate.setAffiliationCancelled(Boolean.TRUE);
            affiliate.setRetirementDate(LocalDate.now());

            //Generar radicado
            String filedNumber = filedService.getNextFiledNumberWorkerRetirement();

            //Registrar retiro
            WorkerRetirement workerRetirement = new WorkerRetirement();
            BeanUtils.copyProperties(affiliation, workerRetirement);
            workerRetirement.setAffiliationType(affiliate.getAffiliationType());
            workerRetirement.setAffiliationSubType(affiliate.getAffiliationSubType());
            workerRetirement.setRetirementDate(LocalDate.now());
            workerRetirement.setFiledNumber(filedNumber);
            workerRetirement.setIdAffiliate(affiliate.getIdAffiliate());
            workerRetirementRepository.save(workerRetirement);
        }

        return affiliate;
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

    private List<Affiliation> findAffiliateByNumberAndTypeIdentification(String numberDocument, String typeDocument){

        Specification<Affiliation> specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.hasDocumentTypeNumber(numberDocument, typeDocument);
        return repositoryAffiliation.findAll(specAffiliation);
    }

    private List<AffiliateMercantile> findAffiliateMercantileByNumberAndTypeIdentification(String numberDocument, String typeDocument){

        Specification<AffiliateMercantile> spc = AffiliateMercantileSpecification.findByNumberAndTypeDocument(numberDocument, typeDocument);
        return affiliateMercantileRepository.findAll(spc);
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

    @Scheduled(cron = "0 0 0 * * *")
    public void workerRetirement() {
        List<WorkerRetirement> retirementListi = workerRetirementRepository.findAll();

        LocalDate today = LocalDate.now();

        retirementListi.stream()
                .filter(retirement -> today.equals(retirement.getRetirementDate()))
                .forEach(retirement -> {
                    Affiliate affiliateToRetired =  iAffiliateRepository.findByIdAffiliate(retirement.getIdAffiliate())
                            .orElseThrow(() -> new AffiliateNotFoundException("Not found affiliate"));
                    affiliateToRetired.setAffiliationCancelled(Boolean.TRUE);
                    affiliateToRetired.setAffiliationStatus(Constant.AFFILIATION_STATUS_INACTIVE);
                    affiliateToRetired.setNoveltyType(Constant.NOVELTY_TYPE_RETIREMENT);
                    affiliateToRetired.setIdPolicy(null);
                    iAffiliateRepository.save(affiliateToRetired);
                });
    }

}
