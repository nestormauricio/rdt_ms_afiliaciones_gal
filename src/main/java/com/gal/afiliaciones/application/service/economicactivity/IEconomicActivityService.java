package com.gal.afiliaciones.application.service.economicactivity;

import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.infrastructure.dto.economicactivity.EconomicActivityDTO;

import java.util.List;

public interface IEconomicActivityService {
    List<EconomicActivityDTO> getEconomicActivityByCodeCIIU(String codeCIIUDecree, String description);
    EconomicActivity getEconomicActivityByRiskCodeCIIUCodeAdditional(String risk, String codeCIIU, String codeAdditional);
    EconomicActivityDTO getEconomicActivityByCode(String code);
    List<EconomicActivity> listEconomicActivity(List<Long> ids);

}
