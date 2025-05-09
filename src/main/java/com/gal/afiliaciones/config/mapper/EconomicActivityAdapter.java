package com.gal.afiliaciones.config.mapper;

import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.infrastructure.dto.economicactivity.EconomicActivityDTO;
import com.gal.afiliaciones.infrastructure.dto.economicactivity.response.EconomicActivityResponseDTO;

import java.util.function.Function;

public class EconomicActivityAdapter {

    private EconomicActivityAdapter() {}

    public static final Function<EconomicActivity, EconomicActivityResponseDTO> entityToDto = (EconomicActivity entity) -> {
        if (entity == null) return null;

        return EconomicActivityResponseDTO.builder()
                .idEconomicActivity(entity.getId())
                .description(entity.getCodeCIIU() + " - " + entity.getDescription())
            .build();
    };

    public static final Function<EconomicActivity, EconomicActivityDTO> entityToEconmyActivityDto = (EconomicActivity entity) -> {
        if (entity == null) return null;

        return EconomicActivityDTO.builder()
                .id(entity.getId())
                .economicActivityCode(entity.getEconomicActivityCode())
                .classRisk(entity.getClassRisk())
                .codeCIIU(entity.getCodeCIIU())
                .additionalCode(entity.getAdditionalCode())
                .codeCIIUDecree(entity.getCodeCIIUDecree())
                .description(entity.getCodeCIIU() + " - " + entity.getDescription())
                .build();
    };

}
