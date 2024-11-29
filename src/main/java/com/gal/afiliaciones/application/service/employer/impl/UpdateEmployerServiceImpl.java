package com.gal.afiliaciones.application.service.employer.impl;

import com.gal.afiliaciones.application.service.affiliationdependent.impl.AffiliationDependentServiceImpl;
import com.gal.afiliaciones.application.service.employer.UpdateEmployerService;
import com.gal.afiliaciones.domain.model.Department;
import com.gal.afiliaciones.domain.model.Municipality;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.DepartmentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.MunicipalityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateMercantileSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliationEmployerDomesticServiceIndependentSpecifications;
import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
import com.gal.afiliaciones.infrastructure.dto.employer.RequestUpdateDataBasicDTO;
import com.gal.afiliaciones.infrastructure.dto.employer.UpdateEmployerDataBasicDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.apache.velocity.exception.ResourceNotFoundException;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UpdateEmployerServiceImpl implements UpdateEmployerService {

    private final AffiliationDependentServiceImpl affiliationDependentService;
    private final AffiliateMercantileRepository affiliateMercantileRepository;
    private final AffiliateRepository affiliateRepository;
    private final IAffiliationEmployerDomesticServiceIndependentRepository domesticRepository;
    private final DepartmentRepository departmentRepository;
    private final MunicipalityRepository municipalityRepository;

    @Override
    public UpdateEmployerDataBasicDTO updateEmployerDataBasic(RequestUpdateDataBasicDTO dto){
        if (dto.getAffiliationSubType().equals(Constant.AFFILIATION_SUBTYPE_DOMESTIC_SERVICES)){
            Specification<Affiliate> spcAffiliate = AffiliateSpecification
                    .findDomesticEmployerByLegalRepresentative(dto.getDocumentNumberEmployer());
            Optional<Affiliate> affiliateOpt = affiliateRepository.findOne(spcAffiliate);
            if(affiliateOpt.isPresent()){
                Specification<Affiliation> spcAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications
                        .hasFiledNumber(affiliateOpt.get().getFiledNumber());
                Optional<Affiliation> affiliationOpt = domesticRepository.findOne(spcAffiliation);
            }

        } else if (dto.getAffiliationSubType().equals(Constant.SUBTYPE_AFFILLATE_EMPLOYER_MERCANTILE)) {
            Specification<Affiliate> spcAffiliate = AffiliateSpecification
                    .findMercantileByLegalRepresentative(dto.getDocumentNumberEmployer());
            Optional<Affiliate> affiliateOpt = affiliateRepository.findOne(spcAffiliate);
            if(affiliateOpt.isPresent()){
                Specification<AffiliateMercantile> spcAffiliation = AffiliateMercantileSpecification
                        .findByFieldNumber(affiliateOpt.get().getFiledNumber());
                Optional<AffiliateMercantile> affiliationOpt = affiliateMercantileRepository.findOne(spcAffiliation);
            }
        }
        return null;
    }

    @Override
    public UpdateEmployerDataBasicDTO searchEmployerDataBasic(String documentType, String documentNumber,
                                                              String affiliationSubType){

        UpdateEmployerDataBasicDTO response = new UpdateEmployerDataBasicDTO();
        if (affiliationSubType.equals(Constant.AFFILIATION_SUBTYPE_DOMESTIC_SERVICES)){
            Specification<Affiliate> spcAffiliate = AffiliateSpecification
                    .findDomesticEmployerByLegalRepresentative(documentNumber);
            Optional<Affiliate> affiliateOpt = affiliateRepository.findOne(spcAffiliate);

            if(affiliateOpt.isPresent()){
                Specification<Affiliation> spcAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications
                        .hasFieldNumber(affiliateOpt.get().getFiledNumber());
                List<Affiliation> affiliationList = domesticRepository.findAll(spcAffiliation);

                if(!affiliationList.isEmpty()){
                    response.setDocumentTypeEmployer(affiliationList.get(0).getIdentificationDocumentType());
                    response.setDocumentNumberEmployer(affiliationList.get(0).getIdentificationDocumentNumber());
                    response.setDigitVerificationEmployer(0);
                    response.setBusinessNameEmployer(affiliateOpt.get().getCompany());
                    response.setEconomicActivityListEmployer(affiliationDependentService
                            .searchEconomicActivitiesDomestic(affiliationList));
                    response.setAddressEmployer(transformAddressContactDomestic(affiliationList.get(0)));
                    response.setPhone1Employer(affiliationList.get(0).getPhone1());
                    response.setPhone2Employer(affiliationList.get(0).getPhone2());
                    response.setEmailEmployer(affiliationList.get(0).getEmail());
                    response.setAcceptDataProcessingPolicies(true);
                }
            }
        } else if (affiliationSubType.equals(Constant.SUBTYPE_AFFILLATE_EMPLOYER_MERCANTILE)) {
            Specification<AffiliateMercantile> spc = AffiliateMercantileSpecification
                    .findByPersonResponsible(documentNumber, documentType);
            List<AffiliateMercantile> affiliateMercantileList = affiliateMercantileRepository.findAll(spc);

            if (!affiliateMercantileList.isEmpty()){
                response.setDocumentTypeEmployer(affiliateMercantileList.get(0).getTypeDocumentIdentification());
                response.setDocumentNumberEmployer(affiliateMercantileList.get(0).getNumberIdentification());
                response.setDigitVerificationEmployer(affiliateMercantileList.get(0).getDigitVerificationDV());
                response.setBusinessNameEmployer(affiliateMercantileList.get(0).getBusinessName());
                response.setEconomicActivityListEmployer(affiliationDependentService
                        .searchEconomicActivitiesMercantile(affiliateMercantileList));
                response.setAddressEmployer(transformAddressContactCompanyMercantile(affiliateMercantileList.get(0)));
                response.setPhone1Employer(affiliateMercantileList.get(0).getPhoneOneContactCompany());
                response.setPhone2Employer(affiliateMercantileList.get(0).getPhoneTwoContactCompany());
                response.setEmailEmployer(affiliateMercantileList.get(0).getEmailContactCompany());
                response.setAcceptDataProcessingPolicies(true);
            }
        }

        return response;

    }

    private AddressDTO transformAddressContactCompanyMercantile(AffiliateMercantile affilation){
        AddressDTO addressDTO = new AddressDTO();
        addressDTO.setAddress(affilation.getAddressContactCompany());
        addressDTO.setIdDepartment(affilation.getIdDepartmentContactCompany());
        addressDTO.setIdCity(affilation.getIdCityContactCompany());
        addressDTO.setIdMainStreet(affilation.getIdMainStreetContactCompany());
        addressDTO.setIdNumberMainStreet(affilation.getIdNumberMainStreetContactCompany());
        addressDTO.setIdLetter1MainStreet(affilation.getIdLetter1MainStreetContactCompany());
        addressDTO.setIsBis(affilation.getIsBisContactCompany());
        addressDTO.setIdLetter2MainStreet(affilation.getIdLetter2MainStreetContactCompany());
        addressDTO.setIdCardinalPointMainStreet(affilation.getIdCardinalPointMainStreetContactCompany());
        addressDTO.setIdNum1SecondStreet(affilation.getIdNum1SecondStreetContactCompany());
        addressDTO.setIdLetterSecondStreet(affilation.getIdLetterSecondStreetContactCompany());
        addressDTO.setIdNum2SecondStreet(affilation.getIdNum2SecondStreetContactCompany());
        addressDTO.setIdCardinalPoint2(affilation.getIdCardinalPoint2ContactCompany());
        addressDTO.setIdHorizontalProperty1(affilation.getIdHorizontalProperty1ContactCompany());
        addressDTO.setIdNumHorizontalProperty1(affilation.getIdNumHorizontalProperty1ContactCompany());
        addressDTO.setIdHorizontalProperty2(affilation.getIdHorizontalProperty2ContactCompany());
        addressDTO.setIdNumHorizontalProperty2(affilation.getIdNumHorizontalProperty2ContactCompany());
        addressDTO.setIdHorizontalProperty3(affilation.getIdHorizontalProperty3ContactCompany());
        addressDTO.setIdNumHorizontalProperty3(affilation.getIdNumHorizontalProperty3ContactCompany());
        addressDTO.setIdHorizontalProperty4(affilation.getIdHorizontalProperty4ContactCompany());
        addressDTO.setIdNumHorizontalProperty4(affilation.getIdNumHorizontalProperty4ContactCompany());
        return addressDTO;
    }

    private AddressDTO transformAddressContactDomestic(Affiliation affilation){
        AddressDTO addressDTO = new AddressDTO();
        addressDTO.setAddress(affilation.getAddress());
        addressDTO.setIdDepartment(findDeparmentByName(affilation.getDepartment()));
        addressDTO.setIdCity(findCityByName(affilation.getCityMunicipality()));
        addressDTO.setIdMainStreet(affilation.getIdMainStreet());
        addressDTO.setIdNumberMainStreet(affilation.getIdNumberMainStreet());
        addressDTO.setIdLetter1MainStreet(affilation.getIdLetter1MainStreet());
        addressDTO.setIsBis(affilation.getIsBis());
        addressDTO.setIdLetter2MainStreet(affilation.getIdLetter2MainStreet());
        addressDTO.setIdCardinalPointMainStreet(affilation.getIdCardinalPointMainStreet());
        addressDTO.setIdNum1SecondStreet(affilation.getIdNum1SecondStreet());
        addressDTO.setIdLetterSecondStreet(affilation.getIdLetterSecondStreet());
        addressDTO.setIdNum2SecondStreet(affilation.getIdNum2SecondStreet());
        addressDTO.setIdCardinalPoint2(affilation.getIdCardinalPoint2());
        addressDTO.setIdHorizontalProperty1(affilation.getIdHorizontalProperty1());
        addressDTO.setIdNumHorizontalProperty1(affilation.getIdNumHorizontalProperty1());
        addressDTO.setIdHorizontalProperty2(affilation.getIdHorizontalProperty2());
        addressDTO.setIdNumHorizontalProperty2(affilation.getIdNumHorizontalProperty2());
        addressDTO.setIdHorizontalProperty3(affilation.getIdHorizontalProperty3());
        addressDTO.setIdNumHorizontalProperty3(affilation.getIdNumHorizontalProperty3());
        addressDTO.setIdHorizontalProperty4(affilation.getIdHorizontalProperty4());
        addressDTO.setIdNumHorizontalProperty4(affilation.getIdNumHorizontalProperty4());
        return addressDTO;
    }

    private Long findDeparmentByName(String name){
        Department department = departmentRepository.findByDepartmentName(name.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Department cannot exists"));

        return department.getIdDepartment().longValue();
    }

    private Long findCityByName(String name){
        Municipality municipality = municipalityRepository.findByMunicipalityName(name.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("City cannot exists"));

        return municipality.getIdMunicipality();
    }


}
