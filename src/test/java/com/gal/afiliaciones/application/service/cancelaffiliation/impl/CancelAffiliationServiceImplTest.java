package com.gal.afiliaciones.application.service.cancelaffiliation.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gal.afiliaciones.config.ex.cancelaffiliation.CancelAffiliationNotFoundException;
import com.gal.afiliaciones.config.ex.cancelaffiliation.DateCancelAffiliationException;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.cancelaffiliate.IUserMainRepository;
import com.gal.afiliaciones.infrastructure.dto.cancelaffiliate.CancelAffiliateDTO;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ContextConfiguration(classes = {CancelAffiliationServiceImpl.class})
@ExtendWith(SpringExtension.class)
@DisabledInAotMode
class CancelAffiliationServiceImplTest {
    @MockBean
    private AffiliateRepository affiliateRepository;

    @Autowired
    private CancelAffiliationServiceImpl cancelAffiliationServiceImpl;

    @MockBean
    private IUserMainRepository iUserMainRepository;

    /**
     * Method under test:
     * {@link CancelAffiliationServiceImpl#consultAffiliation(String, String)}
     */
    @Test
    void testConsultAffiliation() {
        // Arrange
        Affiliate affiliate = new Affiliate();
        affiliate.setAffiliationCancelled(true);
        LocalDate ofResult = LocalDate.of(1970, 1, 1);
        affiliate.setAffiliationDate(ofResult.atStartOfDay());
        affiliate.setAffiliationStatus("Affiliation Status");
        affiliate.setAffiliationSubType("Affiliation Sub Type");
        affiliate.setAffiliationType("Affiliation Type");
        affiliate.setCompany("Company");
        affiliate.setCoverageStartDate(LocalDate.of(1970, 1, 1));
        affiliate.setDocumentNumber("42");
        affiliate.setDocumentType("Document Type");
        affiliate.setFiledNumber("42");
        affiliate.setIdAffiliate(1L);
        affiliate.setIdPolicy(1L);
        affiliate.setIdTypeAffiliate(1L);
        affiliate.setNitCompany("Nit Company");
        affiliate.setObservation("Observation");
        affiliate.setPosition("Position");
        affiliate.setRetirementDate(LocalDate.of(1970, 1, 1));
        affiliate.setRisk("Risk");
        affiliate.setStatusDocument(true);
        affiliate.setUserId(1L);
        Optional<Affiliate> ofResult2 = Optional.of(affiliate);
        when(affiliateRepository.findOne(Mockito.<Specification<Affiliate>>any())).thenReturn(ofResult2);

        UserMain userMain = new UserMain();
        userMain.setAcceptNotification(true);
        userMain.setCompanyName("Company Name");
        userMain.setCreateDate(mock(Timestamp.class));
        userMain.setEmail("jane.doe@example.org");
        userMain.setFirstName("Jane");
        userMain.setId(1L);
        userMain.setIdentification("Identification");
        userMain.setIdentificationType("Identification Type");
        userMain.setPassword("iloveyou");
        userMain.setPhoneNumber("6625550144");
        userMain.setPhoneNumber2("6625550144");
        userMain.setPin("Pin");
        userMain.setProfile("Profile");
        userMain.setProfileImage("Profile Image");
        userMain.setSecondName("Second Name");
        userMain.setSecondSurname("Doe");
        userMain.setStatus(1L);
        userMain.setSurname("Doe");
        userMain.setUserType(1L);
        userMain.setVerificationDigit(1);
        Optional<UserMain> ofResult3 = Optional.of(userMain);
        when(iUserMainRepository.findById(Mockito.<Long>any())).thenReturn(ofResult3);

        // Act
        CancelAffiliateDTO actualConsultAffiliationResult = cancelAffiliationServiceImpl.consultAffiliation("42",
                "Document Type");

        // Assert
        verify(affiliateRepository).findOne(isA(Specification.class));
        verify(iUserMainRepository).findById(eq(1L));
        LocalDateTime affiliationDate = actualConsultAffiliationResult.getAffiliationDate();
        assertEquals("00:00", affiliationDate.toLocalTime().toString());
        LocalDate toLocalDateResult = affiliationDate.toLocalDate();
        assertEquals("1970-01-01", toLocalDateResult.toString());
        assertEquals("42", actualConsultAffiliationResult.getDocumentNumber());
        assertEquals("42", actualConsultAffiliationResult.getFiledNumber());
        assertEquals("Document Type", actualConsultAffiliationResult.getDocumentType());
        assertEquals("Doe", actualConsultAffiliationResult.getSecondSurname());
        assertEquals("Doe", actualConsultAffiliationResult.getSurname());
        assertEquals("Jane", actualConsultAffiliationResult.getFirstName());
        assertEquals("Observation", actualConsultAffiliationResult.getObservation());
        assertEquals("Second Name", actualConsultAffiliationResult.getSecondName());
        assertNull(actualConsultAffiliationResult.getTypeLinkage());
        assertEquals(1L, actualConsultAffiliationResult.getId().longValue());
        assertSame(ofResult, toLocalDateResult);
    }
    /**
     * Method under test:
     * {@link CancelAffiliationServiceImpl#consultAffiliation(String, String)}
     */
    @Test
    void testConsultAffiliation2() {
        // Arrange
        Affiliate affiliate = new Affiliate();
        affiliate.setAffiliationCancelled(true);
        affiliate.setAffiliationDate(LocalDate.of(1970, 1, 1).atStartOfDay());
        affiliate.setAffiliationStatus("Affiliation Status");
        affiliate.setAffiliationSubType("Affiliation Sub Type");
        affiliate.setAffiliationType("Affiliation Type");
        affiliate.setCompany("Company");
        affiliate.setCoverageStartDate(LocalDate.of(1970, 1, 1));
        affiliate.setDocumentNumber("42");
        affiliate.setDocumentType("Document Type");
        affiliate.setFiledNumber("42");
        affiliate.setIdAffiliate(1L);
        affiliate.setIdPolicy(1L);
        affiliate.setIdTypeAffiliate(1L);
        affiliate.setNitCompany("Nit Company");
        affiliate.setObservation("Observation");
        affiliate.setPosition("Position");
        affiliate.setRetirementDate(LocalDate.of(1970, 1, 1));
        affiliate.setRisk("Risk");
        affiliate.setStatusDocument(true);
        affiliate.setUserId(1L);
        Optional<Affiliate> ofResult = Optional.of(affiliate);
        when(affiliateRepository.findOne(Mockito.<Specification<Affiliate>>any())).thenReturn(ofResult);
        when(iUserMainRepository.findById(Mockito.<Long>any()))
                .thenThrow(new CancelAffiliationNotFoundException("An error occurred"));

        // Act and Assert
        assertThrows(CancelAffiliationNotFoundException.class,
                () -> cancelAffiliationServiceImpl.consultAffiliation("42", "Document Type"));
        verify(affiliateRepository).findOne(isA(Specification.class));
        verify(iUserMainRepository).findById(eq(1L));
    }

