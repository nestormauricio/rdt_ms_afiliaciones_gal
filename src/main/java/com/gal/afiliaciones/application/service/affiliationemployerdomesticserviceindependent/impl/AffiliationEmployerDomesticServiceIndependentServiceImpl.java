package com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gal.afiliaciones.application.service.AffiliateService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.AffiliationEmployerDomesticServiceIndependentService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.config.ex.AffiliationsExceptionBase;
import com.gal.afiliaciones.config.ex.Error;
import com.gal.afiliaciones.config.ex.Error.Type;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationAlreadyExistsError;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationNotFoundError;
import com.gal.afiliaciones.config.ex.alfresco.ErrorFindDocumentsAlfresco;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dto.UserDtoApiRegistry;
import com.gal.afiliaciones.infrastructure.dto.affiliate.DataStatusAffiliationDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.DomesticServiceAffiliationStep1DTO;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.AffiliationCancellationTimer;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.DataDocumentAffiliate;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationCancellationTimerRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IDataDocumentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliationEmployerDomesticServiceIndependentSpecifications;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.DataDocumentSpecifications;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.AffiliationEmployerDomesticServiceIndependentDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.DocumentsDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.DomesticServiceAffiliationStep2DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.ManagementAffiliationDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.ManagementDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.VisualizationPendingPerformDTO;
import com.gal.afiliaciones.infrastructure.dto.alfresco.AlfrescoUploadRequest;
import com.gal.afiliaciones.infrastructure.dto.alfresco.Entries;
import com.gal.afiliaciones.infrastructure.dto.user.UserDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(noRollbackFor = AffiliationsExceptionBase.class)
public class AffiliationEmployerDomesticServiceIndependentServiceImpl implements AffiliationEmployerDomesticServiceIndependentService {

    private final GenericWebClient webClient;
    private final AffiliateService affiliateService;
    private final IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;
    private final IDataDocumentRepository dataDocumentRepository;
    private final IAffiliationCancellationTimerRepository timerRepository;
    private final AlfrescoService alfrescoService;
    private final SendEmails sendEmails;
    private final FiledService filedService;
    private static final String REGULARIZATION = "regularizacion";
    private static final String SING = "firma";

    @Value("${folderId.document}")
    private String affiliationFolderId;

    @Override
    public VisualizationPendingPerformDTO visualizationPendingPerform() {

        VisualizationPendingPerformDTO visualizationPendingPerformDTO =  new VisualizationPendingPerformDTO();
        Double total = Double.parseDouble(String.valueOf(repositoryAffiliation.count()));

        Specification<Affiliation> specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.hasFindStageManagement("entrevista web");
        List<Affiliation> listCertificate = repositoryAffiliation.findAll(specAffiliation);
        visualizationPendingPerformDTO.setInterviewWeb(String.valueOf(calculatePercentage(total,Double.parseDouble(String.valueOf(listCertificate.size())))));

        specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.hasFindStageManagement(Constant.STAGE_MANAGEMENT_DOCUMENTAL_REVIEW);
        listCertificate = repositoryAffiliation.findAll(specAffiliation);
        visualizationPendingPerformDTO.setReviewDocumental(String.valueOf(calculatePercentage(total,Double.parseDouble(String.valueOf(listCertificate.size())))));

        specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.hasFindStageManagement(REGULARIZATION);
        listCertificate = repositoryAffiliation.findAll(specAffiliation);
        visualizationPendingPerformDTO.setRegularization(String.valueOf(calculatePercentage(total,Double.parseDouble(String.valueOf(listCertificate.size())))));

        specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.hasFindStageManagement(SING);
        listCertificate = repositoryAffiliation.findAll(specAffiliation);
        visualizationPendingPerformDTO.setSing(String.valueOf(calculatePercentage(total,Double.parseDouble(String.valueOf(listCertificate.size())))));


        return visualizationPendingPerformDTO;
    }

