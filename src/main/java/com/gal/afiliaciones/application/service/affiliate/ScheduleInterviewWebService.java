package com.gal.afiliaciones.application.service.affiliate;

import com.gal.afiliaciones.infrastructure.dto.affiliate.DateInterviewWebDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface ScheduleInterviewWebService {

    Boolean createScheduleInterviewWeb(DateInterviewWebDTO dataStatusAffiliationDTO);
    Map<String, DateInterviewWebDTO>  listScheduleInterviewWeb();
    Boolean deleteInterviewWeb(DateInterviewWebDTO dateInterviewWebDTO);
    List<Map<String, LocalDateTime>> meshTimetable(LocalDate date);
    LocalDate calculateDaysSkilled(LocalDate date);
}
