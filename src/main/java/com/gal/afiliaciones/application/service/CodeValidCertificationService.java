package com.gal.afiliaciones.application.service;

import java.util.Map;

public interface CodeValidCertificationService {
    Map<String, Object> consultCode(String numberDocument, String typeDocument);
}
