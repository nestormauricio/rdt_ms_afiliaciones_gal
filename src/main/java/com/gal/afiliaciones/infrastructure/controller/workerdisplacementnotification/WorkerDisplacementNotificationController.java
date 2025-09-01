package com.gal.afiliaciones.infrastructure.controller.workerdisplacementnotification;

import com.gal.afiliaciones.application.service.workerdisplacementnotification.WorkerDisplacementNotificationService;
import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementQueryRequest;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementQueryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/worker-displacement-notification")
@RequiredArgsConstructor
@Tag(name = "Worker Displacement Notification", description = "Gestión de notificaciones de desplazamiento de trabajadores")
@CrossOrigin(origins = "*")
@Slf4j
public class WorkerDisplacementNotificationController {

    private final WorkerDisplacementNotificationService workerDisplacementNotificationService;

    @PostMapping("/consult")
    @Operation(
        summary = "Consultar trabajador por documento",
        description = "Consulta un trabajador por tipo y número de documento para verificar si tiene más de una relación laboral activa con el empleador que ejecuta la consulta"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Consulta exitosa"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "404", description = "Trabajador o empleador no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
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
                    .body(new BodyResponseConfig<>(null, "Error interno del servidor"));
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
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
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
                    .body(new BodyResponseConfig<>(false, "Error interno del servidor"));
        }
    }
}
