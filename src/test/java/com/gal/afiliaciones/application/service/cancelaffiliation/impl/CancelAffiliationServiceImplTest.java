package com.gal.afiliaciones.application.service.cancelaffiliation.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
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
        assertThrows(DateCancelAffiliationException.class,
                () -> cancelAffiliationServiceImpl.consultAffiliation("42", "Document Type"));
        verify(affiliateRepository).findOne(isA(Specification.class));
    }

    /**
     * Method under test:
     * {@link CancelAffiliationServiceImpl#consultAffiliation(String, String)}
     */
    @Test
    void testConsultAffiliation2() {
        // Arrange
        Optional<Affiliate> emptyResult = Optional.empty();
        when(affiliateRepository.findOne(Mockito.<Specification<Affiliate>>any())).thenReturn(emptyResult);

        // Act and Assert
        assertThrows(CancelAffiliationNotFoundException.class,
                () -> cancelAffiliationServiceImpl.consultAffiliation("42", "Document Type"));
        verify(affiliateRepository).findOne(isA(Specification.class));
    }

    @Test
    void testConsultAffiliation3() {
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
        assertThrows(UserNotFoundInDataBase.class,
                () -> cancelAffiliationServiceImpl.consultAffiliation("42", "Document Type"));
    }

    /**
     * Method under test:
     * {@link CancelAffiliationServiceImpl#deleteByIdentification(String)}
     */
    @Test
    void testDeleteByIdentification() {
        // Arrange
        when(affiliateRepository.findAll(Mockito.<Specification<Affiliate>>any(), Mockito.<Pageable>any()))
                .thenReturn(new PageImpl<>(new ArrayList<>()));

        // Act
        cancelAffiliationServiceImpl.deleteByIdentification("Identification");

        // Assert
        verify(affiliateRepository).findAll(isA(Specification.class), isA(Pageable.class));
    }
}
