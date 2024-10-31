package com.gal.afiliaciones.application.service.affiliate;

import java.time.LocalDateTime;
import java.util.Map;

public interface FiledWebSocketService {

    void changeStateAffiliation(String filedNumber);
    void connectOfficial(String filedNumber, String state);
    void connectUser(String filedNumber, String state);
    void reschedulingInterviewWeb(String numberFiled, LocalDateTime date);
    Map<String, String> notificationByFiledNumber(String filedNumber);

}
