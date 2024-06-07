package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.infrastructure.dto.certificate.CertificateAfiliationDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.ValidCodeCertificateDTO;
import com.gal.afiliaciones.infrastructure.excepcion.CustomHttpException;
import jakarta.mail.MessagingException;
import org.springframework.http.ResponseEntity;

import java.io.IOException;


public interface ConsultCertificateByUserService {

    ResponseEntity<?> consultUser(String documentType, String documentNumber) throws MessagingException, IOException, IllegalAccessException;
    CertificateAfiliationDTO validateCodeOTPCertificate(ValidCodeCertificateDTO consultUserDTO) throws MessagingException, IOException, CustomHttpException, IllegalAccessException;
}
