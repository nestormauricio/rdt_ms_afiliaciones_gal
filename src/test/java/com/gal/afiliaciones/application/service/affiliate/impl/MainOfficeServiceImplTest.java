package com.gal.afiliaciones.application.service.affiliate.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.gal.afiliaciones.application.service.affiliate.WorkCenterService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.MainOffice;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.MainOfficeRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.economicactivity.IEconomicActivityRepository;
import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.MainOfficeDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.MainOfficeGrillaDTO;

class MainOfficeServiceImplTest {

    @Mock
    private SendEmails sendEmails;
    @Mock
    private MainOfficeRepository repository;
    @Mock
    private WorkCenterService workCenterService;
    @Mock
    private AffiliateRepository affiliateRepository;
    @Mock
    private IUserPreRegisterRepository iUserPreRegisterRepository;
    @Mock
    private IEconomicActivityRepository economicActivityRepository;
    @Mock
    private AffiliateMercantileRepository affiliateMercantileRepository;
    @Mock
    private AffiliationDependentRepository affiliationDependentRepository;
    @Mock
    private IAffiliationEmployerDomesticServiceIndependentRepository domesticServiceIndependentRepository;

    @InjectMocks
    private MainOfficeServiceImpl mainOfficeService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllMainOffices_returnsList() {
        MainOffice mainOffice = new MainOffice();
        mainOffice.setId(1L);
        when(repository.findAll(any(Specification.class))).thenReturn(List.of(mainOffice));

        List<MainOfficeGrillaDTO> result = mainOfficeService.getAllMainOffices(1L);

        assertEquals(1, result.size());
        assertEquals(mainOffice.getId(), result.get(0).getId());
    }

    @Test
    void getMainOfficeByCode_returnsOffice() {
        MainOffice office = new MainOffice();
        when(repository.findByCode("CODE")).thenReturn(office);

        MainOffice result = mainOfficeService.getMainOfficeByCode("CODE");

        assertSame(office, result);
    }

    @Test
    void saveMainOffice_entity_savesAndReturns() {
        MainOffice office = new MainOffice();
        when(repository.save(office)).thenReturn(office);

        MainOffice result = mainOfficeService.saveMainOffice(office);

        assertSame(office, result);
    }

    @Test
    void findById_returnsOffice() {
        MainOffice office = new MainOffice();
        when(repository.findById(1L)).thenReturn(Optional.of(office));

        MainOffice result = mainOfficeService.findById(1L);

        assertSame(office, result);
    }

