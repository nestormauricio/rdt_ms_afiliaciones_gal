package com.gal.afiliaciones.service.impl;

import com.gal.afiliaciones.application.service.impl.otp.OtpImpl;
import com.gal.afiliaciones.infrastructure.utils.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class OtpImplTest {
    @InjectMocks
    private OtpImpl otpService;

    @Mock
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);


    }

}
