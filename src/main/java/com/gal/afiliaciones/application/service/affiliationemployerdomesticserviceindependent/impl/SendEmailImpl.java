package com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.impl;

import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.config.ex.AffiliationsExceptionBase;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dto.otp.email.EmailDataDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import com.gal.afiliaciones.infrastructure.utils.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(noRollbackFor = AffiliationsExceptionBase.class)
public class SendEmailImpl implements SendEmails {

    private final EmailService emailService;

    @Value("${login.url}")
    private String link;

    @Override
    public void requestDenied(Affiliation affiliation,  StringBuilder observation) {

        Map<String, Object> data = dataAffiliated(affiliation);
        data.put("numberDocument", affiliation.getIdentificationDocumentNumber());
        data.put("observations", observation);
        data.put("date", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));


        sendEmail(data, Constant.TEMPLANTE_EMAIL_REJECT_DOCUMENTS, affiliation.getEmail());


    }

    @Override
    public void requestAccepted(Affiliation affiliation){


        Map<String, Object> data = dataAffiliated(affiliation);
        data.put("link", link );


        sendEmail(data, Constant.TEMPLANTE_EMAIL_REJECT_DOCUMENTS, affiliation.getEmail());

    }

    @Override
    public void welcome(Affiliation affiliation){

        Map<String, Object> data = dataAffiliated(affiliation);
        data.put("link", link );
        data.put("email", Constant.EMAIL_ARL);

        sendEmail(data, Constant.TEMPLANTE_EMAIL_REJECT_DOCUMENTS, affiliation.getEmail());
    }

    private void sendEmail(Map<String, Object> data, String template, String email){

        EmailDataDTO emailDataDTO = new EmailDataDTO();

        emailDataDTO.setDestinatario(email);
        emailDataDTO.setPlantilla(template);
        emailDataDTO.setDatos(data);

        try {
            emailService.sendSimpleMessage(emailDataDTO, data.get("affair").toString());
        }catch (Exception io){
            throw new IllegalStateException(Constant.USER_NOT_FOUND_IN_DATA_BASE);
        }
    }

    private Map<String, Object> dataAffiliated(Affiliation affiliation){

        Map<String, Object> data = new HashMap<>();

        String affair = Constant.AFFAIR_EMAIL_REJECT_DOCUMENTS
                .concat(" [CC - ")
                .concat(affiliation.getIdentificationDocumentNumber())
                .concat("] - [Radicado - ").concat(affiliation.getFiledNumber()).concat(" ] << ")
                .concat(Constant.NAME_ARL)
                .concat(" >>");

        data.put("user", affiliation.getFirstName().concat(" ").concat(affiliation.getLastName()));
        data.put("firstName", affiliation.getFirstName());
        data.put("secondName", (affiliation.getMiddleName() != null ? affiliation.getMiddleName()  : ""));
        data.put("surname", affiliation.getLastName());
        data.put("secondSurname", (affiliation.getSecondLastName() != null ? affiliation.getSecondLastName() : ""));
        data.put("affair", affair);

        return data;
    }

}
