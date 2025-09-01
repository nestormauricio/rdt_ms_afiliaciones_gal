package com.gal.afiliaciones.application.service.workerdisplacementnotification;

import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementQueryRequest;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementQueryResponse;

public interface WorkerDisplacementNotificationService {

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
}