    @Override
    public Map<String, Object> managementAffiliation(Pageable pageable, String search) {

        List<ManagementAffiliationDTO> listManagementAffiliationDTO = new ArrayList<>();
        Specification<Affiliation> spec = AffiliationEmployerDomesticServiceIndependentSpecifications.hasFilter(search);
        Page<Affiliation> listAffiliation =  repositoryAffiliation.findAll(spec, pageable);

        listAffiliation.forEach(affiliation -> {

            ManagementAffiliationDTO dto = new ManagementAffiliationDTO();
            String nameOrSocialReason = affiliation.getFirstName().concat((affiliation.getSecondName() != null ? " " : "")).concat(affiliation.getSurname()).concat((affiliation.getSecondSurname() != null ? " " : ""));

            dto.setId(affiliation.getId());
            dto.setTypeAffiliation(affiliation.getTypeAffiliation());
            dto.setField(affiliation.getFiledNumber());
            dto.setStageManagement(affiliation.getStageManagement());
            dto.setDateRequest(affiliation.getDateRequest());
            dto.setNameOrSocialReason(nameOrSocialReason);
            dto.setNumberDocument(affiliation.getIdentificationDocumentNumber());

            listManagementAffiliationDTO.add(dto);
        });

        Map<String, Object> pages = new HashMap<>();
        pages.put("numberTotalPages", listAffiliation.getTotalPages());
        pages.put("pageActual", listAffiliation.getNumber());
        pages.put("content", listManagementAffiliationDTO);
        pages.put("totalElements", listAffiliation.getTotalElements());

        return pages;
    }

    @Override
    public ManagementDTO management(Long id) {

        List<DocumentsDTO> listDocumentsDTO = new ArrayList<>();
        ManagementDTO managementDTO = new ManagementDTO();
        AffiliationEmployerDomesticServiceIndependentDTO dto =  new AffiliationEmployerDomesticServiceIndependentDTO();
        Affiliation affiliation = findById(id);
        List<DataDocumentAffiliate> listDataDocumentAffiliate = findDocuments(affiliation.getId());

        if(listDataDocumentAffiliate.isEmpty()){
            throw  new UserNotFoundInDataBase(Constant.ERROR_FIND_DOCUMENT_ALFRESCO);
        }

        listDataDocumentAffiliate.forEach(dataDocumentAffiliate -> {

            LocalDateTime date = LocalDateTime.from(dataDocumentAffiliate.getDateUpload());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy ' a las ' HH:mm" , new Locale("es", "ES"));
            String dateFormat = date.format(formatter);

            DocumentsDTO documentsDTO =  new DocumentsDTO();

            documentsDTO.setIdDocument(dataDocumentAffiliate.getIdAlfresco());
            documentsDTO.setName(dataDocumentAffiliate.getName());
            documentsDTO.setDateTime(dateFormat);
            documentsDTO.setReject(false);

            listDocumentsDTO.add(documentsDTO);

        });

        BeanUtils.copyProperties(affiliation, dto);
        managementDTO.setDocuments(listDocumentsDTO);
        managementDTO.setAffiliation(dto);
        managementDTO.setComment(List.of());

        return managementDTO;
    }

