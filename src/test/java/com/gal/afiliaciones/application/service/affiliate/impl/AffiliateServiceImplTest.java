package com.gal.afiliaciones.application.service.affiliate.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.gal.afiliaciones.application.service.IUserRegisterService;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.application.service.generalnovelty.impl.GeneralNoveltyServiceImpl;
import com.gal.afiliaciones.infrastructure.client.generic.affiliatecompany.ConsultAffiliateCompanyClient;
import com.gal.afiliaciones.infrastructure.client.generic.person.PersonlClient;
import com.gal.afiliaciones.infrastructure.dao.repository.*;
import com.gal.afiliaciones.infrastructure.dao.repository.arl.ArlInformationDao;
import com.gal.afiliaciones.infrastructure.dao.repository.eps.HealthPromotingEntityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.policy.PolicyRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.retirementreason.RetirementReasonWorkerRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.jpa.domain.Specification;

import com.gal.afiliaciones.application.service.GenerateCardAffiliatedService;
import com.gal.afiliaciones.application.service.KeycloakService;
import com.gal.afiliaciones.application.service.RolesUserService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.daily.DailyService;
import com.gal.afiliaciones.application.service.documentnamestandardization.DocumentNameStandardizationService;
import com.gal.afiliaciones.application.service.policy.PolicyService;
import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.Role;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.EmployerSize;
import com.gal.afiliaciones.domain.model.affiliate.RequestChannel;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.EmployerSizeRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.RequestChannelRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdetail.AffiliationDetailRepository;
import com.gal.afiliaciones.infrastructure.dto.affiliate.DataStatusAffiliationDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.UserAffiliateDTO;
import com.gal.afiliaciones.infrastructure.dto.municipality.MunicipalityDTO;
import com.gal.afiliaciones.infrastructure.dto.salary.SalaryDTO;
import com.gal.afiliaciones.infrastructure.dto.sat.AffiliationWorkerIndependentArlDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import com.gal.afiliaciones.infrastructure.utils.KeyCloakProvider;

class AffiliateServiceImplTest {

    @Mock
    private RolesUserService rolesUserService;
    @Mock
    private AffiliateRepository affiliateRepository;
    @Mock
    private IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;
    @Mock
    private SendEmails sendEmails;
    @Mock
    private AlfrescoService alfrescoService;
    @Mock
    private CollectProperties properties;
    @Mock
    private IDataDocumentRepository dataDocumentRepository;
    @Mock
    private GenericWebClient webClient;
    @Mock
    private PolicyService policyService;
    @Mock
    private AffiliateMercantileRepository mercantileRepository;
    @Mock
    private IAffiliationCancellationTimerRepository timerRepository;
    @Mock
    private IUserPreRegisterRepository iUserPreRegisterRepository;
    @Mock
    private DateInterviewWebRepository dateInterviewWebRepository;
    @Mock
    private DailyService dailyService;
    @Mock
    private GenerateCardAffiliatedService cardAffiliatedService;
    @Mock
    private AffiliationDependentRepository dependentRepository;
    @Mock
    private RequestChannelRepository requestChannelRepository;
    @Mock
    private AffiliationDetailRepository affiliationDetailRepository;
    @Mock
    private AffiliateMercantileRepository affiliateMercantileRepository;
    @Mock
    private KeycloakService keycloakService;
    @Mock
    private DocumentNameStandardizationService documentNameStandardizationService;
    @Mock
    private EmployerSizeRepository employerSizeRepository;
    @Mock
    private KeyCloakProvider keyCloakProvider;
    @InjectMocks
    private AffiliateServiceImpl affiliateService;
    @Mock
    private ConsultAffiliateCompanyClient consultAffiliateCompanyClient;
    @Mock
    private FiledService filedService;
    @Mock
    private ArlInformationDao arlInformationDao;
    @Mock
    private MunicipalityRepository municipalityRepository;
    @Mock
    private HealthPromotingEntityRepository healthPromotingEntityRepository;
    @Mock
    private AffiliationDependentRepository affiliationDependentRepository;
    @Mock
    private PolicyRepository policyRepository;
    @Mock
    private IUserRegisterService iUserRegisterService;
    @Mock
    private PersonlClient clientPerson;

