package com.gal.afiliaciones.application.service.policy;

import com.gal.afiliaciones.domain.model.Policy;

public interface PolicyService {

    Policy createPolicy(String idType, String idNumber);
}
