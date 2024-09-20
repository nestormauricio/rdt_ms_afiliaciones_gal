package com.gal.afiliaciones.application.service.affiliationemployerprovisionserviceindependent.impl;

import com.gal.afiliaciones.application.service.affiliationemployerprovisionserviceindependent.AffiliationEmployerProvisionServiceIndependentService;
import com.gal.afiliaciones.config.ex.AffiliationsExceptionBase;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.affiliation.ErrorAffiliationProvisionService;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.EconomicActivityStep2;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.InformationIndependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ProvisionServiceAffiliationStep1DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ProvisionServiceAffiliationStep2DTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional(noRollbackFor = AffiliationsExceptionBase.class)
public class AffiliationEmployerProvisionServiceIndependentServiceImpl implements AffiliationEmployerProvisionServiceIndependentService {

    private final IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;

    private static final String INCOMPLETE_INFORMATION = "Para continuar, asegúrate de completar todos los campos obligatorios.";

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
            // Busca la afiliación actual
            Affiliation affiliation = repositoryAffiliation.findById(dto.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Afiliación no encontrada"));

            BeanUtils.copyProperties(dto, affiliation);
            BeanUtils.copyProperties(dto.getAddressWorkDataCenterDTO(), affiliation);
            BeanUtils.copyProperties(dto.getContractorDataStep2DTO(), affiliation);
            BeanUtils.copyProperties(dto.getContractorDataStep2DTO().getAddressContractDataStep2DTO(), affiliation);

            if (dto.getEconomicActivityStep2() != null) {
                // Convierte y asigna el EconomicActivity
                EconomicActivity economicActivity = convertToEconomicActivity(dto.getEconomicActivityStep2());
                affiliation.setCodeMainEconomicActivity(economicActivity.getEconomicActivityCode());
            }

            repositoryAffiliation.save(affiliation);
            return dto;
        } catch (AffiliationError ex){
            throw new AffiliationError("Error al crear la afiliacion");
        }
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
            throw new ErrorAffiliationProvisionService(INCOMPLETE_INFORMATION);
        }

        if (surname == null || surname.trim().isEmpty() || surname.equalsIgnoreCase("SIN REPRESENTANTE LEGAL") ||
                surname.equalsIgnoreCase("SIN REPRESENTANTE")) {
            throw new ErrorAffiliationProvisionService(INCOMPLETE_INFORMATION);
        }

        String email = contractorDataDTO.getContractorDataDTO().getEmailContractor();
        if (email == null || email.trim().isEmpty() || email.equalsIgnoreCase("SIN CORREO") || !isValidEmail(email)) {
            throw new ErrorAffiliationProvisionService(INCOMPLETE_INFORMATION);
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

    private EconomicActivity convertToEconomicActivity(EconomicActivityStep2 economicActivityDTO) {
        return EconomicActivity.builder()
                .codeCIIUDecree(economicActivityDTO.getCodeCIIU())
                .classRisk(economicActivityDTO.getClassRisk())
                .codeCIIU(economicActivityDTO.getCodeCIIU())
                .additionalCode(economicActivityDTO.getAdditionalCode())
                .description(economicActivityDTO.getDescription())
                .economicActivityCode(economicActivityDTO.getEconomicActivityCode())
                .build();
    }

}
