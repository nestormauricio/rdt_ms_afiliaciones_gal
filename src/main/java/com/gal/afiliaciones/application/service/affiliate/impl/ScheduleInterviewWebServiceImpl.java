package com.gal.afiliaciones.application.service.affiliate.impl;

import com.gal.afiliaciones.application.service.affiliate.ScheduleInterviewWebService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.infrastructure.dto.affiliate.DateInterviewWebDTO;
import lombok.AllArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@AllArgsConstructor
public class ScheduleInterviewWebServiceImpl implements ScheduleInterviewWebService {

    private Map<String, DateInterviewWebDTO> listInterviewWed = new ConcurrentHashMap<>();

    private static final int  DAYS_LIMIT_INTERVIEW = 5;
    private static final long TIME_INTERVIEW_WEB = 15;
    private static final long HOUR_START_LUNCH = 13;
    private static final long HOUR_END_LUNCH = 14;
    private static final long HOUR_START = 9;
    private static final long HOUR_END = 17;
    private static final long MINUTE = 60000;

    @Override
    public Boolean createScheduleInterviewWeb(DateInterviewWebDTO dateInterviewWebDTO) {

        if(listInterviewWed.get(dateInterviewWebDTO.getIdAffiliate()) != null)
            throw new AffiliationError("La afiliacion ya tiene una entrevista web agendada");

        if(validDay(dateInterviewWebDTO.getDay())) {
            throw new AffiliationError("El día de la fecha no es hábil para agendar reuniones");
        }

        if(validateDay(dateInterviewWebDTO.getDay())) {
            throw new AffiliationError("La fecha es mayor al tiempo permitido, el tiempo permitido es " + DAYS_LIMIT_INTERVIEW + " dias");
        }

        if(validateMeshWithRequest(calculateMeshTimetable(dateInterviewWebDTO.getDay()), LocalDateTime.of(dateInterviewWebDTO.getDay(),dateInterviewWebDTO.getHourStart()))) {
            throw new AffiliationError("La hora agendada no corresponde con ninguna de las horas registradas en la malla de los horarios disponibles");
        }

        if(validationGeneral(dateInterviewWebDTO)) {
            throw new AffiliationError("Las Horas o el dia no se encuentran disponibles");
        }

        if(validateTimeMeet(dateInterviewWebDTO)) {
            throw new AffiliationError("La duracion de la reunion no es la permitida, la reunion debe ser de " + TIME_INTERVIEW_WEB + " minutos");
        }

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

    @Override
    public List<Map<String, LocalDateTime>> meshTimetable(LocalDate date) {

        if(validDay(date)){
            throw new AffiliationError("El día de la fecha no es hábil para agendar reuniones");
        }

        return calculateMeshTimetable(date);
    }


    private void schedule(@NotNull String idAffiliate, @NotNull DateInterviewWebDTO requestSchedule){


        for(Map.Entry<String, DateInterviewWebDTO> interview : listInterviewWed.entrySet()){

            if(calculateSchedule(interview.getValue().getHourStart(), requestSchedule.getHourStart()))
                throw new AffiliationError("El horario ya se encuentra agendado!!");


           if(Boolean.TRUE.equals(interview.getValue().getIdOfficial().equals(requestSchedule.getIdOfficial())
                   && !requestSchedule.getOnlyAuthorized())
                   && !validateDateOfficialNotAuthorized(interview.getValue(), requestSchedule)){

               listInterviewWed.put(idAffiliate, requestSchedule);
                return;
           }

           if(Boolean.TRUE.equals(interview.getValue().getIdOfficial().equals(requestSchedule.getIdOfficial())
                   && requestSchedule.getOnlyAuthorized())
                   && !validateDateOfficial(interview.getValue(), requestSchedule)){

               listInterviewWed.put(idAffiliate, requestSchedule);
               return;
           }

            if(Boolean.TRUE.equals(!interview.getValue().getIdOfficial().equals(requestSchedule.getIdOfficial())
                    && !requestSchedule.getOnlyAuthorized())
                    && !validateDateOfficialNotAuthorized(interview.getValue(), requestSchedule)){

                listInterviewWed.put(idAffiliate, requestSchedule);
                return;
            }

            if(Boolean.TRUE.equals(!interview.getValue().getIdOfficial().equals(requestSchedule.getIdOfficial())
                    && requestSchedule.getOnlyAuthorized())
                    && !validateDateOfficial(interview.getValue(), requestSchedule)){

                listInterviewWed.put(idAffiliate, requestSchedule);
                return;
            }

        }

       if(listInterviewWed.isEmpty()) {
           listInterviewWed.put(idAffiliate, requestSchedule);
           return;
       }

       throw new AffiliationError("Error!, no se puede agendar la entrevista porque el funcionario no se encuentra disponible");
    }

    private boolean validateMeshWithRequest(List<Map<String, LocalDateTime>> listDate, LocalDateTime dateRequest){


       for(Map<String, LocalDateTime> map : listDate){
           if(map.get("DATE").equals(dateRequest)){
               return false;
           }

       }

       return true;
    }

    private boolean validateDateOfficialNotAuthorized(DateInterviewWebDTO list, DateInterviewWebDTO request){

        return  (request.getHourStart().toNanoOfDay() == list.getHourEnd().toNanoOfDay()) ||
                (list.getHourStart().toNanoOfDay() == request.getHourEnd().toNanoOfDay());

    }

    private boolean validateDateOfficial(DateInterviewWebDTO list, DateInterviewWebDTO request){
        return list.getHourStart().equals(request.getHourStart());
    }

    private boolean validationGeneral(DateInterviewWebDTO requestSchedule){

        long hourOne = HOUR_START_LUNCH * 3600000000000L;
        long hourTwo = HOUR_END_LUNCH * 3600000000000L;

        return  (requestSchedule.getHourStart().toNanoOfDay() >= hourOne && requestSchedule.getHourStart().toNanoOfDay() <= hourTwo);

    }

    private boolean validateTimeMeet (DateInterviewWebDTO requestSchedule){

        long timeMeet = MINUTE * TIME_INTERVIEW_WEB * 1000000;
        return  ((requestSchedule.getHourEnd().toNanoOfDay() - requestSchedule.getHourStart().toNanoOfDay()) != timeMeet);
    }

    private boolean calculateSchedule(LocalTime startList, LocalTime startRequest){
        return (startList.equals(startRequest));
    }

    private List<Map<String, LocalDateTime>> calculateMeshTimetable(LocalDate date){

        List<Map<String, LocalDateTime>> listTime = new ArrayList<>();

        long start = HOUR_START * MINUTE * 60;
        long end = HOUR_END * MINUTE * 60;
        long timeInterview = TIME_INTERVIEW_WEB * MINUTE;
        long dateNow = LocalDateTime.of(date.getYear(),date.getMonth(),date.getDayOfMonth(),0,0,0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() + start;

        for(long i =  start ; i < end ; i += timeInterview){

            listTime.add(Map.of("DATE", LocalDateTime.ofInstant(Instant.ofEpochMilli(dateNow), ZoneId.systemDefault())));
            dateNow += timeInterview ;
        }

        return listTime;
    }

    private boolean validateDay(LocalDate day){

        if (!day.isBefore(LocalDate.now())) {

            int i = 0;
            LocalDate dateCount = LocalDate.now();

            while( i < DAYS_LIMIT_INTERVIEW){

                if(dateCount.equals(day))
                    return false;

                if(!validDay(dateCount))
                    i++;

                dateCount = dateCount.plusDays(1);

            }

            return true;
        }

        throw new AffiliationError("Error!!, La fecha de la reunion es menor a la actual");
    }

    private boolean validDay(LocalDate day){

        DayOfWeek dayOfWeek = day.getDayOfWeek();
        return (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY);

    }

}
