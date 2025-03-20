package com.gal.afiliaciones.config.mapper;

import com.gal.afiliaciones.domain.model.EconomicActivity;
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

}
