package com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.impl;

import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.AffiliationEmployerDomesticServiceIndependentService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.config.ex.AffiliationsExceptionBase;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.alfresco.ErrorFindDocumentsAlfresco;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.affiliate.DomesticServiceAffiliationDTO;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.AffiliationCancellationTimer;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.DataDocument;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationCancellationTimerRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IDataDocumentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliationEmployerDomesticServiceIndependentSpecifications;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.DataDocumentSpecifications;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.AffiliationEmployerDomesticServiceIndependentDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.DocumentsDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.ManagementAffiliationDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.ManagementDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.VisualizationPendingPerformDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(noRollbackFor = AffiliationsExceptionBase.class)
public class AffiliationEmployerDomesticServiceIndependentServiceImpl implements AffiliationEmployerDomesticServiceIndependentService {

    private final IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;
    private final IDataDocumentRepository dataDocumentRepository;
    private final IAffiliationCancellationTimerRepository timerRepository;
    private final AlfrescoService alfrescoService;
    private final SendEmails sendEmails;
    private static final String REGULARIZATION = "regularizacion";
    private static final String SING = "firma";

    @Override
    public VisualizationPendingPerformDTO visualizationPendingPerform() {

        VisualizationPendingPerformDTO visualizationPendingPerformDTO =  new VisualizationPendingPerformDTO();
        Double total = Double.parseDouble(String.valueOf(repositoryAffiliation.count()));

        Specification<Affiliation> specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.hasFindStageManagement("entrevista web");
        List<Affiliation> listCertificate = repositoryAffiliation.findAll(specAffiliation);
        visualizationPendingPerformDTO.setInterviewWeb(String.valueOf(calculatePercentage(total,Double.parseDouble(String.valueOf(listCertificate.size())))));

        specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.hasFindStageManagement("revision documental");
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
        List<DataDocument> listDataDocument = findDocuments(affiliation.getId());

        if(listDataDocument.isEmpty()){
            throw  new UserNotFoundInDataBase(Constant.ERROR_FIND_DOCUMENT_ALFRESCO);
        }

        listDataDocument.forEach( dataDocument -> {

            LocalDateTime date = LocalDateTime.from(dataDocument.getDateUpload());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy ' a las ' HH:mm" , new Locale("es", "ES"));
            String dateFormat = date.format(formatter);

            DocumentsDTO documentsDTO =  new DocumentsDTO();

            documentsDTO.setIdDocument(dataDocument.getIdAlfresco());
            documentsDTO.setName(dataDocument.getName());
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
    public Affiliation createAffiliation(DomesticServiceAffiliationDTO dto) {
        Affiliation affiliation = new Affiliation();
        affiliation.setAffiliationType(Constant.AFFILIATION_TYPE);
        BeanUtils.copyProperties(dto.getEconomicActivity(), affiliation);
        affiliation.setIsRuralZoneEmployer(dto.getIsRuralZoneEmployer());
        affiliation.setDepartmentEmployer(dto.getDepartmentEmployer());
        affiliation.setMunicipalityEmployer(dto.getMunicipalityEmployer());
        affiliation.setAddressEmployer(dto.getAddressEmployer().getAddress());
        affiliation.setPhone1(dto.getPhone1());
        affiliation.setPhone2(dto.getPhone2());
        affiliation.setEmail(dto.getEmail());
        BeanUtils.copyProperties(dto.getUserLegalRepresentative(), affiliation);
        affiliation.setAddress(dto.getUserLegalRepresentative().getAddress().getAddress());
        return repositoryAffiliation.save(affiliation);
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

    private List<DataDocument> findDocuments(Long id){

        Specification<DataDocument> specAffiliation = DataDocumentSpecifications.hasFindByIdAffiliation(id);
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

}
