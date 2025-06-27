package com.gal.afiliaciones.application.service.affiliate.bulkloadingdependentindependent.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.multipart.MultipartFile;

import com.gal.afiliaciones.application.service.GenerateCardAffiliatedService;
import com.gal.afiliaciones.application.service.affiliate.AffiliateService;
import com.gal.afiliaciones.application.service.affiliate.MainOfficeService;
import com.gal.afiliaciones.application.service.affiliate.recordloadbulk.RecordLoadBulkService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.excelprocessingdata.ExcelProcessingServiceData;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.application.service.policy.PolicyService;
import com.gal.afiliaciones.application.service.risk.RiskFeeService;
import com.gal.afiliaciones.application.service.workingday.WorkingDayService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.config.util.MessageErrorAge;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.DepartmentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.MunicipalityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.OccupationRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.WorkCenterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.economicactivity.IEconomicActivityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.policy.PolicyRepository;
import com.gal.afiliaciones.infrastructure.utils.Constant;


@ExtendWith(MockitoExtension.class)
class BulkLoadingDependentIndependentServiceImplTest {

    @Mock
    private SendEmails sendEmails;
    @Mock
    private FiledService filedService;
    @Mock
    private CollectProperties properties;
    @Mock
    private RiskFeeService riskFeeService;
    @Mock
    private MessageErrorAge messageErrorAge;
    @Mock
    private AlfrescoService alfrescoService;
    @Mock
    private AffiliateService affiliateService;
    @Mock
    private GenericWebClient genericWebClient;
    @Mock
    private WorkingDayService workingDayService;
    @Mock
    private MainOfficeService mainOfficeService;
    @Mock
    private AffiliateRepository affiliateRepository;
    @Mock
    private OccupationRepository occupationRepository;
    @Mock
    private WorkCenterRepository workCenterRepository;
    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private RecordLoadBulkService recordLoadBulkService;
    @Mock
    private MunicipalityRepository municipalityRepository;
    @Mock
    private AffiliationDependentRepository dependentRepository;
    @Mock
    private GenerateCardAffiliatedService cardAffiliatedService;
    @Mock
    private ExcelProcessingServiceData excelProcessingServiceData;
    @Mock
    private IUserPreRegisterRepository iUserPreRegisterRepository;
    @Mock
    private IEconomicActivityRepository iEconomicActivityRepository;
    @Mock
    private AffiliateMercantileRepository affiliateMercantileRepository;
    @Mock
    private IAffiliationEmployerDomesticServiceIndependentRepository domesticServiceIndependentRepository;
    @Mock
    private PolicyRepository policyRepository;
    @Mock
    private PolicyService policyService;
    @Mock
    private MultipartFile file;

    @InjectMocks
    private BulkLoadingDependentIndependentServiceImpl service;

    private UserMain userMain;
    private Affiliate affiliate;

    @BeforeEach
    void setUp() {
        userMain = new UserMain();
        userMain.setId(1L);
        userMain.setIdentification("123456789");
        userMain.setIdentificationType("CC");
        userMain.setFirstName("John");
        userMain.setSecondName("Doe");
        userMain.setSurname("Smith");
        userMain.setSecondSurname("Johnson");

        affiliate = new Affiliate();
        affiliate.setIdAffiliate(1L);
        affiliate.setFiledNumber("F123");
        affiliate.setDocumentType("CC");
        affiliate.setDocumentNumber("123456789");
        affiliate.setNitCompany("987654321");
        affiliate.setCompany("Test Company");
    }

    @Test
    void dataFile_shouldThrowAffiliationError_whenInvalidType() {
        // Arrange
        String type = "INVALID_TYPE";
        Long idUser = 1L;

        // Act & Assert
        assertThrows(AffiliationError.class, () -> service.dataFile(file, type, idUser));
    }

