package com.gal.afiliaciones.application.service.impl.otp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.util.ReflectionTestUtils;

import com.gal.afiliaciones.config.ex.AffiliationsExceptionBase;
import com.gal.afiliaciones.config.ex.otp.OtpCodeInvalid;
import com.gal.afiliaciones.config.ex.validationpreregister.LoginAttemptsError;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.ArlInformation;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.arl.ArlInformationDao;
import com.gal.afiliaciones.infrastructure.dto.otp.OTPDataDTO;
import com.gal.afiliaciones.infrastructure.dto.otp.OTPDataResponseDTO;
import com.gal.afiliaciones.infrastructure.dto.otp.OTPRequestDTO;
import com.gal.afiliaciones.infrastructure.dto.otp.OTPRequestDependentDTO;
import com.gal.afiliaciones.infrastructure.dto.otp.OtpDependentDataDTO;
import com.gal.afiliaciones.infrastructure.dto.otp.email.EmailDataDTO;
import com.gal.afiliaciones.infrastructure.enums.TypeUser;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import com.gal.afiliaciones.infrastructure.utils.EmailService;

import jakarta.mail.MessagingException;

@ExtendWith(MockitoExtension.class)
class OtpImplTest {

    @InjectMocks
    private OtpImpl otpService;

    @Mock
    private EmailService emailService;

    @Mock
    private IUserPreRegisterRepository userPreRegisterRepository;

