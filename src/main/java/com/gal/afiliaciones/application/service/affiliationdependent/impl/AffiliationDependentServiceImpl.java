package com.gal.afiliaciones.application.service.affiliationdependent.impl;

import com.gal.afiliaciones.application.service.affiliate.AffiliateService;
import com.gal.afiliaciones.application.service.affiliate.MainOfficeService;
import com.gal.afiliaciones.application.service.affiliationdependent.AffiliationDependentService;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.domain.model.BondingTypeDependent;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.WorkModality;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.MainOffice;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.dependent.BondingTypeDependentDao;
import com.gal.afiliaciones.infrastructure.dao.repository.dependent.WorkModalityDao;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateMercantileSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliationEmployerDomesticServiceIndependentSpecifications;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationdependent.AffiliationDependentDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationdependent.DependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationdependent.MainOfficeDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AffiliationDependentServiceImpl implements AffiliationDependentService {

    private final BondingTypeDependentDao bondingTypeDependentDao;
    private final IUserPreRegisterRepository iUserPreRegisterRepository;
    private final IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;
    private final MainOfficeService mainOfficeService;
    private final AffiliateMercantileRepository affiliateMercantileRepository;
    private final AffiliationDependentRepository dependentRepository;
    private final AffiliateService affiliateService;
    private final FiledService filedService;
    private final AffiliateRepository affiliateRepository;
    private final WorkModalityDao workModalityDao;

    @Override
    public List<BondingTypeDependent> findAll(){
        return bondingTypeDependentDao.findAll();
    }

    @Override
    public DependentWorkerDTO consultUser(String documentType, String documentNumber){
        DependentWorkerDTO response = new DependentWorkerDTO();

        Specification<Affiliate> specAffiliate = AffiliateSpecification
                .findByDependent(documentNumber, documentType);
        Optional<Affiliate> affiliate = affiliateRepository.findOne(specAffiliate);

        if(affiliate.isPresent())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El documento " + documentType + " " +
                    documentNumber + " ya tiene una relacion laboral activa en la ARL.");

        Specification<UserMain> spUserMain = UserSpecifications.hasDocumentTypeAndNumber(documentType, documentNumber);
        Optional<UserMain> userPreregister = iUserPreRegisterRepository.findOne(spUserMain);

        Specification<Affiliation> specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications
                .findOnlyByDocumentTypeAndNumber(documentNumber, documentType);
        List<Affiliation> userAffiliation = repositoryAffiliation.findAll(specAffiliation);

        if(userPreregister.isEmpty() && userAffiliation.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El documento " + documentType + ": " +
                    documentNumber + " no ha sido encontrado. Para continuar con la afiliación usando los " +
                    "datos ingresados, haz clic en Continuar.");

        if(userPreregister.isPresent()){
            response = mapperUserPreregisterToResponse(userPreregister.get());
        } else {
            validateARL(userAffiliation);
            AddressDTO addressDTO = new AddressDTO();
            BeanUtils.copyProperties(userAffiliation.get(0), response);
            BeanUtils.copyProperties(userAffiliation.get(0), addressDTO);
            if(userAffiliation.get(0).getAge() == null || userAffiliation.get(0).getAge().isEmpty())
                response.setAge(calculateAge(userAffiliation.get(0).getDateOfBirth()));
            else
                response.setAge(Integer.parseInt(userAffiliation.get(0).getAge()));
            response.setAddress(addressDTO);
        }

        response.setIdentificationDocumentType(documentType);
        response.setIdentificationDocumentNumber(documentNumber);
        return response;
    }

    private DependentWorkerDTO mapperUserPreregisterToResponse(UserMain userMain){
        DependentWorkerDTO userResponse = new DependentWorkerDTO();
        BeanUtils.copyProperties(userMain, userResponse);
        userResponse.setDateOfBirth(userMain.getDateBirth());
        userResponse.setGender(userMain.getSex());
        userResponse.setOtherGender(userMain.getOtherSex());
        userResponse.setPhone1(userMain.getPhoneNumber());
        userResponse.setPhone2(userMain.getPhoneNumber2());
        AddressDTO addressDTO = new AddressDTO();
        BeanUtils.copyProperties(userMain, addressDTO);
        userResponse.setAddress(addressDTO);
        if(userMain.getAge() == null)
            userResponse.setAge(calculateAge(userMain.getDateBirth()));

        return userResponse;
    }

    private Integer calculateAge(LocalDate dateBirth){
        LocalDate currentDate = LocalDate.now();
        if (dateBirth != null) {
            return Period.between(dateBirth, currentDate).getYears();
        }
        return null;
    }

    @Override
    public DependentWorkerDTO preloadUserNotExists(String documentType, String documentNumber){
        DependentWorkerDTO response = new DependentWorkerDTO();
        response.setIdentificationDocumentType(documentType);
        response.setIdentificationDocumentNumber(documentNumber);
        return response;
    }

    private void validateARL(List<Affiliation> userAffiliation){
        List<Affiliation> invalidAffiliation = userAffiliation.stream().filter(affiliation ->
                affiliation.getCurrentARL()!=null && !affiliation.getCurrentARL().equals(Constant.CODE_ARL)).toList();

        if(!invalidAffiliation.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El documento " + userAffiliation.get(0)
                    .getIdentificationDocumentType() + " " + userAffiliation.get(0).getIdentificationDocumentNumber() +
                    " ya cuenta con una relacion laboral en otra arl. Solicita el traslado.");
    }

    @Override
    public List<MainOfficeDTO> consultHeadquarters(String documentType, String documentNumber, String affiliationSubtype){
        List<MainOfficeDTO> headquarterList = new ArrayList<>();
        if(affiliationSubtype.equals(Constant.SUBTYPE_AFFILLATE_EMPLOYER_MERCANTILE)){
            Specification<AffiliateMercantile> specAffiliation = AffiliateMercantileSpecification
                    .findByPersonResponsible(documentNumber, documentType);
            List<AffiliateMercantile> affiliationList = affiliateMercantileRepository.findAll(specAffiliation);
            if(!affiliationList.isEmpty())
                headquarterList = searchHeadquartersMercantile(affiliationList);
        } else if (affiliationSubtype.equals(Constant.AFFILIATION_SUBTYPE_DOMESTIC_SERVICES)){
            Specification<Affiliation> specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications
                    .findOnlyByDocumentTypeAndNumber(documentNumber, documentType);
            List<Affiliation> affiliationList = repositoryAffiliation.findAll(specAffiliation);
            if(!affiliationList.isEmpty())
                headquarterList = searchHeadquartersDomestic(affiliationList);
        }
        return headquarterList;
    }

    private List<MainOfficeDTO> searchHeadquartersDomestic(List<Affiliation> affiliationList){
        List<MainOfficeDTO> response = new ArrayList<>();
        affiliationList.forEach(affiliation -> {
            Long idHeadquarter = affiliation.getIdMainHeadquarter();
            if(idHeadquarter!=null) {
                MainOffice mainOffice = mainOfficeService.findById(idHeadquarter);
                MainOfficeDTO mainOfficeDTO = new MainOfficeDTO();
                BeanUtils.copyProperties(mainOffice, mainOfficeDTO);
                response.add(mainOfficeDTO);
            }
        });
        return response;
    }

    private List<MainOfficeDTO> searchHeadquartersMercantile(List<AffiliateMercantile> affiliationList){
        List<MainOfficeDTO> response = new ArrayList<>();
        affiliationList.forEach(affiliation -> {
            Long idHeadquarter = affiliation.getIdMainHeadquarter();
            if(idHeadquarter!=null) {
                MainOffice mainOffice = mainOfficeService.findById(idHeadquarter);
                MainOfficeDTO mainOfficeDTO = new MainOfficeDTO();
                BeanUtils.copyProperties(mainOffice, mainOfficeDTO);
                response.add(mainOfficeDTO);
            }
        });
        return response;
    }

    @Override
    @Transactional
    public AffiliationDependent createAffiliation(AffiliationDependentDTO dto){

        //Mapeo campos afiliacion independiente
        AffiliationDependent affiliation = new AffiliationDependent();
        BeanUtils.copyProperties(dto, affiliation);
        BeanUtils.copyProperties(dto.getWorker(), affiliation);
        BeanUtils.copyProperties(dto.getWorker().getAddress(), affiliation);

        //Generar radicado
        String filedNumber = filedService.getNextFiledNumberAffiliation();

        affiliation.setFiledNumber(filedNumber);
        AffiliationDependent responseAffiliation = dependentRepository.save(affiliation);

        //Guardar afiliacion general
        saveAffiliate(dto, filedNumber);
        return responseAffiliation;

    }

    private Affiliate saveAffiliate(AffiliationDependentDTO dto, String filedNumber){
        Specification<Affiliate> specAffiliation = AffiliateSpecification
                .findByEmployer(dto.getIdentificationNumberEmployer());
        List<Affiliate> affiliateList = affiliateRepository.findAll(specAffiliation);

        List<Affiliate> affiliatesEmployer = new ArrayList<>();
        if(!affiliateList.isEmpty()) {
            affiliatesEmployer = affiliateList.stream().filter(affiliate ->
                    affiliate.getAffiliationType().contains(Constant.TYPE_AFFILLATE_EMPLOYER)).toList();

            if(affiliatesEmployer.isEmpty())
                throw new AffiliationError("Se encontro informacion del empleador");
        }

        Affiliate newAffiliate = new Affiliate();
        newAffiliate.setDocumentType(dto.getWorker().getIdentificationDocumentType());
        newAffiliate.setCompany(affiliatesEmployer.get(0).getCompany());
        newAffiliate.setNitCompany(affiliatesEmployer.get(0).getNitCompany());
        newAffiliate.setDocumentNumber(dto.getWorker().getIdentificationDocumentNumber());
        newAffiliate.setAffiliationType(Constant.TYPE_AFFILLATE_DEPENDENT);
        newAffiliate.setAffiliationDate(LocalDateTime.now());
        newAffiliate.setAffiliationStatus(Constant.AFFILIATION_STATUS_ACTIVE);
        newAffiliate.setAffiliationCancelled(false);
        newAffiliate.setStatusDocument(false);
        newAffiliate.setFiledNumber(filedNumber);
        newAffiliate.setIdPolicy(affiliatesEmployer.get(0).getIdPolicy());
        return affiliateService.createAffiliate(newAffiliate);
    }

    @Override
    public List<WorkModality> findAlllWorkModalities(){
        return workModalityDao.findAll();
    }

}
