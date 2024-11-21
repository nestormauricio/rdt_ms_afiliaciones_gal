package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.infrastructure.dto.certificate.ValidCodeCertificateDTO;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface GenerateCardAffiliatedService {

    ResponseEntity<?> consultUserCard(String numberDocument, String typeDocument);
    ResponseEntity<?> createCardUser(ValidCodeCertificateDTO validCodeCertificateDTO);
    ResponseEntity<Map<String, String>> consultCard(String id);
    ResponseEntity<Object> createCardWithoutOtp(String filedNumber, String numberDocument, String typeDocument);
    String consultCardByAffiliate(String filedNumber);
    ResponseEntity<Object> createCardDependent(String filedNumber, String typeDocument, String numberDocument,
                                               String firstName, String secondName, String surname,
                                               String secondSurname);

}
