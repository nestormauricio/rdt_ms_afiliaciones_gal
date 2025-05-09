package com.gal.afiliaciones.application.service.novelty.impl;

import com.gal.afiliaciones.application.service.IUserRegisterService;
import com.gal.afiliaciones.application.service.affiliationdependent.AffiliationDependentService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.application.service.affiliationindependentcouncillor.AffiliationIndependentCouncillorService;
import com.gal.afiliaciones.application.service.affiliationindependentvolunteer.AffiliationIndependentVolunteerService;
import com.gal.afiliaciones.application.service.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentService;
import com.gal.afiliaciones.application.service.economicactivity.IEconomicActivityService;
import com.gal.afiliaciones.application.service.novelty.PermanentNoveltyService;
import com.gal.afiliaciones.application.service.risk.RiskFeeService;
import com.gal.afiliaciones.config.ex.NoveltyException;
import com.gal.afiliaciones.domain.model.Arl;
import com.gal.afiliaciones.domain.model.Department;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.domain.model.Health;
import com.gal.afiliaciones.domain.model.Municipality;
import com.gal.afiliaciones.domain.model.Occupation;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.MainOffice;
import com.gal.afiliaciones.domain.model.affiliate.RequestChannel;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.domain.model.novelty.ContributorType;
import com.gal.afiliaciones.domain.model.novelty.NoveltyStatus;
import com.gal.afiliaciones.domain.model.novelty.NoveltyStatusCausal;
import com.gal.afiliaciones.domain.model.novelty.PermanentNovelty;
import com.gal.afiliaciones.domain.model.novelty.SubContributorType;
import com.gal.afiliaciones.domain.model.novelty.TypeOfContributor;
import com.gal.afiliaciones.domain.model.novelty.TypeOfUpdate;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.DepartmentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.MunicipalityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.OccupationRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.MainOfficeRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.RequestChannelRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.arl.ArlRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.economicactivity.IEconomicActivityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.eps.HealthPromotingEntityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.ContributorTypeRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.NoveltyStatusCausalRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.NoveltyStatusRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.PermanentNoveltyDao;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.SubContributorTypeRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.TypeOfContributorRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.TypeOfUpdateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateMercantileSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.WorkCenterAddressIndependentDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationdependent.AffiliationDependentDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationdependent.AffiliationIndependentStep1DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationdependent.AffiliationIndependentStep2DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationdependent.ContractDataIndependentDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationdependent.DependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationdependent.IndependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationdependent.SignatoryDataIndependentDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.AddressIndependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ContractorDataStep1DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.InformationIndependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentcouncillor.AffiliationCouncillorStep1DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.DataContributionVolunteerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.IndependentVolunteerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.IndependentVolunteerPILADTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.IndependentTaxiDriverPILADTO;
import com.gal.afiliaciones.infrastructure.dto.economicactivity.EconomicActivityDTO;
import com.gal.afiliaciones.infrastructure.dto.novelty.CreatePermanentNoveltyDTO;
import com.gal.afiliaciones.infrastructure.dto.novelty.DataEmailApplyDTO;
import com.gal.afiliaciones.infrastructure.dto.novelty.DataEmailNotApplyDTO;
import com.gal.afiliaciones.infrastructure.dto.novelty.FilterConsultNoveltyDTO;
import com.gal.afiliaciones.infrastructure.dto.novelty.NoveltyGeneralDataDTO;
import com.gal.afiliaciones.infrastructure.dto.novelty.ResponseConsultNoveltyDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.velocity.exception.ResourceNotFoundException;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PermanentNoveltyServiceImpl implements PermanentNoveltyService {

    private final PermanentNoveltyDao permanentNoveltyDao;
    private final TypeOfUpdateRepository noveltyTypeRepository;
    private final RequestChannelRepository channelRepository;
    private final ContributorTypeRepository contributorTypeRepository;
    private final TypeOfContributorRepository contributantTypeRepository;
    private final SubContributorTypeRepository subContributanTypeRepository;
    private final DepartmentRepository departmentRepository;
    private final MunicipalityRepository municipalityRepository;
    private final HealthPromotingEntityRepository epsRepository;
    private final ArlRepository arlRepository;
    private final IEconomicActivityRepository economicActivityRepository;
    private final NoveltyStatusRepository noveltyStatusRepository;
    private final NoveltyStatusCausalRepository causalRepository;
    private final AffiliateRepository affiliateRepository;
    private final AffiliationDependentService affiliationDependentService;
    private final MainOfficeRepository mainOfficeRepository;
    private final RiskFeeService riskFeeService;
    private final OccupationRepository occupationRepository;
    private final AffiliationIndependentVolunteerService volunteerService;
    private final AffiliationTaxiDriverIndependentService taxiDriverService;
    private final IUserRegisterService userRegisterService;
    private final AffiliateMercantileRepository mercantileRepository;
    private final IEconomicActivityService economicActivityService;
    private final AffiliationIndependentCouncillorService councillorService;
    private final SendEmails sendEmail;

    private static final String CHANNEL_PILA = "PILA";
    private static final String PERMANENT_GROUP = "Permanente";
    private static final LocalDate BIRTHDAY_DEFAULT = LocalDate.of(1900, 1,1);
    private static final List<String> HIGH_RISK = List.of("4", "5");

    @Override
    public PermanentNovelty createPermanentNovelty(CreatePermanentNoveltyDTO dto){
        try {
            PermanentNovelty novelty = new PermanentNovelty();
            BeanUtils.copyProperties(dto, novelty);

            TypeOfUpdate noveltyType = noveltyTypeRepository.findById(dto.getNoveltyTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Novelty type not found."));
            novelty.setNoveltyType(noveltyType);

            RequestChannel channel = channelRepository.findByName(CHANNEL_PILA)
                    .orElseThrow(() -> new ResourceNotFoundException("Request channel not found."));
            novelty.setChannel(channel);

            // Tipo aportante
            ContributorType contributorType = contributorTypeRepository.findByCode(dto.getContributorTypeCode())
                    .orElseThrow(() -> new ResourceNotFoundException("Contributor type not found."));
            novelty.setContributorType(contributorType);

            // Tipo cotizante
            TypeOfContributor contributanType = contributantTypeRepository.findByCode(dto.getContributantTypeCode().shortValue())
                    .orElseThrow(() -> new ResourceNotFoundException("Contributan type not found."));
            novelty.setContributantType(contributanType);

            // Subtipo cotizante
            SubContributorType contributantSubtype = subContributanTypeRepository.findByCode(dto.getContributantSubtypeCode().toString())
                    .orElseThrow(() -> new ResourceNotFoundException("Sub Contributan type not found."));
            novelty.setContributantSubtype(contributantSubtype);

            Department department = departmentRepository.findByDepartmentCode(dto.getDepartmentCode())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found."));
            novelty.setDepartment(department);

            Municipality municipality = municipalityRepository.findByDivipolaCode(
                            dto.getDepartmentCode().concat(dto.getMunicipalityCode()))
                    .orElseThrow(() -> new ResourceNotFoundException("Municipality not found."));
            novelty.setMunicipality(municipality);

            Health healthPromotingEntity = epsRepository.findByCodeEPS(dto.getEpsCode())
                    .orElse(null);
            novelty.setHealthPromotingEntity(healthPromotingEntity);

            Arl occupationalRiskManager = arlRepository.findByCodeARL(dto.getArlCode())
                    .orElseThrow(() -> new ResourceNotFoundException("ARL not found."));
            novelty.setOccupationalRiskManager(occupationalRiskManager);

            EconomicActivity economicActivity = economicActivityRepository.findByEconomicActivityCode(dto.getEconomicActivityCode())
                    .orElseThrow(() -> new ResourceNotFoundException("Economic activity not found."));
            novelty.setEconomicActivity(economicActivity);

            NoveltyStatus status = noveltyStatusRepository.findByStatus(Constant.NOVELTY_PENDING_STATUS)
                    .orElseThrow(() -> new ResourceNotFoundException("Novelty status not found."));
            novelty.setStatus(status);

            NoveltyStatusCausal causal = causalRepository.findByStatus(status)
                    .orElseThrow(() -> new ResourceNotFoundException("Novelty status causal not found."));
            novelty.setCausal(causal);

            PermanentNovelty newNovelty = permanentNoveltyDao.createNovelty(novelty);

            // Aplicar novedad
            processNovelty(newNovelty);

            return newNovelty;
        }catch(Exception ex){
            throw new NoveltyException("Error creando la novedad: "+ex.getMessage());
        }
    }

    private void processNovelty(PermanentNovelty novelty){
        if(novelty.getStatus().getStatus().equalsIgnoreCase(Constant.NOVELTY_PENDING_STATUS)) {
            switch (novelty.getNoveltyType().getCode()) {
                case Constant.NOVELTY_RET:

                case Constant.NOVELTY_VSP:

                case Constant.NOVELTY_VCT:

                default:
                    processIngNovelty(novelty);
            }
        }
    }

    private void processIngNovelty(PermanentNovelty novelty){
        String statusStr = Constant.NOVELTY_PENDING_STATUS;
        Long causalId = Constant.CAUSAL_PENDING;
        Short contributantType = novelty.getContributantType().getCode();

        Specification<Affiliate> spc = AffiliateSpecification.findByNitEmployer(novelty.getContributorIdentification());
        Affiliate affiliate = affiliateRepository.findOne(spc).orElse(null);

        if(affiliate == null) {
            statusStr = Constant.NOVELTY_NOT_APPLY_STATUS;
            causalId = Constant.CAUSAL_EMPLOYER_NOT_AFFILIATE;
        }else if(affiliate.getAffiliationStatus().equalsIgnoreCase(Constant.AFFILIATION_STATUS_INACTIVE)){
            statusStr = Constant.NOVELTY_NOT_APPLY_STATUS;
            causalId = Constant.CAUSAL_EMPLOYER_INACTIVE;
        }else if(contributantType.longValue() == Constant.CODE_CONTRIBUTANT_TYPE_DOMESTIC &&
                novelty.getContributorIdentificationType().equalsIgnoreCase(Constant.NI)){
            statusStr = Constant.NOVELTY_REVIEW_STATUS;
            causalId = Constant.CAUSAL_CONTRIBUTANT_DOMESTIC;
        }else if(novelty.getInitNoveltyDate()==null) {
            statusStr = Constant.NOVELTY_REVIEW_STATUS;
            causalId = Constant.CAUSAL_NOT_DATE_NOVELTY;
        }else if(novelty.getInitNoveltyDate().isBefore(affiliate.getAffiliationDate().toLocalDate().plusDays(1))){
            statusStr = Constant.NOVELTY_NOT_APPLY_STATUS;
            causalId = Constant.CAUSAL_LESS_DATE;
        }else if(novelty.getNoveltyValue()!=null && novelty.getNoveltyValue().equalsIgnoreCase(Constant.NOVELTY_VALUE_C)){
            statusStr = Constant.NOVELTY_REVIEW_STATUS;
            causalId = Constant.CAUSAL_COMPENSATION_FUND;
        }

        NoveltyStatus status = noveltyStatusRepository.findByStatus(statusStr)
                .orElseThrow(() -> new ResourceNotFoundException("Novelty status not found."));
        novelty.setStatus(status);

        NoveltyStatusCausal causal = causalRepository.findById(causalId)
                .orElseThrow(() -> new ResourceNotFoundException("Novelty status causal not found."));
        novelty.setCausal(causal);

        PermanentNovelty noveltyUpdated = permanentNoveltyDao.createNovelty(novelty);

        // Aplicar ingreso
        if(statusStr.equals(Constant.NOVELTY_PENDING_STATUS)) {
            String filedNumber = applyNovelty(noveltyUpdated, affiliate);
            DataEmailApplyDTO dataEmail = new DataEmailApplyDTO();
            dataEmail.setNovelty(novelty.getNoveltyType().getCode().concat(" - ")
                    .concat(novelty.getNoveltyType().getDescription()));
            dataEmail.setFiledNumber(filedNumber);
            dataEmail.setPayrollNumber(novelty.getPayrollNumber()!=null ? novelty.getPayrollNumber().toString() : "");
            dataEmail.setCompleteName(StringUtils.capitalize(novelty.getNameOrCompanyName()));
            dataEmail.setEmailTo(novelty.getEmailContributor());
            sendEmail.emailApplyPILA(dataEmail);
        }else if(statusStr.equals(Constant.NOVELTY_NOT_APPLY_STATUS)){
            DataEmailNotApplyDTO dataEmail = new DataEmailNotApplyDTO();
            dataEmail.setNovelty(novelty.getNoveltyType().getCode().concat(" - ")
                    .concat(novelty.getNoveltyType().getDescription()));
            dataEmail.setPayrollNumber(novelty.getPayrollNumber()!=null ? novelty.getPayrollNumber().toString() : "");
            dataEmail.setCompleteName(StringUtils.capitalize(novelty.getNameOrCompanyName()));
            dataEmail.setEmailTo(novelty.getEmailContributor());
            dataEmail.setCausal(causal.getCausal());
            sendEmail.emailNotApplyPILA(dataEmail);
        }
    }

    private String applyNovelty(PermanentNovelty novelty, Affiliate affiliate){
        LocalDate coverageDate = novelty.getInitNoveltyDate() != null ? novelty.getInitNoveltyDate() :
                novelty.getRegistryDate().toLocalDate().plusDays(1);
        Long idHeadquarter = findIdHeadquarter(affiliate);
        Long idDepartment = novelty.getDepartment().getIdDepartment().longValue();
        Long idCity = novelty.getMunicipality().getIdMunicipality();
        String addressContributor = novelty.getAddressContributor();

        if(novelty.getContributorType().getCode().equals(Constant.CODE_CONTRIBUTOR_TYPE_INDEPENDENT)) {
            //Afiliacion independientes riesgo 1, 2 o 3
            String subtypeAffiliation = getSubTypeAffiliation(novelty.getContributantType().getCode(),
                    novelty.getContributantSubtype().getCode());
            return switch (subtypeAffiliation) {
                case Constant.SUBTYPE_AFFILIATE_INDEPENDENT_VOLUNTEER -> affiliateVolunteerPILA(novelty);
                case Constant.AFFILIATION_SUBTYPE_TAXI_DRIVER -> affiliateTaxiDriverPILA(novelty);
                case Constant.SUBTYPE_AFFILIATE_INDEPENDENT_COUNCILLOR -> affiliateCouncillorPILA(novelty);
                default -> affiliateProvisionServicePILA(novelty);
            };
        }else if(novelty.getContributorType().getCode().equals(Constant.CODE_CONTRIBUTOR_TYPE_EMPLOYER)){
            Long idBondingType = getBondingType(novelty.getContributantType().getCode());

            if(idBondingType!=4) {
                //Afiliacion dependientes, estudiantes y aprendices
                return affiliateDependent(novelty, idBondingType, coverageDate, idHeadquarter, idDepartment, idCity,
                        addressContributor, affiliate);
            }else{
                //Afiliacion independientes riesgo 4 y 5
                return affiliateIndependentRisk4and5(novelty, idBondingType, coverageDate, idHeadquarter, idDepartment,
                        idCity, addressContributor, affiliate);
            }
        }
        return "";
    }

    private String affiliateDependent(PermanentNovelty novelty, Long idBondingType, LocalDate coverageDate,
                                    Long idHeadquarter, Long idDepartment, Long idCity, String addressContributor,
                                      Affiliate affiliate){
        AffiliationDependentDTO dto = new AffiliationDependentDTO();
        dto.setIdAffiliation(0L);
        dto.setIdentificationTypeEmployer(affiliate.getDocumentType());
        dto.setIdentificationNumberEmployer(affiliate.getDocumentNumber());
        dto.setIdBondingType(idBondingType);
        dto.setCoverageDate(coverageDate);
        dto.setPracticeEndDate((idBondingType == 2 || idBondingType == 3) ? dto.getCoverageDate().plusYears(1) : null);
        dto.setWorker(buildDependentWorkerDTO(novelty, idBondingType));
        dto.setIdHeadquarter(idHeadquarter);
        dto.setIdDepartmentWorkCenter(idDepartment);
        dto.setIdCityWorkCenter(idCity);
        dto.setAddressWorkCenter(addressContributor);
        dto.setEconomicActivityCode(novelty.getEconomicActivity().getEconomicActivityCode());
        dto.setRisk(Integer.parseInt(novelty.getRisk()));
        AffiliationDependent affiliation = affiliationDependentService.createAffiliation(dto);
        return affiliation.getFiledNumber();
    }

    private String affiliateIndependentRisk4and5(PermanentNovelty novelty, Long idBondingType, LocalDate coverageDate,
                                               Long idHeadquarter, Long idDepartment, Long idCity,
                                               String addressContributor, Affiliate affiliate){
        String statusStr = Constant.NOVELTY_PENDING_STATUS;
        Long causalId = Constant.CAUSAL_PENDING;

        if(HIGH_RISK.contains(novelty.getRisk())){
            AffiliationIndependentStep1DTO dtoStep1 = new AffiliationIndependentStep1DTO();
            dtoStep1.setIdAffiliation(0L);
            dtoStep1.setIdentificationTypeEmployer(affiliate.getDocumentType());
            dtoStep1.setIdentificationNumberEmployer(affiliate.getDocumentNumber());
            dtoStep1.setIdBondingType(idBondingType);
            dtoStep1.setCoverageDate(coverageDate);
            dtoStep1.setWorker(buildIndependentWorkerDTO(novelty));
            dtoStep1.setIdHeadquarter(idHeadquarter);
            dtoStep1.setIdDepartmentWorkCenter(idDepartment);
            dtoStep1.setIdCityWorkCenter(idCity);
            dtoStep1.setAddressWorkCenter(addressContributor);
            AffiliationDependent newAffiliation = affiliationDependentService.createAffiliationIndependentStep1(dtoStep1);

            AffiliationIndependentStep2DTO dtoStep2 = new AffiliationIndependentStep2DTO();
            dtoStep2.setIdAffiliation(newAffiliation.getId());
            dtoStep2.setIdentificationTypeEmployer(affiliate.getDocumentType());
            dtoStep2.setIdentificationNumberEmployer(affiliate.getDocumentNumber());
            dtoStep2.setContractorData(buildContractorData(novelty));
            dtoStep2.setDataContribution(buildDataContribution(novelty));
            dtoStep2.setSignatoryData(new SignatoryDataIndependentDTO());
            AffiliationDependent affiliation = affiliationDependentService.createAffiliationIndependentStep2(dtoStep2);
            return affiliation.getFiledNumber();
        }else{
            statusStr = Constant.NOVELTY_REVIEW_STATUS;
            causalId = Constant.CAUSAL_CONTRIBUTANT_123;
        }
        return "";
    }

    private String affiliateVolunteerPILA(PermanentNovelty novelty){
        IndependentVolunteerPILADTO dto = new IndependentVolunteerPILADTO();
        dto.setIndependentVolunteerData(buildIndependentVolunteerData(novelty));
        AddressDTO addressDTO = new AddressDTO();
        addressDTO.setIdDepartment(novelty.getDepartment().getIdDepartment().longValue());
        addressDTO.setIdCity(novelty.getMunicipality().getIdMunicipality());
        addressDTO.setAddress(novelty.getAddressContributor());
        dto.setIndependentVolunteerAddress(addressDTO);
        dto.setPhone1(novelty.getPhoneContributor());
        dto.setEmail(novelty.getEmailContributor());
        dto.setOccupationAddress(addressDTO);
        Occupation occupation = occupationRepository.findById(Constant.OTHER_OCCUPATIONS_ID).orElse(null);
        dto.setOccupationDescription(occupation!=null ? occupation.getNameOccupation() : "");
        dto.setOccupationCode(occupation!=null ? occupation.getCodeOccupation() : "");
        dto.setOccupationPhone1(novelty.getPhoneContributor());
        dto.setRisk(novelty.getRisk());
        dto.setPrice(riskFeeService.getFeeByRisk(novelty.getRisk()).multiply(new BigDecimal(100)));
        dto.setContractMonthlyValue(novelty.getSalary());
        dto.setContractIbcValue(novelty.getSalary().multiply(Constant.PERCENTAGE_40));
        Affiliation affiliation = volunteerService.createAffiliationPILA(dto);
        return affiliation.getFiledNumber();
    }

    private IndependentVolunteerDTO buildIndependentVolunteerData(PermanentNovelty novelty){
        IndependentVolunteerDTO independentData = new IndependentVolunteerDTO();
        independentData.setIdentificationDocumentType(novelty.getContributantIdentificationType());
        independentData.setIdentificationDocumentNumber(novelty.getContributantIdentification());
        independentData.setFirstName(novelty.getContributantFirstName());
        independentData.setSecondName(novelty.getContributantSecondName());
        independentData.setSurname(novelty.getContributantSurname());
        independentData.setSecondSurname(novelty.getContributantSecondSurname());
        independentData.setDateOfBirth(BIRTHDAY_DEFAULT);
        long ageLong = ChronoUnit.YEARS.between(independentData.getDateOfBirth(), LocalDate.now());
        independentData.setAge(String.valueOf(ageLong));
        independentData.setGender(Constant.MASCULINE_GENDER);
        independentData.setNationality(Constant.COLOMBIAN_NATIONALITY);
        independentData.setHealthPromotingEntity(novelty.getHealthPromotingEntity()==null ? getIdFosyga() :
                novelty.getHealthPromotingEntity().getId());
        independentData.setIsForeignPension(false);
        independentData.setPensionFundAdministrator(0L);
        return independentData;
    }

    private String affiliateTaxiDriverPILA(PermanentNovelty novelty){
        String statusStr = Constant.NOVELTY_PENDING_STATUS;
        if(isContributorEqualsToContributant(novelty.getContributorIdentificationType(),
                novelty.getContributorIdentification(),
                novelty.getContributantIdentificationType(),
                novelty.getContributantIdentification()))
            statusStr = Constant.NOVELTY_REVIEW_STATUS;
        else {
            IndependentTaxiDriverPILADTO dto = new IndependentTaxiDriverPILADTO();
            dto.setContractorIdentificationType(novelty.getContributorIdentificationType());
            dto.setContractorIdentificationNumber(novelty.getContributorIdentification());
            dto.setContractorDigiteVerification(novelty.getContributorIdentificationType().equals(Constant.NI) ?
                    String.valueOf(userRegisterService.calculateModulo11DV(novelty.getContributorIdentification())) : "0");
            dto.setCompanyName(novelty.getNameOrCompanyName());
            dto.setContractorEmail(novelty.getEmailContributor());
            dto.setIdentificationDocumentType(novelty.getContributantIdentificationType());
            dto.setIdentificationDocumentNumber(novelty.getContributantIdentification());
            dto.setFirstName(novelty.getContributantFirstName());
            dto.setSecondName(novelty.getContributantSecondName());
            dto.setSurname(novelty.getContributantSurname());
            dto.setSecondSurname(novelty.getContributantSecondSurname());
            dto.setDateOfBirth(BIRTHDAY_DEFAULT);
            long ageLong = ChronoUnit.YEARS.between(dto.getDateOfBirth(), LocalDate.now());
            dto.setAge((int) ageLong);
            dto.setNationality(Constant.COLOMBIAN_NATIONALITY);
            dto.setGender(Constant.MASCULINE_GENDER);
            dto.setPensionFundAdministrator(0L);
            dto.setIsForeignPension(false);
            dto.setHealthPromotingEntity(novelty.getHealthPromotingEntity()==null ? getIdFosyga() :
                    novelty.getHealthPromotingEntity().getId());
            dto.setDepartment(novelty.getDepartment().getIdDepartment().longValue());
            dto.setCityMunicipality(novelty.getMunicipality().getIdMunicipality());
            dto.setAddress(novelty.getAddressContributor());
            dto.setPhone1(novelty.getPhoneContributor());
            dto.setEmail(novelty.getEmailContributor());
            Occupation occupation = occupationRepository.findById(Constant.OTHER_OCCUPATIONS_ID).orElse(null);
            dto.setOccupation(occupation!=null ? occupation.getNameOccupation() : "");
            boolean is723 = validateContributor(novelty.getContributorIdentificationType(),
                    novelty.getContributorIdentification(), Constant.AFFILIATION_SUBTYPE_TAXI_DRIVER);
            dto.setActualARLContract(is723 ? null : Constant.CODE_ARL);
            dto.setIs723(is723);
            WorkCenterAddressIndependentDTO workCenterAddress = new WorkCenterAddressIndependentDTO();
            workCenterAddress.setIdDepartmentWorkDataCenter(novelty.getDepartment().getIdDepartment().longValue());
            workCenterAddress.setIdCityWorkDataCenter(novelty.getMunicipality().getIdMunicipality());
            workCenterAddress.setAddressWorkDataCenter(novelty.getAddressContributor());
            dto.setWorkCenter(workCenterAddress);
            dto.setStartDate(novelty.getInitNoveltyDate() != null ? novelty.getInitNoveltyDate() : novelty.getRegistryDate().toLocalDate().plusDays(1));
            dto.setEndDate(dto.getStartDate().plusMonths(1));
            dto.setDuration(calculateDuration(dto.getStartDate(), dto.getEndDate()));
            dto.setTotalContractValue(novelty.getSalary());
            dto.setMonthlyContractValue(novelty.getSalary());
            EconomicActivityDTO economicActivityDTO = new EconomicActivityDTO();
            BeanUtils.copyProperties(novelty.getEconomicActivity(), economicActivityDTO);
            dto.setEconomicActivity(economicActivityDTO);
            Affiliation affiliation = taxiDriverService.createAffiliationPILA(dto);
            return affiliation.getFiledNumber();
        }
        return "";
    }

    private boolean validateContributor(String contributorIdentificationType, String contributorIdentificationNumber,
                                        String independentType){
        boolean isEmployer723 = false;
        // Consultar en la base de datos por el contratante utilizando el repositorio AffiliateMercantileRepository
        Optional<AffiliateMercantile> affiliateOpt =
                mercantileRepository.findByTypeDocumentIdentificationAndNumberIdentification(
                        contributorIdentificationType, contributorIdentificationNumber);

        // Contratante no registrado (se lanza excepción)
        if (affiliateOpt.isEmpty()) {
            isEmployer723 = true;
        }else {
            AffiliateMercantile affiliate = affiliateOpt.get();
            if(independentType.toUpperCase().contains("CONCEJAL") && !affiliate.getNumberIdentification()
                    .equals(Constant.NIT_MAYORALTY_BOGOTA)){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El aportante no cuenta con autorización " +
                        "para este tipo de afiliación.");
            }else if(independentType.equals("Taxista")) {
                // Consultar el id de la actividad economica de taxista
                EconomicActivityDTO activityTaxiDriver = economicActivityService.getEconomicActivityByCode(
                        Constant.CODE_MAIN_ECONOMIC_ACTIVITY_TAXI_DRIVER);

                // Crear una lista de especificaciones que buscarán la actividad económica en cada campo
                Specification<AffiliateMercantile> specEconomicActivity = AffiliateMercantileSpecification
                        .findByActivityEconomic(activityTaxiDriver.getId());

                // Comprobar si alguna de las especificaciones devuelve un registro válido
                List<AffiliateMercantile> mercantileList = mercantileRepository.findAll(specEconomicActivity);
                List<Long> idsAffiliations = mercantileList.stream().map(AffiliateMercantile::getId).toList();
                boolean hasValidActivity = idsAffiliations.contains(affiliate.getId());
                if (!hasValidActivity) {
                    // Contratante activo sin actividad económica válida
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El aportante no cuenta con autorización " +
                            "para este tipo de afiliación.");
                }
            }
        }
        return isEmployer723;
    }

    private boolean isContributorEqualsToContributant(String contributorIdType, String contributorId,
                                                      String contributantIdType, String contributantId){
        return contributorIdType.equalsIgnoreCase(contributantIdType) && contributorId.equalsIgnoreCase(contributantId);
    }

    private String affiliateCouncillorPILA(PermanentNovelty novelty){
        String statusStr = Constant.NOVELTY_PENDING_STATUS;
        if(isContributorEqualsToContributant(novelty.getContributorIdentificationType(),
                novelty.getContributorIdentification(),
                novelty.getContributantIdentificationType(),
                novelty.getContributantIdentification()))
            statusStr = Constant.NOVELTY_REVIEW_STATUS;
        else {
            AffiliationCouncillorStep1DTO dto = new AffiliationCouncillorStep1DTO();
            dto.setIdentificationDocumentType(novelty.getContributantIdentificationType());
            dto.setIdentificationDocumentNumber(novelty.getContributantIdentification());
            boolean is723 = validateContributor(novelty.getContributorIdentificationType(),
                    novelty.getContributorIdentification(), Constant.SUBTYPE_AFFILIATE_INDEPENDENT_COUNCILLOR);
            ContractorDataStep1DTO contractorDataDTO = new ContractorDataStep1DTO();
            contractorDataDTO.setIdentificationDocumentTypeContractor(novelty.getContributorIdentificationType());
            contractorDataDTO.setIdentificationDocumentNumberContractor(novelty.getContributorIdentification());
            contractorDataDTO.setDv(novelty.getContributorIdentificationType().equals(Constant.NI) ?
                    userRegisterService.calculateModulo11DV(novelty.getContributorIdentification()): 0);
            contractorDataDTO.setCompanyName(novelty.getNameOrCompanyName());
            contractorDataDTO.setEmailContractor(novelty.getEmailContributor());
            contractorDataDTO.setCurrentARL(is723 ? null : Constant.CODE_ARL);
            dto.setContractorDataDTO(contractorDataDTO);
            InformationIndependentWorkerDTO informationIndependentWorkerDTO = new InformationIndependentWorkerDTO();
            informationIndependentWorkerDTO.setFirstNameIndependentWorker(novelty.getContributantFirstName());
            informationIndependentWorkerDTO.setSecondNameIndependentWorker(novelty.getContributantSecondName());
            informationIndependentWorkerDTO.setSurnameIndependentWorker(novelty.getContributantSurname());
            informationIndependentWorkerDTO.setSecondSurnameIndependentWorker(novelty.getContributantSecondSurname());
            informationIndependentWorkerDTO.setDateOfBirthIndependentWorker(BIRTHDAY_DEFAULT);
            long ageLong = ChronoUnit.YEARS.between(informationIndependentWorkerDTO.getDateOfBirthIndependentWorker(), LocalDate.now());
            informationIndependentWorkerDTO.setAge(String.valueOf(ageLong));
            informationIndependentWorkerDTO.setNationalityIndependentWorker(Constant.COLOMBIAN_NATIONALITY);
            informationIndependentWorkerDTO.setGender(Constant.MASCULINE_GENDER);
            informationIndependentWorkerDTO.setPensionFundAdministrator(0L);
            informationIndependentWorkerDTO.setIsForeignPension(false);
            informationIndependentWorkerDTO.setHealthPromotingEntity(novelty.getHealthPromotingEntity()==null ?
                            getIdFosyga() : novelty.getHealthPromotingEntity().getId());
            AddressIndependentWorkerDTO addressIndependentWorkerDTO = new AddressIndependentWorkerDTO();
            addressIndependentWorkerDTO.setIdDepartmentIndependentWorker(novelty.getDepartment().getIdDepartment().longValue());
            addressIndependentWorkerDTO.setIdCityIndependentWorker(novelty.getMunicipality().getIdMunicipality());
            addressIndependentWorkerDTO.setAddressIndependentWorker(novelty.getAddressContributor());
            informationIndependentWorkerDTO.setAddressIndependentWorkerDTO(addressIndependentWorkerDTO);
            informationIndependentWorkerDTO.setPhone1IndependentWorker(novelty.getPhoneContributor());
            informationIndependentWorkerDTO.setEmailIndependentWorker(novelty.getEmailContributor());
            informationIndependentWorkerDTO.setOccupation(Constant.OCCUPATION_COUNCILLOR);
            dto.setInformationIndependentWorkerDTO(informationIndependentWorkerDTO);
            dto.setIs723(is723);
            councillorService.createAffiliationStep1(dto);
            return "";
        }
        return "";
    }

    private String affiliateProvisionServicePILA(PermanentNovelty novelty){
        return "";
    }

    private ContractDataIndependentDTO buildContractorData(PermanentNovelty novelty){
        ContractDataIndependentDTO contractData = new ContractDataIndependentDTO();
        contractData.setContractQuality(Constant.CONTRACT_PRIVATE);
        contractData.setContractType(Constant.CONTRACT_TYPE_CIVIL);
        contractData.setTransportSupply(false);
        contractData.setStartDate(novelty.getInitNoveltyDate() != null ? novelty.getInitNoveltyDate() : novelty.getRegistryDate().toLocalDate().plusDays(1));
        contractData.setEndDate(contractData.getStartDate().plusMonths(1));
        contractData.setDuration(calculateDuration(contractData.getStartDate(), contractData.getEndDate()));
        contractData.setJourneyEstablished(Constant.WORKING_DAY_NO_SCHEDULE);
        BigDecimal contractTotalValue = novelty.getSalary().multiply(new BigDecimal(ChronoUnit.MONTHS.between(contractData.getStartDate(), contractData.getEndDate())));
        contractData.setContractTotalValue(contractTotalValue);
        contractData.setContractMonthlyValue(novelty.getSalary());
        contractData.setContractIbcValue(novelty.getSalary().multiply(Constant.PERCENTAGE_40));
        contractData.setEconomicActivityCode(novelty.getEconomicActivity().getEconomicActivityCode());
        return contractData;
    }

    private String calculateDuration(LocalDate startDate, LocalDate endDate){
        long monthsDuration = ChronoUnit.MONTHS.between(startDate, endDate);
        long daysDuration = ChronoUnit.DAYS.between(startDate, endDate);
        return "Meses: "+ monthsDuration +". Días: " + daysDuration;
    }

    private DataContributionVolunteerDTO buildDataContribution(PermanentNovelty novelty){
        DataContributionVolunteerDTO dataContribution = new DataContributionVolunteerDTO();
        dataContribution.setOccupation(novelty.getEconomicActivity().getEconomicActivityCode());
        dataContribution.setRisk(novelty.getRisk());
        dataContribution.setPrice(riskFeeService.getFeeByRisk(novelty.getRisk()).multiply(new BigDecimal(100)));
        dataContribution.setContractIbcValue(novelty.getSalary().multiply(Constant.PERCENTAGE_40));
        return dataContribution;
    }

    private IndependentWorkerDTO buildIndependentWorkerDTO(PermanentNovelty novelty){
        IndependentWorkerDTO independentWorkerDTO = new IndependentWorkerDTO();
        independentWorkerDTO.setIdentificationDocumentType(novelty.getContributantIdentificationType());
        independentWorkerDTO.setIdentificationDocumentNumber(novelty.getContributantIdentification());
        independentWorkerDTO.setFirstName(novelty.getContributantFirstName());
        independentWorkerDTO.setSecondName(novelty.getContributantSecondName());
        independentWorkerDTO.setSurname(novelty.getContributantSurname());
        independentWorkerDTO.setSecondSurname(novelty.getContributantSecondSurname());
        independentWorkerDTO.setDateOfBirth(BIRTHDAY_DEFAULT);
        long ageLong = ChronoUnit.YEARS.between(independentWorkerDTO.getDateOfBirth(), LocalDate.now());
        independentWorkerDTO.setAge((int) ageLong);
        independentWorkerDTO.setGender(Constant.MASCULINE_GENDER);
        independentWorkerDTO.setOtherGender("");
        independentWorkerDTO.setNationality(Constant.COLOMBIAN_NATIONALITY.toString());
        independentWorkerDTO.setHealthPromotingEntity(novelty.getHealthPromotingEntity()==null ? getIdFosyga() :
                novelty.getHealthPromotingEntity().getId());
        independentWorkerDTO.setPensionFundAdministrator(0L);
        AddressDTO addressDTO = new AddressDTO();
        addressDTO.setIdDepartment(novelty.getDepartment().getIdDepartment().longValue());
        addressDTO.setIdCity(novelty.getMunicipality().getIdMunicipality());
        addressDTO.setAddress(novelty.getAddressContributor());
        independentWorkerDTO.setAddress(addressDTO);
        independentWorkerDTO.setPhone1(novelty.getPhoneContributor());
        independentWorkerDTO.setEmail(novelty.getEmailContributor());
        independentWorkerDTO.setIdOccupation(Constant.OTHER_OCCUPATIONS_ID);
        return independentWorkerDTO;
    }

    private Long findIdHeadquarter(Affiliate affiliate){
        List<MainOffice> officeListByContributor = mainOfficeRepository.findByOfficeManager_Id(affiliate.getUserId());
        if(!officeListByContributor.isEmpty()) {
            List<MainOffice> mainOfficeList = officeListByContributor.stream().filter(office ->
                    office.getMain()).toList();
            if(!mainOfficeList.isEmpty())
                return mainOfficeList.get(0).getId();
        }
        return null;
    }

    private DependentWorkerDTO buildDependentWorkerDTO(PermanentNovelty novelty, Long idBondingType){
        DependentWorkerDTO dependentWorkerDTO = new DependentWorkerDTO();
        dependentWorkerDTO.setIdentificationDocumentType(novelty.getContributantIdentificationType());
        dependentWorkerDTO.setIdentificationDocumentNumber(novelty.getContributantIdentification());
        dependentWorkerDTO.setFirstName(novelty.getContributantFirstName());
        dependentWorkerDTO.setSecondName(novelty.getContributantSecondName());
        dependentWorkerDTO.setSurname(novelty.getContributantSurname());
        dependentWorkerDTO.setSecondSurname(novelty.getContributantSecondSurname());
        dependentWorkerDTO.setDateOfBirth(BIRTHDAY_DEFAULT);
        long ageLong = ChronoUnit.YEARS.between(dependentWorkerDTO.getDateOfBirth(), LocalDate.now());
        dependentWorkerDTO.setAge((int) ageLong);
        dependentWorkerDTO.setGender(Constant.MASCULINE_GENDER);
        dependentWorkerDTO.setNationality(Constant.COLOMBIAN_NATIONALITY);
        dependentWorkerDTO.setHealthPromotingEntity(novelty.getHealthPromotingEntity()==null ? getIdFosyga() :
                novelty.getHealthPromotingEntity().getId());
        dependentWorkerDTO.setPensionFundAdministrator(0L);
        dependentWorkerDTO.setOccupationalRiskManager(Constant.CODE_ARL);
        AddressDTO addressDTO = new AddressDTO();
        addressDTO.setIdDepartment(novelty.getDepartment().getIdDepartment().longValue());
        addressDTO.setIdCity(novelty.getMunicipality().getIdMunicipality());
        addressDTO.setAddress(novelty.getAddressContributor());
        dependentWorkerDTO.setAddress(addressDTO);
        dependentWorkerDTO.setPhone1(novelty.getPhoneContributor());
        dependentWorkerDTO.setEmail(novelty.getEmailContributor());
        dependentWorkerDTO.setIdWorkModality(2L); //Presencial
        dependentWorkerDTO.setSalary(novelty.getSalary());
        dependentWorkerDTO.setIdOccupation(findIdOccupation(idBondingType));
        dependentWorkerDTO.setUserFromRegistry(false);
        return dependentWorkerDTO;
    }

    private Long findIdOccupation(Long idbondingType){
        return switch (idbondingType.intValue()){
            case 2 -> Constant.STUDENT_DECRE055_ID; //Estudiante
            case 3 -> Constant.APPRENTICE_SENA_ID; //Aprendiz SENA
            default -> Constant.OTHER_OCCUPATIONS_ID; //Otras ocupaciones
        };
    }

    private String getSubTypeAffiliation(Short contributantType, String contributantSubtype) {
        if (contributantType.longValue() == Constant.CODE_CONTRIBUTANT_TYPE_INDEPENDENT &&
                (contributantSubtype.equals(Constant.CODE_CONTRIBUTANT_SUBTYPE_TAXI_DRIVE) ||
                contributantSubtype.equals(Constant.CODE_CONTRIBUTANT_SUBTYPE_TAXI_DRIVE_WITHOUT_PENSION)))
            return Constant.AFFILIATION_SUBTYPE_TAXI_DRIVER;

        if (contributantType.longValue() == Constant.CODE_CONTRIBUTANT_TYPE_VOLUNTEER)
            return Constant.SUBTYPE_AFFILIATE_INDEPENDENT_VOLUNTEER;

        if (contributantType.longValue() == Constant.CODE_CONTRIBUTANT_TYPE_COUNCILLOR ||
                contributantType.longValue() == Constant.CODE_CONTRIBUTANT_TYPE_EDIL)
            return Constant.SUBTYPE_AFFILIATE_INDEPENDENT_COUNCILLOR;

        return Constant.SUBTYPE_AFFILIATE_INDEPENDENT_PROVISION_SERVICES;
    }

    private Long getBondingType(Short contributantType){
        return switch (contributantType) {
            case 12, 19, 20 -> 3L; //Aprendiz
            case 21, 23, 58 -> 2L; //Estudiante
            case 3 -> 4L; //Independiente riesgo 4 y 5
            default -> 1L; //Dependiente
        };
    }

    @Override
    public List<TypeOfUpdate> getNoveltyTypes(){
        return noveltyTypeRepository.findAll().stream()
                .filter(noveltyType -> noveltyType.getGroup().equalsIgnoreCase(PERMANENT_GROUP)).toList();
    }

    @Override
    public List<NoveltyStatus> getNoveltyStatus(){
        return noveltyStatusRepository.findAll();
    }

    @Override
    public Page<NoveltyGeneralDataDTO> getConsultByFilter(FilterConsultNoveltyDTO filter){
        List<NoveltyGeneralDataDTO> response = permanentNoveltyDao.findByFilters(filter)
                .stream()
                .map(item -> NoveltyGeneralDataDTO.builder()
                        .id(item.getId())
                        .channel(item.getChannel())
                        .registryDate(item.getRegistryDate()!=null ? LocalDate.parse(item.getRegistryDate()) : null)
                        .contributorIdentificationType(item.getContributorIdentificationType())
                        .contributorIdentification(item.getContributorIdentification())
                        .nameOrCompanyName(item.getNameOrCompanyName())
                        .contributantIdentificationType(item.getContributantIdentificationType())
                        .contributantIdentification(item.getContributantIdentification())
                        .contributantName(completeContributantName(item))
                        .noveltyType(item.getNoveltyType())
                        .status(item.getStatus())
                        .causal(item.getCausal())
                        .build()).toList();

        return new PageImpl<>(response);
    }

    private String completeContributantName(ResponseConsultNoveltyDTO novelty){
        String completeName = novelty.getContributantFirstName();

        if (novelty.getContributantSecondName()!=null)
            completeName = completeName.concat(" ").concat(novelty.getContributantSecondName());

        completeName = completeName.concat(" ").concat(novelty.getContributantSurname());

        if (novelty.getContributantSecondSurname()!=null)
            completeName = completeName.concat(" ").concat(novelty.getContributantSecondSurname());

        return completeName;
    }

    private Long getIdFosyga(){
        Health healthFosyga = epsRepository.findByCodeEPS(Constant.FOSYGA_CODE_EPS).orElse(null);
        return healthFosyga!=null ? healthFosyga.getId() : 42L;
    }

}
