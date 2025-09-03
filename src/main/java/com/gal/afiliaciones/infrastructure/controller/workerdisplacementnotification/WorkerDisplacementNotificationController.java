package com.gal.afiliaciones.infrastructure.controller.workerdisplacementnotification;

import com.gal.afiliaciones.application.service.workerdisplacementnotification.WorkerDisplacementNotificationService;
import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.CreateDisplacementRequest;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementListResponse;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementNotificationDTO;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementQueryRequest;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementQueryResponse;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.EmploymentRelationshipDTO;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.SubCompanyDTO;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.UpdateDisplacementRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/worker-displacement-notification")
@RequiredArgsConstructor
@Tag(name = "Worker Displacement Notification", description = "Gestión de notificaciones de desplazamiento de trabajadores")
@CrossOrigin(origins = "*")
@Slf4j
public class WorkerDisplacementNotificationController {

    private final WorkerDisplacementNotificationService workerDisplacementNotificationService;
    private static final String ERROR_INTERNAL_SERVER = "Error interno del servidor";

    @PostMapping("/consult")
    @Operation(
        summary = "Consultar trabajador por documento",
        description = "Consulta un trabajador por tipo y número de documento para verificar si tiene más de una relación laboral activa con el empleador que ejecuta la consulta"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Consulta exitosa"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "404", description = "Trabajador o empleador no encontrado"),
        @ApiResponse(responseCode = "500", description = ERROR_INTERNAL_SERVER)
    })
    public ResponseEntity<BodyResponseConfig<DisplacementQueryResponse>> consultWorker(
            @Parameter(description = "Datos de consulta del trabajador y empleador", required = true)
            @Valid @RequestBody DisplacementQueryRequest request) {
        
        try {
            log.info("Iniciando consulta de trabajador - Empleador: {} {}, Trabajador: {} {}", 
                    request.getEmployerIdentificationType(), 
                    request.getEmployerIdentificationNumber(),
                    request.getWorkerIdentificationType(), 
                    request.getWorkerIdentificationNumber());

            DisplacementQueryResponse response = workerDisplacementNotificationService.consultWorkerByDocument(request);
            
            log.info("Consulta completada exitosamente - Trabajador existe: {}, Múltiples relaciones: {}", 
                    response.isWorkerExists(), response.isHasMultipleActiveRelationships());

            return ResponseEntity.ok(new BodyResponseConfig<>(response, "Consulta de trabajador realizada exitosamente"));
            
        } catch (IllegalArgumentException ex) {
            log.error("Error de validación en consulta de trabajador: {}", ex.getMessage());
            return ResponseEntity.badRequest()
                    .body(new BodyResponseConfig<>(null, "Error de validación: " + ex.getMessage()));
                    
        } catch (Exception ex) {
            log.error("Error inesperado en consulta de trabajador: {}", ex.getMessage(), ex);
            return ResponseEntity.internalServerError()
                    .body(new BodyResponseConfig<>(null, ERROR_INTERNAL_SERVER));
        }
    }

    @GetMapping("/check-multiple-relationships")
    @Operation(
        summary = "Verificar múltiples relaciones activas",
        description = "Verifica si un trabajador tiene múltiples relaciones laborales activas con un empleador específico"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Verificación exitosa"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
        @ApiResponse(responseCode = "500", description = ERROR_INTERNAL_SERVER)
    })
    public ResponseEntity<BodyResponseConfig<Boolean>> checkMultipleRelationships(
            @Parameter(description = "Tipo de documento del trabajador", required = true)
            @RequestParam String workerDocType,
            
            @Parameter(description = "Número de documento del trabajador", required = true)
            @RequestParam String workerDocNumber,
            
            @Parameter(description = "NIT del empleador", required = true)
            @RequestParam String employerNit) {
        
        try {
            log.info("Verificando múltiples relaciones - Trabajador: {} {}, Empleador NIT: {}", 
                    workerDocType, workerDocNumber, employerNit);

            boolean hasMultiple = workerDisplacementNotificationService
                    .hasMultipleActiveRelationships(workerDocType, workerDocNumber, employerNit);
            
            log.info("Verificación completada - Múltiples relaciones: {}", hasMultiple);

            return ResponseEntity.ok(new BodyResponseConfig<>(hasMultiple, 
                    "Verificación de múltiples relaciones realizada exitosamente"));
            
        } catch (Exception ex) {
            log.error("Error verificando múltiples relaciones: {}", ex.getMessage(), ex);
            return ResponseEntity.internalServerError()
                    .body(new BodyResponseConfig<>(false, ERROR_INTERNAL_SERVER));
        }
    }

    // ===== DISPLACEMENT GRID ENDPOINTS =====

    @GetMapping("/displacements")
    @Operation(
        summary = "Obtener desplazamientos",
        description = "Obtiene la lista de desplazamientos. Si se proporcionan datos del trabajador, filtra por trabajador específico. Si solo se proporciona employerNit, obtiene todos los desplazamientos del empleador."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista obtenida exitosamente"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
        @ApiResponse(responseCode = "500", description = ERROR_INTERNAL_SERVER)
    })
    public ResponseEntity<BodyResponseConfig<List<DisplacementNotificationDTO>>> getDisplacements(
            @Parameter(description = "Tipo de documento del trabajador (opcional si solo se quiere filtrar por empleador)")
            @RequestParam(required = false) String workerDocType,
            
            @Parameter(description = "Número de documento del trabajador (opcional si solo se quiere filtrar por empleador)")
            @RequestParam(required = false) String workerDocNumber,
            
            @Parameter(description = "NIT del empleador", required = true)
            @RequestParam String employerNit) {
        
        try {
            List<DisplacementNotificationDTO> displacements;
            
            // If worker parameters are provided, get specific worker displacements
            if (workerDocType != null && workerDocNumber != null) {
                log.info("Obteniendo desplazamientos - Trabajador: {} {}, Empleador NIT: {}", 
                        workerDocType, workerDocNumber, employerNit);
                
                displacements = workerDisplacementNotificationService
                        .getWorkerDisplacements(workerDocType, workerDocNumber, employerNit);
            } else {
                // If only employer NIT is provided, get all employer displacements
                log.info("Obteniendo todos los desplazamientos - Empleador NIT: {}", employerNit);
                
                displacements = workerDisplacementNotificationService
                        .getEmployerDisplacements(employerNit);
            }
            
            log.info("Desplazamientos obtenidos exitosamente - Total: {}", displacements.size());

            return ResponseEntity.ok(new BodyResponseConfig<>(displacements, 
                    "Lista de desplazamientos obtenida exitosamente"));
            
        } catch (Exception ex) {
            log.error("Error obteniendo desplazamientos: {}", ex.getMessage(), ex);
            return ResponseEntity.internalServerError()
                    .body(new BodyResponseConfig<>(null, ERROR_INTERNAL_SERVER));
        }
    }

    @PostMapping("/list-displacements")
    @Operation(
        summary = "Listar desplazamientos con estado de relaciones múltiples",
        description = "Obtiene la lista de desplazamientos del trabajador junto con la verificación de múltiples relaciones activas con el empleador"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista obtenida exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "404", description = "Trabajador o empleador no encontrado"),
        @ApiResponse(responseCode = "500", description = ERROR_INTERNAL_SERVER)
    })
    public ResponseEntity<BodyResponseConfig<DisplacementListResponse>> listWorkerDisplacements(
            @Parameter(description = "Datos de consulta del trabajador y empleador", required = true)
            @Valid @RequestBody DisplacementQueryRequest request) {
        
        try {
            log.info("Listando desplazamientos - Empleador: {} {}, Trabajador: {} {}", 
                    request.getEmployerIdentificationType(), 
                    request.getEmployerIdentificationNumber(),
                    request.getWorkerIdentificationType(), 
                    request.getWorkerIdentificationNumber());

            DisplacementListResponse response = workerDisplacementNotificationService
                    .getWorkerDisplacementsWithRelationshipStatus(request);
            
            log.info("Listado completado exitosamente - Total desplazamientos: {}, Múltiples relaciones: {}", 
                    response.getTotalDisplacements(), response.isHasMultipleActiveRelationships());

            return ResponseEntity.ok(new BodyResponseConfig<>(response, response.getMessage()));
            
        } catch (IllegalArgumentException ex) {
            log.error("Error de validación en listado de desplazamientos: {}", ex.getMessage());
            return ResponseEntity.badRequest()
                    .body(new BodyResponseConfig<>(null, "Error de validación: " + ex.getMessage()));
                    
        } catch (Exception ex) {
            log.error("Error inesperado en listado de desplazamientos: {}", ex.getMessage(), ex);
            return ResponseEntity.internalServerError()
                    .body(new BodyResponseConfig<>(null, ERROR_INTERNAL_SERVER));
        }
    }

    // ===== DISPLACEMENT CRUD ENDPOINTS =====

    @PostMapping("/displacements")
    @Operation(
        summary = "Crear nueva notificación de desplazamiento",
        description = "Crea una nueva notificación de desplazamiento con validación de solapamientos y reglas de negocio"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Desplazamiento creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o reglas de negocio violadas"),
        @ApiResponse(responseCode = "500", description = ERROR_INTERNAL_SERVER)
    })
    public ResponseEntity<BodyResponseConfig<DisplacementNotificationDTO>> createDisplacement(
            @Parameter(description = "Datos del desplazamiento a crear", required = true)
            @Valid @RequestBody CreateDisplacementRequest request) {
        
        try {
            log.info("Creando desplazamiento - Trabajador: {} {}, Empleador: {} {}", 
                    request.getWorkerDocumentType(), request.getWorkerDocumentNumber(),
                    request.getEmployerDocumentType(), request.getEmployerDocumentNumber());

            DisplacementNotificationDTO created = workerDisplacementNotificationService
                    .createDisplacement(request);
            
            log.info("Desplazamiento creado exitosamente - Radicado: {}", created.getFiledNumber());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new BodyResponseConfig<>(created, "Notificación realizada de forma exitosa"));
            
        } catch (IllegalArgumentException ex) {
            log.error("Error de validación creando desplazamiento: {}", ex.getMessage());
            return ResponseEntity.badRequest()
                    .body(new BodyResponseConfig<>(null, ex.getMessage()));
                    
        } catch (Exception ex) {
            log.error("Error inesperado creando desplazamiento: {}", ex.getMessage(), ex);
            return ResponseEntity.internalServerError()
                    .body(new BodyResponseConfig<>(null, ERROR_INTERNAL_SERVER));
        }
    }

    @PutMapping("/displacements/{id}")
    @Operation(
        summary = "Actualizar notificación de desplazamiento",
        description = "Actualiza una notificación de desplazamiento existente con validación de reglas de negocio"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Desplazamiento actualizado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o reglas de negocio violadas"),
        @ApiResponse(responseCode = "404", description = "Desplazamiento no encontrado"),
        @ApiResponse(responseCode = "500", description = ERROR_INTERNAL_SERVER)
    })
    public ResponseEntity<BodyResponseConfig<DisplacementNotificationDTO>> updateDisplacement(
            @Parameter(description = "ID del desplazamiento a actualizar", required = true)
            @PathVariable Long id,
            
            @Parameter(description = "Datos del desplazamiento a actualizar", required = true)
            @Valid @RequestBody UpdateDisplacementRequest request) {
        
        try {
            // Ensure ID consistency
            request.setId(id);
            
            log.info("Actualizando desplazamiento ID: {}", id);

            DisplacementNotificationDTO updated = workerDisplacementNotificationService
                    .updateDisplacement(request);
            
            log.info("Desplazamiento actualizado exitosamente");

            return ResponseEntity.ok(new BodyResponseConfig<>(updated, 
                    "Desplazamiento actualizado exitosamente"));
            
        } catch (IllegalArgumentException ex) {
            log.error("Error de validación actualizando desplazamiento: {}", ex.getMessage());
            return ResponseEntity.badRequest()
                    .body(new BodyResponseConfig<>(null, ex.getMessage()));
                    
        } catch (Exception ex) {
            log.error("Error inesperado actualizando desplazamiento: {}", ex.getMessage(), ex);
            return ResponseEntity.internalServerError()
                    .body(new BodyResponseConfig<>(null, ERROR_INTERNAL_SERVER));
        }
    }

    @DeleteMapping("/displacements/{id}")
    @Operation(
        summary = "Inactivar notificación de desplazamiento",
        description = "Inactiva una notificación de desplazamiento cambiando su estado a INACTIVO"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Desplazamiento inactivado exitosamente"),
        @ApiResponse(responseCode = "400", description = "El desplazamiento no puede ser inactivado"),
        @ApiResponse(responseCode = "404", description = "Desplazamiento no encontrado"),
        @ApiResponse(responseCode = "500", description = ERROR_INTERNAL_SERVER)
    })
    public ResponseEntity<BodyResponseConfig<Void>> inactivateDisplacement(
            @Parameter(description = "ID del desplazamiento a inactivar", required = true)
            @PathVariable Long id) {
        
        try {
            log.info("Inactivando desplazamiento ID: {}", id);

            workerDisplacementNotificationService.inactivateDisplacement(id);
            
            log.info("Desplazamiento inactivado exitosamente");

            return ResponseEntity.ok(new BodyResponseConfig<>(null, 
                    "Desplazamiento inactivado exitosamente"));
            
        } catch (IllegalArgumentException ex) {
            log.error("Error de validación inactivando desplazamiento: {}", ex.getMessage());
            return ResponseEntity.badRequest()
                    .body(new BodyResponseConfig<>(null, ex.getMessage()));
                    
        } catch (Exception ex) {
            log.error("Error inesperado inactivando desplazamiento: {}", ex.getMessage(), ex);
            return ResponseEntity.internalServerError()
                    .body(new BodyResponseConfig<>(null, ERROR_INTERNAL_SERVER));
        }
    }

    @GetMapping("/displacements/{id}")
    @Operation(
        summary = "Obtener desplazamiento por ID",
        description = "Obtiene los detalles de un desplazamiento específico por su ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Desplazamiento encontrado"),
        @ApiResponse(responseCode = "404", description = "Desplazamiento no encontrado"),
        @ApiResponse(responseCode = "500", description = ERROR_INTERNAL_SERVER)
    })
    public ResponseEntity<BodyResponseConfig<DisplacementNotificationDTO>> getDisplacementById(
            @Parameter(description = "ID del desplazamiento", required = true)
            @PathVariable Long id) {
        
        try {
            log.info("Obteniendo desplazamiento por ID: {}", id);

            DisplacementNotificationDTO displacement = workerDisplacementNotificationService
                    .getDisplacementById(id);
            
            return ResponseEntity.ok(new BodyResponseConfig<>(displacement, 
                    "Desplazamiento obtenido exitosamente"));
            
        } catch (IllegalArgumentException ex) {
            log.error("Desplazamiento no encontrado: {}", ex.getMessage());
            return ResponseEntity.notFound().build();
                    
        } catch (Exception ex) {
            log.error("Error obteniendo desplazamiento: {}", ex.getMessage(), ex);
            return ResponseEntity.internalServerError()
                    .body(new BodyResponseConfig<>(null, ERROR_INTERNAL_SERVER ));
        }
    }

    @GetMapping("/displacements/by-filed-number/{filedNumber}")
    @Operation(
        summary = "Obtener desplazamiento por radicado",
        description = "Obtiene los detalles de un desplazamiento específico por su número de radicado"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Desplazamiento encontrado"),
        @ApiResponse(responseCode = "404", description = "Desplazamiento no encontrado"),
        @ApiResponse(responseCode = "500", description = ERROR_INTERNAL_SERVER)
    })
    public ResponseEntity<BodyResponseConfig<DisplacementNotificationDTO>> getDisplacementByFiledNumber(
            @Parameter(description = "Número de radicado", required = true)
            @PathVariable String filedNumber) {
        
        try {
            log.info("Obteniendo desplazamiento por radicado: {}", filedNumber);

            DisplacementNotificationDTO displacement = workerDisplacementNotificationService
                    .getDisplacementByFiledNumber(filedNumber);
            
            return ResponseEntity.ok(new BodyResponseConfig<>(displacement, 
                    "Desplazamiento obtenido exitosamente"));
            
        } catch (IllegalArgumentException ex) {
            log.error("Desplazamiento no encontrado: {}", ex.getMessage());
            return ResponseEntity.notFound().build();
                    
        } catch (Exception ex) {
            log.error("Error obteniendo desplazamiento: {}", ex.getMessage(), ex);
            return ResponseEntity.internalServerError()
                    .body(new BodyResponseConfig<>(null, ERROR_INTERNAL_SERVER));
        }
    }

    // ===== VALIDATION ENDPOINTS =====

    @GetMapping("/validate-dates")
    @Operation(
        summary = "Validar fechas de desplazamiento",
        description = "Valida si las fechas de desplazamiento no se solapan con registros existentes"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Validación completada"),
        @ApiResponse(responseCode = "500", description = ERROR_INTERNAL_SERVER)
    })
    public ResponseEntity<BodyResponseConfig<Boolean>> validateDisplacementDates(
            @Parameter(description = "Tipo de documento del trabajador", required = true)
            @RequestParam String workerDocType,
            
            @Parameter(description = "Número de documento del trabajador", required = true)
            @RequestParam String workerDocNumber,
            
            @Parameter(description = "NIT del empleador", required = true)
            @RequestParam String employerNit,
            
            @Parameter(description = "Fecha de inicio (yyyy-MM-dd)", required = true)
            @RequestParam String startDate,
            
            @Parameter(description = "Fecha de fin (yyyy-MM-dd)", required = true)
            @RequestParam String endDate,
            
            @Parameter(description = "ID a excluir de la validación (para actualizaciones)")
            @RequestParam(required = false) Long excludeId) {
        
        try {
            log.info("Validando fechas de desplazamiento - Trabajador: {} {}, Fechas: {} - {}", 
                    workerDocType, workerDocNumber, startDate, endDate);

            java.time.LocalDate start = java.time.LocalDate.parse(startDate);
            java.time.LocalDate end = java.time.LocalDate.parse(endDate);
            
            boolean isValid = workerDisplacementNotificationService
                    .validateDisplacementDates(workerDocType, workerDocNumber, employerNit, start, end, excludeId);
            
            String message = isValid ? "Fechas válidas" : "Las fechas se solapan con un registro existente";
            
            return ResponseEntity.ok(new BodyResponseConfig<>(isValid, message));
            
        } catch (Exception ex) {
            log.error("Error validando fechas: {}", ex.getMessage(), ex);
            return ResponseEntity.internalServerError()
                    .body(new BodyResponseConfig<>(false, ERROR_INTERNAL_SERVER));
        }
    }

    // ===== HU COMPLIANCE ENDPOINTS =====

    @GetMapping("/employment-relationships")
    @Operation(
        summary = "Obtener relaciones laborales activas",
        description = "Obtiene las relaciones laborales activas entre un trabajador y empleador. Requerido cuando el trabajador tiene múltiples relaciones activas."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista obtenida exitosamente"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
        @ApiResponse(responseCode = "500", description = ERROR_INTERNAL_SERVER)
    })
    public ResponseEntity<BodyResponseConfig<List<EmploymentRelationshipDTO>>> getEmploymentRelationships(
            @Parameter(description = "Tipo de documento del trabajador", required = true)
            @RequestParam String workerDocType,
            
            @Parameter(description = "Número de documento del trabajador", required = true)
            @RequestParam String workerDocNumber,
            
            @Parameter(description = "NIT del empleador", required = true)
            @RequestParam String employerNit) {
        
        try {
            log.info("Obteniendo relaciones laborales - Trabajador: {} {}, Empleador NIT: {}", 
                    workerDocType, workerDocNumber, employerNit);

            List<EmploymentRelationshipDTO> relationships = workerDisplacementNotificationService
                    .getEmploymentRelationships(workerDocType, workerDocNumber, employerNit);
            
            log.info("Relaciones laborales obtenidas exitosamente - Total: {}", relationships.size());

            return ResponseEntity.ok(new BodyResponseConfig<>(relationships, 
                    "Relaciones laborales obtenidas exitosamente"));
                    
        } catch (Exception ex) {
            log.error("Error obteniendo relaciones laborales: {}", ex.getMessage(), ex);
            return ResponseEntity.internalServerError()
                    .body(new BodyResponseConfig<>(null, ERROR_INTERNAL_SERVER));
        }
    }

 
}
