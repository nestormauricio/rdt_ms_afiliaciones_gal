package com.gal.afiliaciones.infrastructure.dao.repository.economicactivity;

import com.gal.afiliaciones.domain.model.EconomicActivity;

import java.util.List;

public interface EconomicActivityDao {

    List<EconomicActivity> findAll();

}
