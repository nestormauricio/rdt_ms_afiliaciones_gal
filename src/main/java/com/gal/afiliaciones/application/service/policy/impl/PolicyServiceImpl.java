package com.gal.afiliaciones.application.service.policy.impl;

import com.gal.afiliaciones.application.service.policy.PolicyService;
import com.gal.afiliaciones.domain.model.Policy;
import com.gal.afiliaciones.infrastructure.dao.repository.policy.PolicyDao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PolicyServiceImpl implements PolicyService {

    private final PolicyDao policyDao;

    @Override
    public Policy createPolicy(String idType, String idNumber) {
        return policyDao.createPolicy(idType, idNumber);
    }
}
