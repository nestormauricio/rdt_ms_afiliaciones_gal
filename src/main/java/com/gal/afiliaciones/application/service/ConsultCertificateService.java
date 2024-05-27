package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.infrastructure.dto.certificate.CertificateAfiliationDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.ConsultUserDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.ValidateCodeDTO;

public interface ConsultCertificateService {

    ConsultUserDTO consultUser(String documentType, String documentNumber);
    ValidateCodeDTO validateCode(String code);
    CertificateAfiliationDTO certificateAfiliation();
}
