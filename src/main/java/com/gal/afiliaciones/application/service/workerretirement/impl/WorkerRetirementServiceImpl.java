package com.gal.afiliaciones.application.service.workerretirement.impl;

import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.application.service.workerretirement.WorkerRetirementService;
import com.gal.afiliaciones.config.ex.workerretirement.WorkerRetirementException;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.domain.model.affiliationdependent.WorkerRetirement;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.WorkerRetirementRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliationDependentSpecification;
import com.gal.afiliaciones.infrastructure.dto.workerretirement.DataWorkerRetirementDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class WorkerRetirementServiceImpl implements WorkerRetirementService {

    private final AffiliateRepository affiliateRepository;
    private final AffiliationDependentRepository affiliationDependentRepository;
    private final IUserPreRegisterRepository userMainRepository;
    private final WorkerRetirementRepository workerRetirementRepository;
    private final FiledService filedService;

    private static final String AFFILIATE_NOT_FOUND = "Afiliación no encontrada";

    @Override
    public DataWorkerRetirementDTO consultWorker(String documentType, String documentNumber, Long idUser, String subType){
        Specification<AffiliationDependent> specDependent = AffiliationDependentSpecification
                .findByTypeAndNumberDocument(documentType, documentNumber);
        AffiliationDependent affiliationDependent = affiliationDependentRepository.findOne(specDependent)
                .orElseThrow(() -> new WorkerRetirementException(Constant.WORKER_UNCONNECTED));

        Specification<Affiliate> specAffiliate = AffiliateSpecification
                .findByField(affiliationDependent.getFiledNumber());
        Affiliate affiliate = affiliateRepository.findOne(specAffiliate)
                .orElseThrow(() -> new WorkerRetirementException(AFFILIATE_NOT_FOUND));

        if(affiliate.getAffiliationStatus().equals(Constant.RETIRED)){
            throw new WorkerRetirementException("El trabajador ya se encuentra retirado");
        }

        validWorkedCompany(idUser, affiliate.getNitCompany(), subType);

        DataWorkerRetirementDTO dataWorkerRetirementDTO = new DataWorkerRetirementDTO();
        BeanUtils.copyProperties(affiliationDependent, dataWorkerRetirementDTO);
        dataWorkerRetirementDTO.setBondingType(affiliate.getAffiliationSubType() != null ?
                affiliate.getAffiliationSubType() : Constant.BONDING_TYPE_DEPENDENT);
        dataWorkerRetirementDTO.setAffiliationStatus(affiliate.getAffiliationStatus());
        dataWorkerRetirementDTO.setAffiliationDate(affiliate.getAffiliationDate().toLocalDate());
        dataWorkerRetirementDTO.setIdAffiliation(affiliationDependent.getId());

        return dataWorkerRetirementDTO;
    }

    private void validWorkedCompany(Long idUser, String nitCompanyWorker, String subType){

        UserMain user = userMainRepository.findById(idUser)
                .orElseThrow( () -> new WorkerRetirementException(Constant.USER_NOT_FOUND_IN_DATA_BASE));

        Specification<Affiliate> specAffiliate = AffiliateSpecification
                .findByEmployerByNumberDocumentAndSubType(user.getIdentification(), subType);
        Affiliate affiliate = affiliateRepository.findOne(specAffiliate)
                .orElseThrow(() -> new WorkerRetirementException(AFFILIATE_NOT_FOUND));

        if(!Objects.equals(nitCompanyWorker, affiliate.getNitCompany())){
            throw new WorkerRetirementException(Constant.WORKER_UNCONNECTED);
        }

    }

    @Override
    @Transactional
    public String retirementWorker(DataWorkerRetirementDTO dto){
        AffiliationDependent affiliationDependent = affiliationDependentRepository.findById(dto.getIdAffiliation())
                .orElseThrow(() -> new WorkerRetirementException(AFFILIATE_NOT_FOUND));

        Specification<Affiliate> specAffiliate = AffiliateSpecification
                .findByField(affiliationDependent.getFiledNumber());
        Affiliate affiliate = affiliateRepository.findOne(specAffiliate)
                .orElseThrow(() -> new WorkerRetirementException(AFFILIATE_NOT_FOUND));

        if(dto.getRetirementDate() == null)
            throw new WorkerRetirementException("La fecha de retiro es obligatoria");

        //Actualizar affiliate si la fehca de retiro es hoy
        if(dto.getRetirementDate().equals(LocalDate.now())) {
            affiliate.setAffiliationCancelled(Boolean.TRUE);
            affiliate.setAffiliationStatus(Constant.RETIRED);
        }
        affiliate.setRetirementDate(dto.getRetirementDate());
        affiliateRepository.save(affiliate);

        //Generar radicado
        String filedNumber = filedService.getNextFiledNumberWorkerRetirement();

        //Registrar retiro
        WorkerRetirement workerRetirement = new WorkerRetirement();
        BeanUtils.copyProperties(dto, workerRetirement);
        workerRetirement.setAffiliationType(affiliate.getAffiliationType());
        workerRetirement.setAffiliationSubType(affiliate.getAffiliationSubType());
        workerRetirement.setFiledNumber(filedNumber);
        workerRetirement.setIdAffiliate(affiliate.getIdAffiliate());
        workerRetirementRepository.save(workerRetirement);

        return filedNumber;
    }

}
