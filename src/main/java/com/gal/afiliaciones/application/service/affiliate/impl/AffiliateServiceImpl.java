package com.gal.afiliaciones.application.service.affiliate.impl;

import com.gal.afiliaciones.application.service.RolesUserService;
import com.gal.afiliaciones.application.service.affiliate.AffiliateService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.config.ex.Error.Type;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationNotFoundError;
import com.gal.afiliaciones.config.ex.affiliation.ResponseMessageAffiliation;
import com.gal.afiliaciones.config.ex.affiliation.WSConsultIndependentWorkerFound;
import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.FindAffiliateReqDTO;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.DataDocumentAffiliate;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IDataDocumentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliationEmployerDomesticServiceIndependentSpecifications;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliationEmployerProvisionServiceIndependentSpecifications;
import com.gal.afiliaciones.infrastructure.dto.affiliate.DataStatusAffiliationDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.RegularizationDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ConsultIndependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ResponseConsultWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ReplacedDocumentDTO;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ResponseUploadOrReplaceFilesDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AffiliateServiceImpl implements AffiliateService {
    private final RolesUserService rolesUserService;
    private final AffiliateRepository affiliateRepository;
    private final IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;
    private final SendEmails sendEmails;
    private final AlfrescoService alfrescoService;
    private final CollectProperties properties;
    private final IDataDocumentRepository dataDocumentRepository;
    private final GenericWebClient webClient;

    private static final String REGULARIZATION = "regularizacion";
    private static final List<Long> arrayCausal = new ArrayList<>(Arrays.asList(1L, 2L, 3L));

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

            for (Affiliate affiliate : affiliateList) {
                Optional<Affiliation> affiliation = repositoryAffiliation.findById(affiliate.getIdTypeAffiliate());
                DataStatusAffiliationDTO data = new DataStatusAffiliationDTO();
                if(!affiliation.isEmpty())
                    BeanUtils.copyProperties(affiliation.get(), data);
                BeanUtils.copyProperties(affiliate, data);
                response.add(data);
            }
        }catch (AffiliateNotFoundException ex){
            
        }
        return response;
    }

    @Override
    public void sing(String filedNumber) {
        Specification<Affiliation> specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.hasFiledNumber(filedNumber);
        Affiliation affiliation = repositoryAffiliation.findOne(specAffiliation)
                .orElseThrow(() -> new AffiliateNotFoundException("Not found affiliation"));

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
        assignRole(affiliate.getUserId(), affiliate.getAffiliationType());
        affiliate.setAffiliationStatus(Constant.AFFILIATION_STATUS_ACTIVE);
        affiliateRepository.save(affiliate);

        sendEmails.welcome(affiliation, affiliate.getIdAffiliate(), affiliate.getAffiliationSubType());

    }

    private Optional<Affiliate> findByIdTypeAffiliate (Long idTypeAffiliate){
        Specification<Affiliate> spectAffiliate = AffiliateSpecification.hasIdTypeAffiliate(idTypeAffiliate);
        return affiliateRepository.findOne(spectAffiliate);
    }

    @Override
    public RegularizationDTO regularizationDocuments(String filedNumber, List<MultipartFile> documents){
        try {
            Specification<Affiliation> specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.hasFiledNumber(filedNumber);
            Affiliation affiliation = repositoryAffiliation.findOne(specAffiliation)
                    .orElseThrow(() -> new AffiliateNotFoundException("Not found affiliation"));

            Affiliate affiliate = findByIdTypeAffiliate(affiliation.getId())
                    .orElseThrow(() -> new AffiliateNotFoundException("Not found affiliation"));

            String idNode = getIdNodeByAffiliationType(affiliate.getAffiliationSubType());
            if (idNode.isEmpty())
                throw new AffiliateNotFoundException("Subtype affiliate is required");

            // Remplazar documentos
            ResponseUploadOrReplaceFilesDTO responseAlfresco = alfrescoService.uploadOrReplaceFiles(idNode,
                    affiliation.getIdentificationDocumentNumber(), documents);

            //Actualizar afiliacion
            affiliation.setIdFolderAlfresco(responseAlfresco.getIdNewFolder());
            affiliation.setStageManagement(Constant.STAGE_MANAGEMENT_DOCUMENTAL_REVIEW);
            repositoryAffiliation.save(affiliation);

            //Actualizar affiliate
            affiliate.setStatusDocument(false);
            affiliateRepository.save(affiliate);

            //Actualizar informacion data_document_affiliate
            updateDataDocuments(affiliation.getId(), responseAlfresco.getDocuments());

            RegularizationDTO response = new RegularizationDTO();
            response.setIdAffiliation(affiliation.getId());
            response.setIdFolderAlfresco(responseAlfresco.getIdNewFolder());

            return response;
        } catch (IOException ex){
            throw new RuntimeException("Error guardando los documentos de regularizacion");
        }
    }

    private String getIdNodeByAffiliationType(String type){
        return switch (type) {
            case Constant.AFFILIATION_SUBTYPE_DOMESTIC_SERVICES -> properties.getAffiliationFolderId();
            case Constant.SUBTYPE_AFFILIATE_INDEPENDENT_VOLUNTEER -> properties.getAffiliationVolunteerFolderId();
            case Constant.AFFILIATION_SUBTYPE_TAXI_DRIVER -> properties.getAffiliationTaxiDriverFolderId();
            default -> "";
        };
    }

    private void updateDataDocuments(Long idAffiliation, List<ReplacedDocumentDTO> documents){
        if(!documents.isEmpty()){

            // Buscar los documentos de la afiliacion y eliminarlos
            List<DataDocumentAffiliate> oldDocumentsList = dataDocumentRepository.findByIdAffiliate(idAffiliation);
            if(!oldDocumentsList.isEmpty()) {
                for (DataDocumentAffiliate oldDocument : oldDocumentsList) {
                    dataDocumentRepository.delete(oldDocument);
                }
            }

            // Agregar los nuevos documentos de la afiliacion
            for(ReplacedDocumentDTO newDocument : documents) {
                DataDocumentAffiliate dataDocument = new DataDocumentAffiliate();
                dataDocument.setIdAffiliate(idAffiliation);
                dataDocument.setIdAlfresco(newDocument.getDocumentId());
                dataDocument.setName(newDocument.getDocumentName());
                dataDocument.setDateUpload(LocalDateTime.now());
                dataDocument.setState(false);
                dataDocument.setRevised(false);
                dataDocumentRepository.save(dataDocument);
            }
        }
    }

    private void assignRole(Long idUser, String affiliationType){
        switch (affiliationType) {
            case Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC -> rolesUserService.updateRoleUser(idUser,(long)569);
            case Constant.TYPE_AFFILLATE_INDEPENDENT -> rolesUserService.updateRoleUser(idUser,(long)573);
            default -> throw new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE);
        };
    }

    @Override
    public Object responseFoundAffiliate(String identificationType, String identificationNumber) {
        Specification<Affiliate> byIdentification = AffiliationEmployerProvisionServiceIndependentSpecifications.byIdentification(identificationNumber);
        Optional<Affiliate> affiliate = affiliateRepository.findOne(byIdentification);
        if (affiliateRepository.count(byIdentification) > 0) {
            return affiliate;
        }
        ConsultIndependentWorkerDTO consultIndependentWorkerDTO = new ConsultIndependentWorkerDTO();
        consultIndependentWorkerDTO.setWorkerDocumentType(identificationType);
        consultIndependentWorkerDTO.setWorkerDocumentNumber(identificationNumber);
        ResponseConsultWorkerDTO consultWorkerDTO = webClient.consultWorkerDTO(consultIndependentWorkerDTO);
        if (consultWorkerDTO != null && arrayCausal.contains(consultWorkerDTO.getCausal())){
            throw new WSConsultIndependentWorkerFound("Ten en cuenta, Te encuentras afiliado a otra ARL, para afiliarte debes realizar " +
                    "el traslado de tu afiliación con todos tus contratos a nuestra ARL.");
        }
        throw new ResponseMessageAffiliation(Constant.AFFILIATE_NOT_FOUND_MESSAGE);
    }

}
