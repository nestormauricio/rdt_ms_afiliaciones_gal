package com.gal.afiliaciones.application.service.novelty.impl;

import com.gal.afiliaciones.application.service.novelty.NoveltyRuafService;
import com.gal.afiliaciones.config.ex.Error.Type;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationNotFoundError;
import com.gal.afiliaciones.config.ex.validationpreregister.AffiliateNotFound;
import com.gal.afiliaciones.domain.model.ArlInformation;
import com.gal.afiliaciones.domain.model.Retirement;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.domain.model.noveltyruaf.NoveltyRuaf;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.arl.ArlInformationDao;
import com.gal.afiliaciones.infrastructure.dao.repository.noveltyruaf.NoveltyRuafRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.retirement.RetirementRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dto.noveltyruaf.DataContributorDTO;
import com.gal.afiliaciones.infrastructure.dto.noveltyruaf.NoveltyRuafDTO;
import com.gal.afiliaciones.infrastructure.dto.workerretirement.DataWorkerRetirementDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NoveltyRuafServiceImpl implements NoveltyRuafService {

    private final NoveltyRuafRepository noveltyRuafRepository;
    private final RetirementRepository retirementRepository;
    private final AffiliateRepository affiliateRepository;
    private final AffiliationDependentRepository affiliationDependentRepository;
    private final IAffiliationEmployerDomesticServiceIndependentRepository affiliationRepository;
    private final ArlInformationDao arlInformationDao;
    private final AffiliateMercantileRepository mercantileRepository;

    @Override
    public NoveltyRuaf createNovelty(NoveltyRuafDTO noveltyRuafDTO){
        NoveltyRuaf novelty = new NoveltyRuaf();
        BeanUtils.copyProperties(noveltyRuafDTO, novelty);
        return noveltyRuafRepository.save(novelty);
    }

    @Override
    public Boolean executeWorkerRetirement(){
        List<Retirement> retirementList = retirementRepository.findWorkerRetirement();
        if(!retirementList.isEmpty()){
            retirementList.forEach( retirement -> {
                Affiliate affiliate = affiliateRepository.findById(retirement.getIdAffiliate())
                        .orElseThrow(() -> new AffiliateNotFound("Affiliate not found"));
                DataWorkerRetirementDTO dataRuaf = new DataWorkerRetirementDTO();
                if(retirement.getAffiliationType().equals(Constant.TYPE_AFFILLATE_DEPENDENT)){
                    AffiliationDependent affiliation = affiliationDependentRepository
                            .findByFiledNumber(affiliate.getFiledNumber())
                            .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));
                    dataRuaf = mapperDependentData(affiliation);
                }else{
                    Affiliation affiliation = affiliationRepository.findByFiledNumber(affiliate.getFiledNumber())
                            .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));
                    dataRuaf = mapperIndependentData(affiliation);
                }
                dataRuaf.setIdRetirementReason(retirement.getIdRetirementReason());
                saveNoveltyRuaf(dataRuaf, affiliate.getNitCompany());
            });
        }
        return true;
    }

    private DataWorkerRetirementDTO mapperIndependentData(Affiliation affiliationIndependent){
        DataWorkerRetirementDTO dataIndependent = new DataWorkerRetirementDTO();
        dataIndependent.setIdentificationDocumentType(affiliationIndependent.getIdentificationDocumentType());
        dataIndependent.setIdentificationDocumentType(affiliationIndependent.getIdentificationDocumentNumber());
        dataIndependent.setFirstName(affiliationIndependent.getFirstName());
        dataIndependent.setSecondName(affiliationIndependent.getSecondName());
        dataIndependent.setSurname(affiliationIndependent.getSurname());
        dataIndependent.setSecondSurname(affiliationIndependent.getSecondSurname());

        return dataIndependent;
    }

    private DataWorkerRetirementDTO mapperDependentData(AffiliationDependent affiliationDependent){
        DataWorkerRetirementDTO dataDependent = new DataWorkerRetirementDTO();
        dataDependent.setIdentificationDocumentType(affiliationDependent.getIdentificationDocumentType());
        dataDependent.setIdentificationDocumentNumber(affiliationDependent.getIdentificationDocumentNumber());
        dataDependent.setFirstName(affiliationDependent.getFirstName());
        dataDependent.setSecondName(affiliationDependent.getSecondName());
        dataDependent.setSurname(affiliationDependent.getSurname());
        dataDependent.setSecondSurname(affiliationDependent.getSecondSurname());

        return dataDependent;
    }

    private void saveNoveltyRuaf(DataWorkerRetirementDTO data, String nitEmployer){
        List<ArlInformation> arlInformation = arlInformationDao.findAllArlInformation();

        NoveltyRuafDTO dto = new NoveltyRuafDTO();
        dto.setArlCode(arlInformation.get(0).getCode());
        dto.setIdentificationType(data.getIdentificationDocumentType());
        dto.setIdentificationNumber(data.getIdentificationDocumentNumber());
        dto.setFirstName(data.getFirstName());
        dto.setSecondName(data.getSecondName());
        dto.setSurname(data.getSurname());
        dto.setSecondSurname(data.getSecondSurname());
        dto.setNoveltyCode(Constant.NOVELTY_RUAF_RETIREMENT_CODE);
        DataContributorDTO dataContributorDTO = findDataContributor(nitEmployer);
        dto.setIdentificationTypeContributor(dataContributorDTO.getIdentificationType());
        dto.setIdentificationNumberContributor(dataContributorDTO.getIdentificationNumber());
        dto.setDvContributor(dataContributorDTO.getDv());
        dto.setDisassociationDateWithContributor(LocalDate.now());
        dto.setNoveltyDate(LocalDate.now());
        dto.setRetirmentCausal(homologationCausal(data.getIdRetirementReason()));
        createNovelty(dto);
    }

    private DataContributorDTO findDataContributor(String nitEmployer){
        DataContributorDTO response = new DataContributorDTO();
        Specification<Affiliate> spcAffiliate = AffiliateSpecification.findByNitEmployer(nitEmployer);
        List<Affiliate> affiliateEmployerList = affiliateRepository.findAll(spcAffiliate);

        if(affiliateEmployerList.isEmpty())
            throw new AffiliateNotFound("Affiliate employer not found");

        Affiliate affiliate = affiliateEmployerList.get(0);
        if(affiliate.getAffiliationSubType().equals(Constant.AFFILIATION_SUBTYPE_DOMESTIC_SERVICES)){
            Affiliation affiliation = affiliationRepository.findByFiledNumber(affiliate.getFiledNumber())
                    .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));
            response.setIdentificationType(affiliation.getIdentificationDocumentType());
        }else{
            AffiliateMercantile affiliation = mercantileRepository.findByFiledNumber(affiliate.getFiledNumber())
                    .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));
            response.setIdentificationType(affiliation.getTypeDocumentIdentification());
            response.setDv(affiliation.getDigitVerificationDV());
        }

        response.setIdentificationNumber(nitEmployer);
        return response;
    }

    private Integer homologationCausal(Long idCausal){
        return switch (idCausal.intValue()){
            case 2 -> Constant.NOVELTY_RUAF_CAUSAL_DEATH;
            case 4 -> Constant.NOVELTY_RUAF_CAUSAL_PENSION;
            default -> Constant.NOVELTY_RUAF_CAUSAL_DISASSOCIATION;
        };
    }

}
