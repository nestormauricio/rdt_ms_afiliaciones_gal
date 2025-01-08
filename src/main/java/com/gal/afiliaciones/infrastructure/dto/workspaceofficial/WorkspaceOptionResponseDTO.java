package com.gal.afiliaciones.infrastructure.dto.workspaceofficial;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkspaceOptionResponseDTO {

    private Long id;
    private Long idModule;
    private Long idOption;
    private String nameImage;

}
