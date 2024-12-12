package com.gal.afiliaciones.application.service.consultationform.impl;

import com.gal.afiliaciones.application.service.consultationform.ConsultationFormService;
import com.gal.afiliaciones.config.ex.validationpreregister.AffiliateNotFound;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.DepartmentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.MunicipalityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dto.consultationform.EmployerInfoDTO;
import com.gal.afiliaciones.infrastructure.dto.consultationform.EmployerInfoParams;
import com.gal.afiliaciones.infrastructure.dto.consultationform.InfoConsultDTO;
import com.gal.afiliaciones.infrastructure.dto.consultationform.WorkerBasicInfoDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ConsultationFormServiceImpl implements ConsultationFormService {

    private final AffiliateRepository affiliateRepository;
    private final IUserPreRegisterRepository userPreRegisterRepository;
    private final DepartmentRepository departmentRepository;
    private final MunicipalityRepository municipalityRepository;
    private final AffiliateMercantileRepository affiliateMercantileRepository;
    private final AffiliationDependentRepository affiliationDependentRepository;
    private final IAffiliationEmployerDomesticServiceIndependentRepository affiliationRepository;


    @Override
    public InfoConsultDTO getInfo(String identification) {

        Affiliate affiliate = affiliateRepository.findByDocumentNumber(identification)
                .orElseThrow(() -> new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND));


        if (affiliate.getAffiliationType().contains("Trabajador")) {

            AffiliationDependent worker = affiliationDependentRepository.findByFiledNumber(affiliate.getFiledNumber())
                    .orElseThrow(() -> new AffiliateNotFound("No affiliation or data found for the given identification."));

            return buildWorkerInfoDTO(affiliate, worker);

        } else if (affiliate.getAffiliationSubType().equals(Constant.SUBTYPE_AFFILLATE_EMPLOYER_MERCANTILE)) {

            AffiliateMercantile mercantile = affiliateMercantileRepository.findByFiledNumber(affiliate.getFiledNumber())
                    .orElseThrow(() -> new AffiliateNotFound("No affiliation or data found for the given identification."));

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
                        .economicActivity(String.valueOf(mercantile.getActivityEconomicPrimary()))
                        .department(mercantile.getDepartment())
                        .city(mercantile.getCityMunicipality())
                        .address(mercantile.getAddress())
                        .phone1(mercantile.getPhoneOne())
                        .phone2(mercantile.getPhoneTwo())
                        .email(mercantile.getEmail())
                        .documentTypeLegalRep(mercantile.getNumberDocumentPersonResponsible())
                        .identificationNumberLegalRep(mercantile.getNumberDocumentPersonResponsible())
                        .legalRepresentativeName(legalRepresentativeName)
                        .nature(mercantile.getLegalStatus())
                        .build();


                return buildEmployerInfoDTO(affiliate, params);


        } else {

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
                    .economicActivity(affiliation.getCodeMainEconomicActivity())
                    .department(affiliation.getDepartment())
                    .city(affiliation.getCityMunicipality())
                    .address(affiliation.getAddress())
                    .phone1(affiliation.getPhone1())
                    .phone2(affiliation.getPhone2())
                    .email(affiliation.getEmail())
                    .documentTypeLegalRep(affiliation.getIdentificationDocumentTypeLegalRepresentative())
                    .identificationNumberLegalRep(affiliation.getIdentificationDocumentNumberContractorLegalRepresentative())
                    .legalRepresentativeName(legalRepresentativeName)
                    .nature(affiliation.getNameLegalNatureEmployer())
                    .build();

            return buildEmployerInfoDTO(affiliate, params);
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
                .documentType(affiliate.getDocumentType())
                .employerIdentificationNumber(params.getIdentificationNumber())
                .verificationDigit(Integer.valueOf(params.getVerificationDigit()))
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
                .typeInfo(affiliate.getAffiliationSubType())
                .build();
    }


    private WorkerBasicInfoDTO buildWorkerInfoDTO(Affiliate affiliate, AffiliationDependent worker) {

        String department = departmentRepository.findById(worker.getIdDepartment())
                .orElseThrow(() -> new AffiliateNotFound("Department not found for the given identification."))
                .getDepartmentName();

        String city = municipalityRepository.findById(worker.getIdCity())
                .orElseThrow(() -> new AffiliateNotFound("City not found for the given identification."))
                .getMunicipalityName();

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
                .departmentOfResidence(department)
                .cityOfResidence(city)
                .fullAddress(worker.getAddress())
                .healthProvider(worker.getHealthPromotingEntity())
                .pensionFund(worker.getPensionFundAdministrator())
                .phoneNumber1(worker.getPhone1())
                .phoneNumber2(worker.getPhone2())
                .email(worker.getEmail())
                .typeInfo("Trabajador")
                .build();
    }
}
