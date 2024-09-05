package com.gal.afiliaciones.application.service.affiliate;

import com.gal.afiliaciones.infrastructure.dto.affiliate.DateInterviewWebDTO;

import java.util.Map;

public interface ScheduleInterviewWebService {

    Boolean createScheduleInterviewWeb(DateInterviewWebDTO dataStatusAffiliationDTO);
    Map<String, DateInterviewWebDTO>  listScheduleInterviewWeb();
    Boolean deleteInterviewWeb(DateInterviewWebDTO dateInterviewWebDTO);
}
