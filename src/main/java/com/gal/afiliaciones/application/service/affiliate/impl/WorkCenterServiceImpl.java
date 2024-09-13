package com.gal.afiliaciones.application.service.affiliate.impl;

import com.gal.afiliaciones.application.service.affiliate.WorkCenterService;
import com.gal.afiliaciones.domain.model.affiliate.WorkCenter;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.WorkCenterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkCenterServiceImpl implements WorkCenterService {

    private final WorkCenterRepository repository;

    @Override
    public List<WorkCenter> getAllWorkCenters() {
        return repository.findAll();
    }

    @Override
    public WorkCenter getWorkCenterByCode(String workCenterCode) {
        return repository.findByCode(workCenterCode);
    }

    @Override
    public WorkCenter saveWorkCenter(WorkCenter workCenter){
        return repository.save(workCenter);
    }

    @Override
    public WorkCenter getWorkCenterById(Long id){
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Work center not found"));
    }

}