    @Mock
    private ArlInformationDao arlInformationDao;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(otpService, "longitudOtp", 6);
        ReflectionTestUtils.setField(otpService, "expiracionOtp", 5);
        ReflectionTestUtils.setField(otpService, "asuntoValidacionOTP", "Validacion OTP");
    }

    @Test
    void generarOtp_Success() throws IllegalAccessException, MessagingException, IOException, AffiliationsExceptionBase {
        OTPRequestDTO requestDTO = new OTPRequestDTO();
        requestDTO.setCedula("123456789");
        requestDTO.setDestinatario("test@example.com");
        requestDTO.setTypeDocument("CC");
        requestDTO.setTypeUser(TypeUser.INT);
        requestDTO.setNameScreen("PreRegister");

        UserMain user = new UserMain();
        user.setFirstName("Test");
        user.setSurname("User");
        user.setGenerateAttempts(0);

        ArlInformation arlInformation = new ArlInformation();
        arlInformation.setName("ARL Test");

        when(userPreRegisterRepository.findOne(any(Specification.class))).thenReturn(Optional.of(user));
        when(arlInformationDao.findAllArlInformation()).thenReturn(List.of(arlInformation));

        OTPDataResponseDTO responseDTO = otpService.generarOtp(requestDTO);

        assertNotNull(responseDTO);
        assertNotNull(responseDTO.getExpiracion());
        assertEquals("Ok", responseDTO.getMensaje());
        verify(emailService, times(1)).sendSimpleMessage(any(EmailDataDTO.class), anyString());
        verify(userPreRegisterRepository, times(1)).save(user);
    }

    @Test
    void generarOtp_UserNotFound() {
        OTPRequestDTO requestDTO = new OTPRequestDTO();
        requestDTO.setCedula("123456789");
        requestDTO.setDestinatario("test@example.com");
        requestDTO.setTypeDocument("CC");
        requestDTO.setTypeUser(TypeUser.INT);
        requestDTO.setNameScreen("PreRegister");

        when(userPreRegisterRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());

        assertThrows(UserNotFoundInDataBase.class, () -> otpService.generarOtp(requestDTO));
    }

    @Test
    void generarOtp_LoginAttemptsError() {
        OTPRequestDTO requestDTO = new OTPRequestDTO();
        requestDTO.setCedula("123456789");
        requestDTO.setDestinatario("test@example.com");
        requestDTO.setTypeDocument("CC");
        requestDTO.setTypeUser(TypeUser.INT);
        requestDTO.setNameScreen("PreRegister");

        UserMain user = new UserMain();
        user.setFirstName("Test");
        user.setSurname("User");
        user.setGenerateAttempts(5);
        user.setGenerateOutTime(LocalDateTime.now().plusHours(1));

        when(userPreRegisterRepository.findOne(any(Specification.class))).thenReturn(Optional.of(user));

        assertThrows(LoginAttemptsError.class, () -> otpService.generarOtp(requestDTO));
    }

    @Test
    void validarOtp_Success() {
        OTPRequestDTO request = new OTPRequestDTO();
        request.setCedula("123456789");
        request.setOtp("123456");
        request.setTypeDocument("CC");
        request.setTypeUser(TypeUser.INT);

        UserMain user = new UserMain();
        user.setFirstName("Test");
        user.setSurname("User");
        user.setValidAttempts(0);

        OTPDataDTO otpDataDTO = new OTPDataDTO();
        otpDataDTO.setOtp("123456");
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, 5);
        otpDataDTO.setExpiracion(calendar.getTime());

        ConcurrentHashMap<String, OTPDataDTO> otpCache = new ConcurrentHashMap<>();
        otpCache.put(request.getCedula(), otpDataDTO);
        ReflectionTestUtils.setField(otpService, "otpCache", otpCache);

        when(userPreRegisterRepository.findOne(any(Specification.class))).thenReturn(Optional.of(user));

        OTPDataDTO responseDTO = otpService.validarOtp(request);

        assertEquals(Constant.VALIDATION_SUCCESSFUL, responseDTO.getMensaje());
        verify(userPreRegisterRepository, times(2)).save(user);
    }

    @Test
    void validarOtp_OtpCodeInvalid_IncorrectCode() {
        OTPRequestDTO request = new OTPRequestDTO();
        request.setCedula("123456789");
        request.setOtp("incorrect");
        request.setTypeDocument("CC");
        request.setTypeUser(TypeUser.INT);

        OTPDataDTO otpDataDTO = new OTPDataDTO();
        otpDataDTO.setOtp("123456");
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, 5);
        otpDataDTO.setExpiracion(calendar.getTime());

        ConcurrentHashMap<String, OTPDataDTO> otpCache = new ConcurrentHashMap<>();
        otpCache.put(request.getCedula(), otpDataDTO);
        ReflectionTestUtils.setField(otpService, "otpCache", otpCache);

        when(userPreRegisterRepository.findOne(any(Specification.class))).thenReturn(Optional.of(new UserMain()));

        assertThrows(OtpCodeInvalid.class, () -> otpService.validarOtp(request));
    }

    @Test
    void validarOtp_OtpCodeInvalid_Expired() {
        OTPRequestDTO request = new OTPRequestDTO();
        request.setCedula("123456789");
        request.setOtp("123456");
        request.setTypeDocument("CC");
        request.setTypeUser(TypeUser.INT);

        OTPDataDTO otpDataDTO = new OTPDataDTO();
        otpDataDTO.setOtp("123456");
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, -5);
        otpDataDTO.setExpiracion(calendar.getTime());

        ConcurrentHashMap<String, OTPDataDTO> otpCache = new ConcurrentHashMap<>();
        otpCache.put(request.getCedula(), otpDataDTO);
        ReflectionTestUtils.setField(otpService, "otpCache", otpCache);

        when(userPreRegisterRepository.findOne(any(Specification.class))).thenReturn(Optional.of(new UserMain()));

        assertThrows(OtpCodeInvalid.class, () -> otpService.validarOtp(request));
    }

    @Test
    void generateOtpDependent_Success() throws IllegalAccessException, MessagingException, IOException, AffiliationsExceptionBase {
        OTPRequestDependentDTO requestDTO = new OTPRequestDependentDTO();
        requestDTO.setCedula("123456789");
        requestDTO.setDestinatario("test@example.com");
        requestDTO.setNameScreen("DependentScreen");

        OtpDependentDataDTO otpDependentDataDTO = new OtpDependentDataDTO();
        otpDependentDataDTO.setRequestDTO(requestDTO);
        otpDependentDataDTO.setFirstName("Dependent");
        otpDependentDataDTO.setSurname("User");

        ArlInformation arlInformation = new ArlInformation();
        arlInformation.setName("ARL Test");

        when(arlInformationDao.findAllArlInformation()).thenReturn(List.of(arlInformation));

        OTPDataResponseDTO responseDTO = otpService.generateOtpDependent(otpDependentDataDTO);

        assertNotNull(responseDTO);
        assertNotNull(responseDTO.getExpiracion());
        assertEquals("Ok", responseDTO.getMensaje());
        verify(emailService, times(1)).sendSimpleMessage(any(EmailDataDTO.class), anyString());
    }

    @Test
    void validateOtpDependent_Success() {
        OTPRequestDependentDTO request = new OTPRequestDependentDTO();
        request.setCedula("123456789");
        request.setOtp("123456");

        OTPDataDTO otpDataDTO = new OTPDataDTO();
        otpDataDTO.setOtp("123456");
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, 5);
        otpDataDTO.setExpiracion(calendar.getTime());

        ConcurrentHashMap<String, OTPDataDTO> otpCache = new ConcurrentHashMap<>();
        otpCache.put(request.getCedula(), otpDataDTO);
        ReflectionTestUtils.setField(otpService, "otpCache", otpCache);

        OTPDataDTO responseDTO = otpService.validateOtpDependent(request);

        assertEquals(Constant.VALIDATION_SUCCESSFUL, responseDTO.getMensaje());
    }

    @Test
    void validateOtpDependent_OtpCodeInvalid_IncorrectCode() {
        OTPRequestDependentDTO request = new OTPRequestDependentDTO();
        request.setCedula("123456789");
        request.setOtp("incorrect");

        OTPDataDTO otpDataDTO = new OTPDataDTO();
        otpDataDTO.setOtp("123456");
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, 5);
        otpDataDTO.setExpiracion(calendar.getTime());

        ConcurrentHashMap<String, OTPDataDTO> otpCache = new ConcurrentHashMap<>();
        otpCache.put(request.getCedula(), otpDataDTO);
        ReflectionTestUtils.setField(otpService, "otpCache", otpCache);

        assertThrows(OtpCodeInvalid.class, () -> otpService.validateOtpDependent(request));
    }

    @Test
    void validateOtpDependent_OtpCodeInvalid_Expired() {
        OTPRequestDependentDTO request = new OTPRequestDependentDTO();
        request.setCedula("123456789");
        request.setOtp("123456");

        OTPDataDTO otpDataDTO = new OTPDataDTO();
        otpDataDTO.setOtp("123456");
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, -5);
        otpDataDTO.setExpiracion(calendar.getTime());

        ConcurrentHashMap<String, OTPDataDTO> otpCache = new ConcurrentHashMap<>();
        otpCache.put(request.getCedula(), otpDataDTO);
        ReflectionTestUtils.setField(otpService, "otpCache", otpCache);

        assertThrows(OtpCodeInvalid.class, () -> otpService.validateOtpDependent(request));
    }

    @Test
    void updateAttemptsAndTime_Success() {
        otpService.updateAttemptsAndTime();
        verify(userPreRegisterRepository, times(1)).save(any(UserMain.class));
    }

    @Test
    void structureUserName_Success() {
        String userName = ReflectionTestUtils.invokeMethod(otpService, "structureUserName", "CC", "123", TypeUser.INT);
        assertEquals("CC-123-INT", userName);
    }

    @Test
    void getArlInformation_Success() {
        ArlInformation arlInformation = new ArlInformation();
        arlInformation.setName("ARL Test");
        when(arlInformationDao.findAllArlInformation()).thenReturn(List.of(arlInformation));

        ArlInformation result = ReflectionTestUtils.invokeMethod(otpService, "getArlInformation");

        assertEquals("ARL Test", result.getName());
    }

    @Test
    void isOtpValid_Valid() {
        OTPDataDTO otpDataDTO = new OTPDataDTO();
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, 5);
        otpDataDTO.setExpiracion(calendar.getTime());

        boolean isValid = ReflectionTestUtils.invokeMethod(otpService, "isOtpValid", otpDataDTO);

        assertTrue(isValid);
    }

    @Test
    void isOtpValid_Expired() {
        OTPDataDTO otpDataDTO = new OTPDataDTO();
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, -5);
        otpDataDTO.setExpiracion(calendar.getTime());

        boolean isValid = ReflectionTestUtils.invokeMethod(otpService, "isOtpValid", otpDataDTO);

        assertFalse(isValid);
    }

    @Test
    void generarCodigoAlfanumerico_Success() {
        ReflectionTestUtils.setField(otpService, "longitudOtp", 10);
        String codigo = ReflectionTestUtils.invokeMethod(otpService, "generarCodigoAlfanumerico");
        assertEquals(10, codigo.length());
        assertTrue(codigo.matches("[a-zA-Z0-9]+"));
    }
}