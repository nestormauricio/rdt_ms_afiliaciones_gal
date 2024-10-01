package com.gal.afiliaciones.application.service.daily;

import com.gal.afiliaciones.infrastructure.dto.daily.DataDailyDTO;
import com.gal.afiliaciones.infrastructure.dto.daily.TokenDailyDTO;

public interface DailyService {

    String createRoom(Long idOfficial);
    String createTokenUser(TokenDailyDTO tokenDailyDTO);
    String createTokenOfficial(Long idOfficial);
    DataDailyDTO startMeet(Long idOfficial);
    DataDailyDTO dataDaily(Long idOfficial);
}
