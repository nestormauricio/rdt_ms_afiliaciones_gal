package com.gal.afiliaciones.application.service.impl.affiliate;


import com.gal.afiliaciones.application.service.WorkCenterService;
import com.gal.afiliaciones.domain.model.affiliate.WorkCenter;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.WorkCenterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkCenterServiceImpl implements WorkCenterService {

    @Autowired
    private WorkCenterRepository repository;

    @Override
    public List<WorkCenter> getAllWorkCenters() {
        return repository.findAll();
    }

    @Override
    public WorkCenter getWorkCenterByCode(String workCenterCode) {
        return repository.findById(workCenterCode).orElse(null);
    }
}