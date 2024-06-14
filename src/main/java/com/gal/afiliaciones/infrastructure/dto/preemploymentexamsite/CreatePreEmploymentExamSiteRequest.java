package com.gal.afiliaciones.infrastructure.dto.preemploymentexamsite;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePreEmploymentExamSiteRequest {

    @NotNull(message = "Required field")
    private String nameSite;
    @NotNull(message = "Required field")
    private Long phoneNumber;
    private String webSite;
    @NotNull(message = "Required field")
    private Long idDepartment;
    @NotNull(message = "Required field")
    private Long idMunicipality;
    @NotNull(message = "Required field")
    private String latitude;
    @NotNull(message = "Required field")
    private String longitude;
    @NotNull(message = "Required field")
    private String address;

}
