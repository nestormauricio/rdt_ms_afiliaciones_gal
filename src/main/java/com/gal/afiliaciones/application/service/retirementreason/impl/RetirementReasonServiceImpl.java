package com.gal.afiliaciones.application.service.retirementreason.impl;

import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.retirementreason.RetirementReasonService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.alfresco.ErrorFindDocumentsAlfresco;
import com.gal.afiliaciones.config.ex.validationpreregister.AffiliateNotFound;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.AffiliationTerminations;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.RetirementReason;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.economicactivity.IEconomicActivityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.retirementreason.AffiliationTerminationsRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.retirementreason.RetirementReasonDao;
import com.gal.afiliaciones.infrastructure.dto.alfresco.AlfrescoUploadRequest;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ConsultFiles;
import com.gal.afiliaciones.infrastructure.dto.alfresco.Entries;
import com.gal.afiliaciones.infrastructure.dto.alfresco.Entry;
import com.gal.afiliaciones.infrastructure.dto.retirementreason.CompanyInfoDTO;
import com.gal.afiliaciones.infrastructure.dto.retirementreason.RegisteredAffiliationsDTO;
import com.gal.afiliaciones.infrastructure.dto.retirementreason.RetirementEmployerDTO;
import com.gal.afiliaciones.infrastructure.utils.Base64ToMultipartFile;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Service
@AllArgsConstructor
public class RetirementReasonServiceImpl implements RetirementReasonService {

    public static final String USER_NOT_FOUND = "User not found";
    public static final String RETIRO_DEFINITIVO = "Retiro definitivo";
    private final RetirementReasonDao dao;
    private final IUserPreRegisterRepository userPreRegisterRepository;
    private final AffiliateRepository affiliationRepository;
    private final AffiliateMercantileRepository affiliateMercantileRepository;
    private final IEconomicActivityRepository economicActivityRepository;
    private final AlfrescoService alfrescoService;
    private final CollectProperties properties;
    private final AffiliationTerminationsRepository affiliationTerminationsRepository;
    private final IAffiliationEmployerDomesticServiceIndependentRepository affiliationDetailRepository;

    @Override
    public List<RetirementReason> findAll() {
        return dao.getAllRetriementReason();
    }

    @Override
    public CompanyInfoDTO getCompanyInfo(Long idUser) {

        UserMain user = userPreRegisterRepository.findById(idUser)
                .orElseThrow(() -> new UserNotFoundInDataBase(USER_NOT_FOUND));

        List<Affiliate> registeredAffiliations = affiliationRepository.findByUserId(idUser);

        if (registeredAffiliations.isEmpty()) {
            throw new AffiliateNotFound("No afiliaciones encontradas para el usuario.");
        }

        Affiliate firstAffiliate = registeredAffiliations.get(0);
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
                .idDocumentType(firstAffiliate.getDocumentType())
                .idDocumentNumber(firstAffiliate.getDocumentNumber())
                .verificationDigit(verificationDigit)
                .businessName(firstAffiliate.getCompany())
                .legalRepDocumentType(user.getIdentificationType())
                .legalRepDocumentNumber(user.getIdentification())
                .registeredEconomicActivities(economicActivities)
                .build();
    }

    @Override
    public String retirementEmployer(RetirementEmployerDTO request) {

        UserMain user = userPreRegisterRepository.findById(request.getIdUser())
                .orElseThrow(() -> new UserNotFoundInDataBase(USER_NOT_FOUND));

        MultipartFile file = castBase64ToMultipartfile(request.getBase64File(), request.getFileName());

        String folderId = createFolderAlfresco(user.getIdentification());

        String idDocument = saveDocument(file, folderId);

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

        return idDocument != null ? "Realizado exitosamente" : "fallido";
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

}
