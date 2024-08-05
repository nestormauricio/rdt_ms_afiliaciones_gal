package com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent;


import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ManagementDTO {

    @NotNull
    private Long id;
    private List<DocumentsDTO> documents;
}
