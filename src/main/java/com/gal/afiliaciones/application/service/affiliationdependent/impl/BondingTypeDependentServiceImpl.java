package com.gal.afiliaciones.application.service.affiliationdependent.impl;

import com.gal.afiliaciones.application.service.affiliationdependent.BondingTypeDependentService;
import com.gal.afiliaciones.domain.model.BondingTypeDependent;
import com.gal.afiliaciones.infrastructure.dao.repository.dependent.BondingTypeDependentDao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BondingTypeDependentServiceImpl implements BondingTypeDependentService {

    private final BondingTypeDependentDao bondingTypeDependentDao;

    @Override
    public List<BondingTypeDependent> findAll(){
        return bondingTypeDependentDao.findAll();
    }

}
