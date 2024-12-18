package com.gal.afiliaciones.application.service.consultationform.impl;

import com.gal.afiliaciones.application.service.consultationform.ConsultEmployerInfo;
import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.domain.model.HistoryOptions;
import com.gal.afiliaciones.domain.model.Policy;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.*;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.WorkerRetirementRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.conciliationbilling.BillingCollectionConciliationRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.economicactivity.IEconomicActivityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.policy.BillingRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.policy.PolicyRepository;
import com.gal.afiliaciones.infrastructure.dto.consultationform.AffiliationInformationDTO;
import com.gal.afiliaciones.infrastructure.dto.consultationform.PolicyDTO;
import com.gal.afiliaciones.infrastructure.dto.retirementreason.RegisteredAffiliationsDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ConsultEmployerInfoImpl implements ConsultEmployerInfo {


    private final AffiliateRepository affiliateRepository;
    private final IUserPreRegisterRepository userPreRegisterRepository;
    private final DepartmentRepository departmentRepository;
    private final MunicipalityRepository municipalityRepository;
    private final AffiliateMercantileRepository affiliateMercantileRepository;
    private final AffiliationDependentRepository affiliationDependentRepository;
    private final IAffiliationEmployerDomesticServiceIndependentRepository affiliationRepository;
    private final IEconomicActivityRepository economicActivityRepository;

    private final HistoryOptionsRepository historyOptionsRepository;

    private final PolicyRepository policyRepository;
    private final BillingRepository billingRepository;
    private final BillingCollectionConciliationRepository billingCollectionConciliationRepository;
    private final WorkerRetirementRepository workerRetirementRepository;

    @Override
    public List<PolicyDTO> getPolicyInfo(String typeIdentification, String identification) {

        List<Affiliate> affiliates = affiliateRepository.findAllByDocumentTypeAndDocumentNumber(typeIdentification, identification);

        return affiliates.stream().map(
                affiliate -> {
                    Policy policy = policyRepository.findById(affiliate.getIdPolicy()).orElseThrow(
                            () -> new RuntimeException(Constant.POLICY_NOT_FOUND));

                    String retirmentDate = affiliate.getRetirementDate() != null ? affiliate.getRetirementDate().toString() : "N/A";

                    String validity = affiliate.getNoveltyType().equals(Constant.NOVELTY_TYPE_RETIREMENT)
                            ? "No"
                            : "Sí";

                    return PolicyDTO.builder()
                            .policyNumber(policy.getCode())
                            .validity(validity)
                            .bonding(affiliate.getAffiliationType())
                            .validityFrom(policy.getEffectiveDateFrom())
                            .validityTo(policy.getEffectiveDateTo())
                            .policyEndDate(retirmentDate)
                            .build();
                }
        ).toList();

    }

    @Override
    public List<RegisteredAffiliationsDTO> getEconomyActivities(String typeIdentification, String identification ) {

        List<Affiliate> affiliates = affiliateRepository.findAllByDocumentTypeAndDocumentNumber(typeIdentification, identification);

        List<RegisteredAffiliationsDTO> economyACtivities = null;

        if (!affiliates.isEmpty()) {
            Affiliate affiliate = affiliates.get(0);

            if (affiliate.getAffiliationSubType().equals(Constant.SUBTYPE_AFFILLATE_EMPLOYER_MERCANTILE)) {

                AffiliateMercantile affiliateMercantile = affiliateMercantileRepository.findByFiledNumber(
                        affiliate.getFiledNumber()).orElseThrow(
                        () -> new RuntimeException(Constant.AFFILIATE_NOT_FOUND));

                List<Long> activityIds = Stream.of(
                                affiliateMercantile.getActivityEconomicPrimary(),
                                affiliateMercantile.getActivityEconomicSecondaryOne(),
                                affiliateMercantile.getActivityEconomicSecondaryTwo(),
                                affiliateMercantile.getActivityEconomicSecondaryThree(),
                                affiliateMercantile.getActivityEconomicSecondaryFour()
                        )
                        .filter(Objects::nonNull)
                        .toList();


                economyACtivities = economicActivityRepository.findEconomicActivities(activityIds).stream().map(
                        economicActivity -> {
                            boolean activityType = Boolean.FALSE;
                            if (affiliateMercantile.getActivityEconomicPrimary().equals(economicActivity.getId())) {
                                activityType = Boolean.TRUE;
                            }

                            return RegisteredAffiliationsDTO.builder()
                                    .classRisk(economicActivity.getClassRisk())
                                    .codeCIIU(economicActivity.getCodeCIIU())
                                    .additionalCode(economicActivity.getAdditionalCode())
                                    .description(economicActivity.getDescription())
                                    .economicActivityCode(economicActivity.getClassRisk()
                                            + economicActivity.getCodeCIIU() +
                                            economicActivity.getAdditionalCode())
                                    .typeActivity(activityType)
                                    .build();
                        }).toList();
            }
        }
        return economyACtivities;
    }

    @Override
    public List<HistoryOptions> getHistoryOptions() {
        return historyOptionsRepository.findAll();
    }

    @Override
    public AffiliationInformationDTO getAffiliationInfoEmployeer(String filedNumber) {

        Affiliate affiliate = affiliateRepository.findByFiledNumber(filedNumber).orElseThrow(
                () -> new AffiliateNotFoundException(Constant.AFFILIATE_NOT_FOUND));

        if(Constant.SUBTYPE_AFFILLATE_EMPLOYER_MERCANTILE.equals(affiliate.getAffiliationSubType())) {

            AffiliateMercantile affiliateMercantile = affiliateMercantileRepository.findByFiledNumber(filedNumber).orElseThrow(
                    () -> new AffiliateNotFoundException(Constant.AFFILIATE_NOT_FOUND));

            UserMain representantLegal = userPreRegisterRepository.findByIdentificationTypeAndIdentification(
                            affiliateMercantile.getTypeDocumentPersonResponsible(),
                            affiliateMercantile.getNumberDocumentPersonResponsible())
                    .orElseThrow(() -> new UserNotFoundInDataBase("User not Found"));

            String economicActivity = getEconomicActivity((affiliateMercantile.getActivityEconomicPrimary()));

            return AffiliationInformationDTO.builder()
                    .documentType(affiliateMercantile.getTypeDocumentIdentification())
                    .documentNumber(affiliateMercantile.getNumberIdentification())
                    .firstName(representantLegal.getFirstName())
                    .middleName(representantLegal.getSecondName())
                    .firstLastName(representantLegal.getSurname())
                    .secondLastName(representantLegal.getSecondSurname())
                    .birthDate(representantLegal.getDateBirth())
                    .gender(representantLegal.getSex())
                    .nationality(representantLegal.getNationality())
                    .afp(affiliateMercantile.getAfp())
                    .eps(affiliateMercantile.getEps())
                    .affiliationDate(affiliateMercantile.getDateCreateAffiliate())
                    .companyName(affiliateMercantile.getBusinessName())
                    .workerType(affiliateMercantile.getTypeAffiliation())
                    .economicActivity(economicActivity)
                    .branchOffice("Bogota")
                    .build();

        }else{

            Affiliation affiliation = affiliationRepository.findByFiledNumber(filedNumber).orElseThrow(
                    () -> new AffiliateNotFoundException(Constant.AFFILIATE_NOT_FOUND));


            String economicActivity = getEconomicActivity(Long.valueOf(affiliation.getCodeMainEconomicActivity()));


            return AffiliationInformationDTO.builder()
                    .documentType(affiliation.getIdentificationDocumentType())
                    .documentNumber(affiliation.getIdentificationDocumentNumber())
                    .firstName(affiliation.getFirstName())
                    .middleName(affiliation.getSecondName())
                    .firstLastName(affiliation.getSurname())
                    .secondLastName(affiliation.getSecondSurname())
                    .birthDate(affiliation.getDateOfBirth())
                    .gender(affiliation.getGender())
                    .nationality(affiliation.getNationality())
                    .afp(affiliation.getPensionFundAdministrator())
                    .eps(affiliation.getHealthPromotingEntity())
                    .affiliationDate(LocalDate.from(affiliate.getAffiliationDate()))
                    .companyName(affiliation.getCompanyName())
                    .workerType(affiliation.getTypeAffiliation())
                    .economicActivity(economicActivity)
                    .branchOffice("Bogota")
                    .build();


        }
    }


    private String getEconomicActivity(Long economicActivityId) {
        return economicActivityRepository.findById(economicActivityId)
                .map(economicActivity -> formatEconomicActivity(economicActivity))
                .orElseGet(() -> economicActivityRepository.findByCodeCIIU(String.valueOf(economicActivityId))
                        .map(economicActivity -> formatEconomicActivity(economicActivity))
                        .orElse("N/A"));
    }

    private String formatEconomicActivity(EconomicActivity economicActivity) {
        return String.format("%s%s%s%s",
                economicActivity.getClassRisk(),
                economicActivity.getCodeCIIU(),
                economicActivity.getAdditionalCode(),
                economicActivity.getDescription());
    }

}
