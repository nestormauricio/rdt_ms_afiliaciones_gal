package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.domain.model.Affiliate.Certificate;

import java.util.List;
import java.util.Optional;

public interface CertificateService {
  Certificate createCertificate(Certificate certificate);


    List<Certificate> findByTypeDocumentAndNumberDocument(String typeDocument, String numberDocument);


    String generateReportCertificate(String numberDocument, String documentType);
    Certificate getValidateCode(String validationCode, String numberDocument);
}
