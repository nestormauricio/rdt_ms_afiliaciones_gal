package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.config.ex.AffiliationsExceptionBase;
import com.gal.afiliaciones.infrastructure.dto.otp.OTPDataDTO;
import com.gal.afiliaciones.infrastructure.dto.otp.OTPDataResponseDTO;
import com.gal.afiliaciones.infrastructure.dto.otp.OTPRequestDTO;
import jakarta.mail.MessagingException;

import java.io.IOException;

public interface OtpService {
    OTPDataResponseDTO generarOtp(OTPRequestDTO requestDTO) throws IllegalAccessException, MessagingException, IOException, AffiliationsExceptionBase;

    OTPDataDTO validarOtp(OTPRequestDTO request);
}
