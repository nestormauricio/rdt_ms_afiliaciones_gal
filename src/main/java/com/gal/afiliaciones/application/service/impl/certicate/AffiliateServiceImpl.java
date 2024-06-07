package com.gal.afiliaciones.application.service.impl.certicate;

import com.gal.afiliaciones.application.service.AffiliateService;
import com.gal.afiliaciones.domain.model.Affiliate.Affiliate;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AffiliateServiceImpl implements AffiliateService {

    @Autowired
    private AffiliateRepository affiliateRepository;

    @Override
    public Optional<Affiliate> getAffiliateById(String id) {
        return affiliateRepository.findById(id);
    }

    @Override
    public Affiliate createAffiliate(Affiliate affiliate) {
        // Validar el usuario antes de guardar (se asume que hay alguna lógica de validación aquí)
        if (validateUser(affiliate.getDocumentNumber())) {
            return affiliateRepository.save(affiliate);
        } else {
            throw new IllegalArgumentException("User validation failed");
        }
    }

    private boolean validateUser(String documentNumber) {
        // Implementa tu lógica de validación de usuario aquí
        return true; // Simula una validación exitosa
    }
}