    @Mock
    private GeneralNoveltyServiceImpl generalNoveltyService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        affiliateService = new AffiliateServiceImpl(
                rolesUserService, affiliateRepository, repositoryAffiliation, sendEmails,
                alfrescoService,
                properties, dataDocumentRepository, webClient, policyService, mercantileRepository,
                timerRepository,
                iUserPreRegisterRepository, dateInterviewWebRepository, dailyService,
                cardAffiliatedService,
                dependentRepository, requestChannelRepository, affiliationDetailRepository,
                affiliateMercantileRepository,
                keycloakService, documentNameStandardizationService, employerSizeRepository,
                consultAffiliateCompanyClient, filedService, arlInformationDao, municipalityRepository,
                healthPromotingEntityRepository,
                affiliationDependentRepository, policyRepository, iUserRegisterService, clientPerson,
                generalNoveltyService, keyCloakProvider);
    }

    @Test
    void testFindAffiliationsByTypeAndNumber_independent() {
        Affiliate affiliate = new Affiliate();
        affiliate.setAffiliationType(Constant.TYPE_AFFILLATE_INDEPENDENT);
        affiliate.setFiledNumber("SOL_AFI_2025000001450");
        List<Affiliate> affiliates = List.of(affiliate);

        Affiliation affiliation = new Affiliation();
        affiliation.setContractEndDate(LocalDate.of(2024, 6, 1));

        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumber("CC", "123")).thenReturn(affiliates);
        when(repositoryAffiliation.findByFiledNumber("SOL_AFI_2025000001450"))
                .thenReturn(Optional.of(affiliation));

        List<UserAffiliateDTO> result = affiliateService.findAffiliationsByTypeAndNumber("CC", "123");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getRetirementDate()).isEqualTo("2024-06-01");
    }

    @Test
    void testFindAffiliationsByTypeAndNumber_dependent() {
        Affiliate affiliate = new Affiliate();
        affiliate.setAffiliationType(Constant.TYPE_AFFILLATE_DEPENDENT);
        affiliate.setFiledNumber("SOL_AFI_2025000001451");
        List<Affiliate> affiliates = List.of(affiliate);

        AffiliationDependent dep = new AffiliationDependent();
        dep.setEndDate(LocalDate.of(2024, 7, 1));

        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumber("CC", "456")).thenReturn(affiliates);
        when(dependentRepository.findByFiledNumber("SOL_AFI_2025000001451")).thenReturn(Optional.of(dep));

        List<UserAffiliateDTO> result = affiliateService.findAffiliationsByTypeAndNumber("CC", "456");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getRetirementDate()).isEqualTo("2024-07-01");
    }

    @Test
    void testCreateAffiliate() {
        Affiliate affiliate = new Affiliate();
        when(affiliateRepository.save(affiliate)).thenReturn(affiliate);

        Affiliate result = affiliateService.createAffiliate(affiliate);

        assertThat(result).isSameAs(affiliate);
        verify(affiliateRepository).save(affiliate);
    }

    @Test
    void testFindAll() {
        List<Affiliate> affiliates = List.of(new Affiliate(), new Affiliate());
        when(affiliateRepository.findAll()).thenReturn(affiliates);

        List<Affiliate> result = affiliateService.findAll();

        assertThat(result).hasSize(2);
        verify(affiliateRepository).findAll();
    }

    @Test
    void testGetEmployerSize() {
        EmployerSize size = new EmployerSize();
        size.setId(1L);
        size.setMinNumberWorker(1);
        size.setMaxNumberWorker(10);
        when(employerSizeRepository.findAll()).thenReturn(List.of(size));

        Long result = affiliateService.getEmployerSize(5);

        assertThat(result).isEqualTo(1L);
    }

    @Test
    void testCalculateIbcAmount_returnsSmlmvIfBelow() {
        SalaryDTO salaryDTO = new SalaryDTO();
        salaryDTO.setValue(1000L);
        when(webClient.getSmlmvByYear(anyInt())).thenReturn(salaryDTO);

        BigDecimal result = affiliateService.calculateIbcAmount(new BigDecimal("500"), new BigDecimal("10"));

        assertThat(result).isEqualTo(new BigDecimal("1000"));
    }

    @Test
    void testCalculateIbcAmount_returnsCalculatedIfAboveSmlmv() {
        SalaryDTO salaryDTO = new SalaryDTO();
        salaryDTO.setValue(100L);
        when(webClient.getSmlmvByYear(anyInt())).thenReturn(salaryDTO);

        BigDecimal result = affiliateService.calculateIbcAmount(new BigDecimal("1000"), new BigDecimal("20"));

        assertThat(result).isGreaterThan(new BigDecimal("100"));
    }

    @Test
    void testFindAffiliate_affiliationWins() {
        Affiliation aff = new Affiliation();
        aff.setId(10L);
        aff.setFiledNumber("SOL_AFI_2025000001450");
        AffiliateMercantile merc = new AffiliateMercantile();
        merc.setId(20L);
        merc.setFiledNumber("SOL_AFI_2025000001433");

        when(affiliationDetailRepository
                .findFirstByIdentificationDocumentTypeAndIdentificationDocumentNumberOrderByFiledNumberDesc(
                        "CC", "123"))
                .thenReturn(Optional.of(aff));
        when(affiliateMercantileRepository
                .findFirstByTypeDocumentIdentificationAndNumberIdentificationOrderByFiledNumberDesc(
                        "CC", "123"))
                .thenReturn(Optional.of(merc));

        Long result = affiliateService.findAffiliate("CC", "123");

        assertThat(result).isEqualTo(10L);
    }

    @Test
    void testFindAffiliate_mercantileWins() {
        Affiliation aff = new Affiliation();
        aff.setId(10L);
        aff.setFiledNumber("SOL_AFI_2025000001450");
        AffiliateMercantile merc = new AffiliateMercantile();
        merc.setId(20L);
        merc.setFiledNumber("SOL_AFI_2025000001455");

        when(affiliationDetailRepository
                .findFirstByIdentificationDocumentTypeAndIdentificationDocumentNumberOrderByFiledNumberDesc(
                        "CC", "123"))
                .thenReturn(Optional.of(aff));
        when(affiliateMercantileRepository
                .findFirstByTypeDocumentIdentificationAndNumberIdentificationOrderByFiledNumberDesc(
                        "CC", "123"))
                .thenReturn(Optional.of(merc));

        Long result = affiliateService.findAffiliate("CC", "123");

        assertThat(result).isEqualTo(20L);
    }

    @Test
    void testFindAffiliate_affiliationOnly() {
        Affiliation aff = new Affiliation();
        aff.setId(10L);
        aff.setFiledNumber("SOL_AFI_2025000001450");

        when(affiliationDetailRepository
                .findFirstByIdentificationDocumentTypeAndIdentificationDocumentNumberOrderByFiledNumberDesc(
                        "CC", "123"))
                .thenReturn(Optional.of(aff));
        when(affiliateMercantileRepository
                .findFirstByTypeDocumentIdentificationAndNumberIdentificationOrderByFiledNumberDesc(
                        "CC", "123"))
                .thenReturn(Optional.empty());

        Long result = affiliateService.findAffiliate("CC", "123");

        assertThat(result).isEqualTo(10L);
    }

    @Test
    void testFindAffiliate_mercantileOnly() {
        AffiliateMercantile merc = new AffiliateMercantile();
        merc.setId(20L);
        merc.setFiledNumber("SOL_AFI_2025000001455");

        when(affiliationDetailRepository
                .findFirstByIdentificationDocumentTypeAndIdentificationDocumentNumberOrderByFiledNumberDesc(
                        "CC", "123"))
                .thenReturn(Optional.empty());
        when(affiliateMercantileRepository
                .findFirstByTypeDocumentIdentificationAndNumberIdentificationOrderByFiledNumberDesc(
                        "CC", "123"))
                .thenReturn(Optional.of(merc));

        Long result = affiliateService.findAffiliate("CC", "123");

        assertThat(result).isEqualTo(20L);
    }

    @Test
    void testFindAffiliate_noneFound_throws() {
        when(affiliationDetailRepository
                .findFirstByIdentificationDocumentTypeAndIdentificationDocumentNumberOrderByFiledNumberDesc(
                        "CC", "123"))
                .thenReturn(Optional.empty());
        when(affiliateMercantileRepository
                .findFirstByTypeDocumentIdentificationAndNumberIdentificationOrderByFiledNumberDesc(
                        "CC", "123"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> affiliateService.findAffiliate("CC", "123"))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void testFindAllRequestChannel_sorted() {
        RequestChannel rc1 = new RequestChannel();
        rc1.setId(2L);
        RequestChannel rc2 = new RequestChannel();
        rc2.setId(1L);
        when(requestChannelRepository.findAll()).thenReturn(List.of(rc1, rc2));

        List<RequestChannel> result = affiliateService.findAllRequestChannel();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(1).getId()).isEqualTo(2L);
    }

    @Test
    void testSing_affiliationIndependent_success() {
        String filedNumber = "SOL_AFI_2025000001450";
        Affiliation affiliation = mock(Affiliation.class);
        when(affiliation.getFiledNumber()).thenReturn(filedNumber);
        when(affiliation.getTypeAffiliation()).thenReturn(Constant.TYPE_AFFILLATE_INDEPENDENT);
        when(affiliation.getStageManagement()).thenReturn("PREVIOUS_STAGE");
        when(affiliation.getIdentificationDocumentType()).thenReturn("CC");
        when(affiliation.getIdentificationDocumentNumber()).thenReturn("123");
        Affiliate affiliate = mock(Affiliate.class);
        when(affiliate.getFiledNumber()).thenReturn(filedNumber);
        when(affiliate.getAffiliationType()).thenReturn(Constant.TYPE_AFFILLATE_INDEPENDENT);
        when(affiliate.getAffiliationCancelled()).thenReturn(false);
        when(affiliate.getStatusDocument()).thenReturn(false);
        when(affiliate.getAffiliationSubType()).thenReturn("SUBTYPE");
        when(affiliate.getUserId()).thenReturn(1L);
        when(affiliate.getIdAffiliate()).thenReturn(2L);
        when(affiliate.getCompany()).thenReturn("COMPANY");
        when(repositoryAffiliation.findOne(any(Specification.class))).thenReturn(Optional.of(affiliation));
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));
        when(affiliate.getAffiliationType()).thenReturn(Constant.TYPE_AFFILLATE_INDEPENDENT);
        when(affiliate.getAffiliationSubType()).thenReturn("SUBTYPE");
        when(affiliate.getUserId()).thenReturn(1L);
        when(affiliate.getIdAffiliate()).thenReturn(2L);
        when(affiliate.getCompany()).thenReturn("COMPANY");
        when(affiliate.getAffiliationCancelled()).thenReturn(false);
        when(affiliate.getStatusDocument()).thenReturn(false);
        when(affiliation.getStageManagement()).thenReturn("PREVIOUS_STAGE");
        when(affiliation.getTypeAffiliation()).thenReturn(Constant.TYPE_AFFILLATE_INDEPENDENT);
        when(mercantileRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());

        Role role = new Role();
        role.setId(1L);
        role.setCode("ROLE");
        role.setRoleName("ROLE");
        when(rolesUserService.findByName(any())).thenReturn(role);

        affiliateService.sing(filedNumber);

        verify(policyService).createPolicy(eq("CC"), eq("123"), any(LocalDate.class), isNull(), eq(2L), eq(0L),
                eq("COMPANY"));
        verify(repositoryAffiliation).save(affiliation);
        verify(rolesUserService).updateRoleUser(eq(1L), any());
        verify(affiliateRepository).save(affiliate);
        verify(cardAffiliatedService).createCardWithoutOtp(filedNumber);
        verify(sendEmails).welcome(eq(affiliation), eq(2L), eq(Constant.TYPE_AFFILLATE_INDEPENDENT),
                eq("SUBTYPE"));
    }

    @Test
    void testSing_affiliationEmployerDomestic_success() {
        String filedNumber = "SOL_AFI_2025000001451";
        Affiliation affiliation = mock(Affiliation.class);
        when(affiliation.getFiledNumber()).thenReturn(filedNumber);
        when(affiliation.getTypeAffiliation()).thenReturn(Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC);
        when(affiliation.getStageManagement()).thenReturn("PREVIOUS_STAGE");
        when(affiliation.getIdentificationDocumentType()).thenReturn("CC");
        when(affiliation.getIdentificationDocumentNumber()).thenReturn("456");
        Affiliate affiliate = mock(Affiliate.class);
        when(affiliate.getFiledNumber()).thenReturn(filedNumber);
        when(affiliate.getAffiliationType()).thenReturn(Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC);
        when(affiliate.getAffiliationCancelled()).thenReturn(false);
        when(affiliate.getStatusDocument()).thenReturn(false);
        when(affiliate.getAffiliationSubType()).thenReturn("SUBTYPE");
        when(affiliate.getUserId()).thenReturn(1L);
        when(affiliate.getIdAffiliate()).thenReturn(2L);
        when(affiliate.getCompany()).thenReturn("COMPANY");
        when(repositoryAffiliation.findOne(any(Specification.class))).thenReturn(Optional.of(affiliation));
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));
        when(affiliate.getAffiliationType()).thenReturn(Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC);
        when(affiliate.getAffiliationSubType()).thenReturn("SUBTYPE");
        when(affiliate.getUserId()).thenReturn(1L);
        when(affiliate.getIdAffiliate()).thenReturn(2L);
        when(affiliate.getCompany()).thenReturn("COMPANY");
        when(affiliate.getAffiliationCancelled()).thenReturn(false);
        when(affiliate.getStatusDocument()).thenReturn(false);
        when(affiliation.getStageManagement()).thenReturn("PREVIOUS_STAGE");
        when(affiliation.getTypeAffiliation()).thenReturn(Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC);
        when(mercantileRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());

        Role role = new Role();
        role.setId(1L);
        role.setCode("ROLE");
        role.setRoleName("ROLE");
        when(rolesUserService.findByName(any())).thenReturn(role);

        affiliateService.sing(filedNumber);

        verify(policyService, times(2)).createPolicy(any(), any(), any(), any(), any(), any(), any());
        verify(repositoryAffiliation).save(affiliation);
        verify(rolesUserService).updateRoleUser(eq(1L), any());
        verify(affiliateRepository).save(affiliate);
        verify(sendEmails).welcome(eq(affiliation), eq(2L), eq(Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC),
                eq("SUBTYPE"));
    }

    @Test
    void testSing_affiliationNotFound_throws() {
        String filedNumber = "SOL_AFI_2025000001499";
        when(repositoryAffiliation.findOne(any(Specification.class))).thenReturn(Optional.empty());
        when(mercantileRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> affiliateService.sing(filedNumber))
                .isInstanceOf(com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException.class);
    }

    @Test
    void testSing_affiliationCancelled_throws() {
        String filedNumber = "SOL_AFI_2025000001452";
        Affiliation affiliation = new Affiliation();
        affiliation.setFiledNumber(filedNumber);
        affiliation.setTypeAffiliation(Constant.TYPE_AFFILLATE_INDEPENDENT);
        affiliation.setStageManagement("PREVIOUS_STAGE");
        Affiliate affiliate = new Affiliate();
        affiliate.setFiledNumber(filedNumber);
        affiliate.setAffiliationType(Constant.TYPE_AFFILLATE_INDEPENDENT);
        affiliate.setAffiliationCancelled(true);
        when(repositoryAffiliation.findOne(any(Specification.class))).thenReturn(Optional.of(affiliation));
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));
        // when(affiliate.getAffiliationCancelled()).thenReturn(true);
        when(mercantileRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> affiliateService.sing(filedNumber))
                .isInstanceOf(com.gal.afiliaciones.config.ex.affiliation.AffiliationError.class);
    }

    @Test
    void testSing_affiliationStatusDocument_throws() {
        String filedNumber = "SOL_AFI_2025000001453";
        Affiliation affiliation = new Affiliation();
        affiliation.setFiledNumber(filedNumber);
        affiliation.setTypeAffiliation(Constant.TYPE_AFFILLATE_INDEPENDENT);
        affiliation.setStageManagement("PREVIOUS_STAGE");
        Affiliate affiliate = mock(Affiliate.class);
        when(affiliate.getFiledNumber()).thenReturn(filedNumber);
        when(affiliate.getAffiliationType()).thenReturn(Constant.TYPE_AFFILLATE_INDEPENDENT);
        when(affiliate.getAffiliationCancelled()).thenReturn(false);
        when(affiliate.getStatusDocument()).thenReturn(true);
        when(repositoryAffiliation.findOne(any(Specification.class))).thenReturn(Optional.of(affiliation));
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));
        when(affiliate.getAffiliationCancelled()).thenReturn(Boolean.FALSE);
        when(affiliate.getStatusDocument()).thenReturn(Boolean.TRUE);
        when(mercantileRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> affiliateService.sing(filedNumber))
                .isInstanceOf(com.gal.afiliaciones.config.ex.affiliation.AffiliationError.class);
    }

    @Test
    void testSing_affiliationRegularization_throws() {
        String filedNumber = "SOL_AFI_2025000001454";
        Affiliation affiliation = mock(Affiliation.class);
        when(affiliation.getFiledNumber()).thenReturn(filedNumber);
        when(affiliation.getTypeAffiliation()).thenReturn(Constant.TYPE_AFFILLATE_INDEPENDENT);
        when(affiliation.getStageManagement()).thenReturn(Constant.REGULARIZATION);

        Affiliate affiliate = mock(Affiliate.class);
        when(affiliate.getFiledNumber()).thenReturn(filedNumber);
        when(affiliate.getAffiliationType()).thenReturn(Constant.TYPE_AFFILLATE_INDEPENDENT);
        when(affiliate.getAffiliationCancelled()).thenReturn(false);
        when(affiliate.getStatusDocument()).thenReturn(false);
        when(affiliate.getIdAffiliate()).thenReturn(2L);
        when(affiliate.getCompany()).thenReturn("COMPANY");
        when(affiliate.getAffiliationSubType()).thenReturn("SUBTYPE");
        when(repositoryAffiliation.findOne(any(Specification.class))).thenReturn(Optional.of(affiliation));
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));
        when(affiliate.getAffiliationCancelled()).thenReturn(Boolean.FALSE);
        when(affiliate.getStatusDocument()).thenReturn(Boolean.FALSE);
        when(affiliation.getStageManagement()).thenReturn(Constant.REGULARIZATION);
        when(mercantileRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> affiliateService.sing(filedNumber))
                .isInstanceOf(com.gal.afiliaciones.config.ex.affiliation.AffiliationError.class);
    }

    @Test
    void testSing_affiliateMercantile_branch() {
        String filedNumber = "SOL_AFI_2025000001500";
        Affiliation affiliation = mock(Affiliation.class);
        when(affiliation.getFiledNumber()).thenReturn(filedNumber);
        when(affiliation.getTypeAffiliation()).thenReturn(Constant.TYPE_AFFILLATE_INDEPENDENT);
        when(affiliation.getStageManagement()).thenReturn("PREVIOUS_STAGE");
        Affiliate affiliate = mock(Affiliate.class);
        when(affiliate.getFiledNumber()).thenReturn(filedNumber);
        when(affiliate.getAffiliationType()).thenReturn(Constant.TYPE_AFFILLATE_INDEPENDENT);
        when(affiliate.getAffiliationCancelled()).thenReturn(false);
        when(affiliate.getStatusDocument()).thenReturn(false);
        AffiliateMercantile merc = new AffiliateMercantile();
        merc.setFiledNumber(filedNumber);
        merc.setAffiliationCancelled(false);
        merc.setStatusDocument(false);
        merc.setStageManagement("PREVIOUS_STAGE");
        merc.setIdUserPreRegister(10L);
        merc.setTypeAffiliation(Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC);
        merc.setTypeDocumentIdentification("CC");
        merc.setNumberIdentification("789");
        merc.setDecentralizedConsecutive(0L);
        merc.setBusinessName("BUSINESS");
        merc.setDateInterview(LocalDateTime.now());
        when(repositoryAffiliation.findOne(any(Specification.class))).thenReturn(Optional.of(affiliation));
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));
        when(affiliate.getAffiliationCancelled()).thenReturn(Boolean.FALSE);
        when(affiliate.getStatusDocument()).thenReturn(Boolean.FALSE);
        when(affiliation.getStageManagement()).thenReturn("PREVIOUS_STAGE");
        when(mercantileRepository.findOne(any(Specification.class))).thenReturn(Optional.of(merc));
        UserMain userMain = new UserMain();
        userMain.setFirstName("John");
        userMain.setSurname("Doe");
        when(iUserPreRegisterRepository.findById(10L)).thenReturn(Optional.of(userMain));
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));
        Role role = new Role();
        role.setId(1L);
        role.setCode("ROLE");
        role.setRoleName("ROLE");
        when(rolesUserService.findByName(any())).thenReturn(role);
        when(affiliate.getIdAffiliate()).thenReturn(2L);
        when(affiliate.getCompany()).thenReturn("COMPANY");

        affiliateService.sing(filedNumber);

        verify(mercantileRepository).save(merc);
        verify(rolesUserService).updateRoleUser(eq(10L), any());
        verify(affiliateRepository, atLeastOnce()).save(affiliate);
        verify(sendEmails).welcomeMercantile(any());
    }

    @Test
    void testSendInformationAffilliationVolunteerToSat_sendsCorrectRequest() {
        Affiliation affiliation = new Affiliation();
        affiliation.setIdentificationDocumentType("CC");
        affiliation.setIdentificationDocumentNumber("123456");
        affiliation.setFirstName("John");
        affiliation.setSurname("Doe");
        affiliation.setMunicipalityEmployer(10L);
        affiliation.setAddressEmployer("Employer Address");
        affiliation.setSecondaryPhone1("3216549870");
        affiliation.setSecondaryEmail("employer@email.com");
        affiliation.setCityMunicipality(20L);
        affiliation.setAddress("Worker Address");
        affiliation.setPhone1("9876543210");
        affiliation.setEmail("worker@email.com");
        affiliation.setContractIbcValue(new BigDecimal("1500000"));

        // Mock webClient.getMunicipalities()
        MunicipalityDTO employerMunicipality = new MunicipalityDTO();
        employerMunicipality.setIdMunicipality(10L);
        employerMunicipality.setDivipolaCode("11001");
        MunicipalityDTO workerMunicipality = new MunicipalityDTO();
        workerMunicipality.setIdMunicipality(20L);
        workerMunicipality.setDivipolaCode("76001");
        BodyResponseConfig<List<MunicipalityDTO>> municipalitiesResponse = new BodyResponseConfig<>();
        municipalitiesResponse.setData(List.of(employerMunicipality, workerMunicipality));
        when(webClient.getMunicipalities()).thenReturn(municipalitiesResponse);

        // Mock webClient.sendAffiliationIndependentToSat
        // doNothing().when(webClient).sendAffiliationIndependentToSat(any(AffiliationWorkerIndependentArlDTO.class));

        // Call private method via reflection
        try {
            java.lang.reflect.Method method = AffiliateServiceImpl.class.getDeclaredMethod(
                    "sendInformationAffilliationVolunteerToSat", Affiliation.class, String.class);
            method.setAccessible(true);
            method.invoke(affiliateService, affiliation, "POL123");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        ArgumentCaptor<AffiliationWorkerIndependentArlDTO> captor = ArgumentCaptor
                .forClass(AffiliationWorkerIndependentArlDTO.class);
        verify(webClient).sendAffiliationIndependentToSat(captor.capture());
        AffiliationWorkerIndependentArlDTO dto = captor.getValue();

        assertThat(dto.getPolicyNumber()).isEqualTo("POL123");
        assertThat(dto.getResponsiblePersonTypeAffiliation()).isEqualTo(Constant.LEGAL_ENTITY);
        assertThat(dto.getResponsiblePersonDocumentTypeAffiliation()).isEqualTo(Constant.NI);
        assertThat(dto.getResponsiblePersonDocumentNumberAffiliation()).isEqualTo(Constant.NIT_CONTRACT_VOLUNTEER);
        assertThat(dto.getResponsiblePersonSocialReasonOrNameAffiliation())
                .isEqualTo(Constant.COMPANY_NAME_CONTRACT_VOLUNTEER);
        assertThat(dto.getWorkerDocumentType()).isEqualTo("CC");
        assertThat(dto.getWorkerDocumentNumber()).isEqualTo("123456");
        assertThat(dto.getWorkerFirstName()).isEqualTo("John");
        assertThat(dto.getWorkerLastName()).isEqualTo("Doe");
        assertThat(dto.getResponsibleAffiliationMunicipalityLocation()).isEqualTo("11001");
        assertThat(dto.getWorkerMunicipalityWork()).isEqualTo("76001");
        assertThat(dto.getResponsibleAffiliationAddressLocation()).isEqualTo("Employer Address");
        assertThat(dto.getResponsibleAffiliationPhoneFixedOrMobile()).isEqualTo(3216549870L);
        assertThat(dto.getResponsibleAffiliationEmail()).isEqualTo("employer@email.com");
        assertThat(dto.getWorkerAddressWork()).isEqualTo("Worker Address");
        assertThat(dto.getWorkerPhoneFixedOrMobile()).isEqualTo(9876543210L);
        assertThat(dto.getWorkerEmail()).isEqualTo("worker@email.com");
        assertThat(dto.getBaseContributionIncome()).isEqualTo(1500000L);
        assertThat(dto.getAffiliationArlDate()).isNotNull();
        assertThat(dto.getWorkerContributorType()).isEqualTo(Constant.INDEPENDENT_VOLUNTEER_CODE_SAT);
        assertThat(dto.getWorkerContributorSubtype()).isEqualTo(Constant.INDEPENDENT_SUBTYPE_CODE_SAT);
    }

    @Test
    void testSendInformationAffilliationVolunteerToSat_handlesMissingMunicipalityGracefully() {
        Affiliation affiliation = new Affiliation();
        affiliation.setMunicipalityEmployer(99L); // Not in mocked list
        affiliation.setCityMunicipality(100L); // Not in mocked list
        affiliation.setIdentificationDocumentType("CC");
        affiliation.setIdentificationDocumentNumber("123456");
        affiliation.setFirstName("John");
        affiliation.setSurname("Doe");
        affiliation.setAddressEmployer("Employer Address");
        affiliation.setSecondaryPhone1("3216549870");
        affiliation.setSecondaryEmail("employer@email.com");
        affiliation.setAddress("Worker Address");
        affiliation.setPhone1("9876543210");
        affiliation.setEmail("worker@email.com");
        affiliation.setContractIbcValue(new BigDecimal("1500000"));

        MunicipalityDTO municipality = new MunicipalityDTO();
        municipality.setIdMunicipality(10L);
        municipality.setDivipolaCode("11001");
        BodyResponseConfig<List<MunicipalityDTO>> municipalitiesResponse = new BodyResponseConfig<>();
        municipalitiesResponse.setData(List.of(municipality));
        when(webClient.getMunicipalities()).thenReturn(municipalitiesResponse);

        // doNothing().when(webClient).sendAffiliationIndependentToSat(any(AffiliationWorkerIndependentArlDTO.class));

        try {
            java.lang.reflect.Method method = AffiliateServiceImpl.class.getDeclaredMethod(
                    "sendInformationAffilliationVolunteerToSat", Affiliation.class, String.class);
            method.setAccessible(true);
            method.invoke(affiliateService, affiliation, "POL123");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        ArgumentCaptor<AffiliationWorkerIndependentArlDTO> captor = ArgumentCaptor
                .forClass(AffiliationWorkerIndependentArlDTO.class);
        verify(webClient).sendAffiliationIndependentToSat(captor.capture());
        AffiliationWorkerIndependentArlDTO dto = captor.getValue();

        assertThat(dto.getResponsibleAffiliationMunicipalityLocation()).isEqualTo("");
        assertThat(dto.getWorkerMunicipalityWork()).isEqualTo("");
    }

    @Test
    void testSingAffiliateMercantile_success() {
        AffiliateMercantile merc = new AffiliateMercantile();
        merc.setIdUserPreRegister(10L);
        merc.setFiledNumber("SOL_AFI_2025000001600");
        merc.setAffiliationCancelled(false);
        merc.setStatusDocument(false);
        merc.setStageManagement("PREVIOUS_STAGE");
        merc.setTypeDocumentIdentification("CC");
        merc.setNumberIdentification("123456");
        merc.setDecentralizedConsecutive(5L);
        merc.setBusinessName("BUSINESS");
        merc.setTypeAffiliation(Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC);
        merc.setDateInterview(LocalDateTime.now());

        UserMain userMain = new UserMain();
        userMain.setFirstName("Jane");
        userMain.setSurname("Smith");

        Affiliate affiliate = new Affiliate();
        affiliate.setFiledNumber("SOL_AFI_2025000001600");
        affiliate.setIdAffiliate(20L);
        affiliate.setCompany("COMPANY");

        when(iUserPreRegisterRepository.findById(10L)).thenReturn(Optional.of(userMain));
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));
        Role role = new Role();
        role.setId(1L);
        role.setCode("ROLE");
        role.setRoleName("ROLE");
        when(rolesUserService.findByName(any())).thenReturn(role);

        // Use reflection to invoke the non-public method
        try {
            java.lang.reflect.Method method = AffiliateServiceImpl.class.getDeclaredMethod(
                    "singAffiliateMercantile", AffiliateMercantile.class);
            method.setAccessible(true);
            method.invoke(affiliateService, merc);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        verify(mercantileRepository).save(merc);
        verify(rolesUserService).updateRoleUser(eq(10L), any());
        verify(policyService, times(2)).createPolicy(any(), any(), any(), any(), any(), any(), any());
        verify(affiliateRepository).save(affiliate);
        verify(sendEmails).welcomeMercantile(any());
    }

    @Test
    void testSingAffiliateMercantile_affiliationCancelled_throws() {
        AffiliateMercantile merc = new AffiliateMercantile();
        merc.setIdUserPreRegister(10L);
        merc.setFiledNumber("SOL_AFI_2025000001601");
        merc.setAffiliationCancelled(true);
        merc.setStatusDocument(false);
        merc.setStageManagement("PREVIOUS_STAGE");

        Affiliate affiliate = new Affiliate();
        affiliate.setFiledNumber("SOL_AFI_2025000001601");

        when(iUserPreRegisterRepository.findById(10L)).thenReturn(Optional.of(new UserMain()));
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));

        // Use reflection to invoke the non-public method
        try {
            java.lang.reflect.Method method = AffiliateServiceImpl.class.getDeclaredMethod(
                    "singAffiliateMercantile", AffiliateMercantile.class);
            method.setAccessible(true);
            assertThatThrownBy(() -> {
                try {
                    method.invoke(affiliateService, merc);
                } catch (java.lang.reflect.InvocationTargetException e) {
                    // Propagate the real exception thrown by the method
                    throw e.getCause();
                }
            }).isInstanceOf(com.gal.afiliaciones.config.ex.affiliation.AffiliationError.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testSingAffiliateMercantile_statusDocument_throws() {
        AffiliateMercantile merc = new AffiliateMercantile();
        merc.setIdUserPreRegister(10L);
        merc.setFiledNumber("SOL_AFI_2025000001602");
        merc.setAffiliationCancelled(false);
        merc.setStatusDocument(true);
        merc.setStageManagement("PREVIOUS_STAGE");

        Affiliate affiliate = new Affiliate();
        affiliate.setFiledNumber("SOL_AFI_2025000001602");

        when(iUserPreRegisterRepository.findById(10L)).thenReturn(Optional.of(new UserMain()));
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));

        // Use reflection to invoke the non-public method
        try {
            java.lang.reflect.Method method = AffiliateServiceImpl.class.getDeclaredMethod(
                    "singAffiliateMercantile", AffiliateMercantile.class);
            method.setAccessible(true);
            assertThatThrownBy(() -> {
                try {
                    method.invoke(affiliateService, merc);
                } catch (java.lang.reflect.InvocationTargetException e) {
                    // Propagate the real exception thrown by the method
                    throw e.getCause();
                }
            }).isInstanceOf(com.gal.afiliaciones.config.ex.affiliation.AffiliationError.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testSingAffiliateMercantile_stageManagementRegularization_throws() {
        AffiliateMercantile merc = new AffiliateMercantile();
        merc.setIdUserPreRegister(10L);
        merc.setFiledNumber("SOL_AFI_2025000001603");
        merc.setAffiliationCancelled(false);
        merc.setStatusDocument(false);
        merc.setStageManagement(Constant.REGULARIZATION);

        Affiliate affiliate = new Affiliate();
        affiliate.setFiledNumber("SOL_AFI_2025000001603");

        when(iUserPreRegisterRepository.findById(10L)).thenReturn(Optional.of(new UserMain()));
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));

        // Use reflection to invoke the non-public method
        try {
            java.lang.reflect.Method method = AffiliateServiceImpl.class.getDeclaredMethod(
                    "singAffiliateMercantile", AffiliateMercantile.class);
            method.setAccessible(true);
            assertThatThrownBy(() -> {
                try {
                    method.invoke(affiliateService, merc);
                } catch (java.lang.reflect.InvocationTargetException e) {
                    // Propagate the real exception thrown by the method
                    throw e.getCause();
                }
            }).isInstanceOf(com.gal.afiliaciones.config.ex.affiliation.AffiliationError.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testSingAffiliateMercantile_stageManagementInterviewWeb_throws() {
        AffiliateMercantile merc = new AffiliateMercantile();
        merc.setIdUserPreRegister(10L);
        merc.setFiledNumber("SOL_AFI_2025000001604");
        merc.setAffiliationCancelled(false);
        merc.setStatusDocument(false);
        merc.setStageManagement("entrevista web");

        Affiliate affiliate = new Affiliate();
        affiliate.setFiledNumber("SOL_AFI_2025000001604");

        when(iUserPreRegisterRepository.findById(10L)).thenReturn(Optional.of(new UserMain()));
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));

        // Usando reflection para invocar el método privado/protegido si no es público
        try {
            java.lang.reflect.Method method = AffiliateServiceImpl.class.getDeclaredMethod(
                    "singAffiliateMercantile", AffiliateMercantile.class);
            method.setAccessible(true);
            assertThatThrownBy(() -> {
                try {
                    method.invoke(affiliateService, merc);
                } catch (java.lang.reflect.InvocationTargetException e) {
                    // Propaga la excepción real lanzada por el método
                    throw e.getCause();
                }
            }).isInstanceOf(com.gal.afiliaciones.config.ex.affiliation.AffiliationError.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testGetDataStatusAffiliations_returnsEmptyList_whenNoAffiliates() {
        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumber("CC", "123")).thenReturn(List.of());

        List<DataStatusAffiliationDTO> result = affiliateService.getDataStatusAffiliations("123", "CC");

        assertThat(result).isEmpty();
    }

    @Test
    void testGetDataStatusAffiliations_returnsEmptyList_whenOnlyDependents() {
        Affiliate dependent = new Affiliate();
        dependent.setAffiliationType(Constant.TYPE_AFFILLATE_DEPENDENT);
        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumber("CC", "123")).thenReturn(List.of(dependent));

        List<DataStatusAffiliationDTO> result = affiliateService.getDataStatusAffiliations("123", "CC");

        assertThat(result).isEmpty();
    }

    @Test
    void testGetDataStatusAffiliations_returnsAffiliationData_whenIndependent() {
        Affiliate affiliate = new Affiliate();
        affiliate.setAffiliationType(Constant.TYPE_AFFILLATE_INDEPENDENT);
        affiliate.setFiledNumber("SOL_AFI_2025000001450");
        affiliate.setIdAffiliate(1L);
        affiliate.setDateAffiliateSuspend(LocalDateTime.of(2024, 6, 1, 0, 0, 0));
        affiliate.setIdOfficial(10L);

        Affiliation affiliation = new Affiliation();
        affiliation.setFiledNumber("SOL_AFI_2025000001450");
        affiliation.setStageManagement("ACTIVE");
        affiliation.setContractEndDate(LocalDate.of(2024, 12, 31));

        UserMain userMain = new UserMain();
        userMain.setFirstName("Jane");
        userMain.setSurname("Smith");

        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumber("CC", "123")).thenReturn(List.of(affiliate));
        when(repositoryAffiliation.findByFiledNumber("SOL_AFI_2025000001450")).thenReturn(Optional.of(affiliation));
        when(iUserPreRegisterRepository.findById(10L)).thenReturn(Optional.of(userMain));

        List<DataStatusAffiliationDTO> result = affiliateService.getDataStatusAffiliations("123", "CC");

        assertThat(result).hasSize(1);
        DataStatusAffiliationDTO dto = result.get(0);
        assertThat(dto.getFiledNumber()).isEqualTo("SOL_AFI_2025000001450");
        assertThat(dto.getStageManagement()).isEqualTo("ACTIVE");
        assertThat(dto.getNameOfficial()).isEqualTo("Jane Smith");
    }

    @Test
    void testGetDataStatusAffiliations_returnsAffiliationData_whenMercantile() {
        Affiliate affiliate = new Affiliate();
        affiliate.setAffiliationType("OTHER_TYPE");
        affiliate.setFiledNumber("SOL_AFI_2025000001455");
        affiliate.setIdAffiliate(2L);

        AffiliateMercantile mercantile = new AffiliateMercantile();
        mercantile.setFiledNumber("SOL_AFI_2025000001455");
        mercantile.setStageManagement("ACTIVE");

        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumber("CC", "789")).thenReturn(List.of(affiliate));
        when(repositoryAffiliation.findByFiledNumber("SOL_AFI_2025000001455")).thenReturn(Optional.empty());
        when(mercantileRepository.findByFiledNumber("SOL_AFI_2025000001455")).thenReturn(Optional.of(mercantile));

        List<DataStatusAffiliationDTO> result = affiliateService.getDataStatusAffiliations("789", "CC");

        assertThat(result).hasSize(1);
        DataStatusAffiliationDTO dto = result.get(0);
        assertThat(dto.getFiledNumber()).isEqualTo("SOL_AFI_2025000001455");
        assertThat(dto.getStageManagement()).isEqualTo("ACTIVE");
    }

    @Test
    void testGetDataStatusAffiliations_filtersOutNullStageManagement() {
        Affiliate affiliate = new Affiliate();
        affiliate.setAffiliationType(Constant.TYPE_AFFILLATE_INDEPENDENT);
        affiliate.setFiledNumber("SOL_AFI_2025000001450");

        Affiliation affiliation = new Affiliation();
        affiliation.setFiledNumber("SOL_AFI_2025000001450");
        affiliation.setStageManagement(null);

        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumber("CC", "123")).thenReturn(List.of(affiliate));
        when(repositoryAffiliation.findByFiledNumber("SOL_AFI_2025000001450")).thenReturn(Optional.of(affiliation));

        List<DataStatusAffiliationDTO> result = affiliateService.getDataStatusAffiliations("123", "CC");

        assertThat(result).isEmpty();
    }
}
