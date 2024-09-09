package com.gal.afiliaciones.application.service.affiliationemployerprovisionserviceindependent.impl;

import com.gal.afiliaciones.application.service.affiliationemployerprovisionserviceindependent.AffiliationEmployerProvisionServiceIndependentService;
import com.gal.afiliaciones.config.ex.AffiliationsExceptionBase;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.affiliation.ErrorAffiliationProvisionService;
import com.gal.afiliaciones.config.ex.affiliation.ResponseMessageAffiliation;
import com.gal.afiliaciones.config.ex.affiliation.WSConsultIndependentWorkerFound;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliationEmployerProvisionServiceIndependentSpecifications;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ConsultIndependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.InformationIndependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ProvisionServiceAffiliationStep1DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ProvisionServiceAffiliationStep2DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ResponseConsultWorkerDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(noRollbackFor = AffiliationsExceptionBase.class)
public class AffiliationEmployerProvisionServiceIndependentServiceImpl implements AffiliationEmployerProvisionServiceIndependentService {

    private final GenericWebClient webClient;
    private final IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;
    private final AffiliateRepository iAffiliateRepository;


    private static final List<Long> arrayCausal = new ArrayList<>(Arrays.asList(1L, 2L, 3L));

    @Override
    public ProvisionServiceAffiliationStep1DTO createAffiliationProvisionServiceStep1(ProvisionServiceAffiliationStep1DTO dto) {
        validateContractorData(dto);
        validateIndependentWorkerData(dto.getInformationIndependentWorkerDTO());
        Affiliation affiliationProvisionServiceStep1 = new Affiliation();
        BeanUtils.copyProperties(dto, affiliationProvisionServiceStep1);
        BeanUtils.copyProperties(dto.getContractorDataDTO(), affiliationProvisionServiceStep1);
        BeanUtils.copyProperties(dto.getInformationIndependentWorkerDTO(), affiliationProvisionServiceStep1);
        BeanUtils.copyProperties(dto.getInformationIndependentWorkerDTO().getAddressIndependentWorkerDTO(), affiliationProvisionServiceStep1);
        repositoryAffiliation.save(affiliationProvisionServiceStep1);
        return dto;

    }

    @Override
    public ProvisionServiceAffiliationStep2DTO createAffiliationProvisionServiceStep2(ProvisionServiceAffiliationStep2DTO dto) {
        try {
            Affiliation affiliation = new Affiliation();
            BeanUtils.copyProperties(dto, affiliation);
            BeanUtils.copyProperties(dto.getAddressWorkDataCenterDTO(), affiliation);
            BeanUtils.copyProperties(dto.getContractorDataStep2DTO(), affiliation);
            BeanUtils.copyProperties(dto.getEconomicActivityStep2(), affiliation);
            BeanUtils.copyProperties(dto.getContractorDataStep2DTO().getAddressContractDataStep2DTO(), affiliation);
            repositoryAffiliation.save(affiliation);
            return dto;
        } catch (AffiliationError ex){
            throw new AffiliationError("Error al crear la afiliacion");
        }
    }

    @Override
    public Object responseFoundAffiliate(String identificationType, String identificationNumber) {
        Specification<Affiliate> byIdentification = AffiliationEmployerProvisionServiceIndependentSpecifications.byIdentification(identificationNumber);
        Optional<Affiliate> affiliate = iAffiliateRepository.findOne(byIdentification);
        if (iAffiliateRepository.count(byIdentification) > 0) {
            return affiliate;
        }
        ConsultIndependentWorkerDTO consultIndependentWorkerDTO = new ConsultIndependentWorkerDTO();
        consultIndependentWorkerDTO.setWorkerDocumentType(identificationType);
        consultIndependentWorkerDTO.setWorkerDocumentNumber(identificationNumber);
        ResponseConsultWorkerDTO consultWorkerDTO = webClient.consultWorkerDTO(consultIndependentWorkerDTO);
        if (consultWorkerDTO != null && arrayCausal.contains(consultWorkerDTO.getCausal())){
            throw new WSConsultIndependentWorkerFound("Ten en cuenta, Te encuentras afiliado a otra ARL, para afiliarte debes realizar " +
                    "el traslado de tu afiliación con todos tus contratos a nuestra ARL.");
        }
        throw new ResponseMessageAffiliation(Constant.AFFILIATE_NOT_FOUND_MESSAGE);
    }

    void validateContractorData(ProvisionServiceAffiliationStep1DTO contractorDataDTO) {
        if (contractorDataDTO == null) {
            throw new ErrorAffiliationProvisionService("Los datos del contratante no pueden ser nulos.");
        }

        String razonSocial = contractorDataDTO.getContractorDataDTO().getCompanyName();
        if (razonSocial == null || razonSocial.trim().isEmpty() || razonSocial.equalsIgnoreCase("SIN RAZON SOCIAL") ||
                razonSocial.equalsIgnoreCase("SIN RAZON") || razonSocial.equalsIgnoreCase("SIN NOMBRE")) {
            throw new ErrorAffiliationProvisionService("Atención. Para continuar, asegúrate de completar todos los campos obligatorios.");
        }

        String identificationDocumentTypeRepLegal = contractorDataDTO.getContractorDataDTO().getIdentificationDocumentTypeLegalRepresentative();
        String identificationDocumentNumberRepLegal = contractorDataDTO.getContractorDataDTO().getIdentificationDocumentNumberContractorLegalRepresentative();
        if (identificationDocumentTypeRepLegal == null || identificationDocumentTypeRepLegal.trim().isEmpty()) {
            throw new ErrorAffiliationProvisionService("El tipo de documento del representante legal es obligatorio.");
        }

        if (identificationDocumentNumberRepLegal == null || identificationDocumentNumberRepLegal.matches("^(\\d)\\1{2,}$")) {
            throw new ErrorAffiliationProvisionService("El documento del representante legal debe tener una estructura válida, por favor actualízala antes de continuar.");
        }

        String firstName = contractorDataDTO.getContractorDataDTO().getFirstNameContractor();
        String surname = contractorDataDTO.getContractorDataDTO().getSurnameContractor();
        if (firstName == null || firstName.trim().isEmpty() || firstName.equalsIgnoreCase("SIN REPRESENTANTE LEGAL") ||
                firstName.equalsIgnoreCase("SIN REPRESENTANTE")) {
            throw new ErrorAffiliationProvisionService("Para continuar, asegúrate de completar todos los campos obligatorios.");
        }

        if (surname == null || surname.trim().isEmpty() || surname.equalsIgnoreCase("SIN REPRESENTANTE LEGAL") ||
                surname.equalsIgnoreCase("SIN REPRESENTANTE")) {
            throw new ErrorAffiliationProvisionService("Para continuar, asegúrate de completar todos los campos obligatorios.");
        }

        String email = contractorDataDTO.getContractorDataDTO().getEmailContractor();
        if (email == null || email.trim().isEmpty() || email.equalsIgnoreCase("SIN CORREO") || !isValidEmail(email)) {
            throw new ErrorAffiliationProvisionService("Para continuar, asegúrate de completar todos los campos obligatorios.");
        }
    }

    private void validateIndependentWorkerData(InformationIndependentWorkerDTO independentWorkerDTO) {
        if (independentWorkerDTO == null) {
            throw new ErrorAffiliationProvisionService("Los datos del trabajador independiente no pueden ser nulos.");
        }

    }

    boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        Pattern pattern = Pattern.compile(emailRegex);
        if (email == null) {
            return false;
        }
        return pattern.matcher(email).matches();
    }


}
