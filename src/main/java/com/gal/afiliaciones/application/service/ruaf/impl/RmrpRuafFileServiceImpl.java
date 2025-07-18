package com.gal.afiliaciones.application.service.ruaf.impl;

import com.gal.afiliaciones.application.service.ruaf.RmrpRuafFileService;
import com.gal.afiliaciones.application.service.ruaf.RuafFilesHelper;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.Occupation;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.OccupationRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdetail.AffiliationDetailRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.stagescollection.StagesCollectionRepository;
import com.gal.afiliaciones.infrastructure.utils.ByteArrayToMultipartFile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class RmrpRuafFileServiceImpl implements RmrpRuafFileService {

    private final AffiliateRepository affiliateRepository;
    private final AffiliationDependentRepository affiliationDependentRepository;
    private final AffiliateMercantileRepository affiliateMercantileRepository;
    private final OccupationRepository occupationRepository;
    private final StagesCollectionRepository stagesCollectionRepository;
    private final AffiliationDetailRepository affiliationDetailRepository;

    private static final DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final String ARL_CODE = "14-23";

    private final CollectProperties properties;
    private final RuafFilesHelper ruafFilesHelper;

    @Override
    public String generateRmrpFile() {
        String fileName = ruafFilesHelper.buildFileName();
        File file = new File(fileName);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            List<Affiliate> affiliations = affiliateRepository.findAllByAffiliationTypeNotIn(List.of("Empleador", "Empleador Servicio Doméstico"));
            writeFirstLine(out, affiliations.size());

            for (Affiliate affiliation : affiliations) {
                try {
                    if (affiliation.getFiledNumber() != null) {
                        Optional<AffiliationDependent> affiliationDependent = affiliationDependentRepository
                                .findByFiledNumber(affiliation.getFiledNumber());

                        if (affiliationDependent.isPresent()) {
                            out.write(generateAffiliationDependentData(affiliationDependent.get(), affiliation));
                        } else {
                            Optional<Affiliation> affiliationDetail = affiliationDetailRepository.findByFiledNumber(affiliation.getFiledNumber());
                            if (affiliationDetail.isPresent()) out.write(generateAffiliationDetailData(affiliationDetail.get(), affiliation));
                        }
                    }
                    out.write("\n".getBytes());
                } catch (Exception e) {
                    log.error("Error en la afiliación {}", affiliation.getFiledNumber());
                }
            }

            byte[] bytes = out.toByteArray();
            String idAlfresco = ruafFilesHelper.uploadAlfrescoFile(fileName, new ByteArrayToMultipartFile(bytes, fileName, fileName, "text/plain"),
                    properties.getFolderIdRuafRmrp());
            ruafFilesHelper.saveRuafFile(fileName, idAlfresco, true);
            out.flush();
        } catch (IOException e) {
            log.error("Error diciente {}", e.getMessage());
            log.error("Error al generar el archivo {}", fileName);
            ruafFilesHelper.saveRuafFile(fileName, null, false);
        }

        return ruafFilesHelper.buildFileName();
    }

    private void writeFirstLine(ByteArrayOutputStream outputStream, Integer size) throws IOException {
        outputStream.write(buildRegistersTypeOne(size));
        outputStream.write("\n".getBytes());
    }

    private byte[] buildRegistersTypeOne(Integer registersQuantity) {
        StringBuilder sb = new StringBuilder("1,014-23,");
        LocalDate firstDate = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).minusWeeks(1);
        LocalDate lastDate = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));

        return sb.append(firstDate).append(",")
                .append(lastDate).append(",")
                .append(registersQuantity).append(",")
                .append(ruafFilesHelper.buildFileName())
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
                buildStringSafe(ruafFilesHelper.buildName(affiliationDetail.getFirstName(), affiliationDetail.getSecondName(),
                        affiliationDetail.getSurname(), affiliationDetail.getSecondSurname())),
                buildStringSafe(null),
                buildStringSafe(occupation != null ? occupation.getCodeOccupation(): null),
                buildStringSafe(affiliationDetail.getIdDepartmentIndependentWorker()),
                buildStringSafe(affiliationDetail.getIdCityIndependentWorker()),
                validateStageCollectionByAffiliation(affiliate),
                buildStringSafe(affiliationDetail.getCodeContributantSubtype()),
                buildStringSafe(null)));
    }

    private String buildStringSafe(String str) {
        return str != null ? str.toUpperCase() : "";
    }

    private String buildStringSafe(Object obj) {
        return obj != null ? obj.toString().toUpperCase() : "";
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

}
