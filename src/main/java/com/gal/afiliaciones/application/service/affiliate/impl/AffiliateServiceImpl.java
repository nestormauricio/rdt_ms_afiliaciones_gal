package com.gal.afiliaciones.application.service.affiliate.impl;

import com.gal.afiliaciones.application.service.RolesUserService;
import com.gal.afiliaciones.application.service.affiliate.AffiliateService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.config.ex.Error.Type;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationNotFoundError;
import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.FindAffiliateReqDTO;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliationEmployerDomesticServiceIndependentSpecifications;
import com.gal.afiliaciones.infrastructure.dto.affiliate.DataStatusAffiliationDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AffiliateServiceImpl implements AffiliateService {
    private final RolesUserService rolesUserService;
    private final AffiliateRepository affiliateRepository;
    private final IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;
    private final SendEmails sendEmails;
    private final AffiliateRepository iAffiliateRepository;

    private static final String REGULARIZATION = "regularizacion";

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

    @Override
    public List<Affiliate> findAll(){
        return affiliateRepository.findAll();
    }

    @Override
    public String findLastConsecutive(String prefix){
        return affiliateRepository.findLastConsecutive(prefix);
    }

    @Override
    public List<DataStatusAffiliationDTO> getDataStatusAffiliations(String numberDocument, String typeDocument){
        List<DataStatusAffiliationDTO> response = new ArrayList<>();
        try {
            List<Affiliate> affiliateList = findAffiliationsByTypeAndNumber(typeDocument, numberDocument);

            if (affiliateList.isEmpty())
                throw new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND);

            // Ir al detalle de la afiliacion y traer la información
            List<Long> idAffiliationDomesticServiceList = affiliateList.stream().map(a -> a.getIdTypeAffiliate()).toList();

            for (Long id : idAffiliationDomesticServiceList) {
                Optional<Affiliation> affiliation = repositoryAffiliation.findById(id);
                DataStatusAffiliationDTO data = new DataStatusAffiliationDTO();
                if(!affiliation.isEmpty())
                    BeanUtils.copyProperties(affiliation.get(), data);
                response.add(data);
            }
        }catch (AffiliateNotFoundException ex){
            
        }
        return response;
    }

    @Override
    public void sing(String numberDocument, String typeDocument) {

        Affiliation affiliation = findAffiliateByNumberAndTypeIdentification(numberDocument, typeDocument)
                    .orElseThrow(() -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));

        Affiliate affiliate = findByIdTypeAffiliate(affiliation.getId())
                .orElseThrow(() -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));

        if (Boolean.TRUE.equals(affiliate.getAffiliationCancelled()) || Boolean.TRUE.equals(affiliate.getStatusDocument())) {
            throw new AffiliationError(Constant.ERROR_AFFILIATION);
        }

        if (Boolean.TRUE.equals(affiliation.getStageManagement().equals(REGULARIZATION))) {
            throw new AffiliationError(Constant.ERROR_AFFILIATION);
        }

        affiliation.setStageManagement("acceptAffiliation");
        repositoryAffiliation.save(affiliation);
        rolesUserService.updateRoleUser(affiliate.getUserId(),(long)569);
        affiliate.setAffiliationStatus(Constant.AFFILIATION_STATUS_ACTIVE);
        iAffiliateRepository.save(affiliate);

        sendEmails.welcome(affiliation, affiliate.getIdAffiliate());

    }

    private Optional<Affiliation> findAffiliateByNumberAndTypeIdentification(String numberDocument, String typeDocument){

        Specification<Affiliation> specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.hasDocumentTypeNumber(numberDocument, typeDocument);
        return repositoryAffiliation.findOne(specAffiliation);
    }

    private Optional<Affiliate> findByIdTypeAffiliate (Long idTypeAffiliate){
        Specification<Affiliate> spectAffiliate = AffiliateSpecification.hasIdTypeAffiliate(idTypeAffiliate);
        return iAffiliateRepository.findOne(spectAffiliate);
    }

}
