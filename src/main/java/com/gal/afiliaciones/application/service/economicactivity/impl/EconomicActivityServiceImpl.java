package com.gal.afiliaciones.application.service.economicactivity.impl;

import com.gal.afiliaciones.application.service.economicactivity.EconomicActivityService;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.infrastructure.dao.repository.economicactivity.EconomicActivityDao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EconomicActivityServiceImpl implements EconomicActivityService {

    private final EconomicActivityDao economicActivityDao;

    @Override
    public List<EconomicActivity> findAll(){
        return economicActivityDao.findAll();
    }

}
