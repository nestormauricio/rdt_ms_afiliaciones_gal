package com.gal.afiliaciones.application.service.consultationform;

import com.gal.afiliaciones.infrastructure.dto.consultationform.ConsultUpdatesDTO;
import com.gal.afiliaciones.infrastructure.dto.consultationform.HistoryAffiliationsWithdrawalsDTO;
import com.gal.afiliaciones.infrastructure.dto.consultationform.InfoConsultDTO;
import com.gal.afiliaciones.infrastructure.dto.consultationform.JobRelationShipDTO;

import java.util.List;

public interface ConsultationFormService {

    InfoConsultDTO getInfo(String typeIdentification, String identification);

    List<JobRelationShipDTO> getJobRelatedInfo(String typeIdentification, String identification);

    List<ConsultUpdatesDTO> consultUpdates(String typeIdentification, String identification);

    List<HistoryAffiliationsWithdrawalsDTO> getHistoryAffiliationsWithdrawals(String typeIdentification, String identification);
}
