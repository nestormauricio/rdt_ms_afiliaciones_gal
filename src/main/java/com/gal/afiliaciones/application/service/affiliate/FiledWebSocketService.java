package com.gal.afiliaciones.application.service.affiliate;

import java.time.LocalDateTime;

public interface FiledWebSocketService {

    void changeStateAffiliation(String filedNumber);
    void connectOfficial(String filedNumber, String state);
    void connectUser(String filedNumber, String state);
    void reschedulingInterviewWeb(String numberFiled, LocalDateTime date);

}
