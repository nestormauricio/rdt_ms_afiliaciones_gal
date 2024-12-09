package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.Certificate;
import com.gal.afiliaciones.domain.model.affiliate.FindAffiliateReqDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.QrDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.RequestUpdateCertificateDTO;

import java.util.List;

public interface CertificateService {


    Certificate createCertificate(Affiliate affiliate);
    String createAndGenerateCertificate(FindAffiliateReqDTO findAffiliateReqDTO);
    List<Certificate> findByTypeDocumentAndNumberDocument(String typeDocument, String numberDocument);
    String generateReportCertificate(String numberDocument, String documentType);
    String getValidateCodeCerticate(String validationCode);
    QrDTO getValidateCodeQR(String idCode);
    String updateCertificate(RequestUpdateCertificateDTO dto);
}
