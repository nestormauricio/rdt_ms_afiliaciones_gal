package com.gal.afiliaciones.application.service.impl.certicate;

import com.gal.afiliaciones.application.service.AffiliateService;

import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.domain.model.affiliate.FindAffiliateReqDTO;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import jakarta.ws.rs.NotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AffiliateServiceImpl implements AffiliateService {

    @Autowired
    private AffiliateRepository affiliateRepository;



    @Override
    public java.util.List<Affiliate> findAffiliationsByTypeAndNumber(String documentType, String documentNumber) {
        try {
            List<Affiliate> affiliations = affiliateRepository.findAllByDocumentTypeAndDocumentNumber(documentType, documentNumber);
            if (affiliations.isEmpty()) {
                throw new AffiliateNotFoundException("No se encontraron afiliaciones para el tipo de documento '" + documentType + "' y número '" + documentNumber + "'");
            }
            return affiliations;
        } catch (Exception e) {
            throw new AffiliateNotFoundException("Error al buscar las afiliaciones por tipo y número de documento");
        }
    }

    @Override
    public Affiliate createAffiliate(Affiliate affiliate) {
        return affiliateRepository.save(affiliate);
    }

    @Override
    public Affiliate findAffiliate(FindAffiliateReqDTO findAffiliateReqDTO) {
        Optional<Affiliate> optionalAffiliate = affiliateRepository.findByIdAffiliateAndDocumentTypeAndDocumentNumberAndAffiliationType(
                findAffiliateReqDTO.getIdAffiliate(),
                findAffiliateReqDTO.getDocumentType(),
                findAffiliateReqDTO.getDocumentNumber(),
                findAffiliateReqDTO.getAffiliationType()
        );
        return optionalAffiliate.orElse(null);
    }
}
