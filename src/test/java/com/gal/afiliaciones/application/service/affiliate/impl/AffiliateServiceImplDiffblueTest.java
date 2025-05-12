package com.gal.afiliaciones.application.service.affiliate.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gal.afiliaciones.application.service.GenerateCardAffiliatedService;
import com.gal.afiliaciones.application.service.KeycloakService;
import com.gal.afiliaciones.application.service.RolesUserService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.daily.DailyService;
import com.gal.afiliaciones.application.service.policy.PolicyService;
import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.DateInterviewWebRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationCancellationTimerRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IDataDocumentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.RequestChannelRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.utils.KeyCloakProvider;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ContextConfiguration(classes = {AffiliateServiceImpl.class})
@ExtendWith(SpringExtension.class)
@DisabledInAotMode
class AffiliateServiceImplDiffblueTest {
    @MockBean
    private AffiliateMercantileRepository affiliateMercantileRepository;

    @MockBean
    private AffiliateRepository affiliateRepository;

    @Autowired
    private AffiliateServiceImpl affiliateServiceImpl;

    @MockBean
    private AffiliationDependentRepository affiliationDependentRepository;

    @MockBean
    private AlfrescoService alfrescoService;

    @MockBean
    private CollectProperties collectProperties;

    @MockBean
    private DailyService dailyService;

    @MockBean
    private DateInterviewWebRepository dateInterviewWebRepository;

    @MockBean
    private GenerateCardAffiliatedService generateCardAffiliatedService;

    @MockBean
    private GenericWebClient genericWebClient;

    @MockBean
    private IAffiliationCancellationTimerRepository iAffiliationCancellationTimerRepository;

    @MockBean
    private IAffiliationEmployerDomesticServiceIndependentRepository iAffiliationEmployerDomesticServiceIndependentRepository;

    @MockBean
    private IDataDocumentRepository iDataDocumentRepository;

    @MockBean
    private IUserPreRegisterRepository iUserPreRegisterRepository;

    @MockBean
    private KeyCloakProvider keyCloakProvider;

    @MockBean
    private KeycloakService keycloakService;

    @MockBean
    private PolicyService policyService;

    @MockBean
    private RequestChannelRepository requestChannelRepository;

    @MockBean
    private RolesUserService rolesUserService;

    @MockBean
    private SendEmails sendEmails;

    /**
     * Test {@link AffiliateServiceImpl#findAffiliate(String, String)}.
     * <ul>
     *   <li>Then return longValue is one.</li>
     * </ul>
     * <p>
     * Method under test: {@link AffiliateServiceImpl#findAffiliate(String, String)}
     */
    @Test
    @DisplayName("Test findAffiliate(String, String); then return longValue is one")
    void testFindAffiliate_thenReturnLongValueIsOne() {
        // Arrange
        Affiliate affiliate = new Affiliate();
        affiliate.setAffiliationCancelled(true);
        affiliate.setAffiliationDate(LocalDate.of(1970, 1, 1).atStartOfDay());
        affiliate.setAffiliationStatus("Affiliation Status");
        affiliate.setAffiliationSubType("Affiliation Sub Type");
        affiliate.setAffiliationType("Affiliation Type");
        affiliate.setCompany("Company");
        affiliate.setCoverageStartDate(LocalDate.of(1970, 1, 1));
        affiliate.setDateAffiliateSuspend(LocalDate.of(1970, 1, 1).atStartOfDay());
        affiliate.setDocumentNumber("42");
        affiliate.setDocumentType("Document Type");
        affiliate.setFiledNumber("42");
        affiliate.setIdAffiliate(1L);
        affiliate.setIdOfficial(1L);
        affiliate.setIdPolicy(1L);
        affiliate.setNitCompany("Nit Company");
        affiliate.setNoveltyType("Novelty Type");
        affiliate.setObservation("Observation");
        affiliate.setPosition("Position");
        affiliate.setRequestChannel(1L);
        affiliate.setRetirementDate(LocalDate.of(1970, 1, 1));
        affiliate.setRisk("Risk");
        affiliate.setStatusDocument(true);
        affiliate.setUserId(1L);
        Optional<Affiliate> ofResult = Optional.of(affiliate);
        when(affiliateRepository.findFirstByDocumentTypeAndDocumentNumberOrderByFiledNumberDesc(Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(ofResult);

        // Act
        Long actualFindAffiliateResult = affiliateServiceImpl.findAffiliate("Document Type", "42");

        // Assert
        verify(affiliateRepository).findFirstByDocumentTypeAndDocumentNumberOrderByFiledNumberDesc(eq("Document Type"),
                eq("42"));
        assertEquals(1L, actualFindAffiliateResult.longValue());
    }

    /**
     * Test {@link AffiliateServiceImpl#findAffiliate(String, String)}.
     * <ul>
     *   <li>Then throw {@link AffiliateNotFoundException}.</li>
     * </ul>
     * <p>
     * Method under test: {@link AffiliateServiceImpl#findAffiliate(String, String)}
     */
    @Test
    @DisplayName("Test findAffiliate(String, String); then throw AffiliateNotFoundException")
    void testFindAffiliate_thenThrowAffiliateNotFoundException() {
        // Arrange
        when(affiliateRepository.findFirstByDocumentTypeAndDocumentNumberOrderByFiledNumberDesc(Mockito.<String>any(),
                Mockito.<String>any())).thenThrow(new AffiliateNotFoundException("An error occurred"));

        // Act and Assert
        assertThrows(AffiliateNotFoundException.class, () -> affiliateServiceImpl.findAffiliate("Document Type", "42"));
        verify(affiliateRepository).findFirstByDocumentTypeAndDocumentNumberOrderByFiledNumberDesc(eq("Document Type"),
                eq("42"));
    }
}
