package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.infrastructure.dto.otp.OTPDataDTO;
import com.gal.afiliaciones.infrastructure.dto.otp.OTPDataResponseDTO;
import com.gal.afiliaciones.infrastructure.dto.otp.OTPRequestDTO;
import com.gal.afiliaciones.infrastructure.excepcion.CustomHttpException;
import jakarta.mail.MessagingException;

import java.io.IOException;

public interface OtpService {
    OTPDataResponseDTO generarOtp(OTPRequestDTO requestDTO) throws IllegalAccessException, IOException, MessagingException;

    OTPDataDTO validarOtp(OTPRequestDTO request)

            throws CustomHttpException, IllegalAccessException, MessagingException, IOException;
}
