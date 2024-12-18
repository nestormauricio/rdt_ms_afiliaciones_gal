package com.gal.afiliaciones.application.service.consultationform;

import com.gal.afiliaciones.domain.model.HistoryOptions;
import com.gal.afiliaciones.infrastructure.dto.consultationform.AffiliationInformationDTO;
import com.gal.afiliaciones.infrastructure.dto.consultationform.PolicyDTO;
import com.gal.afiliaciones.infrastructure.dto.retirementreason.RegisteredAffiliationsDTO;

import java.util.List;

public interface ConsultEmployerInfo {

    List<PolicyDTO> getPolicyInfo(String typeIdentification, String identification);

    List<RegisteredAffiliationsDTO> getEconomyActivities(String typeIdentification, String identification);

    List<HistoryOptions> getHistoryOptions();

    AffiliationInformationDTO getAffiliationInfoEmployeer(String filedNumber);
}
