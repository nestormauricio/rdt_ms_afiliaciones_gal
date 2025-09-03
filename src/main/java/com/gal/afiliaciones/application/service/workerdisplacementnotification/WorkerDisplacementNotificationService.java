package com.gal.afiliaciones.application.service.workerdisplacementnotification;

import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.CreateDisplacementRequest;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementListResponse;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementNotificationDTO;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementQueryRequest;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementQueryResponse;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.EmploymentRelationshipDTO;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.SubCompanyDTO;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.UpdateDisplacementRequest;

import java.util.List;

public interface WorkerDisplacementNotificationService {

    // ===== CONSULTATION METHODS (Already implemented) =====

    /**
     * Consulta un trabajador por tipo y número de documento para verificar
     * si tiene más de una relación laboral activa con el empleador
     * 
     * @param request Datos de consulta del trabajador y empleador
     * @return Respuesta con información del trabajador y estado de relaciones laborales
     */
    DisplacementQueryResponse consultWorkerByDocument(DisplacementQueryRequest request);

    /**
     * Verifica si el trabajador tiene múltiples relaciones laborales activas
     * con el empleador especificado
     * 
     * @param workerDocType Tipo de documento del trabajador
     * @param workerDocNumber Número de documento del trabajador
     * @param employerNit NIT del empleador
     * @return true si tiene más de una relación activa, false en caso contrario
     */
    boolean hasMultipleActiveRelationships(String workerDocType, String workerDocNumber, String employerNit);

    // ===== DISPLACEMENT GRID METHODS =====

    /**
     * Obtiene la lista de desplazamientos para mostrar en la grilla
     * Incluye tanto registros activos como inactivos
     * 
     * @param workerDocType Tipo de documento del trabajador
     * @param workerDocNumber Número de documento del trabajador
     * @param employerNit NIT del empleador
     * @return Lista de desplazamientos para la grilla
     */
    List<DisplacementNotificationDTO> getWorkerDisplacements(String workerDocType, String workerDocNumber, String employerNit);

    /**
     * Obtiene todos los desplazamientos para un empleador específico
     * 
     * @param employerNit NIT del empleador
     * @return Lista de todos los desplazamientos del empleador
     */
    List<DisplacementNotificationDTO> getEmployerDisplacements(String employerNit);

    /**
     * Obtiene la lista de desplazamientos junto con el estado de múltiples relaciones
     * Combina la funcionalidad de listado y verificación de relaciones múltiples
     * 
     * @param request Datos de consulta del trabajador y empleador
     * @return Respuesta combinada con desplazamientos y estado de relaciones
     */
    DisplacementListResponse getWorkerDisplacementsWithRelationshipStatus(DisplacementQueryRequest request);

    // ===== DISPLACEMENT CRUD METHODS =====

    /**
     * Crea una nueva notificación de desplazamiento
     * Valida que no existan solapamientos de fechas
     * 
     * @param request Datos del desplazamiento a crear
     * @return DTO del desplazamiento creado
     */
    DisplacementNotificationDTO createDisplacement(CreateDisplacementRequest request);

    /**
     * Actualiza una notificación de desplazamiento existente
     * Valida reglas de negocio y solapamientos
     * 
     * @param request Datos del desplazamiento a actualizar
     * @return DTO del desplazamiento actualizado
     */
    DisplacementNotificationDTO updateDisplacement(UpdateDisplacementRequest request);

    /**
     * Inactiva una notificación de desplazamiento
     * Cambia el estado a INACTIVO
     * 
     * @param displacementId ID del desplazamiento a inactivar
     */
    void inactivateDisplacement(Long displacementId);

    /**
     * Obtiene un desplazamiento por su ID
     * 
     * @param displacementId ID del desplazamiento
     * @return DTO del desplazamiento encontrado
     */
    DisplacementNotificationDTO getDisplacementById(Long displacementId);

    /**
     * Obtiene un desplazamiento por su número de radicado
     * 
     * @param filedNumber Número de radicado
     * @return DTO del desplazamiento encontrado
     */
    DisplacementNotificationDTO getDisplacementByFiledNumber(String filedNumber);

    // ===== VALIDATION METHODS =====

    /**
     * Valida si se puede crear/actualizar un desplazamiento
     * Verifica solapamientos de fechas y reglas de negocio
     * 
     * @param workerDocType Tipo de documento del trabajador
     * @param workerDocNumber Número de documento del trabajador
     * @param employerNit NIT del empleador
     * @param startDate Fecha de inicio
     * @param endDate Fecha de fin
     * @param excludeId ID a excluir de la validación (para actualizaciones)
     * @return true si es válido, false si hay conflictos
     */
    boolean validateDisplacementDates(String workerDocType, String workerDocNumber, String employerNit, 
                                    java.time.LocalDate startDate, java.time.LocalDate endDate, Long excludeId);

    // ===== UTILITY METHODS =====

    /**
     * Genera un nuevo número de radicado siguiendo el patrón HU #94864
     * Formato: SND-YYYY-NNNNNN
     * 
     * @return Número de radicado generado
     */
    String generateFiledNumber();

    /**
     * Procesa la inactivación automática de desplazamientos vencidos
     * Método para ser llamado por job programado
     * 
     * @return Número de desplazamientos inactivados
     */
    int autoInactivateExpiredDisplacements();

    // ===== HU COMPLIANCE METHODS =====

    /**
     * Obtiene las relaciones laborales activas entre un trabajador y empleador
     * Requerido cuando el trabajador tiene múltiples relaciones activas
     * 
     * @param workerDocType Tipo de documento del trabajador
     * @param workerDocNumber Número de documento del trabajador
     * @param employerNit NIT del empleador
     * @return Lista de relaciones laborales activas
     */
    List<EmploymentRelationshipDTO> getEmploymentRelationships(String workerDocType, String workerDocNumber, String employerNit);

    /**
     * Obtiene las sub-empresas disponibles para el empleador 899999061
     * Requerido según HU #260634
     * 
     * @param employerNit NIT del empleador (debe ser 899999061)
     * @return Lista de sub-empresas disponibles
     */
    List<SubCompanyDTO> getSubCompanies(String employerNit);

}
