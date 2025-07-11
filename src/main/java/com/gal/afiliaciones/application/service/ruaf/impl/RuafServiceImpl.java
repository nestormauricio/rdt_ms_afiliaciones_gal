package com.gal.afiliaciones.application.service.ruaf.impl;

import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.novelty.CustomMultipartFile;
import com.gal.afiliaciones.application.service.ruaf.RuafService;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.Occupation;
import com.gal.afiliaciones.domain.model.noveltyruaf.RuafFiles;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.OccupationRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.domesticservicesaffiliation.DomesticServicesAffiliationRepositoryRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.ruaf.RuafFilesRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.stagescollection.StagesCollectionRepository;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ResponseUploadOrReplaceFilesDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuafServiceImpl implements RuafService {

    private final AffiliateRepository affiliateRepository;
    private final DomesticServicesAffiliationRepositoryRepository domesticServicesAffiliationRepository;
    private final RuafFilesRepository ruafFilesRepository;
    private final AffiliationDependentRepository affiliationDependentRepository;
    private final AffiliateMercantileRepository affiliateMercantileRepository;
    private final OccupationRepository occupationRepository;
    private final StagesCollectionRepository stagesCollectionRepository;

    private static final String INIT_FILENAME = "RUA";
    private static final String INFORMATION_SOURCE = "250";
    private static final String RMRP_FILE = "RMRP";
    private static final String ARL_CODE = "14-23";
    private static final String FILE_EXTENSION = ".txt";

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final AlfrescoService alfrescoService;
    private final CollectProperties properties;

    @Override
    public String generateFiles() {
        String fileName = buildFileName();
        try (FileOutputStream fileOutputStream = new FileOutputStream(buildFileName())) {
            List<Affiliate> affiliations = affiliateRepository.findAllByAffiliationTypeNotIn(List.of("Empleador", "Empleador Servicio Doméstico"));
            fileOutputStream.write(buildRegistersTypeOne(affiliations.size()));
            fileOutputStream.write("\n".getBytes());

            affiliations.forEach(affiliation -> {
                try {
                    Optional<AffiliationDependent> affiliationDependent = affiliationDependentRepository.findByFiledNumber(affiliation.getFiledNumber());

                    if (affiliation.getFiledNumber() != null) {
                        if (affiliationDependent.isPresent()) {
                            fileOutputStream.write(generateAffiliationDependentData(affiliationDependent.get(), affiliation));
                        } else {
                            List<Affiliation> affiliationsDetails = domesticServicesAffiliationRepository.findByFiledNumber(affiliation.getFiledNumber());

                        for  (Affiliation affiliationDetail : affiliationsDetails) {
                                fileOutputStream.write(generateAffiliationDetailData(affiliationDetail, affiliation));
                            }
                        }
                    }
                    fileOutputStream.write("\n".getBytes());
                } catch (IOException e) {
                    ruafFilesRepository.save(RuafFiles.builder()
                            .fileName(fileName)
                            .isSuccessful(false)
                            .build());
                    log.error(e.getMessage());
                }
            });

            ruafFilesRepository.save(RuafFiles.builder()
                    .fileName(fileName)
                    .idAlfresco(uploadAlfrescoFile(fileName, new File(fileName), properties.getFolderIdRuafRmrp()))
                    .isSuccessful(true)
                    .build());
        } catch (IOException e) {
            ruafFilesRepository.save(RuafFiles.builder()
                    .fileName(fileName)
                    .isSuccessful(false)
                    .build());
            log.error(e.getMessage());
        }

        return buildFileName();
    }

    public String buildFileName() {
        return INIT_FILENAME + INFORMATION_SOURCE + RMRP_FILE
            + formatter.format(LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.FRIDAY))) + "NI000860011153CO0014-23.txt";
    }

    private byte[] buildRegistersTypeOne(Integer registersQuantity) {
        StringBuilder sb = new StringBuilder("1,014-23,");
        LocalDate firstDate = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).minusWeeks(1);
        LocalDate lastDate = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));

        return sb.append(firstDate).append(",")
                .append(lastDate).append(",")
                .append(registersQuantity).append(",")
                .append(buildFileName())
                .toString().getBytes();
    }

    private byte[] buildRegistersTypeTwo(List<String> fields) {
        return ("2," + String.join(",", fields)).getBytes();
    }

    private byte[] generateAffiliationDependentData(AffiliationDependent affiliationDependent, Affiliate affiliate) {
        AffiliateMercantile affiliateMercantile = affiliateMercantileRepository.findFirstByNumberIdentification(affiliate.getNitCompany()).orElse(null);
        Occupation occupation = occupationRepository.findById(affiliationDependent.getIdOccupation()).orElse(null);

        return buildRegistersTypeTwo(List.of(buildStringSafe(affiliationDependent.getIdentificationDocumentType()),
                buildStringSafe(affiliationDependent.getIdentificationDocumentNumber()),
                buildStringSafe(affiliationDependent.getGender()),
                buildStringSafe(affiliationDependent.getDateOfBirth()),
                buildStringSafe(affiliationDependent.getSurname()),
                buildStringSafe(affiliationDependent.getSecondSurname()),
                buildStringSafe(affiliationDependent.getFirstName()),
                buildStringSafe(affiliationDependent.getSecondName()),
                formatter2.format(affiliate.getAffiliationDate()),
                ARL_CODE,
                buildStringSafe(affiliationDependent.getCodeContributantType()),
                buildStringSafe(affiliationDependent.getEconomicActivityCode()),
                buildStringSafe(affiliateMercantile != null ? affiliateMercantile.getTypeDocumentIdentification() : ""),
                buildStringSafe(affiliateMercantile != null ? affiliateMercantile.getNumberIdentification() : null),
                buildStringSafe(affiliateMercantile != null ? affiliateMercantile.getDigitVerificationDV() : null),
                buildStringSafe(affiliateMercantile != null ? affiliateMercantile.getBusinessName() : null),
                buildStringSafe(affiliateMercantile != null ? validateRealWorkers(affiliateMercantile) : null),
                buildStringSafe(occupation != null ? occupation.getCodeOccupation(): null),
                buildStringSafe(affiliationDependent.getIdDepartment()),
                buildStringSafe(affiliationDependent.getIdCity()),
                validateStageCollectionByAffiliation(affiliate),
                buildStringSafe(affiliationDependent.getCodeContributantSubtype()),
                buildStringSafe(affiliationDependent.getIdWorkModality())));
    }

    private byte[] generateAffiliationDetailData(Affiliation affiliationDetail, Affiliate affiliate) {
        Occupation occupation = occupationRepository.findByNameOccupation(affiliationDetail.getOccupation().toUpperCase()).orElse(null);

        return buildRegistersTypeTwo(List.of(buildStringSafe(affiliationDetail.getIdentificationDocumentType()),
                buildStringSafe(affiliationDetail.getIdentificationDocumentNumber()),
                buildStringSafe(affiliationDetail.getGender()),
                buildStringSafe(affiliationDetail.getDateOfBirth()),
                buildStringSafe(affiliationDetail.getSurname()),
                buildStringSafe(affiliationDetail.getSecondName()),
                buildStringSafe(affiliationDetail.getFirstName()),
                buildStringSafe(affiliationDetail.getSecondSurname()),
                formatter2.format(affiliate.getAffiliationDate()),
                ARL_CODE,
                buildStringSafe(affiliationDetail.getCodeContributantType()),
                buildStringSafe(affiliationDetail.getCodeMainEconomicActivity()),
                buildStringSafe(affiliationDetail.getIdentificationDocumentType()),
                buildStringSafe(affiliationDetail.getIdentificationDocumentNumber()),
                buildStringSafe(null),
                buildStringSafe(buildName(affiliationDetail.getFirstName(), affiliationDetail.getSecondName(), affiliationDetail.getSurname(), affiliationDetail.getSecondSurname())),
                buildStringSafe(null),
                buildStringSafe(occupation != null ? occupation.getCodeOccupation(): null),
                buildStringSafe(affiliationDetail.getIdDepartmentIndependentWorker()),
                buildStringSafe(affiliationDetail.getIdCityIndependentWorker()),
                validateStageCollectionByAffiliation(affiliate),
                buildStringSafe(affiliationDetail.getCodeContributantSubtype()),
                buildStringSafe(null)));
    }

    private String buildStringSafe(String str) {
        return str != null ? str : "";
    }

    private String buildStringSafe(Object obj) {
        return obj != null ? obj.toString() : "";
    }

    private String validateRealWorkers(AffiliateMercantile affiliateMercantile) {
        return affiliateMercantile.getRealNumberWorkers() != null && affiliateMercantile.getRealNumberWorkers() >= 200 ? "A" : "B";
    }

    private String validateStageCollectionByAffiliation(Affiliate affiliate) {
        return stagesCollectionRepository
                .findByContributorIdentificationTypeAndContributorIdentificationNumber(affiliate.getDocumentType(), affiliate.getDocumentNumber())
                .stream()
                .anyMatch(stageCollection -> stageCollection.getDaysOfDelay() > 0) ? "2" : "1";
    }

    private String buildName(String firstName, String secondName, String lastName, String secondLastName) {
        return firstName
                .concat(secondName != null && !secondName.isEmpty() ? " " + secondName : "")
                .concat(lastName != null && !lastName.isEmpty() ? " " + lastName : "")
                .concat(secondLastName != null && !secondLastName.isEmpty() ? " " + secondLastName : "");
    }

    @Override
    public String uploadAlfrescoFile(String fileName, File file, String idFolderAlfresco) throws IOException {
        MultipartFile multipartFile = new CustomMultipartFile(file, "text/plain");
        List<MultipartFile> documentList = new ArrayList<>();
        documentList.add(multipartFile);
        ResponseUploadOrReplaceFilesDTO responseAlfresco = alfrescoService
                .uploadOrReplaceFiles(idFolderAlfresco,
                        fileName.replace(FILE_EXTENSION, ""), documentList);
        return responseAlfresco.getDocuments().get(0).getDocumentId();
    }

}
