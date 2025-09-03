package com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DisplacementQueryRequest {

    @NotBlank(message = "El número de identificación del empleador es requerido")
    private String employerIdentificationNumber;

    @NotBlank(message = "El tipo de identificación del empleador es requerido")
    private String employerIdentificationType;

    @NotBlank(message = "El número de identificación del trabajador es requerido")
    private String workerIdentificationNumber;

    @NotBlank(message = "El tipo de identificación del trabajador es requerido")
    private String workerIdentificationType;

    // ===== RELATIONSHIP SELECTION (Optional for query) =====
    
    private String employmentRelationshipId;
}
