package com.gal.afiliaciones.application.service.impl.otp;


import com.gal.afiliaciones.application.service.OtpService;
import com.gal.afiliaciones.infrastructure.dto.otp.OTPDataDTO;
import com.gal.afiliaciones.infrastructure.dto.otp.OTPDataResponseDTO;
import com.gal.afiliaciones.infrastructure.dto.otp.OTPRequestDTO;
import com.gal.afiliaciones.infrastructure.dto.otp.email.EmailDataDTO;
import com.gal.afiliaciones.infrastructure.excepcion.CustomHttpException;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import com.gal.afiliaciones.infrastructure.utils.EmailService;
import com.gal.afiliaciones.infrastructure.utils.Otp;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Transactional
@RequiredArgsConstructor
public class OtpImpl implements OtpService {
    private final Map<String, OTPDataDTO> otpCache = new ConcurrentHashMap<>();
    private final SecureRandom secureRandom = new SecureRandom();
    private static final String USER = "usuario";
    private static final String CODE = "codigo";
    private static final String VALIDITY = "vigencia";
    private static final String OK = "Ok";
    @Value("${pqrd.otp.longitud}")
    private int longitudOtp;
    @Value("${pqrd.otp.expiracion}")
    private int expiracionOtp;
    @Value("${spring.mail.otp.asunto.validacionOTP}")
    private String asuntoValidacionOTP;
    private final EmailService emailService;



    @Override
    public OTPDataResponseDTO generarOtp(OTPRequestDTO requestDTO) throws IllegalAccessException, IOException, MessagingException {
        OTPDataDTO verificarOtpDate = otpCache.get(requestDTO.getCedula());
        if (verificarOtpDate != null) {
            otpCache.remove(requestDTO.getCedula());
        }

        String otp = generarCodigoAlfanumerico();

        Calendar tiempoExpiracion = Calendar.getInstance();
        tiempoExpiracion.add(Calendar.MINUTE, expiracionOtp);

        OTPDataDTO otpDataDTO = new OTPDataDTO();
        otpDataDTO.setOtp(otp);
        otpDataDTO.setExpiracion(tiempoExpiracion.getTime());
        otpCache.put(requestDTO.getCedula(), otpDataDTO);

        EmailDataDTO emailDataDTO = new EmailDataDTO();
        emailDataDTO.setDestinatario(requestDTO.getDestinatario());
        emailDataDTO.setPlantilla(Constant.PLANTILLA_OTP);

        Map<String, Object> datos = Otp.convertirDTOaMap(otpDataDTO);
        datos.put(USER, requestDTO.getNombre());
        datos.put(CODE, otp);
        datos.put(VALIDITY, expiracionOtp);
        emailDataDTO.setDatos(datos);

        emailService.sendSimpleMessage(emailDataDTO, asuntoValidacionOTP);

        Date expiracion = otpDataDTO.getExpiracion() != null ? otpDataDTO.getExpiracion() : null;
        String mensaje = otpDataDTO.getMensaje() != null ? otpDataDTO.getMensaje() : OK;

        return OTPDataResponseDTO.builder().expiracion(expiracion).mensaje(mensaje).build();
    }

    @Override
    public OTPDataDTO validarOtp(OTPRequestDTO request) throws CustomHttpException {
        OTPDataDTO otpDataDTO = otpCache.get(request.getCedula());

        if (otpDataDTO == null || !otpDataDTO.getOtp().equals(request.getOtp())) {
            throw new CustomHttpException(Constant.VALIDATION_CODE_INCORRECT, HttpStatus.BAD_REQUEST);
        }

        if (!isOtpValid(otpDataDTO)) {
            otpCache.remove(request.getCedula());
            throw new CustomHttpException(Constant.VALIDATION_CODE_HAS_EXPIRED, HttpStatus.BAD_REQUEST);
        }


        return OTPDataDTO.builder()
                .mensaje(Constant.VALIDATION_SUCCESSFUL)
                .build();
    }
    private boolean isOtpValid(OTPDataDTO otpDataDTO) {
        Date currentTime = new Date();
        return currentTime.compareTo(otpDataDTO.getExpiracion()) <= 0;
    }
    private String generarCodigoAlfanumerico() {
        byte[] randomBytes = new byte[(int) Math.ceil(longitudOtp * 0.75)];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes)
                .replaceAll("[^a-zA-Z0-9]", "")
                .substring(0, longitudOtp);
    }
}