    @Test
    void dataFile_shouldThrowAffiliationError_whenUserNotFound() {
        // Arrange
        String type = Constant.TYPE_AFFILLATE_DEPENDENT;
        Long idUser = 1L;
        when(iUserPreRegisterRepository.findById(idUser)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(AffiliationError.class, () -> service.dataFile(file, type, idUser));
    }

    @Test
    void dataFile_shouldThrowAffiliationError_whenFileTypeNotExcel() {
        // Arrange
        String type = Constant.TYPE_AFFILLATE_DEPENDENT;
        Long idUser = 1L;
        when(iUserPreRegisterRepository.findById(idUser)).thenReturn(Optional.of(userMain));
        when(file.isEmpty()).thenReturn(false);
        when(file.getContentType()).thenReturn("application/pdf");

        // Act & Assert
        assertThrows(AffiliationError.class, () -> service.dataFile(file, type, idUser));
    }

    @Test
    void getTemplateByBondingType_shouldThrowAffiliationError_whenBondingTypeIsEmpty() {
        // Arrange
        String bondingType = "";

        // Act & Assert
        assertThrows(AffiliationError.class, () -> service.getTemplateByBondingType(bondingType));
    }

    @Test
    void getTemplateByBondingType_shouldReturnDocument_whenBondingTypeIsIndependent() {
        // Arrange
        String bondingType = "INDEPENDIENTE";
        String documentId = "doc123";
        String document = "document-content";
        when(properties.getIdTemplateIndependent()).thenReturn(documentId);
        when(alfrescoService.getDocument(documentId)).thenReturn(document);

        // Act
        String result = service.getTemplateByBondingType(bondingType);

        // Assert
        assertEquals(document, result);
        verify(alfrescoService).getDocument(documentId);
    }

    @Test
    void getTemplateByBondingType_shouldReturnDocument_whenBondingTypeIsDependent() {
        // Arrange
        String bondingType = "DEPENDIENTE";
        String documentId = "doc456";
        String document = "document-content-dep";
        when(properties.getIdTemplateDependent()).thenReturn(documentId);
        when(alfrescoService.getDocument(documentId)).thenReturn(document);

        // Act
        String result = service.getTemplateByBondingType(bondingType);

        // Assert
        assertEquals(document, result);
        verify(alfrescoService).getDocument(documentId);
    }

    @Test
    void downloadTemplateGuide_shouldReturnDocument() {
        // Arrange
        String documentId = "guide123";
        String document = "guide-content";
        when(properties.getIdTemplateGuide()).thenReturn(documentId);
        when(alfrescoService.getDocument(documentId)).thenReturn(document);

        // Act
        String result = service.downloadTemplateGuide();

        // Assert
        assertEquals(document, result);
        verify(alfrescoService).getDocument(documentId);
    }

    @Test
    void consultAffiliation_shouldThrowAffiliationError_whenAffiliateNotFound() {
        // Arrange
        String type = "CC";
        String number = "123456789";
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(AffiliationError.class, () -> service.consultAffiliation(type, number));
    }

    @Test
    void consultAffiliation_shouldThrowAffiliationError_whenAffiliateMercantileNotFound() {
        // Arrange
        String type = "CC";
        String number = "123456789";
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));
        when(affiliateMercantileRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(AffiliationError.class, () -> service.consultAffiliation(type, number));
    }

    @Test
    void consultAffiliation_shouldThrowAffiliationError_whenStageManagementNotAccepted() {
        // Arrange
        String type = "CC";
        String number = "123456789";
        AffiliateMercantile affiliateMercantile = new AffiliateMercantile();
        affiliateMercantile.setStageManagement("PENDING");
        
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));
        when(affiliateMercantileRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliateMercantile));

        // Act & Assert
        assertThrows(AffiliationError.class, () -> service.consultAffiliation(type, number));
    }

    @Test
    void consultAffiliation_shouldReturnBusinessName_whenEverythingValid() {
        // Arrange
        String type = "CC";
        String number = "123456789";
        AffiliateMercantile affiliateMercantile = new AffiliateMercantile();
        affiliateMercantile.setStageManagement(Constant.ACCEPT_AFFILIATION);
        affiliateMercantile.setBusinessName("Test Business");
        
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));
        when(affiliateMercantileRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliateMercantile));

        // Act
        String result = service.consultAffiliation(type, number);

        // Assert
        assertEquals("Test Business", result);
    }
    
    @Test
    void dataFileWithNumber_shouldThrowAffiliationError_whenAffiliateNotFound() {
        // Arrange
        String type = Constant.TYPE_AFFILLATE_DEPENDENT;
        String documentNumber = "123456";
        String typeDocument = "CC";
        Long idOfficial = 1L;
        
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(AffiliationError.class, () -> 
            service.dataFileWithNumber(file, type, documentNumber, typeDocument, idOfficial));
    }
}