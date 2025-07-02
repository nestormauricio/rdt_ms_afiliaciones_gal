package com.gal.afiliaciones.application.service.retirementreason.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import com.gal.afiliaciones.application.service.affiliate.WorkCenterService;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.economicactivity.IEconomicActivityService;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.config.ex.affiliation.ExistsRetirementAffiliationException;
import com.gal.afiliaciones.config.ex.validationpreregister.AffiliateNotFound;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.Retirement;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.RetirementReason;
import com.gal.afiliaciones.domain.model.affiliate.RetirementReasonWorker;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.economicactivity.IEconomicActivityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.retirement.RetirementRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.retirementreason.RetirementReasonDao;
import com.gal.afiliaciones.infrastructure.dao.repository.retirementreason.RetirementReasonWorkerDao;
import com.gal.afiliaciones.infrastructure.dto.retirementreason.RetirementEmployerDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import com.gal.afiliaciones.infrastructure.utils.EmailService;

@ExtendWith(MockitoExtension.class)
class RetirementReasonServiceImplTest {

    @Mock
    private RetirementReasonDao dao;
    @Mock
    private IUserPreRegisterRepository userPreRegisterRepository;
    @Mock
    private AffiliateRepository affiliationRepository;
    @Mock
    private AffiliateMercantileRepository affiliateMercantileRepository;
    @Mock
    private IEconomicActivityRepository economicActivityRepository;
    @Mock
    private AlfrescoService alfrescoService;
    @Mock
    private CollectProperties properties;
    @Mock
    private IAffiliationEmployerDomesticServiceIndependentRepository affiliationDetailRepository;
    @Mock
    private WorkCenterService workCenterService;
    @Mock
    private IEconomicActivityService economicActivityService;
    @Mock
    private FiledService filedService;
    @Mock
    private EmailService emailService;
    @Mock
    private RetirementReasonWorkerDao retirementReasonWorkerDao;
    @Mock
    private RetirementRepository retirementRepository;

    @InjectMocks
    private RetirementReasonServiceImpl retirementReasonService;

    @BeforeEach
    void setUp() {
    }

    @Test
    void findAll() {
        List<RetirementReason> retirementReasons = Collections.singletonList(new RetirementReason());
        when(dao.getAllRetriementReason()).thenReturn(retirementReasons);

        List<RetirementReason> result = retirementReasonService.findAll();

        assertEquals(retirementReasons, result);
        verify(dao, times(1)).getAllRetriementReason();
    }

    @Test
    void getCompanyInfo_AffiliateNotFound() {
        String identificationType = "NI";
        String identification = "123456789";
        when(affiliationRepository.findAll(any(Specification.class))).thenReturn(Collections.emptyList());

        assertThrows(AffiliateNotFound.class, () -> retirementReasonService.getCompanyInfo(identificationType, identification));
    }

    @Test
    void getCompanyInfo_Mercantile_ExistsRetirementAffiliationException() {
        String identificationType = "NI";
        String identification = "123456789";

        Affiliate affiliate = new Affiliate();
        affiliate.setAffiliationSubType(Constant.SUBTYPE_AFFILLATE_EMPLOYER_MERCANTILE);
        affiliate.setFiledNumber("123");
        affiliate.setNitCompany("12345");
        affiliate.setCompany("company");
        affiliate.setDocumentType("CC");
        affiliate.setDocumentNumber("123");

        AffiliateMercantile affiliateMercantile = new AffiliateMercantile();
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setFiledNumber("123");

        when(affiliationRepository.findAll(any(Specification.class))).thenReturn(Collections.singletonList(affiliate));
        when(affiliateMercantileRepository.findByFiledNumber(anyString())).thenReturn(Optional.of(affiliateMercantile));
        when(retirementRepository.findByFiledNumber(anyString())).thenReturn(Optional.of(new Retirement()));

        assertThrows(ExistsRetirementAffiliationException.class, () -> retirementReasonService.getCompanyInfo(identificationType, identification));
    }

    @Test
    void getCompanyInfo_Domestic_ExistsRetirementAffiliationException() {
        String identificationType = "CC";
        String identification = "123456789";

        Affiliate affiliate = new Affiliate();
        affiliate.setAffiliationSubType(Constant.AFFILIATION_SUBTYPE_DOMESTIC_SERVICES);
        affiliate.setFiledNumber("123");
        affiliate.setNitCompany("12345");
        affiliate.setCompany("company");
        affiliate.setDocumentType("CC");
        affiliate.setDocumentNumber("123");

        Affiliation affiliationDomestic = new Affiliation();
        affiliationDomestic.setFiledNumber("123");
        affiliationDomestic.setIdentificationDocumentType("CC");
        affiliationDomestic.setIdentificationDocumentNumber("123");
        affiliationDomestic.setFirstName("test");
        affiliationDomestic.setSecondSurname("test2");

        when(affiliationRepository.findAll(any(Specification.class))).thenReturn(Collections.singletonList(affiliate));
        when(affiliationDetailRepository.findByFiledNumber(anyString())).thenReturn(Optional.of(affiliationDomestic));
        when(retirementRepository.findByFiledNumber(anyString())).thenReturn(Optional.of(new Retirement()));

        assertThrows(ExistsRetirementAffiliationException.class, () -> retirementReasonService.getCompanyInfo(identificationType, identification));
    }

    @Test
    void retirementEmployer_UserNotFoundInDataBase() throws Exception {
        RetirementEmployerDTO request = new RetirementEmployerDTO();
        request.setIdUser(1L);
        when(userPreRegisterRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(UserNotFoundInDataBase.class, () -> retirementReasonService.retirementEmployer(request));
    }

    @Test
    void findAllRetirementReasonWorker() {
        List<RetirementReasonWorker> retirementReasonWorkers = Arrays.asList(
                new RetirementReasonWorker(2L, "reason2"),
                new RetirementReasonWorker(1L, "reason1")
        );
        when(retirementReasonWorkerDao.findAllRetirementReasonWorker()).thenReturn(retirementReasonWorkers);

        List<RetirementReasonWorker> result = retirementReasonService.findAllRetirementReasonWorker();

        assertEquals(2, result.size());
        assertEquals("reason1", result.get(0).getReason());
        assertEquals("reason2", result.get(1).getReason());

        verify(retirementReasonWorkerDao, times(1)).findAllRetirementReasonWorker();
    }
}