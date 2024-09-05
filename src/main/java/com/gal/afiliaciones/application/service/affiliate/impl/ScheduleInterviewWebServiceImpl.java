package com.gal.afiliaciones.application.service.affiliate.impl;

import com.gal.afiliaciones.application.service.affiliate.ScheduleInterviewWebService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.infrastructure.dto.affiliate.DateInterviewWebDTO;
import lombok.AllArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Service
@AllArgsConstructor
public class ScheduleInterviewWebServiceImpl implements ScheduleInterviewWebService {

    private Map<String, DateInterviewWebDTO> listInterviewWed = new ConcurrentHashMap<>();

    @Override
    public Boolean createScheduleInterviewWeb(DateInterviewWebDTO dateInterviewWebDTO) {
        schedule(dateInterviewWebDTO.getIdAffiliate(),dateInterviewWebDTO);
        return true;

    }

    @Override
    public Map<String, DateInterviewWebDTO> listScheduleInterviewWeb() {
        return listInterviewWed;
    }

    @Override
    public Boolean deleteInterviewWeb(DateInterviewWebDTO dateInterviewWebDTO) {

        DateInterviewWebDTO interview = listInterviewWed.get(dateInterviewWebDTO.getIdAffiliate());
        Duration duration = Duration.between(LocalTime.now(), interview.getHourStart());

        if(duration.abs().toMinutes() >= 61){
            listInterviewWed.remove(dateInterviewWebDTO.getIdAffiliate(),dateInterviewWebDTO);
            return true;
        }

        return false;
    }

    private void schedule(@NotNull String idAffiliate, @NotNull DateInterviewWebDTO requestSchedule){

        boolean create = true;

                if(validationGeneral(requestSchedule))
                    throw new AffiliationError("Las Horas o el dia no se encuentran disponibles");


              for(Map.Entry<String, DateInterviewWebDTO> interview : listInterviewWed.entrySet()){

                  if(interview.getKey().equals(idAffiliate))
                      throw new AffiliationError("La afiliacion ya tiene una entrevista web agendada");

                  if(Boolean.TRUE.equals(Objects.equals(interview.getValue().getIdOfficial(), requestSchedule.getIdOfficial())
                          && Boolean.TRUE.equals(interview.getValue().getOnlyAuthorized())
                          && calculateScheduleOnlyOfficial(interview.getValue().getHourStart(), interview.getValue().getHourEnd(), requestSchedule))){

                          listInterviewWed.put(idAffiliate, requestSchedule);
                          create = false;

                  }

                  if(Boolean.TRUE.equals(Objects.equals(interview.getValue().getIdOfficial(), requestSchedule.getIdOfficial())
                          && calculateScheduleOnlyOfficial(interview.getValue().getHourStart(), interview.getValue().getHourEnd(), requestSchedule))
                          && !calculateSchedule(interview.getValue().getHourEnd(), requestSchedule)){

                      listInterviewWed.put(idAffiliate, requestSchedule);
                      create = false;

                  }

                  if(!create)
                      break;

              }

            if(create){
                listInterviewWed.put(idAffiliate, requestSchedule);
            }

    }

    private boolean validationGeneral(DateInterviewWebDTO requestSchedule){

        DayOfWeek dayOfWeek = requestSchedule.getDay().getDayOfWeek();
        long hourOne = (LocalTime.of(13,0)).toNanoOfDay();
        long hourTwo = (LocalTime.of(14,0)).toNanoOfDay();
        long hourNine =(LocalTime.of(9,0)).toNanoOfDay();
        long hourFive =(LocalTime.of(17,0)).toNanoOfDay();

        return  (requestSchedule.getHourEnd().toNanoOfDay() - requestSchedule.getHourStart().toNanoOfDay() != 900000000000L)
                || (requestSchedule.getHourStart().toNanoOfDay() >= hourOne && requestSchedule.getHourStart().toNanoOfDay() <= hourTwo)
                || (requestSchedule.getHourStart().toNanoOfDay() <= hourNine || requestSchedule.getHourStart().toNanoOfDay() >= hourFive)
                || (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY);

    }

    private boolean calculateScheduleOnlyOfficial(LocalTime start, LocalTime end, DateInterviewWebDTO requestSchedule){

        long startLong = start.toNanoOfDay();
        long endLong = end.toNanoOfDay();

        return (!requestSchedule.getHourStart().equals(start))
                && !(requestSchedule.getHourStart().toNanoOfDay() >= startLong || requestSchedule.getHourStart().toNanoOfDay() <= endLong);

    }

    private boolean calculateSchedule(LocalTime end, DateInterviewWebDTO requestSchedule){

        return (requestSchedule.getHourStart().equals(end));

    }
}
