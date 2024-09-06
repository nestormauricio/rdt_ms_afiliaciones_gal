package com.gal.afiliaciones.application.service.affiliationindependentvolunteer.impl;

import com.gal.afiliaciones.application.service.affiliationindependentvolunteer.AffiliationIndependentVolunteerService;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.config.ex.Error;
import com.gal.afiliaciones.config.ex.Error.Type;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationAlreadyExistsError;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationNotFoundError;
import com.gal.afiliaciones.config.ex.affiliation.IBCException;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.config.mapper.AddressMapper;
import com.gal.afiliaciones.domain.model.Department;
import com.gal.afiliaciones.domain.model.FamilyMember;
import com.gal.afiliaciones.domain.model.Municipality;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.Danger;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.DataDocumentAffiliate;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.DepartmentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IDataDocumentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.MunicipalityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.DangerRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.FamilyMemberRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.AffiliationIndependentVolunteerStep1DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.AffiliationIndependentVolunteerStep2DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.AffiliationIndependentVolunteerStep3DTO;
import com.gal.afiliaciones.infrastructure.dto.alfresco.AlfrescoUploadRequest;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ConsultFiles;
import com.gal.afiliaciones.infrastructure.dto.alfresco.Entries;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ReplacedDocumentDTO;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ResponseUploadOrReplaceFilesDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.apache.velocity.exception.ResourceNotFoundException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AffiliationIndependentVolunteerServiceImpl implements AffiliationIndependentVolunteerService {

    private final IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;
    private final AffiliateRepository affiliateRepository;
    private final DepartmentRepository departmentRepository;
    private final MunicipalityRepository municipalityRepository;
    private final FamilyMemberRepository familyMemberRepository;
    private final AddressMapper addressMapper;
    private final DangerRepository dangerRepository;
    private final FiledService filedService;
    private final IDataDocumentRepository dataDocumentRepository;
    private final IUserPreRegisterRepository userPreRegisterRepository;
    private final AlfrescoService alfrescoService;

    @Value("${folderId.documents.independientes.voluntarios}")
    private String affiliationFolderId;

    @Override
    public Affiliation createAffiliationStep1(AffiliationIndependentVolunteerStep1DTO dto){
        try {
            // Valida si existe una afiliacion de independiente activa
            List<Affiliate> affiliateExists = findAffiliationIndependentActive(
                    dto.getIndependentVolunteerData().getIdentificationDocumentType(),
                    dto.getIndependentVolunteerData().getIdentificationDocumentNumber());

            if(!affiliateExists.isEmpty()) {
                throw new AffiliationAlreadyExistsError(Error.Type.AFFILIATE_IDEPENDENT_EXIST);
            }else{
                //Consumir SAT
            }

            Affiliation affiliation = new Affiliation();
            // Guardar datos de la ocupacion
            addressMapper.updateAffiliation(affiliation, addressMapper.addressOccupationToAffiliation(dto.getOccupationAddress()));
            Department departmentOccupation = findDepartmentById(dto.getOccupationAddress().getIdDepartment());
            affiliation.setDepartmentEmployer(departmentOccupation.getDepartmentName());
            Municipality municipalityOccupation = findMunicipalityById(dto.getOccupationAddress().getIdCity());
            affiliation.setMunicipalityEmployer(municipalityOccupation.getMunicipalityName());
            affiliation.setSecondaryPhone1(dto.getOccupationPhone1());
            affiliation.setSecondaryPhone2(dto.getOccupationPhone2());

            //Consultar smlmv
            Long smlmvLong = 1300000L;
            BigDecimal smlmv = new BigDecimal(smlmvLong);
            BigDecimal maxValue = smlmv.multiply(new BigDecimal(25));
            if(dto.getContractIbcValue().compareTo(smlmv) < 0 || dto.getContractIbcValue().compareTo(maxValue) > 0)
                throw new IBCException(Error.Type.IBC_LESS_THAN_SMLMV_OR_GREAT_THAN_25_SMLMV);

            // Enviar datos trabajador independiente voluntario a la afiliacion
            BeanUtils.copyProperties(dto, affiliation);
            BeanUtils.copyProperties(dto.getIndependentVolunteerData(), affiliation);
            BeanUtils.copyProperties(dto.getIndependentVolunteerAddress(), affiliation);
            Department department = findDepartmentById(dto.getIndependentVolunteerAddress().getIdDepartment());
            affiliation.setDepartment(department.getDepartmentName());
            Municipality municipality = findMunicipalityById(dto.getIndependentVolunteerAddress().getIdCity());
            affiliation.setCityMunicipality(municipality.getMunicipalityName());

            // Guardar datos del familiar del trabajador
            FamilyMember familyMember = new FamilyMember();
            BeanUtils.copyProperties(dto.getFamilyMember(), familyMember);
            BeanUtils.copyProperties(dto.getFamilyMember().getAddressFamilyMember(), familyMember);
            familyMember.setDepartment(dto.getFamilyMember().getAddressFamilyMember().getIdDepartment());
            familyMember.setCityMunicipality(dto.getFamilyMember().getAddressFamilyMember().getIdCity());
            FamilyMember familyMemberSave = familyMemberRepository.save(familyMember);
            affiliation.setIdFamilyMember(familyMemberSave.getId());

            // Guardar datos generales de la afiliacion
            affiliation.setTypeAffiliation(Constant.TYPE_AFFILLATE_INDEPENDENT);
            affiliation.setDateRequest(LocalDateTime.now().toString());
            affiliation.setIdProcedureType(Constant.PROCEDURE_TYPE_AFFILIATION); // Afiliacion
            affiliation.setNameContributorType(Constant.NAME_CONTRIBUTOR_TYPE_INDEPENDENT_COLUNTEER);
            affiliation.setCodeContributorType(Constant.CODE_CONTRIBUTOR_TYPE_INDEPENDENT_COLUNTEER);

            return repositoryAffiliation.save(affiliation);
        } catch (AffiliationError ex){
            throw new AffiliationError("Error al crear la afiliacion de independiente voluntario en el paso 1");
        }
    }

    private List<Affiliate> findAffiliationIndependentActive(String typeDocument, String numberDocument){
        Specification<Affiliate> specAffiliate = AffiliateSpecification.hasAffiliateByUser(numberDocument, typeDocument);
        List<Affiliate> affiliationsByUser = affiliateRepository.findAll(specAffiliate);
        return affiliationsByUser.stream().filter(a -> a.getAffiliationType()
                        .equals(Constant.TYPE_AFFILLATE_INDEPENDENT) && a.getAffiliationStatus()
                .equals(Constant.AFFILIATION_STATUS_ACTIVE)).toList();
    }

    private Department findDepartmentById(Long idDepartment){
        return departmentRepository.findById(idDepartment)
                .orElseThrow(() -> new ResourceNotFoundException("Department cannot exists"));
    }

    private Municipality findMunicipalityById(Long idMunicipality){
        return municipalityRepository.findById(idMunicipality)
                .orElseThrow(() -> new ResourceNotFoundException("Municipality cannot exists"));
    }

    @Override
    public Danger createAffiliationStep2(AffiliationIndependentVolunteerStep2DTO dto){
        getAffiliationById(dto.getIdAffiliation());

        Danger newDanger = new Danger();
        BeanUtils.copyProperties(dto, newDanger);
        BeanUtils.copyProperties(dto.getPhysicalDanger(), newDanger);
        BeanUtils.copyProperties(dto.getChemistDanger(), newDanger);
        BeanUtils.copyProperties(dto.getBiologicsDanger(), newDanger);
        BeanUtils.copyProperties(dto.getErgonomicDanger(), newDanger);
        BeanUtils.copyProperties(dto.getSecurityDanger(), newDanger);
        BeanUtils.copyProperties(dto.getNaturalPhenomenaDanger(), newDanger);
        BeanUtils.copyProperties(dto.getPsychosocialDanger(), newDanger);
        return dangerRepository.save(newDanger);
    }

    @Override
    public Affiliation createAffiliationStep3(AffiliationIndependentVolunteerStep3DTO dto,
                                              List<MultipartFile> documents){
        try{
            Affiliation affiliationExists = getAffiliationById(dto.getIdAffiliation());
            affiliationExists.setRisk(dto.getRisk());
            affiliationExists.setPrice(dto.getPrice());

            // Guardar documentos en alfresco
            String idFolderByEmployer = saveDocuments(affiliationExists.getIdentificationDocumentNumber(), documents,
                    dto.getIdAffiliation());

            //Generar radicado
            String filedNumber = filedService.getNextFiledNumberAffiliation();

            // Actualizar usuario en la tabla usuario
            Long idUser = findUser(affiliationExists);

            // Asociar a la tabla de afiliaciones
            saveAffiliate(affiliationExists, idUser, filedNumber);

            affiliationExists.setFiledNumber(filedNumber);
            affiliationExists.setIdFolderAlfresco(idFolderByEmployer);
            affiliationExists.setStageManagement(Constant.STAGE_MANAGEMENT_DOCUMENTAL_REVIEW);

            return repositoryAffiliation.save(affiliationExists);
        } catch (AffiliationError ex) {
            throw new AffiliationError("Error al guardar el documento de la afiliacion");
        }
    }

    private Affiliation getAffiliationById(Long id){
        Optional<Affiliation> affiliationExist = repositoryAffiliation.findById(id);

        if(affiliationExist.isEmpty())
            throw new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND);

        return affiliationExist.get();
    }

    private void saveAffiliate(Affiliation dto, Long idUser, String filedNumber){
        Affiliate newAffiliate = new Affiliate();
        newAffiliate.setDocumentType(dto.getIdentificationDocumentType());
        newAffiliate.setDocumentNumber(dto.getIdentificationDocumentNumber());
        newAffiliate.setCompany(dto.getFirstName() + " " + dto.getSecondName() + " " + dto.getSurname() + " " +
                dto.getSecondSurname());
        newAffiliate.setNitCompany(dto.getIdentificationDocumentNumber());
        newAffiliate.setIdTypeAffiliate(dto.getId());
        newAffiliate.setAffiliationDate(LocalDateTime.now());
        newAffiliate.setAffiliationType(Constant.TYPE_AFFILLATE_INDEPENDENT);
        newAffiliate.setAffiliationSubType(Constant.SUBTYPE_AFFILIATE_INDEPENDENT_VOLUNTEER);
        newAffiliate.setAffiliationStatus(Constant.AFFILIATION_STATUS_INACTIVE);
        newAffiliate.setAffiliationCancelled(false);
        newAffiliate.setStatusDocument(false);
        newAffiliate.setUserId(idUser);
        newAffiliate.setFiledNumber(filedNumber);
        affiliateRepository.save(newAffiliate);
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

    private String saveDocuments(String identificationDocumentNumber, List<MultipartFile> documents, Long idAffiliation){
        List<Entries> entriesByUser = new ArrayList<>();
        String idFolderByEmployer = null;
        List<String> documentsList = new ArrayList<>();
        try {
            List<Entries> entriesList = new ArrayList<>();
            Optional<ConsultFiles> filesOptional = alfrescoService.getIdDocumentsFolder(affiliationFolderId);
            if(filesOptional.isPresent())
                entriesList = filesOptional.get().getList().getEntries();

            if(!entriesList.isEmpty())
                entriesByUser = entriesList.stream().filter(entry -> entry.getEntry().getName()
                        .equals(identificationDocumentNumber)).toList();

            if(entriesByUser.isEmpty()){
                idFolderByEmployer = alfrescoService.createFolder(affiliationFolderId, identificationDocumentNumber)
                        .getData().getEntry().getId();
                for(MultipartFile document : documents) {
                    AlfrescoUploadRequest request = new AlfrescoUploadRequest(idFolderByEmployer,
                            document.getOriginalFilename(), document);
                    String idDocument = alfrescoService.uploadFileAlfresco(request).getData().getEntry().getId();
                    documentsList.add(idDocument);
                    DataDocumentAffiliate dataDocument = new DataDocumentAffiliate();
                    dataDocument.setIdAffiliate(idAffiliation);
                    dataDocument.setIdAlfresco(idDocument);
                    dataDocument.setName(document.getOriginalFilename());
                    dataDocument.setDateUpload(LocalDateTime.now());
                    dataDocument.setState(false);
                    dataDocument.setRevised(false);
                    dataDocumentRepository.save(dataDocument);
                }
            }else{
                // Si ya existe carpeta remplaza los archivos
                ResponseUploadOrReplaceFilesDTO responseUpdateAlfresco = alfrescoService.uploadOrReplaceFiles(affiliationFolderId, identificationDocumentNumber, documents);
                idFolderByEmployer = responseUpdateAlfresco.getIdNewFolder();
                for(ReplacedDocumentDTO newDocument : responseUpdateAlfresco.getDocuments()) {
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

}
