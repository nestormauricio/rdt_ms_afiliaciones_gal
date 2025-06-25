package com.gal.afiliaciones.application.service.employeeupdateinfo.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.gal.afiliaciones.application.service.KeycloakService;
import com.gal.afiliaciones.config.ex.validationpreregister.AffiliateNotFound;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdetail.AffiliationDetailRepository;
import com.gal.afiliaciones.infrastructure.dto.employeeupdateinfo.UpdateInfoEmployeeIndependentRequest;
import com.gal.afiliaciones.infrastructure.dto.otp.email.EmailDataDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import com.gal.afiliaciones.infrastructure.utils.EmailService;


class UpdateInfoEmployeeInfoServiceImplTest {

    @Mock
    private EmailService emailService;
    @Mock
    private AffiliateRepository affiliateRepository;
    @Mock
    private IUserPreRegisterRepository userMainRepository;
    @Mock
    private AffiliationDetailRepository affiliationDetailRepository;
    @Mock
    private KeycloakService keycloakService;

    @InjectMocks
    private UpdateInfoEmployeeInfoServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new UpdateInfoEmployeeInfoServiceImpl(
                emailService,
                affiliateRepository,
                userMainRepository,
                affiliationDetailRepository,
                keycloakService
        );
    }

    @Test
    void updateInfoEmployeeIndependet_success_emailNotChanged() throws Exception {
        UpdateInfoEmployeeIndependentRequest request = mockRequest();
        request.setEmail("old@email.com");
        Affiliate affiliate = new Affiliate();
        affiliate.setFiledNumber("123");
        List<Affiliate> affiliates = Collections.singletonList(affiliate);

        UserMain user = new UserMain();
        user.setEmail("old@email.com");

        Affiliation affiliation = new Affiliation();
        affiliation.setEmail("old@email.com");
        affiliation.setFirstName("John");
        affiliation.setSecondName("Doe");

        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumberAndAffiliationStatusAndAffiliationType(
                any(), any(), any(), any())).thenReturn(affiliates);
        when(userMainRepository.findByIdentificationTypeAndIdentification(any(), any()))
                .thenReturn(Optional.of(user));
        when(affiliationDetailRepository.findByFiledNumber("123"))
                .thenReturn(Optional.of(affiliation));

        String result = service.updateInfoEmployeeIndependet(request);

        assertEquals(Constant.UPDATE_INFO_EMPLOYEE_INDEPENDENT, result);
        verify(keycloakService, never()).updateEmailUser(any(), any());
        verify(emailService).sendSimpleMessage(any(EmailDataDTO.class), anyString());
    }

    @Test
    void updateInfoEmployeeIndependet_affiliateNotFound() {
        UpdateInfoEmployeeIndependentRequest request = mockRequest();
        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumberAndAffiliationStatusAndAffiliationType(
                any(), any(), any(), any())).thenReturn(Collections.emptyList());
        UserMain user = new UserMain();
        when(userMainRepository.findByIdentificationTypeAndIdentification(any(), any()))
                .thenReturn(Optional.of(user));

        assertThrows(AffiliateNotFound.class, () -> {
            service.updateInfoEmployeeIndependet(request);
        });
    }

    @Test
    void updateInfoEmployeeIndependet_userNotFound() {
        UpdateInfoEmployeeIndependentRequest request = mockRequest();
        when(userMainRepository.findByIdentificationTypeAndIdentification(any(), any()))
                .thenReturn(Optional.empty());

        assertThrows(AffiliateNotFound.class, () -> {
            service.updateInfoEmployeeIndependet(request);
        });
    }

    private UpdateInfoEmployeeIndependentRequest mockRequest() {
        UpdateInfoEmployeeIndependentRequest req = new UpdateInfoEmployeeIndependentRequest();
        req.setTypeIdentification("CC");
        req.setIdentification("123456");
        req.setDepartment(01L);
        req.setCity(001L);
        req.setBis(false);
        req.setFullAddress("Main 10A");
        req.setPrimaryPhone("12345");
        req.setSecondaryPhone("67890");
        req.setEmail("new@email.com");
        return req;
    }
}