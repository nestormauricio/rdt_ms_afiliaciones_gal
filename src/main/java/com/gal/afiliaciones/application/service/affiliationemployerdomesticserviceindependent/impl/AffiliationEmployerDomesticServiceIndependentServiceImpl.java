package com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.impl;

import com.gal.afiliaciones.application.service.affiliate.AffiliateService;
import com.gal.afiliaciones.application.service.affiliate.MainOfficeService;
import com.gal.afiliaciones.application.service.affiliate.WorkCenterService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.AffiliationEmployerDomesticServiceIndependentService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.config.ex.AffiliationsExceptionBase;
import com.gal.afiliaciones.config.ex.Error;
import com.gal.afiliaciones.config.ex.Error.Type;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationAlreadyExistsError;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationNotFoundError;
import com.gal.afiliaciones.config.ex.alfresco.ErrorFindDocumentsAlfresco;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.domain.model.FamilyMember;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.Danger;
import com.gal.afiliaciones.domain.model.affiliate.MainOffice;
import com.gal.afiliaciones.domain.model.affiliate.WorkCenter;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.DangerRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.FamilyMemberRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dto.EconomicActivityDTO;
import com.gal.afiliaciones.infrastructure.dto.UserDtoApiRegistry;
import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.DomesticServiceAffiliationStep1DTO;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.AffiliationCancellationTimer;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.DataDocumentAffiliate;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationCancellationTimerRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IDataDocumentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliationEmployerDomesticServiceIndependentSpecifications;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.DataDocumentSpecifications;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.DocumentsDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.DomesticServiceAffiliationStep2DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.DomesticServiceResponseDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.ManagementAffiliationDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.ManagementDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.StateAffiliation;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.VisualizationPendingPerformDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.DataContributionVolunteerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.DataIndependentVolunteerResponseDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.DataOccupationVolunteerResponseDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.IndependentVolunteerResponseDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentCreateDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentResponseDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentUpdateDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.WorkCenterAddressDTO;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ConsultFiles;
import com.gal.afiliaciones.infrastructure.dto.alfresco.DocumentBase64;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ReplacedDocumentDTO;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ResponseUploadOrReplaceFilesDTO;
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

