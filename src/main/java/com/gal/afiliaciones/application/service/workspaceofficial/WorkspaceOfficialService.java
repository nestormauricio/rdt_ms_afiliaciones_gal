package com.gal.afiliaciones.application.service.workspaceofficial;

import com.gal.afiliaciones.infrastructure.dto.workspaceofficial.WorkspaceAddOptionDTO;
import com.gal.afiliaciones.infrastructure.dto.workspaceofficial.WorkspaceOptionResponseDTO;

import java.util.List;

public interface WorkspaceOfficialService {

    List<WorkspaceOptionResponseDTO> consultOfficial(Long idOfficial);
    WorkspaceOptionResponseDTO addOption(WorkspaceAddOptionDTO workspaceAddOptionDTO);

}
