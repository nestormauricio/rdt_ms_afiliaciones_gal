package com.gal.afiliaciones.application.service.retirementreason.impl;

import com.gal.afiliaciones.application.service.affiliate.WorkCenterService;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.economicactivity.IEconomicActivityService;
import com.gal.afiliaciones.application.service.retirementreason.RetirementReasonService;
import com.gal.afiliaciones.config.ex.Error.Type;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationNotFoundError;
import com.gal.afiliaciones.config.ex.alfresco.ErrorFindDocumentsAlfresco;
import com.gal.afiliaciones.config.ex.validationpreregister.AffiliateNotFound;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.AffiliationTerminations;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.RetirementReason;
import com.gal.afiliaciones.domain.model.affiliate.WorkCenter;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.economicactivity.IEconomicActivityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.retirementreason.AffiliationTerminationsRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.retirementreason.RetirementReasonDao;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliationEmployerProvisionServiceIndependentSpecifications;
import com.gal.afiliaciones.infrastructure.dto.alfresco.AlfrescoUploadRequest;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ConsultFiles;
import com.gal.afiliaciones.infrastructure.dto.alfresco.Entries;
import com.gal.afiliaciones.infrastructure.dto.alfresco.Entry;
import com.gal.afiliaciones.infrastructure.dto.economicactivity.EconomicActivityDTO;
import com.gal.afiliaciones.infrastructure.dto.retirementreason.CompanyInfoDTO;
import com.gal.afiliaciones.infrastructure.dto.retirementreason.RegisteredAffiliationsDTO;
import com.gal.afiliaciones.infrastructure.dto.retirementreason.RetirementEmployerDTO;
import com.gal.afiliaciones.infrastructure.utils.Base64ToMultipartFile;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.AllArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

@Service
@AllArgsConstructor
public class RetirementReasonServiceImpl implements RetirementReasonService {

    public static final String USER_NOT_FOUND = "User not found";
    public static final String RETIRO_DEFINITIVO = "Retiro definitivo";
    public static final String RETIREMENT_SUCCESS = "Realizado exitosamente";
    private final RetirementReasonDao dao;
    private final IUserPreRegisterRepository userPreRegisterRepository;
    private final AffiliateRepository affiliationRepository;
    private final AffiliateMercantileRepository affiliateMercantileRepository;
    private final IEconomicActivityRepository economicActivityRepository;
    private final AlfrescoService alfrescoService;
    private final CollectProperties properties;
    private final AffiliationTerminationsRepository affiliationTerminationsRepository;
    private final IAffiliationEmployerDomesticServiceIndependentRepository affiliationDetailRepository;
    private final WorkCenterService workCenterService;
    private final IEconomicActivityService economicActivityService;
    @Override
    public List<RetirementReason> findAll() {
        return dao.getAllRetriementReason();
    }

    @Override
    public CompanyInfoDTO getCompanyInfo(String identificacitonType, String identification) {

        Specification<Affiliate> byIdentificationAdnType = AffiliationEmployerProvisionServiceIndependentSpecifications.byIdentificationAndType(identification, identificacitonType);
        List<Affiliate> registeredAffiliations = affiliationRepository.findAll(byIdentificationAdnType);
        List<Affiliate> validAffiliationList = new ArrayList<>();
        if (!registeredAffiliations.isEmpty()) {
            validAffiliationList = registeredAffiliations.stream().filter(affiliation ->
                    affiliation.getAffiliationType().contains(Constant.TYPE_AFFILLATE_EMPLOYER) &&
                            affiliation.getAffiliationStatus().equals(Constant.AFFILIATION_STATUS_ACTIVE)).toList();
        }

        if (validAffiliationList.isEmpty())
            throw new AffiliateNotFound("No afiliaciones encontradas para el usuario.");

        Affiliate firstAffiliate = registeredAffiliations.get(0);
        if(firstAffiliate.getAffiliationSubType().equals(Constant.SUBTYPE_AFFILLATE_EMPLOYER_MERCANTILE)) {
            Optional<AffiliateMercantile> affiliateMercantileOpt = affiliateMercantileRepository.findByFiledNumber(firstAffiliate.getFiledNumber());
            Integer verificationDigit = affiliateMercantileOpt.map(AffiliateMercantile::getDigitVerificationDV).orElse(null);

            List<RegisteredAffiliationsDTO> economicActivities = registeredAffiliations.stream()
                    .map(affiliate -> affiliateMercantileRepository.findByFiledNumber(affiliate.getFiledNumber()))
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .flatMap(affiliateMercantile -> {
                        List<Long> activityIds = Stream.of(
                                        affiliateMercantile.getActivityEconomicPrimary(),
                                        affiliateMercantile.getActivityEconomicSecondaryOne(),
                                        affiliateMercantile.getActivityEconomicSecondaryTwo(),
                                        affiliateMercantile.getActivityEconomicSecondaryThree(),
                                        affiliateMercantile.getActivityEconomicSecondaryFour()
                                )
                                .filter(Objects::nonNull)
                                .toList();

                        return economicActivityRepository.findEconomicActivities(activityIds).stream().map(
                                economicActivity -> {
                                    boolean activityType = Boolean.FALSE;
                                    if (affiliateMercantile.getActivityEconomicPrimary().equals(economicActivity.getId())) {
                                        activityType = Boolean.TRUE;
                                    }

                                    return RegisteredAffiliationsDTO.builder()
                                            .riskClass(Integer.parseInt(economicActivity.getClassRisk()))
                                            .ciuuCode(economicActivity.getCodeCIIU())
                                            .additionalCode(economicActivity.getAdditionalCode())
                                            .description(economicActivity.getDescription())
                                            .economicActivityCode(economicActivity.getClassRisk()
                                                    + economicActivity.getCodeCIIU() +
                                                    economicActivity.getAdditionalCode())
                                            .typeActivity(activityType)
                                            .build();
                                }
                        );
                    })
                    .distinct()
                    .toList();

            return CompanyInfoDTO.builder()
                    .idDocumentType(Constant.NI)
                    .idDocumentNumber(firstAffiliate.getNitCompany())
                    .verificationDigit(verificationDigit)
                    .businessName(firstAffiliate.getCompany())
                    .legalRepDocumentType(firstAffiliate.getDocumentType())
                    .legalRepDocumentNumber(firstAffiliate.getDocumentNumber())
                    .registeredEconomicActivities(economicActivities)
                    .build();

        } else if (firstAffiliate.getAffiliationSubType().equals(Constant.AFFILIATION_SUBTYPE_DOMESTIC_SERVICES)){
            Affiliation affiliationDomesticOpt = affiliationDetailRepository.findByFiledNumber(firstAffiliate.getFiledNumber())
                    .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));

