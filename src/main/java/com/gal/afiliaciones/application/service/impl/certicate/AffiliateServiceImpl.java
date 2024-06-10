package com.gal.afiliaciones.application.service.impl.certicate;

import com.gal.afiliaciones.application.service.AffiliateService;
import com.gal.afiliaciones.application.service.IUserRegisterService;
import com.gal.afiliaciones.domain.model.Affiliate.Affiliate;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import jakarta.ws.rs.NotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AffiliateServiceImpl implements AffiliateService {

    @Autowired
    private AffiliateRepository affiliateRepository;

    @Autowired
    private IUserRegisterService iUserRegisterService;



    @Override
    public Optional<Affiliate> getAffiliateByDocument(String documentType, String documentNumber) {
        if (documentType == null || documentNumber == null) {
            throw new IllegalArgumentException("Document type and number must not be null");
        }

        if (documentType.isEmpty() || documentNumber.isEmpty()) {
            throw new IllegalArgumentException("Document type and number must not be empty");
        }

        Optional<Affiliate> affiliate = affiliateRepository.findByDocumentTypeAndDocumentNumber(documentType, documentNumber);

        if (!affiliate.isPresent()) {
            throw new NotFoundException("Affiliate not found for document type: " + documentType + " and document number: " + documentNumber);
        }

        return affiliate;
    }

    @Override
    public Affiliate createAffiliate(Affiliate affiliate) {
        // You can add any necessary validations here
        return affiliateRepository.save(affiliate);
    }
}
