package com.gal.afiliaciones.application.service.workermanagement.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gal.afiliaciones.application.service.workermanagement.WorkerManagementService;
import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.config.ex.Error.Type;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationNotFoundError;
import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.domain.model.Occupation;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.OccupationRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliationDependentSpecification;
import com.gal.afiliaciones.infrastructure.dto.RegistryOfficeDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationdependent.DependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.workermanagement.FiltersWorkerManagementDTO;
import com.gal.afiliaciones.infrastructure.dto.workermanagement.WorkerManagementDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WorkerManagementServiceImpl implements WorkerManagementService {

    private final AffiliateRepository affiliateRepository;
    private final AffiliationDependentRepository affiliationDependentRepository;
    private final OccupationRepository occupationRepository;
    private final GenericWebClient webClient;

    @Override
    public List<WorkerManagementDTO> findWorkersByEmployer(FiltersWorkerManagementDTO filters){

        String documentNumberEmployer = findEmployerByLegalRepresentative(filters.getIdentificationDocumentNumberEmployer(),
                filters.getAffiliationTypeEmployer());

        if(documentNumberEmployer.isBlank())
            throw new AffiliateNotFoundException("Contratante no existente");

        Specification<Affiliate> specAffiliation = AffiliateSpecification
                .findDependentsByEmployer(documentNumberEmployer);
        List<Affiliate> affiliateList = affiliateRepository.findAll(specAffiliation);

        return mapperDataWorkers(filters, affiliateList, documentNumberEmployer);
    }

    private List<WorkerManagementDTO> mapperDataWorkers(FiltersWorkerManagementDTO filters, List<Affiliate> affiliateList,
                                                        String documentNumberEmployer){
        if(affiliateList.isEmpty())
            return new ArrayList<>();

        //Consulta todos los trabajadores
        if(filters.getStartContractDate()==null && filters.getEndContractDate()==null && filters.getStatus()==null &&
                filters.getIdentificationDocumentType()==null && filters.getIdentificationDocumentNumber()==null &&
                filters.getIdbondingType()==null) {
            return findAllWorkers(affiliateList);
        }else{
            //Consulta con filtros
            return findWorkersByFilters(filters, documentNumberEmployer);
        }
    }

    private List<WorkerManagementDTO> findAllWorkers(List<Affiliate> affiliateList){
        List<WorkerManagementDTO> response = new ArrayList<>();
        affiliateList.forEach(affiliate -> {
            Specification<AffiliationDependent> specAffiliationDependent = AffiliationDependentSpecification.findByFieldNumber(affiliate.getFiledNumber());
            Optional<AffiliationDependent> optionalAffiliationDependent = affiliationDependentRepository.findOne(specAffiliationDependent);

            if (optionalAffiliationDependent.isPresent()) {
                AffiliationDependent affiliation = optionalAffiliationDependent.get();
                WorkerManagementDTO workerManagementDTO = new WorkerManagementDTO();
                workerManagementDTO.setIdentificationDocumentType(affiliation.getIdentificationDocumentType());
                workerManagementDTO.setIdentificationDocumentNumber(affiliation.getIdentificationDocumentNumber());
                workerManagementDTO.setCompleteName(concatCompleteName(affiliation.getFirstName(),
                        affiliation.getSecondName(), affiliation.getSurname(), affiliation.getSecondSurname()));
                workerManagementDTO.setOccupation(findOccupationById(affiliation.getIdOccupation()));
                workerManagementDTO.setStartContractDate(affiliation.getCoverageDate().toString());
                workerManagementDTO.setEndContractDate(affiliation.getEndDate() != null ? affiliation.getEndDate().toString() : "No registra");
                workerManagementDTO.setStatus(affiliate.getAffiliationStatus());
                workerManagementDTO.setFiledNumber(affiliate.getFiledNumber());
                workerManagementDTO.setAffiliationType(affiliate.getAffiliationType());
                workerManagementDTO.setAffiliationSubType(affiliate.getAffiliationSubType());
                workerManagementDTO.setIdAffiliate(affiliate.getIdAffiliate());
                response.add(workerManagementDTO);
            }
        });
        return response;
    }

    private List<WorkerManagementDTO> findWorkersByFilters(FiltersWorkerManagementDTO filters, String documentNumberEmployer){
        List<WorkerManagementDTO> response = new ArrayList<>();

        String startCoverageDate = "";
        if(filters.getStartContractDate()!=null)
            startCoverageDate = filters.getStartContractDate().toString();

        String endCoverageDate = "";
        if(filters.getEndContractDate()!=null)
            endCoverageDate = filters.getEndContractDate().toString();


        List<Map<String, String>> mapSearch = affiliationDependentRepository.findWorkersByFilters(
                documentNumberEmployer, startCoverageDate,
                endCoverageDate, filters.getStatus(), filters.getIdentificationDocumentType(),
                filters.getIdentificationDocumentNumber(), filters.getIdbondingType());
        if(!mapSearch.isEmpty()) {
            mapSearch.forEach(workerMap -> {
                WorkerManagementDTO workerData = new WorkerManagementDTO();
                workerData.setIdentificationDocumentType(workerMap.get("identification_type"));
                workerData.setIdentificationDocumentNumber(workerMap.get("identification_number"));
                workerData.setCompleteName(workerMap.get("complete_name"));
                workerData.setOccupation(workerMap.get("occupation"));
                workerData.setStartContractDate(workerMap.get("coverage_date"));
                workerData.setEndContractDate(workerMap.get("end_date"));
                workerData.setStatus(workerMap.get("affiliation_status"));
                workerData.setFiledNumber(workerMap.get("filed_number"));
                workerData.setAffiliationType(workerMap.get("affiliation_type"));
                workerData.setAffiliationSubType(workerMap.get("affiliation_subtype"));
                workerData.setIdAffiliate(Long.parseLong(workerMap.get("idAffiliate")));
                response.add(workerData);
            });
        }
        return response;
    }

    private String findEmployerByLegalRepresentative(String identificationNumber, String affiliationType){
        List<Affiliate> affiliateList = new ArrayList<>();
        if (affiliationType.equals(Constant.AFFILIATION_SUBTYPE_DOMESTIC_SERVICES)){
            Specification<Affiliate> specAffiliate = AffiliateSpecification
                    .findDomesticEmployerByLegalRepresentative(identificationNumber);
            affiliateList = affiliateRepository.findAll(specAffiliate);
        } else if (affiliationType.equals(Constant.SUBTYPE_AFFILLATE_EMPLOYER_MERCANTILE)){
            Specification<Affiliate> specAffiliate = AffiliateSpecification
                    .findMercantileByLegalRepresentative(identificationNumber);
            affiliateList = affiliateRepository.findAll(specAffiliate);
        }

        if(affiliateList.isEmpty())
            return "";

        return affiliateList.get(0).getNitCompany();

    }

    private String concatCompleteName(String firstName, String secondName, String surname, String secondSurname){
        String completeName = firstName + " ";
        if(secondName!=null)
            completeName = completeName + secondName + " ";

        completeName = completeName + surname + " ";

        if(secondSurname!=null)
            completeName = completeName + secondSurname;

        return completeName;
    }

    private String findOccupationById(Long idOccupation){
        Occupation occupation = occupationRepository.findById(idOccupation)
                .orElse(null);

        if(occupation!=null)
            return capitalize(occupation.getNameOccupation());

        return "";
    }

    public static String capitalize(String inputString) {

        if(inputString!=null && !inputString.isEmpty()) {
            return inputString.substring(0,1).toUpperCase() + inputString.substring(1).toLowerCase();
        }
        return "";

    }

    @Override
    public BodyResponseConfig findDataDependentById(String filedNumber){
        BodyResponseConfig response = new BodyResponseConfig<>();
        AffiliationDependent affiliationDependent = new AffiliationDependent();

        Specification<AffiliationDependent> specAffiliationDependent = AffiliationDependentSpecification
                .findByFieldNumber(filedNumber);
        Optional<AffiliationDependent> optionalAffiliationDependent = affiliationDependentRepository.findOne(specAffiliationDependent);

        if (optionalAffiliationDependent.isEmpty())
            throw new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND);

        BeanUtils.copyProperties(optionalAffiliationDependent.get(), affiliationDependent);

        //Consultar registraduria
        if(!isUserNameCorrect(optionalAffiliationDependent.get())){
            response.setMessage("La información actual del trabajador no " +
                    "coincide con la información de la registraduría, por lo anterior debe ser actualizada.");
        }

        response.setData(affiliationDependent);
        return response;
    }

    private boolean isUserNameCorrect(AffiliationDependent affiliation){
        //Consultar registraduria
        DependentWorkerDTO responseRegistry = searchUserInNationalRegistry(affiliation.getIdentificationDocumentNumber());

        if(responseRegistry.getFirstName()!=null && !responseRegistry.getFirstName().equalsIgnoreCase(affiliation.getFirstName()))
            return false;

        if(responseRegistry.getSecondName()!=null && !responseRegistry.getSecondName().equalsIgnoreCase(affiliation.getSecondName()))
            return false;

        if(responseRegistry.getSurname()!=null && !responseRegistry.getSurname().equalsIgnoreCase(affiliation.getSurname()))
            return false;

        if(responseRegistry.getSecondSurname()!=null && !responseRegistry.getSecondSurname().equalsIgnoreCase(affiliation.getSecondSurname()))
            return false;

        return true;
    }

    private DependentWorkerDTO searchUserInNationalRegistry(String identificationNumber){
        DependentWorkerDTO userRegistry = new DependentWorkerDTO();

        List<RegistryOfficeDTO> registries = webClient.searchNationalRegistry(identificationNumber);

        ObjectMapper mapper = new ObjectMapper();
        List<RegistryOfficeDTO> registryOfficeDTOS = mapper.convertValue(registries,
                new TypeReference<List<RegistryOfficeDTO>>() {
                });

        if(!registryOfficeDTOS.isEmpty()){
            RegistryOfficeDTO registry = registryOfficeDTOS.get(0);
            userRegistry.setIdentificationDocumentType(Constant.CC);
            userRegistry.setIdentificationDocumentNumber(identificationNumber);
            userRegistry.setFirstName(registry.getFirstName());
            userRegistry.setSecondName(registry.getSecondName());
            userRegistry.setSurname(registry.getFirstLastName());
            userRegistry.setSecondSurname(registry.getSecondLastName());
            userRegistry.setDateOfBirth(LocalDate.parse(registry.getBirthDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            userRegistry.setGender(registry.getGender()!=null ? registry.getGender().substring(0,1): "");
            userRegistry.setNationality("1");
        }

        return userRegistry;
    }

}
