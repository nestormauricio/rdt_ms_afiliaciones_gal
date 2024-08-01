package com.gal.afiliaciones.application.service.economicactivity;

import com.gal.afiliaciones.infrastructure.dto.economicactivity.EconomicActivityDTO;

import java.util.List;

public interface IEconomicActivityService {
    List<EconomicActivityDTO> getEconomicActivityByCodeCIIU(String codeCIIUDecree, String description);
}
