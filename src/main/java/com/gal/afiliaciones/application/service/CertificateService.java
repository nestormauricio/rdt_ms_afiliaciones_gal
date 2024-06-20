package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.domain.model.affiliate.Certificate;
import com.gal.afiliaciones.infrastructure.dto.certificate.QrDTO;

import java.util.List;

public interface CertificateService {
  Certificate createCertificate(Certificate certificate);


    List<Certificate> findByTypeDocumentAndNumberDocument(String typeDocument, String numberDocument);
    String generateReportCertificate(String numberDocument, String documentType);
    String getValidateCodeCerticate(String validationCode);
    QrDTO getValidateCodeQR(String idCode);
}