    @Override
    public Affiliation createAffiliationStep1(DomesticServiceAffiliationStep1DTO dto) {
        try {
            // Valida si existe una afiliacion de servicios domesticos activa
            List<Affiliation> affiliationExists = findAffiliationActiveByUser(
                    dto.getIdentificationDocumentType(), dto.getIdentificationDocumentNumber());

            if(!affiliationExists.isEmpty()) {
                if (affiliationExists.get(0).getState())
                    throw new AffiliationAlreadyExistsError(Error.Type.ERROR_AFFILIATION_ALREADY_EXISTS);
            }

            //Crear afiliacion servicios domesticos
            Affiliation affiliation = new Affiliation();
            BeanUtils.copyProperties(dto, affiliation);
            affiliation.setTypeAffiliation(Constant.AFFILIATION_TYPE_EMPLOYER);
            affiliation.setAffiliationCancelled(false);
            affiliation.setState(false);
            affiliation.setDateRequest(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss a")));
            affiliation.setIdProcedureType(Constant.PROCEDURE_TYPE_AFFILIATION);
            affiliation.setNameLegalNatureEmployer(Constant.NAME_LEGAL_NATURE_EMPLOYER);
            affiliation.setCodeLegalNatureEmployer(Constant.CODE_LEGAL_NATURE_EMPLOYER);
            affiliation.setNameContributorType(Constant.NAME_CONTRIBUTOR_TYPE);
            affiliation.setCodeContributorType(Constant.CODE_CONTRIBUTOR_TYPE);
            affiliation.setCodeMainEconomicActivity(Constant.CODE_MAIN_ECONOMIC_ACTIVITY);
            affiliation.setNumHeadquarters(1);
            affiliation.setNumWorkCenters(4);
            int numWorkers = dto.getNumDomesticService() + dto.getNumNurse() + dto.getNumButler() +
                    dto.getNumDriver();
            affiliation.setInitialNumberWorkers(numWorkers);
            Affiliation domesctiServiceAffiliation = repositoryAffiliation.save(affiliation);

            return domesctiServiceAffiliation;
        } catch (AffiliationError ex){
            throw new AffiliationError("Error al crear la afiliacion");
        }
    }

    @Override
    public Affiliation createAffiliationStep2(DomesticServiceAffiliationStep2DTO dto) {
        try {
            //Crear afiliacion servicios domesticos
            Affiliation affiliationExists = getAffiliationById(dto.getIdAffiliation());
            BeanUtils.copyProperties(dto, affiliationExists);
            Affiliation domesctiServiceAffiliation = repositoryAffiliation.save(affiliationExists);

            return domesctiServiceAffiliation;
        } catch (AffiliationError ex){
            throw new AffiliationError("Error al crear la afiliacion");
        }
    }

    @Override
    public Affiliation createAffiliationStep3(Long idAffiliation, MultipartFile document) {

        try{
            Affiliation newAffiliation = getAffiliationById(idAffiliation);
            String identificationDocumentNumber = newAffiliation.getIdentificationDocumentNumber();

            // Guardar documentos en alfresco
            String idFolderByEmployer = saveDocument(identificationDocumentNumber, document);
            DataDocumentAffiliate dataDocument = new DataDocumentAffiliate();
            dataDocument.setIdAffiliate(newAffiliation.getId());
            dataDocument.setIdAlfresco(idFolderByEmployer);
            dataDocument.setName(document.getOriginalFilename());
            dataDocument.setDateUpload(LocalDateTime.now());
            dataDocument.setState(true);
            dataDocumentRepository.save(dataDocument);

            //Generar radicado
            String filedNumber = filedService.getNextFiledNumberAffiliation();

            // Crear usuario en la tabla usuario
            Long idUser = saveUser(newAffiliation);

            // Asociar a la tabla de afiliaciones
            saveAffiliate(newAffiliation, idUser, filedNumber);

            newAffiliation.setFiledNumber(filedNumber);
            newAffiliation.setIdFolderAlfresco(idFolderByEmployer);
            newAffiliation.setStageManagement(Constant.STAGE_MANAGEMENT_DOCUMENTAL_REVIEW);
            return repositoryAffiliation.save(newAffiliation);
        } catch (AffiliationError ex){
            throw new AffiliationError("Error al guardar el documento de la afiliacion");
        }
    }

    @Override
    public String consultDocument(String id) {
        return alfrescoService.getDocument(id).orElseThrow(() -> new ErrorFindDocumentsAlfresco(Constant.ERROR_FIND_DOCUMENT_ALFRESCO));
    }

    @Override
    public void stateAffiliation(ManagementDTO managementDTO){

        Affiliation affiliation = findById(managementDTO.getAffiliation().getId());
        AffiliationCancellationTimer timer =  new AffiliationCancellationTimer();

        if(affiliation.getStageManagement().equals(REGULARIZATION) || affiliation.getStageManagement().equals(SING)){
            throw new AffiliationError(Constant.ERROR_AFFILIATION);
        }

        timer.setNumberDocument(affiliation.getIdentificationDocumentNumber());
        timer.setTypeDocument(affiliation.getIdentificationDocumentType());

        AtomicBoolean documents = new AtomicBoolean(false);

        managementDTO.getDocuments().forEach( document -> {

            if(document.isReject()){
                documents.set(true);
            }
        });

        if(managementDTO.isRejectAffiliation() || documents.get()){

            timer.setType('H');
            timerRepository.save(timer);

            affiliation.setState(false);
            affiliation.setStageManagement(REGULARIZATION);
            repositoryAffiliation.save(affiliation);

            StringBuilder observation = new StringBuilder();
            managementDTO.getComment().forEach(comment ->
                    observation.append("<li><p class=\"text\" style=\"color: #393B38 !important; margin: 0; font-size: 10px !important;\" >").append(comment).append("</li></p>"));

            sendEmails.requestDenied(affiliation, observation);

            return;
        }

        timer.setType('D');
        affiliation.setStageManagement(SING);
        repositoryAffiliation.save(affiliation);
        timerRepository.save(timer);

        sendEmails.requestAccepted(affiliation);

    }

    @Override
    public void sing(String numberDocument, String typeDocument) {

        Affiliation affiliation = findAffiliateByNumberAndTypeIdentification(numberDocument, typeDocument)
                .orElseThrow( () -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));

        if(Boolean.TRUE.equals(affiliation.getStageManagement().equals(REGULARIZATION) || !affiliation.getState()) || Boolean.TRUE.equals(affiliation.getAffiliationCancelled())){
            throw new AffiliationError(Constant.ERROR_AFFILIATION);
        }

        affiliation.setStageManagement("acceptAffiliation");
        repositoryAffiliation.save(affiliation);

    }