    /**
     * Method under test:
     * {@link CancelAffiliationServiceImpl#consultAffiliation(String, String)}
     */

    @Test
    void testConsultAffiliation3() {
        // Arrange
        Affiliate affiliate = mock(Affiliate.class);
        when(affiliate.getUserId()).thenThrow(new UserNotFoundInDataBase("Not all who wander are lost"));
        when(affiliate.getAffiliationDate()).thenReturn(LocalDate.of(1970, 1, 1).atStartOfDay());
        doNothing().when(affiliate).setAffiliationCancelled(Mockito.<Boolean>any());
        doNothing().when(affiliate).setAffiliationDate(Mockito.<LocalDateTime>any());
        doNothing().when(affiliate).setAffiliationStatus(Mockito.<String>any());
        doNothing().when(affiliate).setAffiliationSubType(Mockito.<String>any());
        doNothing().when(affiliate).setAffiliationType(Mockito.<String>any());
        doNothing().when(affiliate).setCompany(Mockito.<String>any());
        doNothing().when(affiliate).setCoverageStartDate(Mockito.<LocalDate>any());
        doNothing().when(affiliate).setDocumentNumber(Mockito.<String>any());
        doNothing().when(affiliate).setDocumentType(Mockito.<String>any());
        doNothing().when(affiliate).setFiledNumber(Mockito.<String>any());
        doNothing().when(affiliate).setIdAffiliate(Mockito.<Long>any());
        doNothing().when(affiliate).setIdPolicy(Mockito.<Long>any());
        doNothing().when(affiliate).setIdTypeAffiliate(Mockito.<Long>any());
        doNothing().when(affiliate).setNitCompany(Mockito.<String>any());
        doNothing().when(affiliate).setObservation(Mockito.<String>any());
        doNothing().when(affiliate).setPosition(Mockito.<String>any());
        doNothing().when(affiliate).setRetirementDate(Mockito.<LocalDate>any());
        doNothing().when(affiliate).setRisk(Mockito.<String>any());
        doNothing().when(affiliate).setStatusDocument(Mockito.<Boolean>any());
        doNothing().when(affiliate).setUserId(Mockito.<Long>any());
        affiliate.setAffiliationCancelled(true);
        affiliate.setAffiliationDate(LocalDate.of(1970, 1, 1).atStartOfDay());
        affiliate.setAffiliationStatus("Affiliation Status");
        affiliate.setAffiliationSubType("Affiliation Sub Type");
        affiliate.setAffiliationType("Affiliation Type");
        affiliate.setCompany("Company");
        affiliate.setCoverageStartDate(LocalDate.of(1970, 1, 1));
        affiliate.setDocumentNumber("42");
        affiliate.setDocumentType("Document Type");
        affiliate.setFiledNumber("42");
        affiliate.setIdAffiliate(1L);
        affiliate.setIdPolicy(1L);
        affiliate.setIdTypeAffiliate(1L);
        affiliate.setNitCompany("Nit Company");
        affiliate.setObservation("Observation");
        affiliate.setPosition("Position");
        affiliate.setRetirementDate(LocalDate.of(1970, 1, 1));
        affiliate.setRisk("Risk");
        affiliate.setStatusDocument(true);
        affiliate.setUserId(1L);
        Optional<Affiliate> ofResult = Optional.of(affiliate);
        when(affiliateRepository.findOne(Mockito.<Specification<Affiliate>>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(UserNotFoundInDataBase.class,
                () -> cancelAffiliationServiceImpl.consultAffiliation("42", "Document Type"));
        verify(affiliate).getAffiliationDate();
        verify(affiliate).getUserId();
        verify(affiliate).setAffiliationCancelled(eq(true));
        verify(affiliate).setAffiliationDate(isA(LocalDateTime.class));
        verify(affiliate).setAffiliationStatus(eq("Affiliation Status"));
        verify(affiliate).setAffiliationSubType(eq("Affiliation Sub Type"));
        verify(affiliate).setAffiliationType(eq("Affiliation Type"));
        verify(affiliate).setCompany(eq("Company"));
        verify(affiliate).setCoverageStartDate(isA(LocalDate.class));
        verify(affiliate).setDocumentNumber(eq("42"));
        verify(affiliate).setDocumentType(eq("Document Type"));
        verify(affiliate).setFiledNumber(eq("42"));
        verify(affiliate).setIdAffiliate(eq(1L));
        verify(affiliate).setIdPolicy(eq(1L));
        verify(affiliate).setIdTypeAffiliate(eq(1L));
        verify(affiliate).setNitCompany(eq("Nit Company"));
        verify(affiliate).setObservation(eq("Observation"));
        verify(affiliate).setPosition(eq("Position"));
        verify(affiliate).setRetirementDate(isA(LocalDate.class));
        verify(affiliate).setRisk(eq("Risk"));
        verify(affiliate).setStatusDocument(eq(true));
        verify(affiliate).setUserId(eq(1L));
        verify(affiliateRepository).findOne(isA(Specification.class));
    }

    /**
     * Method under test:
     * {@link CancelAffiliationServiceImpl#consultAffiliation(String, String)}
     */
    @Test
    void testConsultAffiliation4() {
        // Arrange
        Optional<Affiliate> emptyResult = Optional.empty();
        when(affiliateRepository.findOne(Mockito.<Specification<Affiliate>>any())).thenReturn(emptyResult);
        new UserNotFoundInDataBase("Not all who wander are lost");
        new UserNotFoundInDataBase("Not all who wander are lost");
        new UserNotFoundInDataBase("Not all who wander are lost");
        new UserNotFoundInDataBase("Not all who wander are lost");
        new UserNotFoundInDataBase("Not all who wander are lost");

        // Act and Assert
        assertThrows(CancelAffiliationNotFoundException.class,
                () -> cancelAffiliationServiceImpl.consultAffiliation("42", "Document Type"));
        verify(affiliateRepository).findOne(isA(Specification.class));
    }
    @Test
    void testConsultAffiliation5() {
        // Arrange
        Affiliate affiliate = new Affiliate();
        affiliate.setAffiliationDate(LocalDate.of(1970, 1, 1).atStartOfDay());
        affiliate.setAffiliationStatus("Affiliation Status");
        affiliate.setAffiliationSubType("Affiliation Sub Type");
        affiliate.setAffiliationType("Affiliation Type");
        affiliate.setCompany("Company");
        affiliate.setCoverageStartDate(LocalDate.of(1970, 1, 1));
        affiliate.setDocumentNumber("42");
        affiliate.setDocumentType("Document Type");
        affiliate.setIdAffiliate(1L);
        affiliate.setIdTypeAffiliate(1L);
        affiliate.setNitCompany("Nit Company");
        affiliate.setPosition("Position");
        affiliate.setRetirementDate(LocalDate.of(1970, 1, 1));
        affiliate.setRisk("Risk");
        affiliate.setUserId(1L);
        Optional<Affiliate> ofResult = Optional.of(affiliate);
        when(affiliateRepository.findOne(Mockito.<Specification<Affiliate>>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(UserNotFoundInDataBase.class,
                () -> cancelAffiliationServiceImpl.consultAffiliation("42", "Document Type"));
        verify(affiliateRepository).findOne(isA(Specification.class));
    }

    @Test
    void testConsultAffiliation6() {
        // Arrange
        Affiliate affiliate = new Affiliate();
        affiliate.setDocumentType("Document Type");
        affiliate.setDocumentNumber("42");
        affiliate.setAffiliationDate(LocalDateTime.MAX);
        Optional<Affiliate> result = Optional.of(affiliate);
        when(affiliateRepository.findOne(Mockito.<Specification<Affiliate>>any())).thenReturn(result);
        Optional<UserMain> emptyResult = Optional.empty();
        when(iUserMainRepository.findOne(Mockito.<Specification<UserMain>>any())).thenReturn(emptyResult);
        // Act and Assert
        assertThrows(DateCancelAffiliationException.class,
                () -> cancelAffiliationServiceImpl.consultAffiliation("42", "Document Type"));
    }
    /**
     * Method under test:
     * {@link CancelAffiliationServiceImpl#updateStatusCanceledAffiliate(String, String)}
     */
    @Test
    void testUpdateStatusCanceledAffiliate() {
        // Arrange
        when(affiliateRepository.findAll(Mockito.<Specification<Affiliate>>any(), Mockito.<Pageable>any()))
                .thenReturn(new PageImpl<>(new ArrayList<>()));

        // Act
        cancelAffiliationServiceImpl.updateStatusCanceledAffiliate("Identification", "Observation");

        // Assert
        verify(affiliateRepository).findAll(isA(Specification.class), isA(Pageable.class));
    }

    /**
     * Method under test:
     * {@link CancelAffiliationServiceImpl#updateStatusCanceledAffiliate(String, String)}
     */
    @Test
    void testUpdateStatusCanceledAffiliate2() {
        // Arrange
        Affiliate affiliate = new Affiliate();
        affiliate.setAffiliationCancelled(true);
        affiliate.setAffiliationDate(LocalDate.of(1970, 1, 1).atStartOfDay());
        affiliate.setAffiliationStatus("Affiliation Status");
        affiliate.setAffiliationSubType("Affiliation Sub Type");
        affiliate.setAffiliationType("Affiliation Type");
        affiliate.setCompany("Company");
        affiliate.setCoverageStartDate(LocalDate.of(1970, 1, 1));
        affiliate.setDocumentNumber("42");
        affiliate.setDocumentType("Document Type");
        affiliate.setFiledNumber("42");
        affiliate.setIdAffiliate(1L);
        affiliate.setIdPolicy(1L);
        affiliate.setIdTypeAffiliate(1L);
        affiliate.setNitCompany("Nit Company");
        affiliate.setObservation("Observation");
        affiliate.setPosition("Position");
        affiliate.setRetirementDate(LocalDate.of(1970, 1, 1));
        affiliate.setRisk("Risk");
        affiliate.setStatusDocument(true);
        affiliate.setUserId(1L);

        ArrayList<Affiliate> content = new ArrayList<>();
        content.add(affiliate);
        PageImpl<Affiliate> pageImpl = new PageImpl<>(content);

        Affiliate affiliate2 = new Affiliate();
        affiliate2.setAffiliationCancelled(true);
        affiliate2.setAffiliationDate(LocalDate.of(1970, 1, 1).atStartOfDay());
        affiliate2.setAffiliationStatus("Affiliation Status");
        affiliate2.setAffiliationSubType("Affiliation Sub Type");
        affiliate2.setAffiliationType("Affiliation Type");
        affiliate2.setCompany("Company");
        affiliate2.setCoverageStartDate(LocalDate.of(1970, 1, 1));
        affiliate2.setDocumentNumber("42");
        affiliate2.setDocumentType("Document Type");
        affiliate2.setFiledNumber("42");
        affiliate2.setIdAffiliate(1L);
        affiliate2.setIdPolicy(1L);
        affiliate2.setIdTypeAffiliate(1L);
        affiliate2.setNitCompany("Nit Company");
        affiliate2.setObservation("Observation");
        affiliate2.setPosition("Position");
        affiliate2.setRetirementDate(LocalDate.of(1970, 1, 1));
        affiliate2.setRisk("Risk");
        affiliate2.setStatusDocument(true);
        affiliate2.setUserId(1L);
        when(affiliateRepository.save(Mockito.<Affiliate>any())).thenReturn(affiliate2);
        when(affiliateRepository.findAll(Mockito.<Specification<Affiliate>>any(), Mockito.<Pageable>any()))
                .thenReturn(pageImpl);

        // Act
        cancelAffiliationServiceImpl.updateStatusCanceledAffiliate("Identification", "Observation");

        // Assert
        verify(affiliateRepository).findAll(isA(Specification.class), isA(Pageable.class));
        verify(affiliateRepository).save(isA(Affiliate.class));
    }
}
