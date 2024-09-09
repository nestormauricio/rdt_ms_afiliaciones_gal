package com.gal.afiliaciones.application.service.affiliate.impl;

import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.affiliation.ErrorAffiliationProvisionService;
import com.gal.afiliaciones.config.ex.affiliation.ResponseMessageAffiliation;
import com.gal.afiliaciones.config.ex.affiliation.WSConsultIndependentWorkerFound;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ConsultIndependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ResponseConsultWorkerDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ContextConfiguration(classes = {AffiliateServiceImpl.class})
@ExtendWith(SpringExtension.class)
@DisabledInAotMode
class AffiliateServiceImplTest {

    @Autowired
    private AffiliateServiceImpl affiliateService;

    @MockBean
    private AffiliateRepository affiliateRepository;

    @MockBean
    private GenericWebClient genericWebClient;

    /**
     * Method under test:
     * {@link AffiliateServiceImpl#responseFoundAffiliate(String, String)}
     */
    @Test
    void testResponseFoundAffiliate() {
        // Arrange
        when(affiliateRepository.findOne(Mockito.<Specification<Affiliate>>any()))
                .thenThrow(new ErrorAffiliationProvisionService("Not all who wander are lost"));

        // Act and Assert
        assertThrows(ErrorAffiliationProvisionService.class, () -> affiliateService
                .responseFoundAffiliate("Identification Type", "42"));
        verify(affiliateRepository).findOne(isA(Specification.class));
    }

    /**
     * Method under test:
     * {@link AffiliateServiceImpl#responseFoundAffiliate(String, String)}
     */
    @Test
    void testResponseFoundAffiliate2() {
        // Arrange
        when(genericWebClient.consultWorkerDTO(Mockito.<ConsultIndependentWorkerDTO>any()))
                .thenReturn(new ResponseConsultWorkerDTO());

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
        when(affiliateRepository.count(Mockito.<Specification<Affiliate>>any())).thenReturn(0L);

        // Act and Assert
        assertThrows(ResponseMessageAffiliation.class, () -> affiliateService
                .responseFoundAffiliate("Identification Type", "42"));
        verify(genericWebClient).consultWorkerDTO(isA(ConsultIndependentWorkerDTO.class));
        verify(affiliateRepository).count(isA(Specification.class));
        verify(affiliateRepository).findOne(isA(Specification.class));
    }

    /**
     * Method under test:
     * {@link AffiliateServiceImpl#responseFoundAffiliate(String, String)}
     */
    @Test
    void testResponseFoundAffiliate3() {
        // Arrange
        ResponseConsultWorkerDTO responseConsultWorkerDTO = new ResponseConsultWorkerDTO();
        responseConsultWorkerDTO.setCausal(1L);
        when(genericWebClient.consultWorkerDTO(Mockito.<ConsultIndependentWorkerDTO>any()))
                .thenReturn(responseConsultWorkerDTO);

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
        when(affiliateRepository.count(Mockito.<Specification<Affiliate>>any())).thenReturn(0L);

        // Act and Assert
        assertThrows(WSConsultIndependentWorkerFound.class, () -> affiliateService
                .responseFoundAffiliate("Identification Type", "42"));
        verify(genericWebClient).consultWorkerDTO(isA(ConsultIndependentWorkerDTO.class));
        verify(affiliateRepository).count(isA(Specification.class));
        verify(affiliateRepository).findOne(isA(Specification.class));
    }

    /**
     * Method under test:
     * {@link AffiliateServiceImpl#responseFoundAffiliate(String, String)}
     */
    @Test
    void testResponseFoundAffiliate4() {
        // Arrange
        when(genericWebClient.consultWorkerDTO(Mockito.<ConsultIndependentWorkerDTO>any())).thenReturn(null);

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
        when(affiliateRepository.count(Mockito.<Specification<Affiliate>>any())).thenReturn(0L);

        // Act and Assert
        assertThrows(ResponseMessageAffiliation.class, () -> affiliateService
                .responseFoundAffiliate("Identification Type", "42"));
        verify(genericWebClient).consultWorkerDTO(isA(ConsultIndependentWorkerDTO.class));
        verify(affiliateRepository).count(isA(Specification.class));
        verify(affiliateRepository).findOne(isA(Specification.class));
    }

    /**
     * Method under test:
     * {@link AffiliateServiceImpl#responseFoundAffiliate(String, String)}
     */
    @Test
    void testResponseFoundAffiliate5() {
        // Arrange
        ResponseConsultWorkerDTO responseConsultWorkerDTO = mock(ResponseConsultWorkerDTO.class);
        when(responseConsultWorkerDTO.getCausal()).thenThrow(new AffiliationError("Not all who wander are lost"));
        when(genericWebClient.consultWorkerDTO(Mockito.<ConsultIndependentWorkerDTO>any()))
                .thenReturn(responseConsultWorkerDTO);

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
        when(affiliateRepository.count(Mockito.<Specification<Affiliate>>any())).thenReturn(0L);

        // Act and Assert
        assertThrows(AffiliationError.class, () -> affiliateService
                .responseFoundAffiliate("Identification Type", "42"));
        verify(genericWebClient).consultWorkerDTO(isA(ConsultIndependentWorkerDTO.class));
        verify(responseConsultWorkerDTO).getCausal();
        verify(affiliateRepository).count(isA(Specification.class));
        verify(affiliateRepository).findOne(isA(Specification.class));
    }

}