    private Double calculatePercentage(Double total, Double number){
        return (100/total) * number;
    }

    private Optional<Affiliation> findAffiliateByNumberAndTypeIdentification(String numberDocument, String typeDocument){

        Specification<Affiliation> specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.hasDocumentTypeNumber(numberDocument, typeDocument);
        return repositoryAffiliation.findOne(specAffiliation);
    }

    private Affiliation findById(Long id){

        Specification<Affiliation> specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.hasFindById(id);
        return repositoryAffiliation.findOne(specAffiliation).orElseThrow( () -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));
    }

    private List<DataDocumentAffiliate> findDocuments(Long id){

        Specification<DataDocumentAffiliate> specAffiliation = DataDocumentSpecifications.hasFindByIdAffiliation(id);
        return new ArrayList<>(dataDocumentRepository.findAll(specAffiliation));
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void timers(){

        List<AffiliationCancellationTimer> listTimer = timerRepository.findAll();


        for(AffiliationCancellationTimer timer : listTimer){

            if(!calculateTime(timer.getDateStart().toLocalTime()) || calculateDate(timer.getDateStart().toLocalDate())){

                Optional<Affiliation> affiliateOptional = findAffiliateByNumberAndTypeIdentification(timer.getNumberDocument(), timer.getTypeDocument());

                if(affiliateOptional.isPresent()){

                    Affiliation affiliate = affiliateOptional.get();
                    affiliate.setAffiliationCancelled(true);
                    repositoryAffiliation.save(affiliate);
                }
            }
        }
    }

    private boolean calculateTime(LocalTime dateLastAttempt){
        return Duration.between(dateLastAttempt, LocalTime.now()).toHours() <= 24;
    }

    private boolean calculateDate(LocalDate date){
        return ChronoUnit.DAYS.between(date, LocalDate.now()) > 7;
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
        newAffiliate.setAffiliationType(Constant.AFFILIATION_TYPE_EMPLOYER);
        newAffiliate.setAffiliationSubType(Constant.AFFILIATION_SUBTYPE_DOMESTIC_SERVICES);
        newAffiliate.setAffiliationStatus(Constant.AFFILIATION_STATUS_ACTIVE);
        newAffiliate.setUserId(idUser);
        newAffiliate.setFiledNumber(filedNumber);
        affiliateService.createAffiliate(newAffiliate);
    }

    private Long saveUser(Affiliation dto){
        Long userCreatedId = null;
        try {
            Optional<UserDtoApiRegistry> userExists = webClient.getByIdentification(dto.getIdentificationDocumentNumber());
            if(!userExists.isEmpty())
                return userExists.get().getId();

            UserDTO user = new UserDTO();
            user.setId(0L);
            user.setIdentificationType(dto.getIdentificationDocumentType());
            user.setIdentification(dto.getIdentificationDocumentNumber());
            user.setFirstName(dto.getFirstName());
            user.setSecondName(dto.getSecondName());
            user.setCompanyName("");
            user.setSurname(dto.getSurname());
            user.setSecondSurname(dto.getSecondSurname());
            user.setStatus(Constant.USER_STATUS_ACTIVE);
            user.setUserType(Constant.EXTERNAL_USER_TYPE);
            user.setEmail(dto.getSecondaryEmail());
            user.setPhoneNumber(dto.getSecondaryPhone1());
            Date date = new Date();
            user.setCreateDate(new Timestamp(date.getTime()));

            BodyResponseConfig<UserDTO> responseUser = webClient.createUser(user);

            ObjectMapper mapper = new ObjectMapper();
            UserDTO userDTO = mapper.convertValue(responseUser.getData(),
                    new TypeReference<UserDTO>() {
                    });

            userCreatedId = userDTO.getId();
        }catch (Exception ex){
            throw new AffiliationError("Error guardando el usuario de la afiliacion");
        }
        return userCreatedId;
    }

    private String saveDocument(String identificationDocumentNumber, MultipartFile document){
        List<Entries> entriesByUser = new ArrayList<>();
        String idFolderByEmployer = null;
        try {
            List<Entries> entriesList = alfrescoService.getIdDocumentsFolder(affiliationFolderId).get().getList()
                    .getEntries();
            if(!entriesList.isEmpty()){
                entriesByUser = entriesList.stream().filter(entry -> entry.getEntry().getName()
                        .equals(identificationDocumentNumber)).toList();

            }

            if(entriesByUser.isEmpty()){
                idFolderByEmployer = alfrescoService.createFolder(affiliationFolderId, identificationDocumentNumber)
                        .getData().getEntry().getId();
                AlfrescoUploadRequest request = new AlfrescoUploadRequest(idFolderByEmployer, document.getOriginalFilename(),
                        document);
                alfrescoService.uploadFileAlfresco(request);
            }else{
                idFolderByEmployer = entriesByUser.stream().findFirst().get().getEntry().getId();
            }
        }catch (IOException ex){
            throw new AffiliationError("Error guardando el documento de la afiliacion");
        }
        return idFolderByEmployer;
    }

    private List<Affiliation> findAffiliationActiveByUser(String typeDocument, String numberDocument){

        Specification<Affiliation> specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications
                .hasEmployer(numberDocument, typeDocument);
        return repositoryAffiliation.findAll(specAffiliation);
    }

    private Affiliation getAffiliationById(Long id){
        Optional<Affiliation> affiliationExist = repositoryAffiliation.findById(id);

        if(affiliationExist.isEmpty())
            throw new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND);

        return affiliationExist.get();
    }

    @Override
    public List<DataStatusAffiliationDTO> getDataStatusAffiliations(String numberDocument, String typeDocument){
        List<Affiliate> affiliateList = affiliateService.findAffiliationsByTypeAndNumber(typeDocument, numberDocument);

        if(affiliateList.isEmpty())
            throw new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND);

        // Ir al detalle de la afiliacion y traer la información
        List<Long> idAffiliationDomesticServiceList = affiliateList.stream().map(a -> a.getIdTypeAffiliate()).toList();

        List<DataStatusAffiliationDTO> response = new ArrayList<>();
        for (Long id : idAffiliationDomesticServiceList){
            Affiliation affiliation = repositoryAffiliation.findById(id).get();
            DataStatusAffiliationDTO data = new DataStatusAffiliationDTO();
            BeanUtils.copyProperties(affiliation, data);
            response.add(data);
        }

        return response;
    }

}
