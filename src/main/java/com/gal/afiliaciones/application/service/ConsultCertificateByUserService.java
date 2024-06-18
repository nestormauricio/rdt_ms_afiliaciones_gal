package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.config.ex.otp.OtpCodeInvalid;
import com.gal.afiliaciones.infrastructure.dto.certificate.CertificateAfiliationDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.ValidCodeCertificateDTO;
import jakarta.mail.MessagingException;
import org.springframework.http.ResponseEntity;

import java.io.IOException;


public interface ConsultCertificateByUserService {

    ResponseEntity<?> consultUser(String documentType, String documentNumber) throws MessagingException, IOException, IllegalAccessException;
    CertificateAfiliationDTO validateCodeOTPCertificate(ValidCodeCertificateDTO consultUserDTO) throws MessagingException, IOException, OtpCodeInvalid, IllegalAccessException;
}
