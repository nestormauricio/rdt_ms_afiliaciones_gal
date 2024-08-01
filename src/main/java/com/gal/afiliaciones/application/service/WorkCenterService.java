package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.domain.model.affiliate.WorkCenter;

import java.util.List;

public interface WorkCenterService {
    List<WorkCenter> getAllWorkCenters();
    WorkCenter getWorkCenterByCode(String workCenterCode);
}