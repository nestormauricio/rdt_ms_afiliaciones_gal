package com.gal.afiliaciones.application.service.observationsaffiliation;

import com.gal.afiliaciones.domain.model.ObservationsAffiliation;

import java.util.List;

public interface ObservationsAffiliationService {

    ObservationsAffiliation create(String observation, String filedNumber);
    List<ObservationsAffiliation> findByFiledNumber(String filedNumber);
}
