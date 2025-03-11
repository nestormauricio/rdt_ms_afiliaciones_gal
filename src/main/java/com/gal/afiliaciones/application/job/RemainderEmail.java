package com.gal.afiliaciones.application.job;


import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.RequestCollectionRequestRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.RequestCorrectionRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.otp.email.EmailDataDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import com.gal.afiliaciones.infrastructure.utils.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class RemainderEmail {

    private final IUserPreRegisterRepository userPreRegisterRepository;
    private final EmailService emailService;
    private final AffiliateMercantileRepository affiliateMercantileRepository;
    private final IAffiliationEmployerDomesticServiceIndependentRepository affiliationDomesticRepository;
    private final IUserPreRegisterRepository iUserPreRegisterRepository;

    private final AffiliateRepository affiliateRepository;


    @Scheduled(cron = "0 0 8 * * ?")
    public void sendEmailsToInactiveUsers() {
        List<UserMain> users = userPreRegisterRepository.findAll();
        for (UserMain user : users) {
            List<Affiliate> affiliations = affiliateRepository.findByUserId(user.getId());
            for (Affiliate affiliate : affiliations) {
                long daysElapsed = getDaysElapsed(affiliate);
                if (!isAffiliationCompleted(affiliate) && daysElapsed > Constant.REMINDER_START_DAYS && daysElapsed <= Constant.REMINDER_END_DAYS) {
                    sendReminderEmail(user, affiliate);
                }
            }
        }
    }

    private long getDaysElapsed(Affiliate currentAffiliate) {
        LocalDateTime currentDateTime = LocalDateTime.now();
        LocalDateTime affiliationDate = currentAffiliate.getAffiliationDate();
        return ChronoUnit.DAYS.between(affiliationDate, currentDateTime);
    }

    private boolean isAffiliationCompleted(Affiliate affiliate) {
        String op = affiliate.getAffiliationSubType();
        return switch (op) {
            case Constant.SUBTYPE_AFFILLATE_EMPLOYER_MERCANTILE ->
                    affiliateMercantileRepository.findByFiledNumber(affiliate.getFiledNumber())
                            .map(m -> m.getStageManagement().equals(Constant.ACCEPT_AFFILIATION))
                            .orElse(false);
            case Constant.AFFILIATION_SUBTYPE_DOMESTIC_SERVICES ->
                    affiliationDomesticRepository.findByFiledNumber(affiliate.getFiledNumber())
                            .map(d -> d.getStageManagement().equals(Constant.ACCEPT_AFFILIATION))
                            .orElse(false);
            default -> false;
        };
    }

    private void sendReminderEmail(UserMain user, Affiliate affiliate) {
        EmailDataDTO emailDataDTO = new EmailDataDTO();

        Map<String, Object> data = new HashMap<>();
        data.put("fullName", user.getFirstName() + " " + user.getSecondName());
        data.put("limitDate", affiliate.getAffiliationDate().plusDays(31).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        emailDataDTO.setPlantilla("afiliacion-pendiente.html");
        emailDataDTO.setDestinatario(user.getEmail());
        emailDataDTO.setDatos(data);

        try {
            emailService.sendSimpleMessage(emailDataDTO, Constant.REMAINDER_AFFILIATION);
        }catch (Exception io){
            log.error("Log timer affiliation: " + Constant.USER_NOT_FOUND_IN_DATA_BASE);
        }

    }


}
