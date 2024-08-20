package com.gal.afiliaciones.infrastructure.dao.repository.policy;

import com.gal.afiliaciones.domain.model.Policy;

public interface PolicyDao {

    Policy createPolicy(String idType, String idNumber);
}