            List<RegisteredAffiliationsDTO> economicActivitiesList = findEconomicActivitiesDomestic(affiliationDomesticOpt);

            return CompanyInfoDTO.builder()
                    .idDocumentType(affiliationDomesticOpt.getIdentificationDocumentType())
                    .idDocumentNumber(affiliationDomesticOpt.getIdentificationDocumentNumber())
                    .businessName(firstAffiliate.getCompany())
                    .legalRepDocumentType(affiliationDomesticOpt.getIdentificationDocumentType())
                    .legalRepDocumentNumber(affiliationDomesticOpt.getIdentificationDocumentType())
                    .registeredEconomicActivities(economicActivitiesList)
                    .build();
        }
        return null;
    }

    @Override
    public String retirementEmployer(RetirementEmployerDTO request) {

        UserMain user = userPreRegisterRepository.findById(request.getIdUser())
                .orElseThrow(() -> new UserNotFoundInDataBase(USER_NOT_FOUND));

        MultipartFile file = castBase64ToMultipartfile(request.getBase64File(), request.getFileName());

        String folderId = createFolderAlfresco(user.getIdentification());

        saveDocument(file, folderId);

        List<Affiliate> registeredAffiliations = affiliationRepository.findByUserId(request.getIdUser());

        registeredAffiliations.forEach(affiliate -> {
            Optional<AffiliateMercantile> affiliateMercantileOpt = affiliateMercantileRepository.findByFiledNumber(affiliate.getFiledNumber());
            Optional<Affiliation> affiliateDetailOpt = affiliationDetailRepository.findByFiledNumber(affiliate.getFiledNumber());

            affiliateMercantileOpt.ifPresent(affiliateMercantile ->
                    saveAffiliationTermination(
                            affiliate.getIdAffiliate(),
                            affiliateMercantile.getId(),
                            null,
                            request.getReasonId()
                    )
            );

            affiliateDetailOpt.ifPresent(affiliateDetail ->
                    saveAffiliationTermination(
                            affiliate.getIdAffiliate(),
                            null,
                            affiliateDetail.getId(),
                            request.getReasonId()
                    )
            );
        });

        return RETIREMENT_SUCCESS;
    }

    private void saveAffiliationTermination(Long idAffiliate, Long idMercantile, Long idDetail, Long reasonId) {
        affiliationTerminationsRepository.save(
                AffiliationTerminations.builder()
                        .idAfiliation(idAffiliate)
                        .idAfiliationMercatil(idMercantile)
                        .idAfiliationDetal(idDetail)
                        .dateTermination(LocalDate.now())
                        .reasonTermination(RetirementReason.builder().id(reasonId).build())
                        .typeUpdate(RETIRO_DEFINITIVO)
                        .build()
        );
    }

    private MultipartFile castBase64ToMultipartfile(String base64String, String name) {
        return new Base64ToMultipartFile(base64String, name);
    }


    private String createFolderAlfresco(String numberIdentification) {

        List<Entries> entriesByUser = new ArrayList<>();
        String idFolder = null;

        try {

            List<Entries> entriesList = new ArrayList<>();
            Optional<ConsultFiles> optionalFiles = alfrescoService.getIdDocumentsFolder(properties.getFolderIdMercantile());

            if (optionalFiles.isPresent())
                entriesList = optionalFiles.get().getList().getEntries();

            if (!entriesList.isEmpty())
                entriesByUser = entriesList.stream().filter(entry -> entry.getEntry().getName().equals(numberIdentification)).toList();

            Optional<Entries> optionalEntries = entriesByUser.stream().findFirst();

            if (optionalEntries.isPresent()) {
                Entry entry = optionalEntries.get().getEntry();
                idFolder = entry.getId();
            } else {
                idFolder = alfrescoService.createFolder(properties.getRetirementFolder(), numberIdentification).getData().getEntry().getId();

            }

            return idFolder;

        } catch (Exception e) {
            throw new AffiliationError(e.getMessage());
        }
    }


    private String saveDocument(MultipartFile document, String idFolderAlfresco) {

        String idDocument = null;

        try {

            if (document.isEmpty()) {
                throw new AffiliationError("Error al cargar el documento, esta vacio!!");
            }

            String nameDocument = Objects.requireNonNull(document.getName()).substring(Objects.requireNonNull(document.getOriginalFilename()).lastIndexOf(".") + 1);

            if (!List.of("jpg", "pdf", "png").contains(nameDocument.toLowerCase()))
                throw new AffiliationError("Error al subir el documento. El formato del archivo no es válido. Por favor, adjunta el archivo en el formato correcto: JPG, PDF, PNG.");

            if ((document.getSize() / 1048576) > 6)
                throw new AffiliationError("Error al subir el documento. Verifica que el tamaño del archivo no supere los 6MB.");


            AlfrescoUploadRequest request = new AlfrescoUploadRequest(idFolderAlfresco, document.getOriginalFilename(), document);
            idDocument = alfrescoService.uploadFileAlfresco(request).getData().getEntry().getId();

            if (idDocument == null)
                throw new ErrorFindDocumentsAlfresco("Error guardando el documento en alfresco");

            return idDocument;

        } catch (IOException ex) {
            throw new AffiliationError("Error guardando el documento de la afiliacion");
        }

    }

    private List<RegisteredAffiliationsDTO> findEconomicActivitiesDomestic(Affiliation affiliation){
        List<RegisteredAffiliationsDTO> economicActivitiesList = new ArrayList<>();

        WorkCenter workCenter1 = workCenterService.getWorkCenterById(affiliation.getIdWorkCenter1());
        EconomicActivityDTO economicActivity1 = economicActivityService.getEconomicActivityByCode(workCenter1.getEconomicActivityCode());
        economicActivity1.setEconomicActivityCode(workCenter1.getEconomicActivityCode());
        RegisteredAffiliationsDTO registeredAffiliations1 = new RegisteredAffiliationsDTO();
        BeanUtils.copyProperties(economicActivity1, registeredAffiliations1);
        registeredAffiliations1.setTypeActivity(Boolean.TRUE);
        economicActivitiesList.add(registeredAffiliations1);

        WorkCenter workCenter2 = workCenterService.getWorkCenterById(affiliation.getIdWorkCenter2());
        EconomicActivityDTO economicActivity2 = economicActivityService.getEconomicActivityByCode(workCenter2.getEconomicActivityCode());
        economicActivity2.setEconomicActivityCode(workCenter2.getEconomicActivityCode());
        RegisteredAffiliationsDTO registeredAffiliations2 = new RegisteredAffiliationsDTO();
        BeanUtils.copyProperties(economicActivity2, registeredAffiliations2);
        registeredAffiliations2.setTypeActivity(Boolean.FALSE);
        economicActivitiesList.add(registeredAffiliations2);

        WorkCenter workCenter3 = workCenterService.getWorkCenterById(affiliation.getIdWorkCenter3());
        EconomicActivityDTO economicActivity3 = economicActivityService.getEconomicActivityByCode(workCenter3.getEconomicActivityCode());
        economicActivity3.setEconomicActivityCode(workCenter3.getEconomicActivityCode());
        RegisteredAffiliationsDTO registeredAffiliations3 = new RegisteredAffiliationsDTO();
        BeanUtils.copyProperties(economicActivity3, registeredAffiliations3);
        registeredAffiliations3.setTypeActivity(Boolean.FALSE);
        economicActivitiesList.add(registeredAffiliations3);

        WorkCenter workCenter4 = workCenterService.getWorkCenterById(affiliation.getIdWorkCenter4());
        EconomicActivityDTO economicActivity4 = economicActivityService.getEconomicActivityByCode(workCenter4.getEconomicActivityCode());
        economicActivity4.setEconomicActivityCode(workCenter4.getEconomicActivityCode());
        RegisteredAffiliationsDTO registeredAffiliations4 = new RegisteredAffiliationsDTO();
        BeanUtils.copyProperties(economicActivity4, registeredAffiliations4);
        registeredAffiliations4.setTypeActivity(Boolean.FALSE);
        economicActivitiesList.add(registeredAffiliations4);

        return economicActivitiesList;
    }

}
