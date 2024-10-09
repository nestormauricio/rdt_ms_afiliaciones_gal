package com.gal.afiliaciones.application.service.cancelaffiliation.impl;

import com.gal.afiliaciones.application.service.cancelaffiliation.ICancelAffiliationService;
import com.gal.afiliaciones.config.ex.cancelaffiliation.CancelAffiliationNotFoundException;
import com.gal.afiliaciones.config.ex.cancelaffiliation.DateCancelAffiliationException;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.cancelaffiliate.CancelAffiliateDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CancelAffiliationServiceImpl implements ICancelAffiliationService {
    private final AffiliateRepository affiliateRepository;
    private final IUserPreRegisterRepository userMainRepository;

    @Override
    public CancelAffiliateDTO consultAffiliation(String documentNumber, String documentType) {
        Optional<Affiliate> affiliate = affiliateRepository.findOne(UserSpecifications.findAffiliateByIdentification(documentType,documentNumber));
        if (affiliate.isEmpty()){
            throw new CancelAffiliationNotFoundException(Constant.CANCEL_AFFILIATION_NOT_FOUND);
        }
        if (ChronoUnit.HOURS.between(affiliate.get().getAffiliationDate(),LocalDateTime.now() ) > 24){
            throw new DateCancelAffiliationException(Constant.DATE_CANCEL_AFFILIATION);
        }
        Optional<UserMain> user = userMainRepository.findById(affiliate.get().getUserId());
        if (user.isEmpty()){
            throw new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE);
        }
        CancelAffiliateDTO cancelAffiliateDTO = new CancelAffiliateDTO();
        BeanUtils.copyProperties(affiliate.get(),cancelAffiliateDTO);
        BeanUtils.copyProperties(user.get(),cancelAffiliateDTO);
        return cancelAffiliateDTO;
    }
    @Transactional
    @Override
    public void updateStatusCanceledAffiliate(String identification, String observation) {
        Page<Affiliate> page = affiliateRepository.findAll(UserSpecifications.hasIdentification(identification), PageRequest.of(0, 1));
        Optional<Affiliate> entity = page.stream().findFirst();
        entity.ifPresent(affiliate -> {
            affiliate.setAffiliationCancelled(Boolean.TRUE);
            affiliate.setDateAffiliateSuspend(LocalDateTime.now());
            affiliate.setObservation(observation);
            affiliateRepository.save(affiliate);
        });
    }
}
