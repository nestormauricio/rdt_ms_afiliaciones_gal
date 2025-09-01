package com.gal.afiliaciones.infrastructure.controller.workerdisplacementnotification;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gal.afiliaciones.application.service.workerdisplacementnotification.WorkerDisplacementNotificationService;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.CreateDisplacementRequest;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementNotificationDTO;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementQueryRequest;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementQueryResponse;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.UpdateDisplacementRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WorkerDisplacementNotificationController.class)
class WorkerDisplacementNotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WorkerDisplacementNotificationService service;

    @Autowired
    private ObjectMapper objectMapper;

    private DisplacementQueryRequest queryRequest;
    private DisplacementQueryResponse queryResponse;
    private CreateDisplacementRequest createRequest;
    private UpdateDisplacementRequest updateRequest;
    private DisplacementNotificationDTO displacementDTO;

    @BeforeEach
    void setUp() {
        queryRequest = DisplacementQueryRequest.builder()
                .employerIdentificationType("NI")
                .employerIdentificationNumber("900123456")
                .workerIdentificationType("CC")
                .workerIdentificationNumber("87654321")
                .build();

        queryResponse = DisplacementQueryResponse.builder()
                .workerExists(true)
                .hasMultipleActiveRelationships(true)
                .activeRelationshipsCount(2)
                .workerDocumentType("CC")
                .workerDocumentNumber("87654321")
                .messageResponse("Trabajador encontrado. Se habilitará la grilla de desplazamientos debido a múltiples relaciones activas.")
                .build();

        createRequest = CreateDisplacementRequest.builder()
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

        updateRequest = UpdateDisplacementRequest.builder()
                .id(1L)
                .displacementStartDate(LocalDate.now().plusDays(2))
                .displacementEndDate(LocalDate.now().plusDays(6))
                .displacementDepartmentCode(11)
                .displacementMunicipalityCode("001")
                .displacementReason("Updated displacement reason")
                .build();

        displacementDTO = DisplacementNotificationDTO.builder()
                .id(1L)
                .filedNumber("SND-2024-000001")
                .workerDocumentType("CC")
                .workerDocumentNumber("87654321")
                .workerFullName("Juan Carlos Pérez González")
                .workerAffiliationType("Trabajador Dependiente")
                .employerDocumentType("NI")
                .employerDocumentNumber("900123456")
                .contractorCompanyName("EMPRESA EJEMPLO S.A.S.")
                .displacementStartDate(LocalDate.now().plusDays(1))
                .displacementEndDate(LocalDate.now().plusDays(5))
                .displacementDepartmentCode("11")
                .displacementDepartmentName("Bogotá D.C.")
                .displacementMunicipalityCode("001")
                .displacementMunicipalityName("Bogotá D.C.")
                .displacementReason("Test displacement reason")
                .status("ACTIVO")
                .canBeEdited(true)
                .canBeInactivated(true)
                .createdDate(LocalDateTime.now())
                .build();
    }

    // ===== CONSULTATION ENDPOINT TESTS =====

    @Test
    void consultWorker_ShouldReturnSuccess_WhenValidRequest() throws Exception {
        // Arrange
        when(service.consultWorkerByDocument(any(DisplacementQueryRequest.class)))
                .thenReturn(queryResponse);

        // Act & Assert
        mockMvc.perform(post("/api/v1/worker-displacement-notification/consult")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(queryRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.workerExists").value(true))
                .andExpect(jsonPath("$.data.hasMultipleActiveRelationships").value(true))
                .andExpect(jsonPath("$.data.activeRelationshipsCount").value(2));
    }

    @Test
    void consultWorker_ShouldReturnBadRequest_WhenInvalidRequest() throws Exception {
        // Arrange
        when(service.consultWorkerByDocument(any(DisplacementQueryRequest.class)))
                .thenThrow(new IllegalArgumentException("Invalid request"));

        // Act & Assert
        mockMvc.perform(post("/api/v1/worker-displacement-notification/consult")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(queryRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Error de validación: Invalid request"));
    }

    @Test
    void checkMultipleRelationships_ShouldReturnSuccess_WhenValidParams() throws Exception {
        // Arrange
        when(service.hasMultipleActiveRelationships("CC", "87654321", "900123456"))
                .thenReturn(true);

        // Act & Assert
        mockMvc.perform(get("/api/v1/worker-displacement-notification/check-multiple-relationships")
                        .param("workerDocType", "CC")
                        .param("workerDocNumber", "87654321")
                        .param("employerNit", "900123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));
    }

    // ===== DISPLACEMENT GRID ENDPOINT TESTS =====

    @Test
    void getWorkerDisplacements_ShouldReturnDisplacementList_WhenValidParams() throws Exception {
        // Arrange
        List<DisplacementNotificationDTO> displacements = Arrays.asList(displacementDTO);
        when(service.getWorkerDisplacements("CC", "87654321", "900123456"))
                .thenReturn(displacements);

        // Act & Assert
        mockMvc.perform(get("/api/v1/worker-displacement-notification/displacements")
                        .param("workerDocType", "CC")
                        .param("workerDocNumber", "87654321")
                        .param("employerNit", "900123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].filedNumber").value("SND-2024-000001"))
                .andExpect(jsonPath("$.data[0].status").value("ACTIVO"));
    }

    @Test
    void getWorkerDisplacements_ShouldReturnEmptyList_WhenNoDisplacements() throws Exception {
        // Arrange
        when(service.getWorkerDisplacements("CC", "87654321", "900123456"))
                .thenReturn(Collections.emptyList());

        // Act & Assert
        mockMvc.perform(get("/api/v1/worker-displacement-notification/displacements")
                        .param("workerDocType", "CC")
                        .param("workerDocNumber", "87654321")
                        .param("employerNit", "900123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    // ===== DISPLACEMENT CRUD ENDPOINT TESTS =====

    @Test
    void createDisplacement_ShouldReturnCreated_WhenValidRequest() throws Exception {
        // Arrange
        when(service.createDisplacement(any(CreateDisplacementRequest.class), anyLong()))
                .thenReturn(displacementDTO);

        // Act & Assert
        mockMvc.perform(post("/api/v1/worker-displacement-notification/displacements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.filedNumber").value("SND-2024-000001"))
                .andExpect(jsonPath("$.data.status").value("ACTIVO"))
                .andExpect(jsonPath("$.message").value("Notificación realizada de forma exitosa"));
    }

    @Test
    void createDisplacement_ShouldReturnBadRequest_WhenValidationError() throws Exception {
        // Arrange
        when(service.createDisplacement(any(CreateDisplacementRequest.class), anyLong()))
                .thenThrow(new IllegalArgumentException("El trabajador tiene un registro que coincide con los datos registrados, por favor valida de nuevo."));

        // Act & Assert
        mockMvc.perform(post("/api/v1/worker-displacement-notification/displacements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El trabajador tiene un registro que coincide con los datos registrados, por favor valida de nuevo."));
    }

    @Test
    void updateDisplacement_ShouldReturnSuccess_WhenValidRequest() throws Exception {
        // Arrange
        when(service.updateDisplacement(any(UpdateDisplacementRequest.class), anyLong()))
                .thenReturn(displacementDTO);

        // Act & Assert
        mockMvc.perform(put("/api/v1/worker-displacement-notification/displacements/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.message").value("Desplazamiento actualizado exitosamente"));
    }

    @Test
    void updateDisplacement_ShouldReturnBadRequest_WhenCannotBeEdited() throws Exception {
        // Arrange
        when(service.updateDisplacement(any(UpdateDisplacementRequest.class), anyLong()))
                .thenThrow(new IllegalArgumentException("El desplazamiento registrado ya inició, Favor validar"));

        // Act & Assert
        mockMvc.perform(put("/api/v1/worker-displacement-notification/displacements/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El desplazamiento registrado ya inició, Favor validar"));
    }

    @Test
    void inactivateDisplacement_ShouldReturnSuccess_WhenValidId() throws Exception {
        // Arrange
        doNothing().when(service).inactivateDisplacement(1L, 1L);

        // Act & Assert
        mockMvc.perform(delete("/api/v1/worker-displacement-notification/displacements/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Desplazamiento inactivado exitosamente"));
    }

    @Test
    void inactivateDisplacement_ShouldReturnBadRequest_WhenCannotBeInactivated() throws Exception {
        // Arrange
        doThrow(new IllegalArgumentException("El desplazamiento no puede ser inactivado"))
                .when(service).inactivateDisplacement(1L, 1L);

        // Act & Assert
        mockMvc.perform(delete("/api/v1/worker-displacement-notification/displacements/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El desplazamiento no puede ser inactivado"));
    }

    @Test
    void getDisplacementById_ShouldReturnDisplacement_WhenValidId() throws Exception {
        // Arrange
        when(service.getDisplacementById(1L)).thenReturn(displacementDTO);

        // Act & Assert
        mockMvc.perform(get("/api/v1/worker-displacement-notification/displacements/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.filedNumber").value("SND-2024-000001"));
    }

    @Test
    void getDisplacementById_ShouldReturnNotFound_WhenDisplacementNotExists() throws Exception {
        // Arrange
        when(service.getDisplacementById(1L))
                .thenThrow(new IllegalArgumentException("Desplazamiento no encontrado"));

        // Act & Assert
        mockMvc.perform(get("/api/v1/worker-displacement-notification/displacements/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getDisplacementByFiledNumber_ShouldReturnDisplacement_WhenValidFiledNumber() throws Exception {
        // Arrange
        when(service.getDisplacementByFiledNumber("SND-2024-000001")).thenReturn(displacementDTO);

        // Act & Assert
        mockMvc.perform(get("/api/v1/worker-displacement-notification/displacements/by-filed-number/SND-2024-000001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.filedNumber").value("SND-2024-000001"));
    }

    // ===== VALIDATION ENDPOINT TESTS =====

    @Test
    void validateDisplacementDates_ShouldReturnTrue_WhenDatesAreValid() throws Exception {
        // Arrange
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);
        
        when(service.validateDisplacementDates("CC", "87654321", "900123456", startDate, endDate, null))
                .thenReturn(true);

        // Act & Assert
        mockMvc.perform(get("/api/v1/worker-displacement-notification/validate-dates")
                        .param("workerDocType", "CC")
                        .param("workerDocNumber", "87654321")
                        .param("employerNit", "900123456")
                        .param("startDate", startDate.toString())
                        .param("endDate", endDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true))
                .andExpect(jsonPath("$.message").value("Fechas válidas"));
    }

    @Test
    void validateDisplacementDates_ShouldReturnFalse_WhenDatesOverlap() throws Exception {
        // Arrange
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);
        
        when(service.validateDisplacementDates("CC", "87654321", "900123456", startDate, endDate, null))
                .thenReturn(false);

        // Act & Assert
        mockMvc.perform(get("/api/v1/worker-displacement-notification/validate-dates")
                        .param("workerDocType", "CC")
                        .param("workerDocNumber", "87654321")
                        .param("employerNit", "900123456")
                        .param("startDate", startDate.toString())
                        .param("endDate", endDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(false))
                .andExpect(jsonPath("$.message").value("Las fechas se solapan con un registro existente"));
    }
}