import javax.ws.rs.NotFoundException;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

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
    private final MainOfficeService mainOfficeService;
    private final WorkCenterService workCenterService;
    private final AffiliateRepository iAffiliateRepository;
    private final FamilyMemberRepository familyMemberRepository;
    private final DangerRepository dangerRepository;
    private static final String REGULARIZATION = "regularizacion";
    private static final String SING = "firma";

    @Value("${folderId.document}")
    private String affiliationFolderId;

    private Long idWorkCenter1 = null;
    private Long idWorkCenter2 = null;
    private Long idWorkCenter3 = null;
    private Long idWorkCenter4 = null;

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

            Optional<Affiliate> optionalAffiliate = findByIdTypeAffiliate(affiliation.getId());

            if(optionalAffiliate.isPresent()){

                Affiliate affiliate = findByIdTypeAffiliate(affiliation.getId()).get();

                if(Boolean.TRUE.equals(!affiliate.getAffiliationCancelled())){

                    ManagementAffiliationDTO dto = new ManagementAffiliationDTO();
                    String nameOrSocialReason = affiliation.getFirstName().concat((affiliation.getSecondName() != null ? " " : "")).concat(affiliation.getSurname()).concat((affiliation.getSecondSurname() != null ? " " : ""));

                    dto.setId(affiliation.getId());
                    dto.setTypeAffiliation(affiliation.getTypeAffiliation());
                    dto.setField(affiliation.getFiledNumber());
                    dto.setStageManagement(affiliation.getStageManagement());
                    dto.setDateRequest(affiliation.getDateRequest());
                    dto.setNameOrSocialReason(nameOrSocialReason);
                    dto.setNumberDocument(affiliation.getIdentificationDocumentNumber());
                    dto.setAssignedTo("");
                    dto.setDateInterview("");

                    listManagementAffiliationDTO.add(dto);
                }
            }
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
        Affiliation affiliation = findById(id);

        Affiliate affiliate = findByIdTypeAffiliate(affiliation.getId())
                .orElseThrow( () -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));

        String affiliationSubType = affiliate.getAffiliationSubType();
        Object newAffiliationDTO = getAffiliationDataByType(affiliationSubType, affiliation, affiliate.getAffiliationSubType());

        if(Boolean.TRUE.equals(affiliate.getAffiliationCancelled()) || Boolean.TRUE.equals(affiliate.getStatusDocument())){
            throw new AffiliationError(Constant.ERROR_AFFILIATION);
        }

        List<DataDocumentAffiliate> listDataDocumentAffiliate = findDocuments(affiliation.getId());

        if(listDataDocumentAffiliate.isEmpty()){
            throw  new UserNotFoundInDataBase(Constant.ERROR_FIND_DOCUMENT_ALFRESCO);
        }

        listDataDocumentAffiliate.forEach(dataDocumentAffiliate -> {

            LocalDateTime date = LocalDateTime.from(dataDocumentAffiliate.getDateUpload());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy ' a las ' HH:mm" , new Locale("es", "ES"));
            String dateFormat = date.format(formatter);

            DocumentsDTO documentsDTO =  new DocumentsDTO();

            documentsDTO.setId(dataDocumentAffiliate.getId());
            documentsDTO.setIdDocument(dataDocumentAffiliate.getIdAlfresco());
            documentsDTO.setName(dataDocumentAffiliate.getName());
            documentsDTO.setDateTime(dateFormat);
            documentsDTO.setRevised(dataDocumentAffiliate.getRevised());
            documentsDTO.setReject(dataDocumentAffiliate.getState());

            listDocumentsDTO.add(documentsDTO);

        });

        managementDTO.setDocuments(listDocumentsDTO);
        managementDTO.setAffiliation(newAffiliationDTO);

        return managementDTO;
    }

    @Override
    public Affiliation createAffiliationStep1(DomesticServiceAffiliationStep1DTO dto) {
        try {
            // Válida si existe una afiliacion de servicios domesticos activa
            List<Affiliate> affiliationExists = findAffiliateActive(
                    dto.getIdentificationDocumentType(), dto.getIdentificationDocumentNumber());

            if(!affiliationExists.isEmpty())
                throw new AffiliationAlreadyExistsError(Error.Type.ERROR_AFFILIATION_ALREADY_EXISTS);

            //Crear afiliacion servicios domesticos
            Affiliation affiliation = new Affiliation();
            BeanUtils.copyProperties(dto, affiliation);
            affiliation.setTypeAffiliation(Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC);
            affiliation.setDateRequest(LocalDateTime.now().toString());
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

            return repositoryAffiliation.save(affiliation);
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
            return repositoryAffiliation.save(affiliationExists);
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
            String idFolderByEmployer = saveDocument(identificationDocumentNumber, document, idAffiliation);

            //Generar radicado
            String filedNumber = filedService.getNextFiledNumberAffiliation();

            // Crear usuario en la tabla usuario
            Long idUser = findUser(newAffiliation);

            // Asociar a la tabla de afiliaciones
            saveAffiliate(newAffiliation, idUser, filedNumber);

            // Crear sede principal y centros de trabajo
            MainOffice mainOffice = saveMainOffice(newAffiliation);
            saveWorkCenters(newAffiliation);

            newAffiliation.setFiledNumber(filedNumber);
            newAffiliation.setIdFolderAlfresco(idFolderByEmployer);
            newAffiliation.setStageManagement(Constant.STAGE_MANAGEMENT_DOCUMENTAL_REVIEW);
            newAffiliation.setIdMainHeadquarter(mainOffice.getId());
            newAffiliation.setIdWorkCenter1(idWorkCenter1);
            newAffiliation.setIdWorkCenter2(idWorkCenter2);
            newAffiliation.setIdWorkCenter3(idWorkCenter3);
            newAffiliation.setIdWorkCenter4(idWorkCenter4);

            return repositoryAffiliation.save(newAffiliation);
        } catch (AffiliationError ex){
            throw new AffiliationError("Error al guardar el documento de la afiliacion");
        }
    }

    @Override
    public List<DocumentBase64> consultDocument(String id) {
        DocumentBase64 document = new DocumentBase64();
        document.setFileName("");
        document.setBase64Image(alfrescoService.getDocument(id));
        return List.of(document);
    }

    @Override
    public void stateAffiliation(StateAffiliation stateAffiliation){

        Affiliation affiliation = findAffiliateByFieldNumber(stateAffiliation.getFieldNumber())
                .orElseThrow( () -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));
        AffiliationCancellationTimer timer =  new AffiliationCancellationTimer();

        Affiliate affiliate = findByIdTypeAffiliate(affiliation.getId())
                .orElseThrow( () -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));

        if(Boolean.TRUE.equals(affiliate.getAffiliationCancelled()) || Boolean.TRUE.equals(affiliate.getStatusDocument())){
            throw new AffiliationError(Constant.ERROR_AFFILIATION);
        }

        if(affiliation.getStageManagement().equals(REGULARIZATION) || affiliation.getStageManagement().equals(SING)){
            throw new AffiliationError(Constant.ERROR_AFFILIATION);
        }

        timer.setNumberDocument(affiliation.getIdentificationDocumentNumber());
        timer.setTypeDocument(affiliation.getIdentificationDocumentType());

        if(Boolean.TRUE.equals(stateAffiliation.getRejectAffiliation())){

            timer.setType('H');
            timer.setDateStart(LocalDateTime.now());
            timerRepository.save(timer);

            affiliate.setStatusDocument(true);
            affiliation.setStageManagement(REGULARIZATION);
            repositoryAffiliation.save(affiliation);
            iAffiliateRepository.save(affiliate);

            StringBuilder observation = new StringBuilder();

            if(stateAffiliation.getComment() != null){
                stateAffiliation.getComment().forEach(comment ->
                        observation.append("<li><p class=\"text\" style=\"color: #393B38 !important; margin: 0; font-size: 10px !important;\" >").append(comment).append("</li></p>"));

            }


            sendEmails.requestDenied(affiliation, observation);

            return;
        }


        if(!findDocumentsRejects(affiliation.getId()).isEmpty()){
            throw new AffiliationError(Constant.ERROR_DOCUMENTS_REJECT);
        }

        timer.setType('D');
        affiliation.setStageManagement(SING);
        repositoryAffiliation.save(affiliation);
        timerRepository.save(timer);

        sendEmails.requestAccepted(affiliation);

    }

    @Override
    public void stateDocuments(List<DocumentsDTO> listDocumentsDTOS, Long idAffiliate) {

        listDocumentsDTOS.forEach(document -> {


                DataDocumentAffiliate dataDocumentAffiliate = dataDocumentRepository
                        .findById(document.getId())
                        .orElseThrow(() -> new ErrorFindDocumentsAlfresco(Constant.ERROR_FIND_DOCUMENT_ALFRESCO));

                dataDocumentAffiliate.setRevised(true);
                dataDocumentAffiliate.setState(document.isReject());
                dataDocumentRepository.save(dataDocumentAffiliate);

        });


    }

    private Double calculatePercentage(Double total, Double number){
        return (100/total) * number;
    }

    private Optional<Affiliate> findByIdTypeAffiliate (Long idTypeAffiliate){
        Specification<Affiliate> spectAffiliate = AffiliateSpecification.hasIdTypeAffiliate(idTypeAffiliate);
        return iAffiliateRepository.findOne(spectAffiliate);
    }

    private Optional<Affiliation> findAffiliateByNumberAndTypeIdentification(String numberDocument, String typeDocument){

        Specification<Affiliation> specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.hasDocumentTypeNumber(numberDocument, typeDocument);
        return repositoryAffiliation.findOne(specAffiliation);
    }

    private Optional<Affiliation> findAffiliateByFieldNumber(String fieldNumber){

        Specification<Affiliation> specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.hasFieldNumber(fieldNumber);
        return repositoryAffiliation.findOne(specAffiliation);
    }


    public Affiliation findById(Long id){

        Specification<Affiliation> specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.hasFindById(id);
        return repositoryAffiliation.findOne(specAffiliation).orElseThrow( () -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));
    }

    private List<DataDocumentAffiliate> findDocuments(Long id){

        Specification<DataDocumentAffiliate> specAffiliation = DataDocumentSpecifications.hasFindByIdAffiliation(id);
        return new ArrayList<>(dataDocumentRepository.findAll(specAffiliation));
    }

    private List<DataDocumentAffiliate> findDocumentsRejects(Long id){

        Specification<DataDocumentAffiliate> specAffiliation = DataDocumentSpecifications.hasFindDocumentReject(id);
        return dataDocumentRepository.findAll(specAffiliation);
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void timers(){

        List<AffiliationCancellationTimer> listTimer = timerRepository.findAll();


        for(AffiliationCancellationTimer timer : listTimer){

            if(!calculateTime(timer.getDateStart().toLocalTime()) || calculateDate(timer.getDateStart().toLocalDate())){

                Optional<Affiliation> affiliateOptional = findAffiliateByNumberAndTypeIdentification(timer.getNumberDocument(), timer.getTypeDocument());

                if(affiliateOptional.isPresent()){

                    Affiliation affiliation = affiliateOptional.get();
                    Affiliate affiliate = findByIdTypeAffiliate(affiliation.getId())
                            .orElseThrow( () -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));

                    affiliate.setAffiliationCancelled(true);
                    repositoryAffiliation.save(affiliation);
                    iAffiliateRepository.save(affiliate);
                    timerRepository.delete(timer);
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
        newAffiliate.setAffiliationType(Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC);
        newAffiliate.setAffiliationSubType(Constant.AFFILIATION_SUBTYPE_DOMESTIC_SERVICES);
        newAffiliate.setAffiliationStatus(Constant.AFFILIATION_STATUS_INACTIVE);
        newAffiliate.setAffiliationCancelled(false);
        newAffiliate.setStatusDocument(false);
        newAffiliate.setUserId(idUser);
        newAffiliate.setFiledNumber(filedNumber);
        affiliateService.createAffiliate(newAffiliate);
    }

    private Long findUser(Affiliation dto){
        try {
            Optional<UserDtoApiRegistry> userExists = webClient.getByIdentification(dto.getIdentificationDocumentNumber());
            if(userExists.isEmpty())
                throw new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE);

            return userExists.get().getId();
        }catch (Exception ex){
            throw new AffiliationError("Error consultando el usuario de la afiliacion");
        }
    }

    private String saveDocument(String identificationDocumentNumber, MultipartFile document, Long idAffiliation){
        String idFolderByEmployer = null;
        List<MultipartFile> documents = new ArrayList<>();
        documents.add(document);
        try {
            Optional<ConsultFiles> filesOptional = alfrescoService.getIdDocumentsFolder(affiliationFolderId);
            if(filesOptional.isPresent()) {
                ResponseUploadOrReplaceFilesDTO responseUpdateAlfresco = alfrescoService
                        .uploadOrReplaceFiles(affiliationFolderId, identificationDocumentNumber, documents);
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

    private Affiliation getAffiliationById(Long id){
        Optional<Affiliation> affiliationExist = repositoryAffiliation.findById(id);

        if(affiliationExist.isEmpty())
            throw new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND);

        return affiliationExist.get();
    }

    private MainOffice saveMainOffice(Affiliation affiliation){
        Optional<UserDtoApiRegistry> userExists = webClient.getByIdentification(affiliation
                .getIdentificationDocumentNumber());

        UserDtoApiRegistry  userDtoApiRegistry = new UserDtoApiRegistry();
        if(!userExists.isEmpty())
            userDtoApiRegistry = userExists.get();

        UserMain userMain = new UserMain();
        BeanUtils.copyProperties(userDtoApiRegistry, userMain);

        String zone = "Urbana";
        if(affiliation.getIsRuralZoneEmployer().booleanValue())
            zone = "Rural";

        MainOffice mainOffice = new MainOffice();
        mainOffice.setCode("1");
        mainOffice.setMainOfficeName("Principal");
        mainOffice.setMainOfficeDepartment(affiliation.getDepartmentEmployer());
        mainOffice.setMainOfficeCity(affiliation.getMunicipalityEmployer());
        mainOffice.setMainOfficeZone(zone);
        mainOffice.setMainOfficeAddress(affiliation.getAddressEmployer());
        mainOffice.setMainOfficePhoneNumber(affiliation.getPhone1());
        mainOffice.setMainOfficeEmail(affiliation.getEmail());
        mainOffice.setOfficeManager(userMain);

        return mainOfficeService.saveMainOffice(mainOffice);
    }

    private boolean saveWorkCenters(Affiliation affiliation) {
        try
        {
            Optional<UserDtoApiRegistry> userExists = webClient.getByIdentification(affiliation
                    .getIdentificationDocumentNumber());

            UserDtoApiRegistry userDtoApiRegistry = new UserDtoApiRegistry();
            if (!userExists.isEmpty())
                userDtoApiRegistry = userExists.get();

            UserMain userMain = new UserMain();
            BeanUtils.copyProperties(userDtoApiRegistry, userMain);

            String zone = "Urbana";
            if (affiliation.getIsRuralZoneEmployer().booleanValue())
                zone = "Rural";

            // Empleados servicio domestico
            WorkCenter workCenter1 = new WorkCenter();
            workCenter1.setCode("1");
            workCenter1.setEconomicActivityCode("1970001");
            workCenter1.setTotalWorkers(affiliation.getNumDomesticService());
            workCenter1.setRiskClass("1");
            workCenter1.setWorkCenterDepartment(affiliation.getDepartmentEmployer());
            workCenter1.setWorkCenterCity(affiliation.getMunicipalityEmployer());
            workCenter1.setWorkCenterZone(zone);
            workCenter1.setWorkCenterManager(userMain);
            WorkCenter saveWorkCenter1 = workCenterService.saveWorkCenter(workCenter1);
            idWorkCenter1 = saveWorkCenter1.getId();

            // Mayordomos
            WorkCenter workCenter2 = new WorkCenter();
            workCenter2.setCode("2");
            workCenter2.setEconomicActivityCode("1970002");
            workCenter2.setTotalWorkers(affiliation.getNumButler());
            workCenter2.setRiskClass("1");
            workCenter2.setWorkCenterDepartment(affiliation.getDepartmentEmployer());
            workCenter2.setWorkCenterCity(affiliation.getMunicipalityEmployer());
            workCenter2.setWorkCenterZone(zone);
            workCenter2.setWorkCenterManager(userMain);
            WorkCenter saveWorkCenter2 = workCenterService.saveWorkCenter(workCenter2);
            idWorkCenter2 = saveWorkCenter2.getId();

            // Conductores
            WorkCenter workCenter3 = new WorkCenter();
            workCenter3.setCode("3");
            workCenter3.setEconomicActivityCode("3970001");
            workCenter3.setTotalWorkers(affiliation.getNumDriver());
            workCenter3.setRiskClass("3");
            workCenter3.setWorkCenterDepartment(affiliation.getDepartmentEmployer());
            workCenter3.setWorkCenterCity(affiliation.getMunicipalityEmployer());
            workCenter3.setWorkCenterZone(zone);
            workCenter3.setWorkCenterManager(userMain);
            WorkCenter saveWorkCenter3 = workCenterService.saveWorkCenter(workCenter3);
            idWorkCenter3 = saveWorkCenter3.getId();

            // Enfermeros
            WorkCenter workCenter4 = new WorkCenter();
            workCenter4.setCode("4");
            workCenter4.setEconomicActivityCode("3869201");
            workCenter4.setTotalWorkers(affiliation.getNumNurse());
            workCenter4.setRiskClass("3");
            workCenter4.setWorkCenterDepartment(affiliation.getDepartmentEmployer());
            workCenter4.setWorkCenterCity(affiliation.getMunicipalityEmployer());
            workCenter4.setWorkCenterZone(zone);
            workCenter4.setWorkCenterManager(userMain);
            WorkCenter saveWorkCenter4 = workCenterService.saveWorkCenter(workCenter4);
            idWorkCenter4 = saveWorkCenter4.getId();

            return true;
        }catch(Exception ex){
            return false;
        }
    }

    private Object getAffiliationDataByType(String subTypeAffiliation, Affiliation allData, String subtype) {
        switch (subTypeAffiliation) {
            case Constant.AFFILIATION_SUBTYPE_DOMESTIC_SERVICES:
                DomesticServiceResponseDTO domesticServiceResponse = new DomesticServiceResponseDTO();
                BeanUtils.copyProperties(allData, domesticServiceResponse);
                domesticServiceResponse.setAffiliationSubType(subtype);
                return domesticServiceResponse;

            case Constant.SUBTYPE_AFFILIATE_INDEPENDENT_VOLUNTEER:
                IndependentVolunteerResponseDTO independentVolunteerResponse = new IndependentVolunteerResponseDTO();
                DataIndependentVolunteerResponseDTO dataVolunteer = new DataIndependentVolunteerResponseDTO();
                BeanUtils.copyProperties(allData, dataVolunteer);
                independentVolunteerResponse.setDataIndependent(dataVolunteer);
                // Set data seccion conyuge
                FamilyMember familyMember = familyMemberRepository.findById(allData.getIdFamilyMember())
                        .orElseThrow(() -> new NotFoundException("Not found spouse data"));
                independentVolunteerResponse.setDataFamilyMember(familyMember);
                // Set data seccion ocupacion
                DataOccupationVolunteerResponseDTO dataOccupation = new DataOccupationVolunteerResponseDTO();
                BeanUtils.copyProperties(allData, dataOccupation);
                independentVolunteerResponse.setDataOccupation(dataOccupation);
                // Set data riesgos
                Danger danger = dangerRepository.findByIdAffiliation(allData.getId());
                independentVolunteerResponse.setDataDanger(danger);
                // Set data aportes
                DataContributionVolunteerDTO dataContribution = new DataContributionVolunteerDTO();
                BeanUtils.copyProperties(allData, dataContribution);
                independentVolunteerResponse.setDataContribution(dataContribution);
                // Set datos generales afiliacion
                independentVolunteerResponse.setIdentificationDocumentType(allData.getIdentificationDocumentType());
                independentVolunteerResponse.setIdentificationDocumentNumber(allData.getIdentificationDocumentNumber());
                independentVolunteerResponse.setId(allData.getId());
                independentVolunteerResponse.setAffiliationSubType(subtype);
                independentVolunteerResponse.setStageManagement(allData.getStageManagement());
                independentVolunteerResponse.setFiledNumber(allData.getFiledNumber());
                return independentVolunteerResponse;

            case Constant.AFFILIATION_SUBTYPE_TAXI_DRIVER:
                // Crea el objeto de respuesta específico para taxistas
                AffiliationTaxiDriverIndependentResponseDTO taxiDriverResponse = new AffiliationTaxiDriverIndependentResponseDTO();
                BeanUtils.copyProperties(allData, taxiDriverResponse); // Copia propiedades comunes

                // Maneja la creación de la afiliación
                AffiliationTaxiDriverIndependentCreateDTO createDTO = new AffiliationTaxiDriverIndependentCreateDTO();
                BeanUtils.copyProperties(allData, createDTO);
                taxiDriverResponse.setAffiliationTaxiDriverIndependentCreateDTO(createDTO);

                // Maneja la actualización de la afiliación
                AffiliationTaxiDriverIndependentUpdateDTO updateDTO = new AffiliationTaxiDriverIndependentUpdateDTO();
                BeanUtils.copyProperties(allData, updateDTO);
                taxiDriverResponse.setAffiliationTaxiDriverIndependentUpdateDTO(updateDTO);

                // Maneja los datos de la actividad económica
                EconomicActivity economicActivity = allData.getCodeMainEconomicActivity();
                EconomicActivityDTO economicActivityDTO = new EconomicActivityDTO();
                if (economicActivity != null) {
                    economicActivityDTO.setClassRisk(economicActivity.getClassRisk());
                    economicActivityDTO.setCodeCIIU(economicActivity.getCodeCIIU());
                    economicActivityDTO.setAdditionalCode(economicActivity.getAdditionalCode());
                    economicActivityDTO.setDescription(economicActivity.getDescription());
                    economicActivityDTO.setEconomicActivityCode(economicActivity.getEconomicActivityCode());
                }
                taxiDriverResponse.setEconomicActivity(economicActivityDTO);

                // Maneja los datos de la dirección
                WorkCenterAddressDTO workCenterDTO = new WorkCenterAddressDTO();
                if (allData.getWorkCenter() != null) {
                    BeanUtils.copyProperties(allData.getWorkCenter(), workCenterDTO);
                }
                taxiDriverResponse.setWorkCenter(workCenterDTO);

                // Maneja los datos de contribución
                DataContributionVolunteerDTO contributionDTO = new DataContributionVolunteerDTO();
                BeanUtils.copyProperties(allData, contributionDTO);
                taxiDriverResponse.setDataContributionVolunteerDTO(contributionDTO);

                // Establece valores específicos de identificación y otros campos relevantes
                taxiDriverResponse.setIdentificationDocumentType(allData.getIdentificationDocumentType());
                taxiDriverResponse.setIdentificationDocumentNumber(allData.getIdentificationDocumentNumber());
                taxiDriverResponse.setId(allData.getId());
                taxiDriverResponse.setAffiliationSubType(subtype);
                taxiDriverResponse.setFiledNumber(allData.getFiledNumber());
                taxiDriverResponse.setStageManagement(allData.getStageManagement());

                // Retorna el objeto con todos los datos procesados
                return taxiDriverResponse;


            default:
                return allData;
        }
    }


    private List<Affiliate> findAffiliateActive(String typeDocument, String numberDocument){
        try
        {
            List<Affiliate> affiliationsByUser = affiliateService.findAffiliationsByTypeAndNumber(typeDocument, numberDocument);

            return affiliationsByUser.stream().filter(a -> a.getAffiliationType()
                    .equals(Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC) && a.getAffiliationStatus()
                    .equals(Constant.AFFILIATION_STATUS_ACTIVE)).toList();
        } catch (Exception ex){
            return new ArrayList<>();
        }
    }

}
