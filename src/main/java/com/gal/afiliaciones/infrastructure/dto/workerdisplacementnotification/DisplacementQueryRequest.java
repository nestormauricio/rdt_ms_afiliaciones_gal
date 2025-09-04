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
    // Employer is inferred from current logged-in user; no employer fields required

    @NotBlank(message = "El número de identificación del trabajador es requerido")
    private String workerIdentificationNumber;

    @NotBlank(message = "El tipo de identificación del trabajador es requerido")
    private String workerIdentificationType;

    // ===== RELATIONSHIP SELECTION (Optional for query) =====
    
    private String employmentRelationshipId;

    // ===== PAGINATION AND SORTING =====
    private Integer page;
    private Integer size;
    private String sortBy;
    private String sortOrder;
}
