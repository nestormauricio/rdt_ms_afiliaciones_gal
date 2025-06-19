package com.gal.afiliaciones.application.service.affiliate.impl;

import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.MainOffice;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateActivityEconomic;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.MainOfficeRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateMercantileSpecification;
import com.gal.afiliaciones.infrastructure.dto.affiliate.MainOfficeGrillaDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import com.gal.afiliaciones.application.service.affiliate.WorkCenterService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.WorkCenter;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.economicactivity.IEconomicActivityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.MainOfficeSpecification;
import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.MainOfficeDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.Optional;
import java.util.Collections;
import java.util.List;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {MainOfficeServiceImpl.class})
class MainOfficeServiceImplTest {

    @MockBean private MainOfficeRepository repository;
    @MockBean private SendEmails sendEmails;
    @MockBean private WorkCenterService workCenterService;
    @MockBean private AffiliateRepository affiliateRepository;
    @MockBean private IUserPreRegisterRepository iUserPreRegisterRepository;
    @MockBean private IEconomicActivityRepository economicActivityRepository;
    @MockBean private AffiliateMercantileRepository affiliateMercantileRepository;
    @MockBean private AffiliationDependentRepository affiliationDependentRepository;
    @MockBean private IAffiliationEmployerDomesticServiceIndependentRepository domesticServiceIndependentRepository;

    @Autowired
    private MainOfficeServiceImpl mainOfficeService;

    @Captor
    ArgumentCaptor<MainOffice> mainOfficeCaptor;

    private UserMain userMain;
    private Affiliate affiliate;
    private AffiliateMercantile affiliateMercantile;
    private EconomicActivity economicActivity1;
    private EconomicActivity economicActivity2;
    private MainOffice existingMainOffice;
    private MainOffice existingOfficeToUpdate;
    private EconomicActivity economicActivity3; // New activity for update

    @BeforeEach
    void setUp() {
        userMain = new UserMain();
        userMain.setId(1L);
        userMain.setIdentificationType("CC");
        userMain.setIdentification("123456789");
        userMain.setFirstName("Test");
        userMain.setSurname("User");
        userMain.setEmail("test.user@example.com");

        affiliate = new Affiliate();
        affiliate.setIdAffiliate(1L);
        affiliate.setFiledNumber("F123");
        affiliate.setCompany("Test Company");
        affiliate.setNitCompany("987654321");
        affiliate.setDocumentType("CC");
        affiliate.setDocumentNumber("123456789");

        affiliateMercantile = new AffiliateMercantile();
        affiliateMercantile.setEmail("merc@example.com");

        economicActivity1 = new EconomicActivity();
        economicActivity1.setId(101L);
        economicActivity1.setClassRisk("1");
        economicActivity1.setCodeCIIU("0111");
        economicActivity1.setAdditionalCode("01");
        economicActivity1.setDescription("Activity 1");

        economicActivity2 = new EconomicActivity();
        economicActivity2.setId(102L);
        economicActivity2.setClassRisk("2");
        economicActivity2.setCodeCIIU("0222");
        economicActivity2.setAdditionalCode("02");
        economicActivity2.setDescription("Activity 2");

        existingMainOffice = new MainOffice();
        existingMainOffice.setId(99L);
        existingMainOffice.setOfficeManager(userMain);
        existingMainOffice.setMain(true);
        existingMainOffice.setCode("S0000");

        existingOfficeToUpdate = new MainOffice();
        existingOfficeToUpdate.setId(50L);
        existingOfficeToUpdate.setOfficeManager(userMain);
        existingOfficeToUpdate.setMain(false); // Not the main office
        existingOfficeToUpdate.setCode("S0050");
        existingOfficeToUpdate.setMainOfficeName("Office To Update");
        existingOfficeToUpdate.setAddress("Old Address 456");
        existingOfficeToUpdate.setIdDepartment(5L);
        existingOfficeToUpdate.setIdCity(101L);
        existingOfficeToUpdate.setMainOfficePhoneNumber("3109998888");
        existingOfficeToUpdate.setMainOfficeEmail("update.me@example.com");
        existingOfficeToUpdate.setMainOfficeZone(Constant.URBAN_ZONE);
        existingOfficeToUpdate.setTypeDocumentResponsibleHeadquarters("CC");
        existingOfficeToUpdate.setNumberDocumentResponsibleHeadquarters("111222333");
        existingOfficeToUpdate.setFirstNameResponsibleHeadquarters("OldResp");
        existingOfficeToUpdate.setSurnameResponsibleHeadquarters("OldSible");
        existingOfficeToUpdate.setPhoneOneResponsibleHeadquarters("3151112233");
        existingOfficeToUpdate.setEmailResponsibleHeadquarters("old.resp@example.com");


        economicActivity3 = new EconomicActivity();
        economicActivity3.setId(103L);
        economicActivity3.setClassRisk("3");
        economicActivity3.setCodeCIIU("0333");
        economicActivity3.setAdditionalCode("03");
        economicActivity3.setDescription("Activity 3");

        // Reset existingMainOffice code for code generation tests if needed
        existingMainOffice.setCode("S0000");
    }


