package com.gal.afiliaciones.infrastructure.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ExportDocumentsDTO {

    private String nombre;
    private String archivo;
}
