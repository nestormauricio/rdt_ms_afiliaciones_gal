package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.infrastructure.dto.certificate.ValidCodeCertificateDTO;
import org.springframework.http.ResponseEntity;

public interface GenerateCardAffiliatedService {

    ResponseEntity<?> consultUserCard(String numberDocument, String typeDocument);
    ResponseEntity<?> createCardUser(ValidCodeCertificateDTO validCodeCertificateDTO);
    ResponseEntity<?> consultCard(String id);
}
