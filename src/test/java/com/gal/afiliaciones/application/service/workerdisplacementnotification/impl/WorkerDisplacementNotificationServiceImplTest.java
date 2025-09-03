package com.gal.afiliaciones.application.service.workerdisplacementnotification.impl;

import com.gal.afiliaciones.config.ex.validationpreregister.AffiliateNotFound;
import com.gal.afiliaciones.domain.model.Department;
import com.gal.afiliaciones.domain.model.Municipality;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.domain.model.workerdisplacementnotification.WorkerDisplacementNotification;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.DepartmentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.MunicipalityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.workerdisplacementnotification.WorkerDisplacementNotificationRepository;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.CreateDisplacementRequest;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementNotificationDTO;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementQueryRequest;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementQueryResponse;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.UpdateDisplacementRequest;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkerDisplacementNotificationServiceImplTest {

    private static final String EMPLOYER_DOC = "12345678";
    private static final String WORKER_DOC = "87654321";
    private static final String EMPLOYER_NIT = "900123456";
    private static final String FILED_PREFIX_1 = "SND-2024-000001";
    private static final String FILED_PREFIX_2 = "SND-2024-000002";
    private static final String FILE_CODE_1 = "FIL001";
    private static final String FILE_CODE_2 = "FIL002";
    private static final String STATUS_ACTIVE = "ACTIVO";

    @Mock
    private AffiliateRepository affiliateRepository;

    @Mock
    private AffiliationDependentRepository affiliationDependentRepository;

    @Mock
    private IAffiliationEmployerDomesticServiceIndependentRepository affiliationRepository;

    @Mock
    private WorkerDisplacementNotificationRepository displacementRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private MunicipalityRepository municipalityRepository;

    @Mock
    private FiledService filedService;

    @Mock
    private IUserPreRegisterRepository userPreRegisterRepository;

    @InjectMocks
    private WorkerDisplacementNotificationServiceImpl service;

    private DisplacementQueryRequest request;
    private Affiliate employer;
    private Affiliate worker1;
    private Affiliate worker2;
    private AffiliationDependent dependentAffiliation;

    @BeforeEach
    void setUp() {
        request = DisplacementQueryRequest.builder()
                .employerIdentificationType("CC")
                .employerIdentificationNumber(EMPLOYER_DOC)
                .workerIdentificationType("CC")
                .workerIdentificationNumber(WORKER_DOC)
                .build();

        employer = Affiliate.builder()
                .idAffiliate(1L)
                .documentType("CC")
                .documentNumber(EMPLOYER_DOC)
                .nitCompany(EMPLOYER_NIT)
                .affiliationType(Constant.TYPE_AFFILLATE_EMPLOYER)
                .affiliationStatus(Constant.AFFILIATION_STATUS_ACTIVE)
                .build();

        worker1 = Affiliate.builder()
                .idAffiliate(2L)
                .documentType("CC")
                .documentNumber(WORKER_DOC)
                .nitCompany(EMPLOYER_NIT)
                .affiliationType(Constant.TYPE_AFFILLATE_DEPENDENT)
                .affiliationStatus(Constant.AFFILIATION_STATUS_ACTIVE)
                .filedNumber(FILE_CODE_1)
                .build();

        worker2 = Affiliate.builder()
                .idAffiliate(3L)
                .documentType("CC")
                .documentNumber(WORKER_DOC)
                .nitCompany(EMPLOYER_NIT)
                .affiliationType(Constant.TYPE_AFFILLATE_DEPENDENT)
                .affiliationStatus(Constant.AFFILIATION_STATUS_ACTIVE)
                .filedNumber(FILE_CODE_2)
                .build();

        dependentAffiliation = AffiliationDependent.builder()
                .filedNumber(FILE_CODE_1)
                .firstName("Juan")
                .secondName("Carlos")
                .surname("Pérez")
                .secondSurname("García")
                .dateOfBirth(LocalDate.of(1990, 5, 15))
                .gender("M")
                .nationality(1L)
                .phone1("3001234567")
                .email("juan.perez@email.com")
                .address("Calle 123 # 45-67")
                .build();
    }

    @Test
    void consultWorkerByDocument_ShouldReturnWorkerExists_WhenWorkerFoundWithSingleRelationship() {
        // Arrange
        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumber("CC", EMPLOYER_DOC))
                .thenReturn(Collections.singletonList(employer));
        when(affiliateRepository.findByNitCompany(EMPLOYER_NIT))
                .thenReturn(Arrays.asList(employer, worker1));
        when(affiliationDependentRepository.findByFiledNumber(FILE_CODE_1))
                .thenReturn(Optional.of(dependentAffiliation));

        // Act
        DisplacementQueryResponse response = service.consultWorkerByDocument(request);

        // Assert
        assertTrue(response.isWorkerExists());
        assertFalse(response.isHasMultipleActiveRelationships());
        assertEquals(1, response.getActiveRelationshipsCount());
        assertEquals("Juan", response.getWorkerFirstName());
        assertEquals("Pérez", response.getWorkerFirstSurname());
        assertEquals("Trabajador encontrado con una relación laboral activa.", response.getMessageResponse());
    }

    @Test
    void consultWorkerByDocument_ShouldReturnMultipleRelationships_WhenWorkerHasMultipleActiveRelationships() {
        // Arrange
        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumber("CC", EMPLOYER_DOC))
                .thenReturn(Collections.singletonList(employer));
        when(affiliateRepository.findByNitCompany(EMPLOYER_NIT))
                .thenReturn(Arrays.asList(employer, worker1, worker2));
        when(affiliationDependentRepository.findByFiledNumber(FILE_CODE_1))
                .thenReturn(Optional.of(dependentAffiliation));

        // Act
        DisplacementQueryResponse response = service.consultWorkerByDocument(request);

        // Assert
        assertTrue(response.isWorkerExists());
        assertTrue(response.isHasMultipleActiveRelationships());
        assertEquals(2, response.getActiveRelationshipsCount());
        assertEquals("Trabajador encontrado. Se habilitará la grilla de desplazamientos debido a múltiples relaciones activas.", 
                response.getMessageResponse());
    }

    @Test
    void consultWorkerByDocument_ShouldReturnWorkerNotFound_WhenWorkerDoesNotExist() {
        // Arrange
        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumber("CC", EMPLOYER_DOC))
                .thenReturn(Collections.singletonList(employer));
        when(affiliateRepository.findByNitCompany(EMPLOYER_NIT))
                .thenReturn(Collections.singletonList(employer)); // Only employer, no workers

        // Act
        DisplacementQueryResponse response = service.consultWorkerByDocument(request);

        // Assert
        assertFalse(response.isWorkerExists());
        assertFalse(response.isHasMultipleActiveRelationships());
        assertEquals(0, response.getActiveRelationshipsCount());
        assertEquals("Atención. El trabajador no existe, por favor valida nuevamente.", response.getMessageResponse());
    }

    @Test
    void consultWorkerByDocument_ShouldThrowException_WhenEmployerNotFound() {
        // Arrange
        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumber("CC", EMPLOYER_DOC))
                .thenReturn(Collections.emptyList());

        // Act & Assert
        assertThrows(AffiliateNotFound.class, () -> service.consultWorkerByDocument(request));
    }

    @Test
    void consultWorkerByDocument_ShouldThrowException_WhenRequestIsNull() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> service.consultWorkerByDocument(null));
    }

    @Test
    void consultWorkerByDocument_ShouldThrowException_WhenEmployerIdIsEmpty() {
        // Arrange
        request.setEmployerIdentificationNumber("");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> service.consultWorkerByDocument(request));
    }

    @Test
    void hasMultipleActiveRelationships_ShouldReturnTrue_WhenWorkerHasMultipleActiveRelationships() {
        // Arrange
        when(affiliateRepository.findByNitCompany(EMPLOYER_NIT))
                .thenReturn(Arrays.asList(employer, worker1, worker2));

        // Act
        boolean result = service.hasMultipleActiveRelationships("CC", WORKER_DOC, EMPLOYER_NIT);

        // Assert
        assertTrue(result);
    }

    @Test
    void hasMultipleActiveRelationships_ShouldReturnFalse_WhenWorkerHasSingleActiveRelationship() {
        // Arrange
        when(affiliateRepository.findByNitCompany(EMPLOYER_NIT))
                .thenReturn(Arrays.asList(employer, worker1));

        // Act
        boolean result = service.hasMultipleActiveRelationships("CC", WORKER_DOC, EMPLOYER_NIT);

        // Assert
        assertFalse(result);
    }

    @Test
    void hasMultipleActiveRelationships_ShouldReturnFalse_WhenExceptionOccurs() {
        // Arrange
        when(affiliateRepository.findByNitCompany(EMPLOYER_NIT))
                .thenThrow(new RuntimeException("Database error"));

        // Act
        boolean result = service.hasMultipleActiveRelationships("CC", WORKER_DOC, EMPLOYER_NIT);

        // Assert
        assertFalse(result);
    }

    // ===== NEW DISPLACEMENT CRUD TESTS =====

    @Test
    void getWorkerDisplacements_ShouldReturnDisplacementList_WhenDisplacementsExist() {
        // Arrange
        WorkerDisplacementNotification displacement1 = createMockDisplacement(1L, FILED_PREFIX_1);
        WorkerDisplacementNotification displacement2 = createMockDisplacement(2L, FILED_PREFIX_2);
        
        when(displacementRepository.findByWorkerAndEmployer("CC", WORKER_DOC, EMPLOYER_NIT))
                .thenReturn(Arrays.asList(displacement1, displacement2));

        // Act
        List<DisplacementNotificationDTO> result = service.getWorkerDisplacements("CC", WORKER_DOC, EMPLOYER_NIT);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(FILED_PREFIX_1, result.get(0).getFiledNumber());
        assertEquals(FILED_PREFIX_2, result.get(1).getFiledNumber());
    }

    @Test
    void getWorkerDisplacements_ShouldReturnEmptyList_WhenNoDisplacementsExist() {
        // Arrange
        when(displacementRepository.findByWorkerAndEmployer("CC", WORKER_DOC, EMPLOYER_NIT))
                .thenReturn(Collections.emptyList());

        // Act
        List<DisplacementNotificationDTO> result = service.getWorkerDisplacements("CC", WORKER_DOC, EMPLOYER_NIT);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void createDisplacement_ShouldCreateSuccessfully_WhenValidRequest() {
        // Arrange
        CreateDisplacementRequest request = createValidCreateRequest();
        Department department = createMockDepartment();
        Municipality municipality = createMockMunicipality();
        WorkerDisplacementNotification savedDisplacement = createMockDisplacement(1L, FILED_PREFIX_1);

        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumber("CC", WORKER_DOC))
                .thenReturn(Arrays.asList(worker1));
        when(affiliateRepository.findByNitCompany(EMPLOYER_NIT))
                .thenReturn(Arrays.asList(employer));
        when(displacementRepository.findOverlappingDisplacements(any(), any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(departmentRepository.findByDepartmentCode("11"))
                .thenReturn(Optional.of(department));
        when(municipalityRepository.findAll())
                .thenReturn(Arrays.asList(municipality));
        when(displacementRepository.count()).thenReturn(0L);
        when(displacementRepository.save(any(WorkerDisplacementNotification.class)))
                .thenReturn(savedDisplacement);

        // Act
        DisplacementNotificationDTO result = service.createDisplacement(request);

        // Assert
        assertNotNull(result);
        assertEquals(FILED_PREFIX_1, result.getFiledNumber());
        assertEquals(STATUS_ACTIVE, result.getStatus());
    }

    @Test
    void createDisplacement_ShouldThrowException_WhenWorkerNotFound() {
        // Arrange
        CreateDisplacementRequest request = createValidCreateRequest();
        
        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumber("CC", WORKER_DOC))
                .thenReturn(Collections.emptyList());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> service.createDisplacement(request));
        assertEquals("Trabajador no encontrado", exception.getMessage());
    }

    @Test
    void createDisplacement_ShouldThrowException_WhenDatesOverlap() {
        // Arrange
        CreateDisplacementRequest request = createValidCreateRequest();
        WorkerDisplacementNotification existingDisplacement = createMockDisplacement(1L, FILED_PREFIX_1);

        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumber("CC", WORKER_DOC))
                .thenReturn(Arrays.asList(worker1));
        when(affiliateRepository.findByNitCompany(EMPLOYER_NIT))
                .thenReturn(Arrays.asList(employer));
        when(displacementRepository.findOverlappingDisplacements(any(), any(), any(), any(), any(), any()))
                .thenReturn(Arrays.asList(existingDisplacement));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> service.createDisplacement(request));
        assertEquals("El trabajador tiene un registro que coincide con los datos registrados, por favor valida de nuevo.", exception.getMessage());
    }

    @Test
    void updateDisplacement_ShouldUpdateSuccessfully_WhenValidRequest() {
        // Arrange
        UpdateDisplacementRequest request = createValidUpdateRequest();
        WorkerDisplacementNotification existingDisplacement = createMockDisplacement(1L, FILED_PREFIX_1);
        Department department = createMockDepartment();
        Municipality municipality = createMockMunicipality();

        // Make displacement editable
        existingDisplacement.setDisplacementEndDate(LocalDate.now().plusDays(10));
        existingDisplacement.setStatus(STATUS_ACTIVE);

        when(displacementRepository.findById(1L))
                .thenReturn(Optional.of(existingDisplacement));
        when(displacementRepository.findOverlappingDisplacements(any(), any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(departmentRepository.findByDepartmentCode("11"))
                .thenReturn(Optional.of(department));
        when(municipalityRepository.findAll())
                .thenReturn(Arrays.asList(municipality));
        when(displacementRepository.save(any(WorkerDisplacementNotification.class)))
                .thenReturn(existingDisplacement);

        // Act
        DisplacementNotificationDTO result = service.updateDisplacement(request);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void updateDisplacement_ShouldThrowException_WhenDisplacementNotFound() {
        // Arrange
        UpdateDisplacementRequest request = createValidUpdateRequest();
        
        when(displacementRepository.findById(1L))
                .thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> service.updateDisplacement(request));
        assertEquals("Desplazamiento no encontrado", exception.getMessage());
    }

    @Test
    void updateDisplacement_ShouldThrowException_WhenDisplacementCannotBeEdited() {
        // Arrange
        UpdateDisplacementRequest request = createValidUpdateRequest();
        WorkerDisplacementNotification existingDisplacement = createMockDisplacement(1L, FILED_PREFIX_1);
        
        // Make displacement non-editable (past end date)
        existingDisplacement.setDisplacementEndDate(LocalDate.now().minusDays(1));
        existingDisplacement.setStatus(STATUS_ACTIVE);

        when(displacementRepository.findById(1L))
                .thenReturn(Optional.of(existingDisplacement));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> service.updateDisplacement(request));
        assertEquals("El desplazamiento registrado ya inició, Favor validar", exception.getMessage());
    }

    @Test
    void inactivateDisplacement_ShouldInactivateSuccessfully_WhenValidId() {
        // Arrange
        WorkerDisplacementNotification displacement = createMockDisplacement(1L, FILED_PREFIX_1);
        displacement.setStatus(STATUS_ACTIVE);

        when(displacementRepository.findById(1L))
                .thenReturn(Optional.of(displacement));
        when(displacementRepository.save(any(WorkerDisplacementNotification.class)))
                .thenReturn(displacement);

        // Act
        assertDoesNotThrow(() -> service.inactivateDisplacement(1L));

        // Assert - verify the displacement was inactivated
        assertEquals("INACTIVO", displacement.getStatus());
    }

    @Test
    void inactivateDisplacement_ShouldThrowException_WhenDisplacementNotFound() {
        // Arrange
        when(displacementRepository.findById(1L))
                .thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> service.inactivateDisplacement(1L));
        assertEquals("Desplazamiento no encontrado", exception.getMessage());
    }

    @Test
    void validateDisplacementDates_ShouldReturnTrue_WhenNoDatesOverlap() {
        // Arrange
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);
        
        when(displacementRepository.findOverlappingDisplacements("CC", "87654321", "900123456", startDate, endDate, null))
                .thenReturn(Collections.emptyList());

        // Act
        boolean result = service.validateDisplacementDates("CC", "87654321", "900123456", startDate, endDate, null);

        // Assert
        assertTrue(result);
    }

    @Test
    void validateDisplacementDates_ShouldReturnFalse_WhenDatesOverlap() {
        // Arrange
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);
        WorkerDisplacementNotification existingDisplacement = createMockDisplacement(1L, "SND-2024-000001");
        
        when(displacementRepository.findOverlappingDisplacements("CC", "87654321", "900123456", startDate, endDate, null))
                .thenReturn(Arrays.asList(existingDisplacement));

        // Act
        boolean result = service.validateDisplacementDates("CC", "87654321", "900123456", startDate, endDate, null);

        // Assert
        assertFalse(result);
    }

    @Test
    void generateFiledNumber_ShouldGenerateCorrectFormat() {
        // Arrange
        when(displacementRepository.count()).thenReturn(5L);

        // Act
        String result = service.generateFiledNumber();

        // Assert
        assertNotNull(result);
        assertTrue(result.startsWith("SND-2024-"));
        assertTrue(result.endsWith("000006")); // count + 1
    }

    @Test
    void autoInactivateExpiredDisplacements_ShouldInactivateExpiredDisplacements() {
        // Arrange
        WorkerDisplacementNotification expiredDisplacement = createMockDisplacement(1L, "SND-2024-000001");
        expiredDisplacement.setDisplacementEndDate(LocalDate.now().minusDays(1));
        expiredDisplacement.setStatus("ACTIVO");

        when(displacementRepository.findDisplacementsToAutoInactivate(any(LocalDate.class)))
                .thenReturn(Arrays.asList(expiredDisplacement));
        when(displacementRepository.save(any(WorkerDisplacementNotification.class)))
                .thenReturn(expiredDisplacement);

        // Act
        int result = service.autoInactivateExpiredDisplacements();

        // Assert
        assertEquals(1, result);
        assertEquals("INACTIVO", expiredDisplacement.getStatus());
    }

    // ===== HELPER METHODS FOR TESTS =====

    private WorkerDisplacementNotification createMockDisplacement(Long id, String filedNumber) {
        return WorkerDisplacementNotification.builder()
                .id(id)
                .filedNumber(filedNumber)
                .workerAffiliate(worker1)
                .employerAffiliate(employer)
                .displacementDepartment(createMockDepartment())
                .displacementMunicipality(createMockMunicipality())
                .displacementStartDate(LocalDate.now().plusDays(1))
                .displacementEndDate(LocalDate.now().plusDays(5))
                .displacementReason("Test displacement reason")
                .status("ACTIVO")
                .build();
    }

    private CreateDisplacementRequest createValidCreateRequest() {
        return CreateDisplacementRequest.builder()
                .workerDocumentType("CC")
                .workerDocumentNumber("87654321")
                .employerDocumentType("NI")
                .employerDocumentNumber("900123456")
                .displacementStartDate(LocalDate.now().plusDays(1))
                .displacementEndDate(LocalDate.now().plusDays(5))
                .displacementDepartmentCode(11)
                .displacementMunicipalityCode("001")
                .displacementReason("Test displacement reason")
                .build();
    }

    private UpdateDisplacementRequest createValidUpdateRequest() {
        return UpdateDisplacementRequest.builder()
                .id(1L)
                .displacementStartDate(LocalDate.now().plusDays(2))
                .displacementEndDate(LocalDate.now().plusDays(6))
                .displacementDepartmentCode(11)
                .displacementMunicipalityCode("001")
                .displacementReason("Updated displacement reason")
                .build();
    }

    private Department createMockDepartment() {
        Department department = new Department();
        department.setIdDepartment(11);
        department.setDepartmentName("Bogotá D.C.");
        department.setDepartmentCode("11");
        return department;
    }

    private Municipality createMockMunicipality() {
        Municipality municipality = new Municipality();
        municipality.setIdMunicipality(1L);
        municipality.setMunicipalityName("Bogotá D.C.");
        municipality.setMunicipalityCode("001");
        municipality.setIdDepartment(11L);
        return municipality;
    }
}
