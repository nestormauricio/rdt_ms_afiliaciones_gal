package com.gal.afiliaciones.application.service.affiliate.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.gal.afiliaciones.application.service.documentnamestandardization.DocumentNameStandardizationService;
import com.gal.afiliaciones.domain.model.affiliate.EmployerSize;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.EmployerSizeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.gal.afiliaciones.application.service.GenerateCardAffiliatedService;
import com.gal.afiliaciones.application.service.KeycloakService;
import com.gal.afiliaciones.application.service.RolesUserService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.daily.DailyService;
import com.gal.afiliaciones.application.service.policy.PolicyService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.affiliation.ErrorAffiliationProvisionService;
import com.gal.afiliaciones.config.ex.affiliation.ResponseMessageAffiliation;
import com.gal.afiliaciones.config.ex.affiliation.WSConsultIndependentWorkerFound;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.DateInterviewWebRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationCancellationTimerRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IDataDocumentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.RequestChannelRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdetail.AffiliationDetailRepository;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ConsultIndependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ResponseConsultWorkerDTO;
import com.gal.afiliaciones.infrastructure.utils.KeyCloakProvider;

@ContextConfiguration(classes = {AffiliateServiceImpl.class})
@ExtendWith(SpringExtension.class)
@DisabledInAotMode
class AffiliateServiceImplTest {

    @Autowired
    private AffiliateServiceImpl affiliateService;

    @MockBean
    private AffiliateRepository affiliateRepository;

    @MockBean
    private GenericWebClient webClient;

    @MockBean
    private RolesUserService rolesUserService;

    @MockBean
    private IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;

    @MockBean
    private SendEmails sendEmails;

    @MockBean
    private AlfrescoService alfrescoService;

    @MockBean
    private CollectProperties properties;

    @MockBean
    private IDataDocumentRepository dataDocumentRepository;

    @MockBean
    private PolicyService policyService;

    @MockBean(name = "mercantileRepository")
    private AffiliateMercantileRepository mercantileRepository;

    @MockBean
    private IAffiliationCancellationTimerRepository timerRepository;

    @MockBean(name = "affiliateMercantileRepository")
    private AffiliateMercantileRepository affiliateMercantileRepository;

    @MockBean
    private IUserPreRegisterRepository iUserPreRegisterRepository;

    @MockBean
    private DateInterviewWebRepository dateInterviewWebRepository;

    @MockBean
    private DailyService dailyService;

    @MockBean
    private GenerateCardAffiliatedService cardAffiliatedService;

    @MockBean
    private AffiliationDependentRepository dependentRepository;

    @MockBean
    private AffiliationDetailRepository affiliationDetailRepository;

    @MockBean
    private RequestChannelRepository requestChannelRepository;

    @MockBean
    private KeycloakService keycloakService;

    @MockBean
    private KeyCloakProvider keyCloakProvider;

    @MockBean
    private DocumentNameStandardizationService documentNameStandardizationService;

    @MockBean
    private EmployerSizeRepository employerSizeRepository;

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
        when(webClient.consultWorkerDTO(Mockito.<ConsultIndependentWorkerDTO>any()))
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
        verify(webClient).consultWorkerDTO(isA(ConsultIndependentWorkerDTO.class));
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
        when(webClient.consultWorkerDTO(Mockito.<ConsultIndependentWorkerDTO>any()))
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
        verify(webClient).consultWorkerDTO(isA(ConsultIndependentWorkerDTO.class));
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
        when(webClient.consultWorkerDTO(Mockito.<ConsultIndependentWorkerDTO>any())).thenReturn(null);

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
        verify(webClient).consultWorkerDTO(isA(ConsultIndependentWorkerDTO.class));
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
        when(webClient.consultWorkerDTO(Mockito.<ConsultIndependentWorkerDTO>any()))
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
        verify(webClient).consultWorkerDTO(isA(ConsultIndependentWorkerDTO.class));
        verify(responseConsultWorkerDTO).getCausal();
        verify(affiliateRepository).count(isA(Specification.class));
        verify(affiliateRepository).findOne(isA(Specification.class));
    }

    /**
     * Method under test:
     * {@link AffiliateServiceImpl#getEmployerSize(int)}
     */
    @Test
    public void testGetEmployerSize_MatchFound() {
        EmployerSize size1 = new EmployerSize(1L, 0, 1, "Unipersonal");
        EmployerSize size2 = new EmployerSize(2L, 2, 9, "Microempresa");
        EmployerSize size3 = new EmployerSize(3L, 10, 49, "Pequeña");
        EmployerSize size4 = new EmployerSize(4L, 50, 99, "Mediana");
        EmployerSize size5 = new EmployerSize(5L, 100, 999999999, "Grande");

        List<EmployerSize> sizes = Arrays.asList(size1, size2, size3, size4, size5);
        when(employerSizeRepository.findAll()).thenReturn(sizes);

        Long result = affiliateService.getEmployerSize(12);
        assertEquals(3L, result);
    }

}
