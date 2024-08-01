package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.infrastructure.dto.EconomicActivityDTO;

import java.util.List;

public interface IEconomicActivityService {
    List<EconomicActivityDTO> getEconomicActivityByCodeCIIU(String codeCIIUDecree);

}
