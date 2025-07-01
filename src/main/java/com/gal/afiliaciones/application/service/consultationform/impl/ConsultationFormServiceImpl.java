package com.gal.afiliaciones.application.service.consultationform.impl;

import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.AffiliationEmployerDomesticServiceIndependentService;
import com.gal.afiliaciones.application.service.consultationform.ConsultationFormService;
import com.gal.afiliaciones.config.ex.Error.Type;
import com.gal.afiliaciones.config.ex.PolicyException;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationNotFoundError;
import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.config.ex.validationpreregister.AffiliateNotFound;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.Billing;
import com.gal.afiliaciones.domain.model.BillingCollectionConciliation;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.domain.model.Occupation;
import com.gal.afiliaciones.domain.model.Policy;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateActivityEconomic;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.domain.model.Retirement;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.DataDocumentAffiliate;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.OccupationRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.policy.PolicyRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.retirement.RetirementRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.conciliationbilling.BillingCollectionConciliationRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.policy.BillingRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dto.consultationform.*;
import com.gal.afiliaciones.infrastructure.dto.consultationform.infoworker.ContractsJobRelatedDTO;
import com.gal.afiliaciones.infrastructure.dto.consultationform.infoworker.HistoryAffiliationsWithdrawalsHistoryDTO;
import com.gal.afiliaciones.infrastructure.dto.consultationform.infoworker.HistoryJobRelatedDTO;
import com.gal.afiliaciones.infrastructure.dto.consultationform.infoworker.UpdatesWorkerHistoryDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConsultationFormServiceImpl implements ConsultationFormService {

    private final AffiliateRepository affiliateRepository;
    private final IUserPreRegisterRepository userPreRegisterRepository;
    private final AffiliateMercantileRepository affiliateMercantileRepository;
    private final AffiliationDependentRepository affiliationDependentRepository;
    private final IAffiliationEmployerDomesticServiceIndependentRepository affiliationRepository;
    private final AffiliationEmployerDomesticServiceIndependentService affiliationEmployerDomesticServiceIndependentService;
    private final GenericWebClient genericWebClient;

    private final BillingRepository billingRepository;
    private final BillingCollectionConciliationRepository billingCollectionConciliationRepository;
    private final RetirementRepository retirementRepository;

    private final OccupationRepository occupationRepository;
    private final PolicyRepository policyRepository;

    private static final String PORTAL_CHANNEL = "Portal";

    @Override
    public InfoConsultDTO getInfo(String typeIdentification, String identification) {

        List<Affiliate> affiliates;
        if (!typeIdentification.equals(Constant.NI)) {
            affiliates = affiliateRepository.findAllByDocumentTypeAndDocumentNumber(typeIdentification, identification);
        } else {
            Specification<Affiliate> spc = AffiliateSpecification.findByNit(identification);
            affiliates = affiliateRepository.findAll(spc);
        }

        if (affiliates.isEmpty()) {
            throw new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND);
        }

        Affiliate affiliate = affiliates.get(0);

        if (affiliate.getAffiliationType().equals(Constant.TYPE_AFFILLATE_INDEPENDENT)) {
            //independiente - details
            Affiliation affiliation = affiliationRepository.findByFiledNumber(affiliate.getFiledNumber())
                    .orElseThrow(() -> new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND));

            return buildWorkerInfoDTO(affiliate, affiliation);

        } else if (affiliate.getAffiliationSubType().contains(Constant.AFFILIATION_SUBTYPE_DOMESTIC_SERVICES)) {
            //servicios domesticos
            Affiliation affiliation = affiliationRepository.findByFiledNumber(affiliate.getFiledNumber())
                    .orElseThrow(() -> new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND));

            String legalRepresentativeName = Stream.of(
                            affiliation.getLegalRepFirstName(),
                            affiliation.getLegalRepSecondName(),
                            affiliation.getLegalRepSurname(),
                            affiliation.getLegalRepSecondSurname()
                    )
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining(" "));

            EmployerInfoParams params = EmployerInfoParams.builder()
                    .identificationNumber(affiliation.getIdentificationDocumentNumber())
                    .verificationDigit(String.valueOf(affiliation.getDv()))
                    .economicActivity(affiliation.getEconomicActivity()
                            .stream()
                            .filter(AffiliateActivityEconomic::getIsPrimary)
                            .map(AffiliateActivityEconomic::getActivityEconomic)
                            .map(EconomicActivity::getEconomicActivityCode)
                            .findFirst()
                            .orElse(""))
                    .department(affiliation.getDepartment())
                    .city(affiliation.getCityMunicipality())
                    .address(affiliation.getAddress())
                    .phone1(affiliation.getPhone1())
                    .phone2(affiliation.getPhone2())
                    .email(affiliation.getEmail())
                    .documentTypeLegalRep(affiliate.getDocumentType())
                    .identificationNumberLegalRep(affiliate.getDocumentNumber())
                    .legalRepresentativeName(legalRepresentativeName)
                    .nature(affiliation.getNameLegalNatureEmployer())
                    .typeInfo("Empleador")
                    .build();

            return buildEmployerInfoDTO(affiliate, params);

        } else if (affiliate.getAffiliationSubType().contains(Constant.SUBTYPE_AFFILLATE_EMPLOYER_MERCANTILE)) {
            //empleador Mercantil
            log.info("Iniciando consulta a affiliateMercantileRepository...");
            AffiliateMercantile mercantile = affiliateMercantileRepository.findByFiledNumber(affiliate.getFiledNumber())
                    .orElseThrow(() -> new AffiliateNotFoundException(Constant.AFFILIATE_NOT_FOUND));
            log.info("Consulta completada con éxito.");

            UserMain representantLegal = userPreRegisterRepository.findByIdentificationTypeAndIdentification(
                            mercantile.getTypeDocumentPersonResponsible(),
                            mercantile.getNumberDocumentPersonResponsible())
                    .orElseThrow(() -> new UserNotFoundInDataBase("User not Found"));


            String legalRepresentativeName = Stream.of(
                            representantLegal.getFirstName(),
                            representantLegal.getSecondName(),
                            representantLegal.getSurname(),
                            representantLegal.getSecondSurname()
                    )
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining(" "));


            EmployerInfoParams params = EmployerInfoParams.builder()
                    .identificationNumber(mercantile.getNumberIdentification())
                    .verificationDigit(String.valueOf(mercantile.getDigitVerificationDV()))
                    .economicActivity(String.valueOf(
                            mercantile.getEconomicActivity()
                                    .stream()
                                    .filter(AffiliateActivityEconomic::getIsPrimary)
                                    .map(activity -> activity.getActivityEconomic().getId())
                                    .findFirst()
                                    .orElse(null)))
                    .department(mercantile.getDepartment())
                    .city(mercantile.getCityMunicipality())
                    .address(mercantile.getAddress())
                    .phone1(mercantile.getPhoneOne())
                    .phone2(mercantile.getPhoneTwo())
                    .email(mercantile.getEmail())
                    .documentTypeLegalRep(mercantile.getTypeDocumentPersonResponsible())
                    .identificationNumberLegalRep(mercantile.getNumberDocumentPersonResponsible())
                    .legalRepresentativeName(legalRepresentativeName)
                    .nature(mercantile.getLegalStatus())
                    .typeInfo("Empleador")
                    .build();


            return buildEmployerInfoDTO(affiliate, params);


        } else {
            //dependiente
            AffiliationDependent worker = affiliationDependentRepository.findByFiledNumber(affiliate.getFiledNumber())
                    .orElseThrow(() -> new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND));

            return  buildWorkerDependentInfoDTO(affiliate, worker);
        }
    }


    private InfoConsultDTO buildEmployerInfoDTO(Affiliate affiliate, EmployerInfoParams params) {

        Long totalEmployees = affiliateRepository.countByNitCompany(affiliate.getNitCompany());

        Long employeesIndependentActive = affiliateRepository.countAffiliationEmployees(
                affiliate.getNitCompany(), Constant.AFFILIATION_STATUS_ACTIVE, Constant.TYPE_AFFILLATE_INDEPENDENT);

        Long employeesDependentActive = affiliateRepository.countAffiliationEmployees(
                affiliate.getNitCompany(), Constant.AFFILIATION_STATUS_ACTIVE, Constant.TYPE_AFFILLATE_DEPENDENT);

        Long employeesInactive = affiliateRepository.countAffiliationEmployees(
                affiliate.getNitCompany(), Constant.AFFILIATION_STATUS_INACTIVE, Constant.TYPE_AFFILLATE_DEPENDENT);

        return EmployerInfoDTO.builder()
                .documentType(Constant.NI)
                .employerIdentificationNumber(params.getIdentificationNumber())
                .verificationDigit(params.getVerificationDigit() != null ? params.getVerificationDigit() : null)
                .companyName(affiliate.getCompany())
                .affiliationDate(Optional.ofNullable(affiliate.getAffiliationDate()).map(Object::toString).orElse(null))
                .coverageDate(Optional.ofNullable(affiliate.getCoverageStartDate()).map(Object::toString).orElse(null))
                .economicActivity(params.getEconomicActivity())
                .department(params.getDepartment())
                .city(params.getCity())
                .fullAddress(params.getAddress())
                .phoneNumber1(params.getPhone1())
                .phoneNumber2(params.getPhone2())
                .email(params.getEmail())
                .legalRepresentativeDocumentType(params.getDocumentTypeLegalRep())
                .legalRepresentativeIdentificationNumber(params.getIdentificationNumberLegalRep())
                .legalRepresentativeName(params.getLegalRepresentativeName())
                .activeDependentEmployees(employeesDependentActive)
                .activeIndependentEmployees(employeesIndependentActive)
                .totalActiveEmployees(employeesDependentActive.intValue() + employeesIndependentActive.intValue())
                .totalInactiveEmployees(employeesInactive.intValue())
                .totalEmployees(totalEmployees - 1L)
                .nature(params.getNature())
                .isActive(Constant.AFFILIATION_STATUS_ACTIVE.equals(affiliate.getAffiliationStatus()))
                .typeInfo(params.getTypeInfo())
                .filedNumber(affiliate.getFiledNumber())
                .build();
    }


    private WorkerBasicInfoDTO buildWorkerInfoDTO(Affiliate affiliate, Affiliation worker) {

        String typeAffilition =
                affiliate.getAffiliationType().equals(Constant.AFFILIATION_SUBTYPE_DOMESTIC_SERVICES)
                        ? Constant.TYPE_AFFILLATE_EMPLOYER
                        : Constant.EMPLOYEE;

        return WorkerBasicInfoDTO.builder()
                .documentType(worker.getIdentificationDocumentType())
                .documentNumber(worker.getIdentificationDocumentNumber())
                .isActive(Constant.AFFILIATION_STATUS_ACTIVE.equals(affiliate.getAffiliationStatus()))
                .firstName(worker.getFirstName())
                .middleName(worker.getSecondName())
                .lastName(worker.getSurname())
                .secondLastName(worker.getSecondSurname())
                .birthDate(worker.getDateOfBirth())
                .gender(worker.getGender())
                .departmentOfResidence(worker.getDepartment())
                .cityOfResidence(worker.getCityMunicipality())
                .fullAddress(worker.getAddress())
                .healthProvider(worker.getHealthPromotingEntity())
                .pensionFund(worker.getPensionFundAdministrator())
                .phoneNumber1(worker.getPhone1())
                .phoneNumber2(worker.getPhone2())
                .email(worker.getEmail())
                .typeInfo(typeAffilition)
                .affiliateNumber(affiliate.getFiledNumber())
                .build();
    }

    private WorkerBasicInfoDTO buildWorkerDependentInfoDTO(Affiliate affiliate, AffiliationDependent worker) {

        return WorkerBasicInfoDTO.builder()
                .documentType(worker.getIdentificationDocumentType())
                .documentNumber(worker.getIdentificationDocumentNumber())
                .isActive(Constant.AFFILIATION_STATUS_ACTIVE.equals(affiliate.getAffiliationStatus()))
                .firstName(worker.getFirstName())
                .middleName(worker.getSecondName())
                .lastName(worker.getSurname())
                .secondLastName(worker.getSecondSurname())
                .birthDate(worker.getDateOfBirth())
                .gender(worker.getGender())
                .departmentOfResidence(worker.getIdDepartment())
                .cityOfResidence(worker.getIdCity())
                .fullAddress(worker.getAddress())
                .healthProvider(worker.getHealthPromotingEntity())
                .pensionFund(worker.getPensionFundAdministrator())
                .phoneNumber1(worker.getPhone1())
                .phoneNumber2(worker.getPhone2())
                .email(worker.getEmail())
                .typeInfo(Constant.EMPLOYEE)
                .affiliateNumber(affiliate.getFiledNumber())
                .build();
    }


    @Override
    public List<JobRelationShipDTO> getJobRelatedInfo(String typeIdentification, String identification) {

        List<JobRelationShipDTO> response = new ArrayList<>();
        List<Affiliate> affiliates = affiliateRepository.findAllByDocumentTypeAndDocumentNumber(typeIdentification, identification);

        affiliates.forEach(
                affiliate -> {

                    String paymentStatus = getPaymentStatus(affiliate);

                    response.add(JobRelationShipDTO.builder()
                            .documentNumber(affiliate.getDocumentNumber())
                            .employerName(affiliate.getCompany())
                            .typeOfLinkage(affiliate.getAffiliationSubType())
                            .linkDate(LocalDate.from(affiliate.getAffiliationDate()))
                            .coverageStartDate(affiliate.getCoverageStartDate())
                            .retirementDate(affiliate.getRetirementDate())
                            .affiliationStatus(affiliate.getAffiliationStatus())
                            .paymentStatus(paymentStatus)
                            .filedNumber(affiliate.getFiledNumber())
                            .build());

                }
        );

        if (response.isEmpty())
            throw new AffiliateNotFound("No affiliation or data found for the given identification.");

        return response;
    }

    private String getPaymentStatus(Affiliate affiliate) {
        BillingCollectionConciliation billingCollectionConciliation = new BillingCollectionConciliation();
        Billing billing = getLastBillingByPaymentPeriod(affiliate.getDocumentNumber());

        if (billing != null) {
            billingCollectionConciliation =
                    billingCollectionConciliationRepository.findByBillingId(billing.getId())
                            .orElse(null);
        }

        return (billing == null || billingCollectionConciliation == null ||
                !billingCollectionConciliation.getStatus().equals(Constant.CONCILIATION_NOT_COLLECTED))
                ? "No Pago"
                : "Con pago";
    }

    private Billing getLastBillingByPaymentPeriod(String contributorId) {
        List<Billing> billings = billingRepository.findByContributorId(contributorId);
        return billings.stream()
                .sorted((b1, b2) -> b2.getPaymentPeriod().compareTo(b1.getPaymentPeriod()))
                .findFirst()
                .orElse(null);
    }


    @Override
    public List<HistoryAffiliationsWithdrawalsDTO> getHistoryAffiliationsWithdrawals(String typeIdentification, String identification) {

        List<Affiliate> affiliates = affiliateRepository.findAllByDocumentTypeAndDocumentNumber(typeIdentification, identification);

        return affiliates.stream()
                .map(affiliate -> {

                    String updateDate = getUpdateDate(affiliate);

                    return HistoryAffiliationsWithdrawalsDTO.builder()
                            .channel(PORTAL_CHANNEL)
                            .updateDate(updateDate)
                            .affiliationWithdrawal(affiliate.getNoveltyType())
                            .employerDocumentNumber(affiliate.getNitCompany())
                            .employerName(affiliate.getCompany())
                            .typeOfLinkage(affiliate.getAffiliationType())
                            .affiliationStatus(affiliate.getAffiliationStatus())
                            .filedNumber(affiliate.getFiledNumber())
                            .build();
                })
                .toList();
    }

    @Override
    public HistoryJobRelatedDTO getHistoryJobRelated(String filedNumber) {
        Affiliate affiliate = affiliateRepository.findByFiledNumber(filedNumber)
                .orElseThrow(() -> new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND));

        String paymentStatus = getPaymentStatus(affiliate);

        if(affiliate.getAffiliationType().equals(Constant.TYPE_AFFILLATE_DEPENDENT)) {

            AffiliationDependent affiliationDependent = affiliationDependentRepository.findByFiledNumber(filedNumber)
                    .orElseThrow(() -> new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND));

            return HistoryJobRelatedDTO.builder()
                    .affiliationStatus(affiliate.getAffiliationStatus())
                    .typeOfLinkage(affiliate.getAffiliationSubType())
                    .linkDate(LocalDate.from(affiliate.getAffiliationDate()))
                    .lastCoverageDate(String.valueOf(affiliate.getCoverageStartDate()))
                    .retirementDate(affiliate.getRetirementDate() != null ? affiliate.getRetirementDate().toString() : "NA")
                    .economicActivity(affiliationDependent.getEconomicActivityCode()!=null ? affiliationDependent.getEconomicActivityCode() : "NA")
                    .riskLevel(affiliationDependent.getRisk())
                    .rate(affiliationDependent.getPriceRisk())
                    .paymentStatus(paymentStatus)
                    .build();
        }else{

            Affiliation worker = affiliationRepository.findByFiledNumber(affiliate.getFiledNumber())
                    .orElseThrow(() -> new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND));

            return HistoryJobRelatedDTO.builder()
                    .affiliationStatus(affiliate.getAffiliationStatus())
                    .typeOfLinkage(affiliate.getAffiliationSubType())
                    .linkDate(LocalDate.from(affiliate.getAffiliationDate()))
                    .lastCoverageDate(String.valueOf(affiliate.getCoverageStartDate()))
                    .retirementDate(affiliate.getRetirementDate() != null ? affiliate.getRetirementDate().toString() : "NA")
                    .economicActivity(worker.getEconomicActivity()
                            .stream()
                            .filter(AffiliateActivityEconomic::getIsPrimary)
                            .map(AffiliateActivityEconomic::getActivityEconomic)
                            .map(EconomicActivity::getEconomicActivityCode)
                            .findFirst()
                            .orElse("NA"))
                    .riskLevel(Integer.parseInt(worker.getRisk()))
                    .rate(worker.getPrice())
                    .paymentStatus(paymentStatus)
                    .build();
        }



    }

    @Override
    public List<ContractsJobRelatedDTO> getContractsJobRelated(String filedNumber) {

        Affiliate affiliate = affiliateRepository.findByFiledNumber(filedNumber)
                .orElseThrow(() -> new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND));

        List<Affiliate> contracts = affiliateRepository.findAllByDocumentTypeAndDocumentNumber
                (affiliate.getDocumentType(), affiliate.getDocumentNumber());

        return contracts.stream().map(
                contract -> {
                    if(contract.getAffiliationType().equals(Constant.TYPE_AFFILLATE_DEPENDENT)){
                        AffiliationDependent worker = affiliationDependentRepository.findByFiledNumber(contract.getFiledNumber())
                                .orElseThrow(() -> new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND));

                        return ContractsJobRelatedDTO.builder()
                                .contractNumber(worker.getIdentificationDocumentType())
                                .validityFrom(String.valueOf(worker.getStartDate()))
                                .validityTo(worker.getEndDate() == null ? "NA" : worker.getEndDate().toString())
                                .contractStatus(Constant.AFFILIATION_STATUS_ACTIVE.equals(contract.getAffiliationStatus()))
                                .build();
                    }else{
                        Affiliation worker = affiliationRepository.findByFiledNumber(contract.getFiledNumber())
                                .orElseThrow(() -> new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND));

                        return ContractsJobRelatedDTO.builder()
                                .contractNumber(worker.getIdentificationDocumentType())
                                .validityFrom(String.valueOf(worker.getStartDate()))
                                .validityTo(worker.getEndDate() == null ? "NA" : worker.getEndDate().toString())
                                .contractStatus(Constant.AFFILIATION_STATUS_ACTIVE.equals(contract.getAffiliationStatus()))
                                .build();
                    }
                }
        ).toList();

    }


    @Override
    public HistoryAffiliationsWithdrawalsHistoryDTO getAffiliationWithdrawalsHistory(String filedNumber) {

        Affiliate affiliate = affiliateRepository.findByFiledNumber(filedNumber)
                .orElseThrow(() -> new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND));

        String filingDate = getFilingDate(affiliate);

        if(affiliate.getAffiliationType().equals(Constant.TYPE_AFFILLATE_INDEPENDENT)) {

            Affiliation worker = affiliationRepository.findByFiledNumber(affiliate.getFiledNumber())
                    .orElseThrow(() -> new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND));

            return HistoryAffiliationsWithdrawalsHistoryDTO.builder()
                    .channel(PORTAL_CHANNEL)
                    .FilingDate(filingDate)
                    .eps(worker.getHealthPromotingEntity())
                    .ocupation(worker.getOccupation())
                    .address(worker.getAddress())
                    .build();
        }

        AffiliationDependent worker = affiliationDependentRepository.findByFiledNumber(filedNumber)
                .orElseThrow(() -> new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND));

        return HistoryAffiliationsWithdrawalsHistoryDTO.builder()
                .channel(PORTAL_CHANNEL)
                .FilingDate(filingDate)
                .eps(worker.getHealthPromotingEntity())
                .ocupation(findOccupationById(worker.getIdOccupation()))
                .address(worker.getAddress())
                .build();

    }

    private String findOccupationById(Long idOccupation){
        Occupation occupation = occupationRepository.findById(idOccupation).orElse(null);
        return occupation !=null ? occupation.getNameOccupation() : "";
    }

    private String getFilingDate(Affiliate affiliate) {
        if (Constant.NOVELTY_TYPE_AFFILIATION.equals(affiliate.getNoveltyType())) {
            return affiliate.getAffiliationDate().toString();
        } else {
            Retirement retirement = retirementRepository.findByIdAffiliate(affiliate.getIdAffiliate())
                    .orElseThrow(() -> new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND));
            return retirement.getRetirementDate().toString();
        }
    }

    @Override
    public UpdatesWorkerHistoryDTO getUpdatesWorkerHistory(String filedNumber) {

        Affiliate affiliate = affiliateRepository.findByFiledNumber(filedNumber)
                .orElseThrow(() -> new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND));
        List<Policy> policyList = policyRepository.findByIdAffiliate(affiliate.getIdAffiliate());

        if(policyList.isEmpty())
            throw new PolicyException(Type.POLICY_NOT_FOUND);

        Billing billing = billingRepository.findByPolicy_Id(policyList.get(0).getId())
                .orElse(null);

        String filingDate = getFilingDate(affiliate);
        String filedNumberUpdate = getFiledNumber(affiliate);

        return UpdatesWorkerHistoryDTO.builder()
                .channel(PORTAL_CHANNEL)
                .filingDate(filingDate)
                .noveltyType(affiliate.getNoveltyType())
                .retirementNovelty(Constant.NOVELTY_TYPE_RETIREMENT.equals(affiliate.getNoveltyType()) ? "Sí" : "No")
                .quotedDays(billing != null ? billing.getBillingDays() : 0)
                .recordNumber(filedNumberUpdate)
                .retirementDate(affiliate.getRetirementDate() != null ? affiliate.getRetirementDate().toString() : "N/A")
                .affiliationType(affiliate.getAffiliationType())
                .observation(affiliate.getObservation())
                .build();
    }

    @Override
    public DocumentsOfAffiliationDTO getDocumentAffiliationWorker(String filedNumber) {

        Affiliate affiliate = affiliateRepository.findByFiledNumber(filedNumber)
                .orElseThrow(() -> new AffiliateNotFound("Affiliation not found for the given identification."));

        List<DataDocumentAffiliate> infoAffiliation = affiliationEmployerDomesticServiceIndependentService
                .findDocuments(affiliate.getIdAffiliate());

        List<String> documentsBse64 = getDocumentsBase64(infoAffiliation);


        if(affiliate.getAffiliationType().equals(Constant.TYPE_AFFILLATE_INDEPENDENT)){

            Affiliation worker = affiliationRepository.findByFiledNumber(affiliate.getFiledNumber())
                    .orElseThrow(() -> new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND));

            return DocumentsOfAffiliationDTO.builder()
                    .documentType(worker.getIdentificationDocumentType())
                    .documentNumber(worker.getIdentificationDocumentNumber())
                    .firstName(worker.getFirstName())
                    .middleName(worker.getSecondName())
                    .lastName(worker.getSurname())
                    .secondLastName(worker.getSecondSurname())
                    .documentIds(documentsBse64)
                    .build();
        }

        AffiliationDependent worker = affiliationDependentRepository.findByFiledNumber(filedNumber)
                .orElseThrow(() -> new AffiliateNotFound("AffiliationDependent not found for the given identification."));

        return DocumentsOfAffiliationDTO.builder()
                .documentType(worker.getIdentificationDocumentType())
                .documentNumber(worker.getIdentificationDocumentNumber())
                .firstName(worker.getFirstName())
                .middleName(worker.getSecondName())
                .lastName(worker.getSurname())
                .secondLastName(worker.getSecondSurname())
                .documentIds(documentsBse64)
                .build();
    }

    private List<String> getDocumentsBase64(List<DataDocumentAffiliate> infoAffiliation) {
        return infoAffiliation.stream()
                .map(document -> genericWebClient.getFileBase64(document.getIdAlfresco()).block())
                .toList();
    }

    private String getFiledNumber(Affiliate affiliate) {
        if (Constant.NOVELTY_TYPE_AFFILIATION.equals(affiliate.getNoveltyType())) {
            return affiliate.getFiledNumber();
        } else {
            Retirement retirement = retirementRepository.findByIdAffiliate(affiliate.getIdAffiliate())
                    .orElseThrow(() -> new AffiliateNotFound("Retirement not found for the given identification."));
            return retirement.getFiledNumber();
        }
    }

    @Override
    public List<ConsultUpdatesDTO> consultUpdates(String typeIdentification, String identification) {
        List<Affiliate> affiliates = affiliateRepository.findAllByDocumentTypeAndDocumentNumber(typeIdentification, identification);

        return affiliates.stream()
                .map(affiliate -> {

                    String updateDate = getUpdateDate(affiliate);
                    String filedNumber = "";

                    if (Constant.NOVELTY_TYPE_RETIREMENT.equals(affiliate.getNoveltyType())) {
                        Retirement workerTermination = retirementRepository.findByIdAffiliate(affiliate.getIdAffiliate())
                                .orElseThrow(() -> new AffiliateNotFound("AffiliationTerminations not found for the given identification."));
                        filedNumber = workerTermination.getFiledNumber();
                    } else if (Constant.NOVELTY_TYPE_AFFILIATION.equals(affiliate.getNoveltyType())) {
                        filedNumber = affiliate.getFiledNumber();
                    }

                    return ConsultUpdatesDTO.builder()
                            .channel(PORTAL_CHANNEL)
                            .updateDate(updateDate)
                            .filedNumber(filedNumber)
                            .affiliationWithdrawal(affiliate.getNoveltyType())
                            .employerDocumentNumber(affiliate.getNitCompany())
                            .employerName(affiliate.getCompany())
                            .typeOfLinkage(affiliate.getAffiliationType())
                            .affiliationStatus(affiliate.getAffiliationStatus())
                            .build();
                })
                .toList();
    }


    private String getUpdateDate(Affiliate affiliate) {
        return String.valueOf(Optional.ofNullable(affiliate.getNoveltyType())
                .filter("Retiro"::equalsIgnoreCase)
                .map(novelty -> affiliate.getRetirementDate())
                .orElse(LocalDate.from(affiliate.getAffiliationDate())));
    }

    @Override
    public List<GeneralConsultDTO> generalConsult(String typeIdentification, String identification){
        List<GeneralConsultDTO> response = new ArrayList<>();
        Specification<Affiliate> spcAffiliate = AffiliateSpecification.findByIdentificationTypeAndNumber(typeIdentification, identification);
        List<Affiliate> affiliateList = affiliateRepository.findAll(spcAffiliate);
        affiliateList.forEach(affiliate -> {
            if(affiliate.getAffiliationType().equals(Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC)){
                Affiliation affiliation = affiliationRepository.findByFiledNumber(affiliate.getFiledNumber())
                        .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));
                GeneralConsultDTO generalConsultDTO = new GeneralConsultDTO(concatCompleteName(affiliation.getFirstName(),
                        affiliation.getSecondName(), affiliation.getSurname(), affiliation.getSecondSurname()),
                        Constant.TYPE_AFFILLATE_EMPLOYER);
                response.add(generalConsultDTO);
            }else if(affiliate.getAffiliationType().equals(Constant.TYPE_AFFILLATE_EMPLOYER)){
                AffiliateMercantile affiliation = affiliateMercantileRepository.findByFiledNumber(affiliate.getFiledNumber())
                        .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));
                GeneralConsultDTO generalConsultDTO = new GeneralConsultDTO(affiliation.getBusinessName(), Constant.TYPE_AFFILLATE_EMPLOYER);
                response.add(generalConsultDTO);
            }else if(affiliate.getAffiliationType().equals(Constant.TYPE_AFFILLATE_INDEPENDENT)){
                Affiliation affiliation = affiliationRepository.findByFiledNumber(affiliate.getFiledNumber())
                        .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));
                GeneralConsultDTO generalConsultDTO = new GeneralConsultDTO(concatCompleteName(affiliation.getFirstName(),
                        affiliation.getSecondName(), affiliation.getSurname(), affiliation.getSecondSurname()),
                        Constant.EMPLOYEE);
                if(!response.contains(generalConsultDTO))
                    response.add(generalConsultDTO);
            }else{
                AffiliationDependent affiliation = affiliationDependentRepository.findByFiledNumber(affiliate.getFiledNumber())
                        .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));
                GeneralConsultDTO generalConsultDTO = new GeneralConsultDTO(concatCompleteName(affiliation.getFirstName(),
                        affiliation.getSecondName(), affiliation.getSurname(), affiliation.getSecondSurname()), Constant.EMPLOYEE);
                if(!response.contains(generalConsultDTO))
                    response.add(generalConsultDTO);
            }
        });
        return response;
    }

    private String concatCompleteName(String firstName, String secondName, String surname, String secondSurname){
        String completeName = firstName;

        if(secondName!=null && !secondName.isBlank())
            completeName = completeName + " " + secondName;

        completeName = completeName + " " + surname;

        if(secondSurname!=null && !secondSurname.isBlank())
            completeName = completeName + " " + secondSurname;

        return completeName;
    }

}
