package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.domain.model.Affiliate.TrazabilityCerticate;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.TrazabilityCertificateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public interface TrazabilityCertificateService {

    void recordAction(String certificateId, String userId, String action);
}