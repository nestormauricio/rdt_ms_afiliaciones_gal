package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.domain.model.Affiliate.Certificate;

import java.util.Optional;

public interface CertificateService {
    Certificate generateCertificate(String affiliateId);
    Optional<Certificate> getCertificateById(String id);
    Optional<Certificate> validateCertificate(String validationCode);
}
