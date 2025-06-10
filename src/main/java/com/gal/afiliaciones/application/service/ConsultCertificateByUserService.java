package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.config.ex.otp.OtpCodeInvalid;
import com.gal.afiliaciones.infrastructure.dto.certificate.ResponseGrillaCetificateDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.ValidCodeCertificateDTO;
import jakarta.mail.MessagingException;

import java.io.IOException;
import java.util.List;


public interface ConsultCertificateByUserService {

    ValidCodeCertificateDTO consultUser(String documentType, String documentNumber)
            throws MessagingException, IOException, IllegalAccessException;
    List<ResponseGrillaCetificateDTO> validateCodeOTPCertificate(ValidCodeCertificateDTO consultUserDTO)
            throws MessagingException, IOException, OtpCodeInvalid, IllegalAccessException;

    void findUser(ValidCodeCertificateDTO validCodeCertificateDTO, String type);
}
