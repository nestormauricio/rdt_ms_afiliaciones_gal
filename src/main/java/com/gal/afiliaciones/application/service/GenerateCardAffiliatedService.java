package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.infrastructure.dto.certificate.ValidCodeCertificateDTO;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface GenerateCardAffiliatedService {

    ResponseEntity<?> consultUserCard(String numberDocument, String typeDocument);
    Map<String, Object> createCardUser(ValidCodeCertificateDTO validCodeCertificateDTO);
}
