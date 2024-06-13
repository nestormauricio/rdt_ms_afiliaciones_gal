package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.domain.model.Affiliate.Certificate;

import java.util.Optional;

public interface CertificateService {
    Certificate createCertificate(String documentNumber, String documentType);
    Certificate validateCertificate(String validationCode, String documentNumber);
    Optional<Certificate> searchCertificate(String documentNumber, String documentType);
    String generateReportCertificate(String documentNumber, String documentType);
}
