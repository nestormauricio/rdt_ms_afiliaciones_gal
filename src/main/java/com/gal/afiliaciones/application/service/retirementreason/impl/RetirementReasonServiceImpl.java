package com.gal.afiliaciones.application.service.retirementreason.impl;

import com.gal.afiliaciones.application.service.retirementreason.RetirementReasonService;
import com.gal.afiliaciones.config.ex.validationpreregister.AffiliateNotFound;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.RetirementReason;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.economicactivity.IEconomicActivityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.retirementreason.RetirementReasonDao;
import com.gal.afiliaciones.infrastructure.dto.retirementreason.CompanyInfoDTO;
import com.gal.afiliaciones.infrastructure.dto.retirementreason.RegisteredAffiliationsDTO;
import com.gal.afiliaciones.infrastructure.dto.retirementreason.RetirementEmployerDTO;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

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
    private final RetirementReasonDao dao;
    private final IUserPreRegisterRepository userPreRegisterRepository;
    private final AffiliateRepository affiliationRepository;
    private final AffiliateMercantileRepository affiliateMercantileRepository;
    private final IEconomicActivityRepository economicActivityRepository;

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
                            .collect(Collectors.toList());

                    return economicActivityRepository.findEconomicActivities(activityIds).stream().map(
                            economicActivity -> {
                                boolean activityType = Boolean.FALSE;
                                if (affiliateMercantile.getActivityEconomicPrimary().equals(economicActivity.getId())) {
                                    activityType =  Boolean.TRUE;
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
                .collect(Collectors.toList());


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
    public String retirementEmployer(RetirementEmployerDTO retirementEmployerDTO) {
        return "";
    }
}