    @Test
    void testGetAllMainOffices_Success_OfficesFound() {
        // Arrange
        Long idUser = 1L;
        UserMain userManager = new UserMain();
        userManager.setId(idUser);

        MainOffice office1 = new MainOffice();
        office1.setId(10L);
        office1.setCode("S0001");
        office1.setMainOfficeName("Office One");
        office1.setAddress("123 Main St");
        office1.setIdDepartment(5L);
        office1.setIdCity(101L);
        office1.setOfficeManager(userManager);
        office1.setMain(true);

        MainOffice office2 = new MainOffice();
        office2.setId(11L);
        office2.setCode("S0002");
        office2.setMainOfficeName("Office Two");
        office2.setAddress("456 Side St");
        office2.setIdDepartment(5L);
        office2.setIdCity(102L);
        office2.setOfficeManager(userManager);
        office2.setMain(false);

        List<MainOffice> mockOffices = List.of(office1, office2);

        Mockito.when(repository.findAll(ArgumentMatchers.<Specification<MainOffice>>any())).thenReturn(mockOffices);

        // Act
        List<MainOfficeGrillaDTO> result = mainOfficeService.getAllMainOffices(idUser);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());

        MainOfficeGrillaDTO dto1 = result.get(0);
        assertEquals(office1.getId(), dto1.getId());
        assertEquals(office1.getCode(), dto1.getCode());
        assertEquals(office1.getMainOfficeName(), dto1.getMainOfficeName());
        assertEquals(office1.getAddress(), dto1.getAddress());
        assertEquals(office1.getIdDepartment(), dto1.getIdDepartment());
        assertEquals(office1.getIdCity(), dto1.getIdCity());
        assertEquals(office1.getMain(), dto1.getMain());

        MainOfficeGrillaDTO dto2 = result.get(1);
        assertEquals(office2.getId(), dto2.getId());
        assertEquals(office2.getCode(), dto2.getCode());
        assertEquals(office2.getMainOfficeName(), dto2.getMainOfficeName());

