package com.gal.afiliaciones.application.service.workerdisplacementnotification.impl;

import com.gal.afiliaciones.config.ex.validationpreregister.AffiliateNotFound;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementQueryRequest;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementQueryResponse;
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

    @Mock
    private AffiliateRepository affiliateRepository;

    @Mock
    private AffiliationDependentRepository affiliationDependentRepository;

    @Mock
    private IAffiliationEmployerDomesticServiceIndependentRepository affiliationRepository;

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
                .employerIdentificationNumber("12345678")
                .workerIdentificationType("CC")
                .workerIdentificationNumber("87654321")
                .build();

        employer = Affiliate.builder()
                .idAffiliate(1L)
                .documentType("CC")
                .documentNumber("12345678")
                .nitCompany("900123456")
                .affiliationType(Constant.TYPE_AFFILLATE_EMPLOYER)
                .affiliationStatus(Constant.AFFILIATION_STATUS_ACTIVE)
                .build();

        worker1 = Affiliate.builder()
                .idAffiliate(2L)
                .documentType("CC")
                .documentNumber("87654321")
                .nitCompany("900123456")
                .affiliationType(Constant.TYPE_AFFILLATE_DEPENDENT)
                .affiliationStatus(Constant.AFFILIATION_STATUS_ACTIVE)
                .filedNumber("FIL001")
                .build();

        worker2 = Affiliate.builder()
                .idAffiliate(3L)
                .documentType("CC")
                .documentNumber("87654321")
                .nitCompany("900123456")
                .affiliationType(Constant.TYPE_AFFILLATE_DEPENDENT)
                .affiliationStatus(Constant.AFFILIATION_STATUS_ACTIVE)
                .filedNumber("FIL002")
                .build();

        dependentAffiliation = AffiliationDependent.builder()
                .filedNumber("FIL001")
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
        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumber("CC", "12345678"))
                .thenReturn(Collections.singletonList(employer));
        when(affiliateRepository.findByNitCompany("900123456"))
                .thenReturn(Arrays.asList(employer, worker1));
        when(affiliationDependentRepository.findByFiledNumber("FIL001"))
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
        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumber("CC", "12345678"))
                .thenReturn(Collections.singletonList(employer));
        when(affiliateRepository.findByNitCompany("900123456"))
                .thenReturn(Arrays.asList(employer, worker1, worker2));
        when(affiliationDependentRepository.findByFiledNumber("FIL001"))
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
        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumber("CC", "12345678"))
                .thenReturn(Collections.singletonList(employer));
        when(affiliateRepository.findByNitCompany("900123456"))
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
        when(affiliateRepository.findAllByDocumentTypeAndDocumentNumber("CC", "12345678"))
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
        when(affiliateRepository.findByNitCompany("900123456"))
                .thenReturn(Arrays.asList(employer, worker1, worker2));

        // Act
        boolean result = service.hasMultipleActiveRelationships("CC", "87654321", "900123456");

        // Assert
        assertTrue(result);
    }

    @Test
    void hasMultipleActiveRelationships_ShouldReturnFalse_WhenWorkerHasSingleActiveRelationship() {
        // Arrange
        when(affiliateRepository.findByNitCompany("900123456"))
                .thenReturn(Arrays.asList(employer, worker1));

        // Act
        boolean result = service.hasMultipleActiveRelationships("CC", "87654321", "900123456");

        // Assert
        assertFalse(result);
    }

    @Test
    void hasMultipleActiveRelationships_ShouldReturnFalse_WhenExceptionOccurs() {
        // Arrange
        when(affiliateRepository.findByNitCompany("900123456"))
                .thenThrow(new RuntimeException("Database error"));

        // Act
        boolean result = service.hasMultipleActiveRelationships("CC", "87654321", "900123456");

        // Assert
        assertFalse(result);
    }
}
