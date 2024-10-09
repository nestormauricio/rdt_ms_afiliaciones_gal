package com.gal.afiliaciones.application.service.affiliationindependentcouncillor.impl;

import com.gal.afiliaciones.application.service.affiliationindependentcouncillor.AffiliationIndependentCouncillorService;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.config.ex.Error;
import com.gal.afiliaciones.config.ex.Error.Type;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationAlreadyExistsError;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationNotFoundError;
import com.gal.afiliaciones.config.ex.affiliation.WSConsultIndependentWorkerFound;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.DataDocumentAffiliate;
import com.gal.afiliaciones.domain.model.mayoraltydependence.MayoraltyDependenceBogota;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IDataDocumentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.mayoraltydependence.MayoraltyDependenceBogotaDao;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ConsultIndependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ResponseConsultWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentcouncillor.AffiliationCouncillorStep1DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentcouncillor.AffiliationCouncillorStep2DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentcouncillor.AffiliationCouncillorStep3DTO;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ConsultFiles;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ReplacedDocumentDTO;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ResponseUploadOrReplaceFilesDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AffiliationIndependentCouncillorServiceImpl implements AffiliationIndependentCouncillorService {

    private final IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;
    private final AffiliateRepository affiliateRepository;
    private final GenericWebClient webClient;
    private final MayoraltyDependenceBogotaDao mayoraltyDependenceBogotaDao;
    private final FiledService filedService;
    private final IUserPreRegisterRepository userPreRegisterRepository;
    private final IDataDocumentRepository dataDocumentRepository;
    private final AlfrescoService alfrescoService;
    private final CollectProperties properties;

    private static final List<Long> arrayCausal = new ArrayList<>(Arrays.asList(0L, 1L, 2L));

    @Override
    public AffiliationCouncillorStep1DTO createAffiliationStep1(AffiliationCouncillorStep1DTO dto){
        try {
            Affiliation affiliation = new Affiliation();
            if(dto.getId() == 0) {
                // Valida si existe una afiliacion de independiente activa
                List<Affiliate> affiliateExists = findAffiliationIndependentActive(
                        dto.getIdentificationDocumentType(), dto.getIdentificationDocumentNumber());

                if (!affiliateExists.isEmpty()) {
                    throw new AffiliationAlreadyExistsError(Error.Type.AFFILIATE_IDEPENDENT_EXIST);
                } else {
                    //Consultar SAT para saber si el usuario se puede afiliacion
                    ConsultIndependentWorkerDTO consultIndependentWorkerDTO = new ConsultIndependentWorkerDTO();
                    consultIndependentWorkerDTO.setWorkerDocumentType(dto.getIdentificationDocumentType());
                    consultIndependentWorkerDTO.setWorkerDocumentNumber(dto.getIdentificationDocumentNumber());
                    ResponseConsultWorkerDTO consultWorkerDTO = webClient.consultWorkerDTO(consultIndependentWorkerDTO);
                    if (consultWorkerDTO != null && arrayCausal.contains(consultWorkerDTO.getCausal())){
                        throw new WSConsultIndependentWorkerFound("Ten en cuenta, Te encuentras afiliado a otra ARL, para afiliarte debes realizar " +
                                "el traslado de tu afiliación con todos tus contratos a nuestra ARL.");
                    }
                }
            }else{
                affiliation = repositoryAffiliation.findById(dto.getId())
                        .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));
            }

            // Mapea los campos a la entidad
            BeanUtils.copyProperties(convertDataDtoToIndependent(dto), affiliation);
            BeanUtils.copyProperties(dto, affiliation);
            BeanUtils.copyProperties(dto.getContractorDataDTO(), affiliation);
            BeanUtils.copyProperties(dto.getInformationIndependentWorkerDTO(), affiliation);
            BeanUtils.copyProperties(dto.getInformationIndependentWorkerDTO().getAddressIndependentWorkerDTO(), affiliation);
            affiliation.setId(dto.getId());
            Affiliation newAffiliation = repositoryAffiliation.save(affiliation);

            dto.setId(newAffiliation.getId());
            return dto;
        } catch (AffiliationError ex){
            throw new AffiliationError("Error al crear la afiliacion de independiente concejal/edil en el paso 1");
        }
    }

    private List<Affiliate> findAffiliationIndependentActive(String typeDocument, String numberDocument){
        Specification<Affiliate> specAffiliate = AffiliateSpecification.hasAffiliateByUser(numberDocument, typeDocument);
        List<Affiliate> affiliationsByUser = affiliateRepository.findAll(specAffiliate);
        return affiliationsByUser.stream().filter(a -> a.getAffiliationType()
                .equals(Constant.TYPE_AFFILLATE_INDEPENDENT) && a.getAffiliationStatus()
                .equals(Constant.AFFILIATION_STATUS_ACTIVE)).toList();
    }

    private Affiliation convertDataDtoToIndependent(AffiliationCouncillorStep1DTO dto){
        Affiliation affiliation = new Affiliation();
        affiliation.setFirstName(dto.getInformationIndependentWorkerDTO().getFirstNameIndependentWorker());
        affiliation.setSecondName(dto.getInformationIndependentWorkerDTO().getSecondNameIndependentWorker());
        affiliation.setSurname(dto.getInformationIndependentWorkerDTO().getSurnameIndependentWorker());
        affiliation.setSecondSurname(dto.getInformationIndependentWorkerDTO().getSecondSurnameIndependentWorker());
        affiliation.setDateOfBirth(dto.getInformationIndependentWorkerDTO().getDateOfBirthIndependentWorker());
        affiliation.setAge(dto.getInformationIndependentWorkerDTO().getAge());
        affiliation.setGender(dto.getInformationIndependentWorkerDTO().getGender());
        affiliation.setNationality(dto.getInformationIndependentWorkerDTO().getNationalityIndependentWorker());
        affiliation.setHealthPromotingEntity(dto.getInformationIndependentWorkerDTO().getHealthPromotingEntity());
        affiliation.setPensionFundAdministrator(dto.getInformationIndependentWorkerDTO().getPensionFundAdministrator());
        affiliation.setPhone1(dto.getInformationIndependentWorkerDTO().getPhone1IndependentWorker());
        affiliation.setPhone2(dto.getInformationIndependentWorkerDTO().getPhone2IndependentWorker());
        affiliation.setEmail(dto.getInformationIndependentWorkerDTO().getEmailIndependentWorker());

        return affiliation;
    }

    @Override
    public List<MayoraltyDependenceBogota> findAllMayoraltyDependence(){
        return mayoraltyDependenceBogotaDao.findAll();
    }

    @Override
    public AffiliationCouncillorStep2DTO createAffiliationStep2(AffiliationCouncillorStep2DTO dto){
        try {
            // Busca la afiliación actual
            Affiliation affiliation = repositoryAffiliation.findById(dto.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Afiliación no encontrada"));

            BeanUtils.copyProperties(dto, affiliation);
            BeanUtils.copyProperties(dto.getAddressWorkDataCenterDTO(), affiliation);
            BeanUtils.copyProperties(dto.getContractorDataStep2DTO(), affiliation);
            BeanUtils.copyProperties(dto.getContractorDataStep2DTO().getAddressContractDataStep2DTO(), affiliation);
            affiliation.setCodeMainEconomicActivity(Long.toString(dto.getCodeMainEconomicActivity()));

            Affiliation newAffiliation = repositoryAffiliation.save(affiliation);
            dto.setId(newAffiliation.getId());
            return dto;
        } catch (AffiliationError ex){
            throw new AffiliationError("Error al crear la afiliacion");
        }
    }

    @Override
    @Transactional
    public AffiliationCouncillorStep3DTO createAffiliationStep3(AffiliationCouncillorStep3DTO dto, List<MultipartFile>
            documents){
        // Busca la afiliación actual
        Affiliation affiliation = repositoryAffiliation.findById(dto.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Afiliación no encontrada"));

        Affiliate affiliate =  findByFieldAffiliate(affiliation.getFiledNumber());

        BeanUtils.copyProperties(dto, affiliation);

        // Guardar documentos en alfresco
        String idFolderByEmployer = saveDocuments(affiliation.getIdentificationDocumentNumber(), documents, affiliate.getIdAffiliate());

        //Generar radicado
        String filedNumber = filedService.getNextFiledNumberAffiliation();

        // Buscar usuario
        Long idUser = findUser(affiliation);

        // Asociar a la tabla de afiliaciones
        saveAffiliate(affiliation, idUser, filedNumber);

        affiliation.setFiledNumber(filedNumber);
        affiliation.setIdFolderAlfresco(idFolderByEmployer);
        affiliation.setStageManagement(Constant.STAGE_MANAGEMENT_DOCUMENTAL_REVIEW);
        affiliation.setTypeAffiliation(Constant.TYPE_AFFILLATE_INDEPENDENT);
        affiliation.setDateRequest(LocalDateTime.now().toString());

        Affiliation newAffiliation = repositoryAffiliation.save(affiliation);
        dto.setId(newAffiliation.getId());
        dto.setFiledNumber(newAffiliation.getFiledNumber());
        return dto;
    }

    private Long findUser(Affiliation dto){
        try {
            UserMain user = userPreRegisterRepository.findOne(UserSpecifications.byIdentification(
                            dto.getIdentificationDocumentNumber()))
                    .orElseThrow(() -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));

            return user.getId();
        }catch (Exception ex){
            throw new AffiliationError("Error consultando el usuario de la afiliacion");
        }
    }

    private void saveAffiliate(Affiliation dto, Long idUser, String filedNumber){
        Affiliate newAffiliate = new Affiliate();
        newAffiliate.setDocumentType(dto.getIdentificationDocumentType());
        newAffiliate.setDocumentNumber(dto.getIdentificationDocumentNumber());
        newAffiliate.setCompany(dto.getCompanyName());
        newAffiliate.setNitCompany(dto.getIdentificationDocumentNumberContractor());
        newAffiliate.setAffiliationDate(LocalDateTime.now());
        newAffiliate.setAffiliationType(Constant.TYPE_AFFILLATE_INDEPENDENT);
        newAffiliate.setAffiliationSubType(Constant.SUBTYPE_AFFILIATE_INDEPENDENT_COUNCILLOR);
        newAffiliate.setAffiliationStatus(Constant.AFFILIATION_STATUS_INACTIVE);
        newAffiliate.setAffiliationCancelled(false);
        newAffiliate.setStatusDocument(false);
        newAffiliate.setUserId(idUser);
        newAffiliate.setFiledNumber(filedNumber);
        affiliateRepository.save(newAffiliate);
    }

    private String saveDocuments(String identificationDocumentNumber, List<MultipartFile> documents, Long idAffiliation){
        String idFolderByEmployer = null;
        try {
            Optional<ConsultFiles> filesOptional = alfrescoService.getIdDocumentsFolder(properties.getAffiliationCouncillorFolderId());
            if(filesOptional.isPresent()) {
                ResponseUploadOrReplaceFilesDTO responseUpdateAlfresco = alfrescoService
                        .uploadOrReplaceFiles(properties.getAffiliationProvisionServicesFolderId(), identificationDocumentNumber, documents);
                idFolderByEmployer = responseUpdateAlfresco.getIdNewFolder();
                for (ReplacedDocumentDTO newDocument : responseUpdateAlfresco.getDocuments()) {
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
        }catch (IOException ex){
            throw new AffiliationError("Error guardando el documento de la afiliacion");
        }
        return idFolderByEmployer;
    }

    private Affiliate findByFieldAffiliate(String field){
        Specification<Affiliate> spec = AffiliateSpecification.findByField(field);
        return affiliateRepository.findOne(spec).orElseThrow(() -> new AffiliationError(Constant.AFFILIATE_NOT_FOUND));
    }

}