        Mockito.verify(repository, Mockito.times(1)).findAll(ArgumentMatchers.<Specification<MainOffice>>any());
    }

    @Test
    void testGetAllMainOffices_Success_NoOfficesFound() {
        // Arrange
        Long idUser = 2L;
        Mockito.when(repository.findAll(ArgumentMatchers.<Specification<MainOffice>>any())).thenReturn(Collections.emptyList());

        // Act
        List<MainOfficeGrillaDTO> result = mainOfficeService.getAllMainOffices(idUser);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        Mockito.verify(repository, Mockito.times(1)).findAll(ArgumentMatchers.<Specification<MainOffice>>any());
    }

    @Test
    void testGetAllMainOffices_Error_RepositoryException() {
        // Arrange
        Long idUser = 3L;
        String errorMessage = "Database connection failed";
        Mockito.when(repository.findAll(ArgumentMatchers.<Specification<MainOffice>>any()))
               .thenThrow(new DataAccessResourceFailureException(errorMessage));

        // Act & Assert
        DataAccessResourceFailureException exception = assertThrows(DataAccessResourceFailureException.class, () -> {
            mainOfficeService.getAllMainOffices(idUser);
        });

        assertEquals(errorMessage, exception.getMessage());
        Mockito.verify(repository, Mockito.times(1)).findAll(ArgumentMatchers.<Specification<MainOffice>>any());
    }

    // --- Tests for saveMainOffice(MainOfficeDTO) ---

    private MainOfficeDTO createValidMainOfficeDTO(boolean isMain) {
        MainOfficeDTO dto = new MainOfficeDTO();
        dto.setOfficeManager(userMain.getId());
        dto.setMainOfficeName("New Office");
        dto.setMainOfficeZone(Constant.URBAN_ZONE);
        dto.setMainOfficePhoneNumber("3101234567");
        dto.setMainOfficeEmail("new.office@example.com");
        dto.setMain(isMain);
        dto.setTypeDocumentResponsibleHeadquarters("CC");
        dto.setNumberDocumentResponsibleHeadquarters("123456789");
        dto.setFirstNameResponsibleHeadquarters("Resp");
        dto.setSurnameResponsibleHeadquarters("Onsible");
        dto.setPhoneOneResponsibleHeadquarters("3117654321");
        dto.setEmailResponsibleHeadquarters("resp.onsible@example.com");

        AddressDTO addressDTO = new AddressDTO();
        addressDTO.setIdDepartment(5L);
        addressDTO.setIdCity(101L);
        addressDTO.setAddress("New Address 123");
        dto.setAddressDTO(addressDTO);

        List<Long> activities = new ArrayList<>();
        activities.add(economicActivity1.getId());
        activities.add(economicActivity2.getId());
        dto.setEconomicActivity(activities);

        return dto;
    }

    @Test
    void testSaveMainOffice_Success_NewMainTrue() {
        // Arrange
        MainOfficeDTO dto = createValidMainOfficeDTO(true);
        String expectedCode = "S0001";

        when(repository.findAll(any(Specification.class))).thenReturn(Collections.emptyList()); // Address & Name check
        when(iUserPreRegisterRepository.findById(userMain.getId())).thenReturn(Optional.of(userMain));
        when(economicActivityRepository.findById(economicActivity1.getId())).thenReturn(Optional.of(economicActivity1));
        when(economicActivityRepository.findById(economicActivity2.getId())).thenReturn(Optional.of(economicActivity2));
        when(workCenterService.getWorkCenterByCodeAndIdUser(anyString(), eq(userMain))).thenReturn(null);
        when(workCenterService.getNumberCode(userMain)).thenReturn(0L);
        when(workCenterService.saveWorkCenter(any(WorkCenter.class))).thenReturn(new WorkCenter());
        when(repository.findAll(Sort.by(Sort.Direction.DESC, "code"))).thenReturn(List.of(existingMainOffice)); // For code generation
        when(repository.findAll(MainOfficeSpecification.findAllByIdUser(userMain.getId()))).thenReturn(Collections.emptyList()); // No existing offices for user
        // Mock findOne for the first check (if needed elsewhere, keep it)
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));
        // *** ADD THIS MOCK: Mock findAll for findByNumberAndTypeDocument ***
        when(affiliateRepository.findAll(ArgumentMatchers.<Specification<Affiliate>>any())).thenReturn(List.of(affiliate));
        when(affiliateMercantileRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliateMercantile)); // Find affiliation type
        when(domesticServiceIndependentRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());
        doNothing().when(sendEmails).sendEmailHeadquarters(anyMap(), anyString());
        when(repository.save(mainOfficeCaptor.capture())).thenAnswer(invocation -> {
            MainOffice savedOffice = invocation.getArgument(0);
            savedOffice.setId(100L); // Simulate saving and getting an ID
            // Simulate code assignment if it's the new office being saved
            if (savedOffice.getCode() == null || savedOffice.getCode().isEmpty()) {
                 savedOffice.setCode(expectedCode);
            }
            return savedOffice;
        });


        // Act
        MainOffice result = mainOfficeService.saveMainOffice(dto);

        // Assert
        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals(expectedCode, result.getCode());
        assertEquals(dto.getMainOfficeName(), result.getMainOfficeName());
        assertTrue(result.getMain()); // Should be main as it's the first one

        verify(iUserPreRegisterRepository).findById(userMain.getId());
        verify(economicActivityRepository, times(2)).findById(anyLong());
        verify(workCenterService, times(2)).getWorkCenterByCodeAndIdUser(anyString(), eq(userMain));
        verify(workCenterService, times(2)).getNumberCode(userMain);
        verify(workCenterService, times(2)).saveWorkCenter(any(WorkCenter.class));
        verify(repository).findAll(Sort.by(Sort.Direction.DESC, "code"));
        // Verify findAll was called by findByNumberAndTypeDocument
        verify(affiliateRepository).findAll(ArgumentMatchers.<Specification<Affiliate>>any());
        verify(affiliateMercantileRepository).findOne(any(Specification.class));
        verify(domesticServiceIndependentRepository).findOne(any(Specification.class));
        verify(sendEmails).sendEmailHeadquarters(anyMap(), eq(affiliateMercantile.getEmail()));
        verify(repository).save(mainOfficeCaptor.capture()); // Saved the new office
        assertEquals(expectedCode, mainOfficeCaptor.getValue().getCode());
        assertTrue(mainOfficeCaptor.getValue().getMain());
    }

     @Test
    void testSaveMainOffice_Success_NewMainFalseExistingMain() {
        // Arrange
        MainOfficeDTO dto = createValidMainOfficeDTO(false); // Requesting not main
        String expectedCode = "S0001";

        when(repository.findAll(any(Specification.class))).thenReturn(Collections.emptyList()); // Address & Name check pass
        when(iUserPreRegisterRepository.findById(userMain.getId())).thenReturn(Optional.of(userMain));
        when(economicActivityRepository.findById(economicActivity1.getId())).thenReturn(Optional.of(economicActivity1));
        when(economicActivityRepository.findById(economicActivity2.getId())).thenReturn(Optional.of(economicActivity2));
        when(workCenterService.getWorkCenterByCodeAndIdUser(anyString(), eq(userMain))).thenReturn(null);
        when(workCenterService.getNumberCode(userMain)).thenReturn(0L);
        when(workCenterService.saveWorkCenter(any(WorkCenter.class))).thenReturn(new WorkCenter());
        when(repository.findAll(Sort.by(Sort.Direction.DESC, "code"))).thenReturn(List.of(existingMainOffice)); // For code generation
        when(repository.findAll(MainOfficeSpecification.findAllByIdUser(userMain.getId()))).thenReturn(List.of(existingMainOffice)); // Existing office for user
        when(repository.findAll(MainOfficeSpecification.findByMainTrue(userMain.getId()))).thenReturn(List.of(existingMainOffice)); // Find the current main one
        // Mock findOne (if needed elsewhere)
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));
        // *** ADD THIS MOCK: Mock findAll for findByNumberAndTypeDocument ***
        when(affiliateRepository.findAll(ArgumentMatchers.<Specification<Affiliate>>any())).thenReturn(List.of(affiliate));
        when(affiliateMercantileRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliateMercantile));
        when(domesticServiceIndependentRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());
        doNothing().when(sendEmails).sendEmailHeadquarters(anyMap(), anyString());

        // Capture saves: first for updating old main, second for saving new one
        when(repository.save(mainOfficeCaptor.capture())).thenAnswer(invocation -> {
            MainOffice savedOffice = invocation.getArgument(0);
            if (savedOffice.getId() == null) { // Saving the new office
                savedOffice.setId(101L);
                savedOffice.setCode(expectedCode);
            }
            return savedOffice;
        });

        // Act
        MainOffice result = mainOfficeService.saveMainOffice(dto);

        // Assert
        assertNotNull(result);
        assertEquals(101L, result.getId());
        assertEquals(expectedCode, result.getCode());

        // Verify mocks
        verify(iUserPreRegisterRepository).findById(userMain.getId());
        verify(economicActivityRepository, times(2)).findById(anyLong());
        verify(repository).findAll(Sort.by(Sort.Direction.DESC, "code"));
        // Verify findAll was called by findByNumberAndTypeDocument
        verify(affiliateRepository).findAll(ArgumentMatchers.<Specification<Affiliate>>any());
        verify(affiliateMercantileRepository).findOne(any(Specification.class));
        verify(domesticServiceIndependentRepository).findOne(any(Specification.class));
        verify(sendEmails).sendEmailHeadquarters(anyMap(), eq(affiliateMercantile.getEmail()));

    }

    @Test
    void testSaveMainOffice_Error_AddressExists() {
        // Arrange
        MainOfficeDTO dto = createValidMainOfficeDTO(true);
        // Modify when(): Use any() to match the Specification argument
        when(repository.findAll(ArgumentMatchers.<Specification<MainOffice>>any()))
                .thenReturn(List.of(new MainOffice())); // Simulate address exists

        // Act & Assert
        AffiliationError exception = assertThrows(AffiliationError.class, () -> {
            mainOfficeService.saveMainOffice(dto);
        });
        assertEquals("La sede ya se encuentra creada, Valida la información y vuelve a intentar", exception.getError().getMessage());
        // Modify verify(): Use any() to match the Specification argument
        verify(repository).findAll(ArgumentMatchers.<Specification<MainOffice>>any());
        verify(repository, never()).save(any());
    }

    @Test
    void testSaveMainOffice_Error_NameExists() {
        // Arrange
        MainOfficeDTO dto = createValidMainOfficeDTO(true);
        // First findAll call (address check) should return empty list
        when(repository.findAll(ArgumentMatchers.<Specification<MainOffice>>any()))
                .thenReturn(Collections.emptyList()) // Address check passes
                // Second findAll call (name check) should return a list
                .thenReturn(List.of(new MainOffice())); // Simulate name exists

        // Act & Assert
        AffiliationError exception = assertThrows(AffiliationError.class, () -> {
            mainOfficeService.saveMainOffice(dto);
        });
        assertEquals("La sede ya se encuentra creada, Valida la información y vuelve a intentar", exception.getError().getMessage());
        // Verify findAll was called twice with any Specification
        verify(repository, times(2)).findAll(ArgumentMatchers.<Specification<MainOffice>>any());
        verify(repository, never()).save(any());
    }

     @Test
    void testSaveMainOffice_Error_InvalidPhone() {
        // Arrange
        MainOfficeDTO dto = createValidMainOfficeDTO(true);
        dto.setMainOfficePhoneNumber("123"); // Invalid phone

        when(repository.findAll(any(Specification.class))).thenReturn(Collections.emptyList()); // Address & Name check pass

        // Act & Assert
        AffiliationError exception = assertThrows(AffiliationError.class, () -> {
            mainOfficeService.saveMainOffice(dto);
        });
        assertEquals(Constant.PHONE, exception.getError().getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void testSaveMainOffice_Error_UserNotFound() {
        // Arrange
        MainOfficeDTO dto = createValidMainOfficeDTO(true);
        when(repository.findAll(any(Specification.class))).thenReturn(Collections.emptyList()); // Address & Name check pass
        when(iUserPreRegisterRepository.findById(dto.getOfficeManager())).thenReturn(Optional.empty()); // User not found

        // Act & Assert
        AffiliationError exception = assertThrows(AffiliationError.class, () -> {
            mainOfficeService.saveMainOffice(dto);
        });
        assertEquals(Constant.USER_NOT_FOUND, exception.getError().getMessage());
        verify(iUserPreRegisterRepository).findById(dto.getOfficeManager());
        verify(repository, never()).save(any());
    }

    @Test
    void testSaveMainOffice_Error_EconomicActivityNotFound() {
        // Arrange
        MainOfficeDTO dto = createValidMainOfficeDTO(true);
        Long nonExistentActivityId = 999L;
        dto.getEconomicActivity().add(nonExistentActivityId); // Add an ID that won't be found

        when(repository.findAll(any(Specification.class))).thenReturn(Collections.emptyList()); // Address & Name check pass
        when(iUserPreRegisterRepository.findById(userMain.getId())).thenReturn(Optional.of(userMain));
        when(economicActivityRepository.findById(economicActivity1.getId())).thenReturn(Optional.of(economicActivity1));
        when(economicActivityRepository.findById(economicActivity2.getId())).thenReturn(Optional.of(economicActivity2));
        when(economicActivityRepository.findById(nonExistentActivityId)).thenReturn(Optional.empty()); // Simulate not found

        // Act & Assert
        AffiliationError exception = assertThrows(AffiliationError.class, () -> {
            mainOfficeService.saveMainOffice(dto);
        });
        assertTrue(exception.getError().getMessage().contains("No se encontro la actividad economica con id: " + nonExistentActivityId));
        verify(economicActivityRepository, times(3)).findById(anyLong()); // Called for all 3 IDs
        verify(repository, never()).save(any());
    }
    // --- Tests for findId ---

    @Test
    void testFindId_Success_OfficeFound() {
        // Arrange
        Long officeId = 150L;
        MainOffice foundOffice = new MainOffice();
        foundOffice.setId(officeId);
        foundOffice.setCode("S0150");
        foundOffice.setMainOfficeName("Found Office");
        foundOffice.setMainOfficeZone(Constant.RURAL_ZONE);
        foundOffice.setAddress("789 Found St");
        foundOffice.setIdDepartment(10L);
        foundOffice.setIdCity(202L);
        foundOffice.setMainOfficePhoneNumber("3209876543");
        foundOffice.setMainOfficeEmail("found.office@example.com");
        foundOffice.setMain(false);
        foundOffice.setOfficeManager(userMain); // Use userMain from setUp
        // Address properties (copied by BeanUtils)
        foundOffice.setIdMainStreet(1L);
        // Responsible person properties (copied by BeanUtils)
        foundOffice.setTypeDocumentResponsibleHeadquarters("CC");
        foundOffice.setNumberDocumentResponsibleHeadquarters("987654321");
        foundOffice.setFirstNameResponsibleHeadquarters("Resp");
        foundOffice.setSecondNameResponsibleHeadquarters("Onse");
        foundOffice.setSurnameResponsibleHeadquarters("Able");
        foundOffice.setSecondSurnameResponsibleHeadquarters("Person");
        foundOffice.setPhoneOneResponsibleHeadquarters("3121112233");
        foundOffice.setPhoneTwoResponsibleHeadquarters("3134445566");
        foundOffice.setEmailResponsibleHeadquarters("responsible@example.com");
        Optional<AffiliateMercantile> affiliateMercantile = Optional.of(new AffiliateMercantile());
        foundOffice.setIdAffiliate(150L);

        EconomicActivity economicActivity1 = new EconomicActivity();
        economicActivity1.setId(101L);
        AffiliateActivityEconomic affiliateActivityEconomic =  new AffiliateActivityEconomic();
        affiliateActivityEconomic.setActivityEconomic(economicActivity1);

        EconomicActivity economicActivity2 = new EconomicActivity();
        AffiliateActivityEconomic affiliateActivityEconomic2 =  new AffiliateActivityEconomic();
        affiliateActivityEconomic2.setActivityEconomic(economicActivity2);

        EconomicActivity economicActivity3 = new EconomicActivity();
        AffiliateActivityEconomic affiliateActivityEconomic3 =  new AffiliateActivityEconomic();
        affiliateActivityEconomic3.setActivityEconomic(economicActivity3);

        EconomicActivity economicActivity4 = new EconomicActivity();
        AffiliateActivityEconomic affiliateActivityEconomic4 =  new AffiliateActivityEconomic();
        affiliateActivityEconomic4.setActivityEconomic(economicActivity4);

        EconomicActivity economicActivity5 = new EconomicActivity();
        AffiliateActivityEconomic affiliateActivityEconomic5 =  new AffiliateActivityEconomic();
        affiliateActivityEconomic5.setActivityEconomic(economicActivity5);

        affiliateMercantile.get().setEconomicActivity(List.of(
                affiliateActivityEconomic,
                affiliateActivityEconomic2,
                affiliateActivityEconomic3,
                affiliateActivityEconomic4,
                affiliateActivityEconomic5));

        Affiliate affiliate = new Affiliate();
        affiliate.setFiledNumber("1");
        affiliate.setAffiliationSubType("Actividades mercantiles");

        when(repository.findById(officeId)).thenReturn(Optional.of(foundOffice));
        when(affiliateRepository.findById(150L)).thenReturn(Optional.of(affiliate));
        when(affiliateMercantileRepository.findOne(any(Specification.class))).thenReturn(affiliateMercantile);


        // Act
        MainOfficeDTO resultDTO = mainOfficeService.findId(officeId);

        // Assert
        assertNotNull(resultDTO);
        assertEquals(foundOffice.getMainOfficeName(), resultDTO.getMainOfficeName());
        assertEquals(foundOffice.getMainOfficeZone(), resultDTO.getMainOfficeZone());
        assertEquals(foundOffice.getMainOfficePhoneNumber(), resultDTO.getMainOfficePhoneNumber());
        assertEquals(foundOffice.getMainOfficeEmail(), resultDTO.getMainOfficeEmail());
        assertEquals(foundOffice.getMain(), resultDTO.getMain());
        assertEquals(userMain.getId(), resultDTO.getOfficeManager()); // Check manager ID

        // Assert AddressDTO properties
        assertNotNull(resultDTO.getAddressDTO());
        assertEquals(foundOffice.getIdDepartment(), resultDTO.getAddressDTO().getIdDepartment());
        assertEquals(foundOffice.getIdCity(), resultDTO.getAddressDTO().getIdCity());
        assertEquals(foundOffice.getAddress(), resultDTO.getAddressDTO().getAddress());
        assertEquals(foundOffice.getIdMainStreet(), resultDTO.getAddressDTO().getIdMainStreet());
        assertEquals(foundOffice.getIdNumberMainStreet(), resultDTO.getAddressDTO().getIdNumberMainStreet());

        // Assert Responsible person properties
        assertEquals(foundOffice.getTypeDocumentResponsibleHeadquarters(),
                resultDTO.getTypeDocumentResponsibleHeadquarters());
        assertEquals(foundOffice.getNumberDocumentResponsibleHeadquarters(),
                resultDTO.getNumberDocumentResponsibleHeadquarters());
        assertEquals(foundOffice.getFirstNameResponsibleHeadquarters(),
                resultDTO.getFirstNameResponsibleHeadquarters());
        assertEquals(foundOffice.getSecondNameResponsibleHeadquarters(),
                resultDTO.getSecondNameResponsibleHeadquarters());
        assertEquals(foundOffice.getSurnameResponsibleHeadquarters(), resultDTO.getSurnameResponsibleHeadquarters());
        assertEquals(foundOffice.getSecondSurnameResponsibleHeadquarters(),
                resultDTO.getSecondSurnameResponsibleHeadquarters());
        assertEquals(foundOffice.getPhoneOneResponsibleHeadquarters(), resultDTO.getPhoneOneResponsibleHeadquarters());
        assertEquals(foundOffice.getPhoneTwoResponsibleHeadquarters(), resultDTO.getPhoneTwoResponsibleHeadquarters());
        assertEquals(foundOffice.getEmailResponsibleHeadquarters(), resultDTO.getEmailResponsibleHeadquarters());

        // Assert Economic Activities
        assertNotNull(resultDTO.getEconomicActivity());
        assertEquals(5, resultDTO.getEconomicActivity().size());
        assertEquals(economicActivity1.getId(), resultDTO.getEconomicActivity().get(0));
        assertEquals(economicActivity2.getId(), resultDTO.getEconomicActivity().get(1));
        assertNull(resultDTO.getEconomicActivity().get(2));
        assertNull(resultDTO.getEconomicActivity().get(3));
        assertNull(resultDTO.getEconomicActivity().get(4));

        verify(repository, times(1)).findById(officeId);
    }

    @Test
    void testFindId_Error_OfficeNotFound() {
        // Arrange
        Long nonExistentOfficeId = 999L;
        when(repository.findById(nonExistentOfficeId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            mainOfficeService.findId(nonExistentOfficeId);
        });

        assertEquals("Sede no encontrada", exception.getMessage());
        verify(repository, times(1)).findById(nonExistentOfficeId);
    }

    // --- Tests for findByIdUserAndDepartmentAndCity ---

    @Test
    void testFindByIdUserAndDepartmentAndCity_Success_OfficesFound() {
        // Arrange
        Long idUser = 1L;
        Long departmentId = 5L;
        Long cityId = 101L;
        UserMain userManager = new UserMain();
        userManager.setId(idUser);

        MainOffice office1 = new MainOffice();
        office1.setId(20L);
        office1.setCode("S0020");
        office1.setMainOfficeName("City Office One");
        office1.setAddress("1 City Plaza");
        office1.setIdDepartment(departmentId);
        office1.setIdCity(cityId);
        office1.setOfficeManager(userManager);
        office1.setMain(false);

        MainOffice office2 = new MainOffice();
        office2.setId(21L);
        office2.setCode("S0021");
        office2.setMainOfficeName("City Office Two");
        office2.setAddress("2 City Road");
        office2.setIdDepartment(departmentId);
        office2.setIdCity(cityId);
        office2.setOfficeManager(userManager);
        office2.setMain(true); // Let's assume this one is main for this city

        List<MainOffice> mockOffices = List.of(office1, office2);

        when(repository.findAll(ArgumentMatchers.<Specification<MainOffice>>any())).thenReturn(mockOffices);

        // Act
        List<MainOfficeGrillaDTO> result = mainOfficeService.findByIdUserAndDepartmentAndCity(idUser, departmentId,
                cityId);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());

        // Verify mapping for the first DTO
        MainOfficeGrillaDTO dto1 = result.get(0);
        assertEquals(office1.getId(), dto1.getId());
        assertEquals(office1.getCode(), dto1.getCode());
        assertEquals(office1.getMainOfficeName(), dto1.getMainOfficeName());
        assertEquals(office1.getAddress(), dto1.getAddress());
        assertEquals(office1.getIdDepartment(), dto1.getIdDepartment());
        assertEquals(office1.getIdCity(), dto1.getIdCity());
        assertEquals(office1.getMain(), dto1.getMain());

        // Verify mapping for the second DTO
        MainOfficeGrillaDTO dto2 = result.get(1);
        assertEquals(office2.getId(), dto2.getId());
        assertEquals(office2.getCode(), dto2.getCode());
        assertEquals(office2.getMainOfficeName(), dto2.getMainOfficeName());
        assertEquals(office2.getMain(), dto2.getMain());

        verify(repository, times(1)).findAll(ArgumentMatchers.<Specification<MainOffice>>any());
    }

    @Test
    void testFindByIdUserAndDepartmentAndCity_Success_NoOfficesFound() {
        // Arrange
        Long idUser = 2L;
        Long departmentId = 6L;
        Long cityId = 202L;
        when(repository.findAll(ArgumentMatchers.<Specification<MainOffice>>any())).thenReturn(Collections.emptyList());

        // Act
        List<MainOfficeGrillaDTO> result = mainOfficeService.findByIdUserAndDepartmentAndCity(idUser, departmentId,
                cityId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(repository, times(1)).findAll(ArgumentMatchers.<Specification<MainOffice>>any());
    }

    @Test
    void testFindByIdUserAndDepartmentAndCity_Error_RepositoryException() {
        // Arrange
        Long idUser = 3L;
        Long departmentId = 7L;
        Long cityId = 303L;
        String errorMessage = "DB error during city search";
        when(repository.findAll(ArgumentMatchers.<Specification<MainOffice>>any()))
                .thenThrow(new DataAccessResourceFailureException(errorMessage));

        // Act & Assert
        DataAccessResourceFailureException exception = assertThrows(DataAccessResourceFailureException.class, () -> {
            mainOfficeService.findByIdUserAndDepartmentAndCity(idUser, departmentId, cityId);
        });

        assertEquals(errorMessage, exception.getMessage());
        verify(repository, times(1)).findAll(ArgumentMatchers.<Specification<MainOffice>>any());
    }

    @Test
    void testUpdate_Success_ChangeNameAndActivity() {
        // Arrange
        Long officeIdToUpdate = existingOfficeToUpdate.getId();
        String filedNumber = affiliate.getFiledNumber();

        existingOfficeToUpdate.setIdAffiliate(1L);

        MainOfficeDTO updateDto = new MainOfficeDTO();
        updateDto.setOfficeManager(userMain.getId());
        updateDto.setMainOfficeName("Updated Office Name"); // New Name
        updateDto.setMainOfficeZone(Constant.URBAN_ZONE);
        updateDto.setMainOfficePhoneNumber("3101112233"); // New Phone
        updateDto.setMainOfficeEmail("updated.office@example.com");
        updateDto.setMain(false); // Keep as not main
        updateDto.setTypeDocumentResponsibleHeadquarters("CC");
        updateDto.setNumberDocumentResponsibleHeadquarters("111222333");
        updateDto.setFirstNameResponsibleHeadquarters("NewResp"); // New Responsible Name
        updateDto.setSurnameResponsibleHeadquarters("NewSible");
        updateDto.setPhoneOneResponsibleHeadquarters("3154445566"); // New Responsible Phone
        updateDto.setEmailResponsibleHeadquarters("new.resp@example.com");


        AddressDTO addressDTO = new AddressDTO();
        addressDTO.setIdDepartment(5L);
        addressDTO.setIdCity(101L);
        addressDTO.setAddress("New Updated Address 789"); // New Address
        updateDto.setAddressDTO(addressDTO);

        Optional<AffiliateMercantile> optionalAffiliateMercantile = Optional.of(new AffiliateMercantile());
        optionalAffiliateMercantile.get().setId(1L);

        EconomicActivity economicActivity = new EconomicActivity();
        economicActivity.setId(101L);
        economicActivity.setEconomicActivityCode("");
        economicActivity.setClassRisk("");
        economicActivity.setCodeCIIU("");
        economicActivity.setAdditionalCode("");
        AffiliateActivityEconomic affiliateActivityEconomic =  new AffiliateActivityEconomic();
        affiliateActivityEconomic.setActivityEconomic(economicActivity);


        optionalAffiliateMercantile.get().setEconomicActivity(List.of(
                affiliateActivityEconomic));


        // Keep activity 1, replace activity 2 with activity 3
        List<Long> updatedActivities = Arrays.asList(economicActivity1.getId(), economicActivity3.getId());
        updateDto.setEconomicActivity(updatedActivities);

        when(affiliateMercantileRepository.findById(1L)).thenReturn(optionalAffiliateMercantile);

        // --- Mocking dependencies for update ---
        when(repository.findById(officeIdToUpdate)).thenReturn(Optional.of(existingOfficeToUpdate));
        // Mock name check: Assume new name doesn't exist elsewhere for this user
        when(repository.findAll(MainOfficeSpecification.findByIdUserAndName(userMain.getId(), updateDto.getMainOfficeName())))
                .thenReturn(Collections.emptyList());
        // --- MODIFICATION START ---
        // Use any(Specification.class) to ensure the mock works for calls inside helper methods like findByFiledNumber
        when(affiliateRepository.findOne(ArgumentMatchers.<Specification<Affiliate>>any())).thenReturn(Optional.of(affiliate));
        // --- MODIFICATION END ---
        when(iUserPreRegisterRepository.findById(userMain.getId())).thenReturn(Optional.of(userMain));
        when(economicActivityRepository.findById(economicActivity1.getId())).thenReturn(Optional.of(economicActivity1));
        // when(economicActivityRepository.findById(economicActivity2.getId())).thenReturn(Optional.of(economicActivity2)); // Not needed for update path if removed
        when(economicActivityRepository.findById(economicActivity3.getId())).thenReturn(Optional.of(economicActivity3));

        // Mock worker check (validWorkedAssociated): Assume no workers associated with activity 2 (being removed)
        when(affiliateRepository.findAll(AffiliateSpecification.findDependentsByEmployer(affiliate.getNitCompany())))
                .thenReturn(Collections.emptyList()); // Or return affiliates whose dependents are not linked
        when(affiliationDependentRepository.findAll(ArgumentMatchers.<Specification<AffiliationDependent>>any()))
                .thenReturn(Collections.emptyList());

        // --- MODIFICATION START ---
        // Mock affiliation type check (findAffiliation) using any(Specification.class)
        when(affiliateMercantileRepository.findOne(ArgumentMatchers.<Specification<AffiliateMercantile>>any()))
                .thenReturn(Optional.of(affiliateMercantile));
        when(domesticServiceIndependentRepository.findOne(ArgumentMatchers.<Specification<Affiliation>>any()))
                .thenReturn(Optional.empty());
        // --- MODIFICATION END ---

        // Mock workCenter creation/update
        when(workCenterService.getWorkCenterByCodeAndIdUser(anyString(), eq(userMain))).thenReturn(null); // Assume new work centers needed
        when(workCenterService.getNumberCode(userMain)).thenReturn(1L); // Next code is 2
        when(workCenterService.saveWorkCenter(ArgumentMatchers.<WorkCenter>any())).thenReturn(new WorkCenter());

        // Mock main flag handling (not changing main status here)
        when(repository.findAll(MainOfficeSpecification.findAllByIdUser(userMain.getId()))).thenReturn(List.of(existingOfficeToUpdate, existingMainOffice)); // More than one office exists

        // Mock email sending
        doNothing().when(sendEmails).sendEmailHeadquarters(anyMap(), eq(affiliateMercantile.getEmail()));

        // Mock save
        when(repository.save(mainOfficeCaptor.capture())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        MainOffice updatedOffice = mainOfficeService.update(updateDto, officeIdToUpdate, filedNumber);

        // Assert
        assertNotNull(updatedOffice);
        assertEquals(officeIdToUpdate, updatedOffice.getId()); // ID should remain the same
        assertEquals(updateDto.getMainOfficeName(), updatedOffice.getMainOfficeName());
        assertEquals(updateDto.getAddressDTO().getAddress(), updatedOffice.getAddress());
        assertEquals(updateDto.getMainOfficePhoneNumber(), updatedOffice.getMainOfficePhoneNumber());
        assertEquals(updateDto.getFirstNameResponsibleHeadquarters(), updatedOffice.getFirstNameResponsibleHeadquarters());

        // Verify interactions
        verify(repository).findById(officeIdToUpdate);
        // --- MODIFICATION START ---
        // Verify findOne was called (at least once, likely multiple times due to helper methods)
        verify(affiliateRepository, atLeastOnce()).findOne(any(Specification.class));
        // --- MODIFICATION END ---
        verify(iUserPreRegisterRepository).findById(userMain.getId());
        verify(economicActivityRepository).findById(economicActivity1.getId());
        verify(economicActivityRepository).findById(economicActivity3.getId());

        // Verify workCenter calls for the activities present in the DTO (1 and 3)
        verify(workCenterService, times(2)).getWorkCenterByCodeAndIdUser(anyString(), eq(userMain));
        verify(workCenterService, times(2)).getNumberCode(userMain);
        verify(workCenterService, times(2)).saveWorkCenter(any(WorkCenter.class));

        verify(sendEmails).sendEmailHeadquarters(anyMap(), eq(affiliateMercantile.getEmail()));
        verify(repository).save(updatedOffice); // Verify the final save

        // Check captured value
        MainOffice captured = mainOfficeCaptor.getValue();
        assertEquals(updateDto.getMainOfficeName(), captured.getMainOfficeName());
    }

}
