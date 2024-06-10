package com.gal.afiliaciones.application.service;

import org.springframework.http.ResponseEntity;

public interface GenerateCardAffiliatedService {

    ResponseEntity<?> consultCardAffiliated(String numberDocument, String typeDocument);
}
