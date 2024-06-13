package com.gal.afiliaciones.application.service.impl.certicate;

import com.gal.afiliaciones.application.service.AffiliateService;
import com.gal.afiliaciones.application.service.IUserRegisterService;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.Affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import jakarta.ws.rs.NotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class AffiliateServiceImpl implements AffiliateService {

    @Autowired
    private AffiliateRepository affiliateRepository;



    @Autowired
    private IUserPreRegisterRepository iUserPreRegisterRepository;
    @Override
    public Affiliate getAffiliateByDocument(String documentType, String documentNumber) {
        if (documentType == null || documentNumber == null) {
            throw new IllegalArgumentException("Document type and number must not be null");
        }

        if (documentType.isEmpty() || documentNumber.isEmpty()) {
            throw new IllegalArgumentException("Document type and number must not be empty");
        }

        Affiliate affiliate = affiliateRepository.findByDocumentTypeAndDocumentNumber(documentType, documentNumber);

        if (!(affiliate.getId() == null)) {
            throw new NotFoundException("Affiliate not found for document type: " + documentType + " and document number: " + documentNumber);
        }

        return affiliate;
    }

    @Override
    public Affiliate createAffiliate(Affiliate affiliate) {
        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber(affiliate.getDocumentType(),affiliate.getDocumentNumber());
        User user = iUserPreRegisterRepository.findOne(spec).orElseThrow(() -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));
        return affiliateRepository.save(affiliate);
    }
}
