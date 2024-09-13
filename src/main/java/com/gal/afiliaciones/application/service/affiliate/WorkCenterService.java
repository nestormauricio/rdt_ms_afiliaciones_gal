package com.gal.afiliaciones.application.service.affiliate;

import com.gal.afiliaciones.domain.model.affiliate.WorkCenter;

import java.util.List;

public interface WorkCenterService {
    List<WorkCenter> getAllWorkCenters();
    WorkCenter getWorkCenterByCode(String workCenterCode);
    WorkCenter saveWorkCenter(WorkCenter workCenter);
    WorkCenter getWorkCenterById(Long id);

}