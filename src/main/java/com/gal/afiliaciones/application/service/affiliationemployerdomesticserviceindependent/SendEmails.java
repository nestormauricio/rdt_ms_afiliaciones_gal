package com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent;

import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import jakarta.mail.MessagingException;

import java.io.IOException;

public interface SendEmails {

    void requestDenied(Affiliation affiliation, StringBuilder observation);
    void requestAccepted(Affiliation affiliation);
    void welcome(Affiliation affiliation, Long idAffiliate, String affiliationType, String subtypeAffiliate);
}