    @Test
    void findById_notFound_throws() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> mainOfficeService.findById(1L));
    }

    @Test
    void findCode_incrementsCode() {
        MainOffice office = new MainOffice();
        office.setCode("S0009");
        when(repository.findAll(any(Sort.class))).thenReturn(List.of(office));

        String code = mainOfficeService.findCode();

        assertEquals("S0010", code);
    }

    @Test
    void findCode_noOffices_returnsS0001() {
        when(repository.findAll(any(Sort.class))).thenReturn(List.of());

        String code = mainOfficeService.findCode();

        assertEquals("S0001", code);
    }

    @Test
    void findByIdUserAndDepartmentAndCity_returnsList() {
        MainOffice office = new MainOffice();
        office.setId(2L);
        when(repository.findAll(any(Specification.class))).thenReturn(List.of(office));

        List<MainOfficeGrillaDTO> result = mainOfficeService.findByIdUserAndDepartmentAndCity(1L, 2L, 3L);

        assertEquals(1, result.size());
        assertEquals(2L, result.get(0).getId());
    }

    @Test
    void delete_mainOfficeIsMain_throws() {
        MainOffice office = new MainOffice();
        office.setMain(true);
        when(repository.findById(1L)).thenReturn(Optional.of(office));
        Affiliate affiliate = new Affiliate();
        affiliate.setFiledNumber("F1");
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));
        AffiliateMercantile mercantile = new AffiliateMercantile();
        mercantile.setEconomicActivity(new ArrayList<>());
        when(affiliateMercantileRepository.findOne(any(Specification.class))).thenReturn(Optional.of(mercantile));

        assertThrows(AffiliationError.class, () -> mainOfficeService.delete(1L, "F1"));
    }

    @Test
    void delete_lastOffice_throws() {
        MainOffice office = new MainOffice();
        office.setMain(false);
        office.setOfficeManager(new UserMain());
        office.getOfficeManager().setId(10L);
        when(repository.findById(1L)).thenReturn(Optional.of(office));
        Affiliate affiliate = new Affiliate();
        affiliate.setFiledNumber("F1");
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));
        AffiliateMercantile mercantile = new AffiliateMercantile();
        mercantile.setEconomicActivity(new ArrayList<>());
        when(affiliateMercantileRepository.findOne(any(Specification.class))).thenReturn(Optional.of(mercantile));
        when(repository.findAll(any(Specification.class))).thenReturn(List.of(office));

        assertThrows(AffiliationError.class, () -> mainOfficeService.delete(1L, "F1"));
    }

    @Test
    void delete_successful() {
        MainOffice office = new MainOffice();
        office.setMain(false);
        UserMain user = new UserMain();
        user.setId(10L);
        office.setOfficeManager(user);
        when(repository.findById(1L)).thenReturn(Optional.of(office));
        Affiliate affiliate = new Affiliate();
        affiliate.setFiledNumber("F1");
        affiliate.setCompany("Test");
        when(affiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));
        AffiliateMercantile mercantile = new AffiliateMercantile();
        mercantile.setEconomicActivity(new ArrayList<>());
        mercantile.setEmail("test@test.com");
        when(affiliateMercantileRepository.findOne(any(Specification.class))).thenReturn(Optional.of(mercantile));
        when(repository.findAll(any(Specification.class))).thenReturn(List.of(office, new MainOffice()));

        String result = mainOfficeService.delete(1L, "F1");

        assertEquals("OK", result);
        verify(repository).delete(office);
    }

    // Additional tests for update, saveMainOffice(MainOfficeDTO), and findId can be
    // added similarly.

    @Test
    void update_mainOfficeNameExists_throws() {
        MainOfficeDTO dto = new MainOfficeDTO();
        dto.setMainOfficeName("Existing Name");
        dto.setOfficeManager(1L);
        dto.setEconomicActivity(new ArrayList<>());
        dto.setAddressDTO(new AddressDTO());

        MainOffice existingOffice = new MainOffice();
        existingOffice.setId(2L); // Different ID
        existingOffice.setMainOfficeName("Existing Name");

        MainOffice officeToUpdate = new MainOffice();
        officeToUpdate.setId(1L);
        officeToUpdate.setMainOfficeName("Old Name");

        when(repository.findById(1L)).thenReturn(Optional.of(officeToUpdate));
        when(repository.findAll(any(Specification.class))).thenReturn(List.of(existingOffice));

        assertThrows(AffiliationError.class, () -> mainOfficeService.update(dto, 1L, "F1"));
    }

    @Test
    void validWorkedAssociated_withNoDependentsAndNoMainHeadquarter_doesNotThrow()
            throws IllegalAccessException, NoSuchMethodException, java.lang.reflect.InvocationTargetException {
        Long idHeadquarter = 1L;
        Long idEconomicActivity = 2L;
        Affiliate affiliate = new Affiliate();
        affiliate.setNitCompany("123");
        affiliate.setFiledNumber("F1");

        // No dependents
        when(affiliateRepository.findAll(any(Specification.class))).thenReturn(List.of());

        // findAffiliation returns AffiliateMercantile with different idMainHeadquarter
        AffiliateMercantile mercantile = new AffiliateMercantile();
        mercantile.setIdMainHeadquarter(99L);
        when(affiliateMercantileRepository.findOne(any(Specification.class))).thenReturn(Optional.of(mercantile));
        when(domesticServiceIndependentRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());

        // Should not throw
        // Usando reflection para acceder al método no visible
        java.lang.reflect.Method method = mainOfficeService.getClass()
                .getDeclaredMethod("validWorkedAssociated", Long.class, Long.class, Affiliate.class);
        method.setAccessible(true);
        method.invoke(mainOfficeService, idHeadquarter, idEconomicActivity, affiliate);
    }

    @Test
    void validWorkedAssociated_withNullIdEconomicActivity_doesNotThrow()
            throws IllegalAccessException, NoSuchMethodException, java.lang.reflect.InvocationTargetException {
        {
            Long idHeadquarter = 1L;
            Long idEconomicActivity = null;
            Affiliate affiliate = new Affiliate();
            affiliate.setNitCompany("123");
            affiliate.setFiledNumber("F1");

            // Should not throw, as idEconomicActivity is null
            // Usando reflection para acceder al método no visible
            java.lang.reflect.Method method = mainOfficeService.getClass()
                    .getDeclaredMethod("validWorkedAssociated", Long.class, Long.class, Affiliate.class);
            method.setAccessible(true);
            method.invoke(mainOfficeService, idHeadquarter, idEconomicActivity, affiliate);
        }
    }
}