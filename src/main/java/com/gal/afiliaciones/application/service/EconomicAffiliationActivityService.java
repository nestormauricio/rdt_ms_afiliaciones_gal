package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.domain.model.affiliate.EconomicAffiliationActivity;

import java.util.List;

public interface EconomicAffiliationActivityService {
     List<EconomicAffiliationActivity> getAllActivities();

     EconomicAffiliationActivity getActivityByCode(String code);
}
