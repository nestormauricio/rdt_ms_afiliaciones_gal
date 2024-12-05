package com.gal.afiliaciones.application.service.cancelaffiliation.impl;

import com.gal.afiliaciones.application.service.cancelaffiliation.ICancelAffiliationService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.cancelaffiliation.CancelAffiliationNotFoundException;
import com.gal.afiliaciones.config.ex.cancelaffiliation.DateCancelAffiliationException;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliationDependentSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.cancelaffiliate.CancelAffiliateDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CancelAffiliationServiceImpl implements ICancelAffiliationService {

    private final AffiliateRepository affiliateRepository;
    private final IUserPreRegisterRepository userMainRepository;
    private final AffiliationDependentRepository affiliationDependentRepository;

    @Override
    public CancelAffiliateDTO consultAffiliation(String documentType, String documentNumber, Long idUser) {

        UserMain user = userMainRepository.findById(idUser).orElseThrow( () -> new AffiliationError(Constant.USER_NOT_FOUND_IN_DATA_BASE));

        Specification<AffiliationDependent> specDependent = AffiliationDependentSpecification.findByTypeAndNumberDocument(documentType, documentNumber);
        Optional<AffiliationDependent> optionalAffiliationDependent = affiliationDependentRepository.findOne(specDependent);

        if(optionalAffiliationDependent.isEmpty()){
            throw new CancelAffiliationNotFoundException(Constant.CANCEL_AFFILIATION_NOT_FOUND);
        }

        AffiliationDependent affiliationDependent = optionalAffiliationDependent.get();

        Specification<Affiliate> specAffiliate = AffiliateSpecification.findByField(affiliationDependent.getFiledNumber());
        Optional<Affiliate> affiliate = affiliateRepository.findOne(specAffiliate);

        if (affiliate.isEmpty()){
            throw new CancelAffiliationNotFoundException(Constant.CANCEL_AFFILIATION_NOT_FOUND);
        }

        if(Boolean.TRUE.equals(affiliate.get().getAffiliationCancelled()) && affiliate.get().getAffiliationStatus().equals(Constant.AFFILIATION_STATUS_INACTIVE)){
            throw new CancelAffiliationNotFoundException(Constant.ERROR_AFFILIATION);
        }

        if (ChronoUnit.DAYS.between(affiliationDependent.getStartDate(), LocalDate.now()) > 1){
            throw new DateCancelAffiliationException(Constant.DATE_CANCEL_AFFILIATION);
        }

        if(!Objects.equals(user.getIdentification(), affiliate.get().getNitCompany())){
            throw new DateCancelAffiliationException(Constant.WORKER_UNCONNECTED);
        }

        CancelAffiliateDTO cancelAffiliateDTO = new CancelAffiliateDTO();
        BeanUtils.copyProperties(affiliationDependent,cancelAffiliateDTO);

        return cancelAffiliateDTO;
    }

    @Transactional
    @Override
    public void updateStatusCanceledAffiliate(String identification, String observation) {

        Page<Affiliate> page = affiliateRepository.findAll(UserSpecifications.hasIdentification(identification), PageRequest.of(0, 1));
        Optional<Affiliate> entity = page.stream().findFirst();
        entity.ifPresent(affiliate -> {
            affiliate.setAffiliationCancelled(Boolean.TRUE);
            affiliate.setAffiliationStatus(Constant.AFFILIATION_STATUS_INACTIVE);
            affiliate.setDateAffiliateSuspend(LocalDateTime.now());
            affiliate.setObservation(observation);
            affiliateRepository.save(affiliate);
        });
    }
}
