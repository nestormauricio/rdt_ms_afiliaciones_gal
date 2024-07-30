package com.gal.afiliaciones.infrastructure.dao.repository.economicactivity.impl;

import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.infrastructure.dao.repository.economicactivity.EconomicActivityDao;
import com.gal.afiliaciones.infrastructure.dao.repository.economicactivity.EconomicActivityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class EconomicActivityDaoImpl implements EconomicActivityDao {

    private final EconomicActivityRepository repository;

    @Override
    public List<EconomicActivity> findAll(){
        return repository.findAll();
    }

}
