package com.gal.afiliaciones.application.service.affiliationtaxidriverindependent.impl;

import com.gal.afiliaciones.application.service.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentService;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentDAO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentCreateDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentPreLoadDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AffiliationTaxiDriverIndependentServiceImpl implements AffiliationTaxiDriverIndependentService {

    private final AffiliationTaxiDriverIndependentDAO dao;

    @Override
    public void createAffiliation(AffiliationTaxiDriverIndependentCreateDTO dto) {
        // Obtener el UserMain
        UserMain userMain = dao.findPreloadedData(dto.getIdentificationDocumentType(), dto.getIdentificationDocumentNumber())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario no encontrado para realizar la afiliación"));

        // Crear la entidad Affiliate y asignar el userId
        Affiliate affiliate = convertToEntity(dto);
        affiliate.setUserId(userMain.getId());

        dao.createAffiliation(affiliate);
    }

    @Override
    public Optional<AffiliationTaxiDriverIndependentPreLoadDTO> preloadAffiliationData(String identificationType, String identification) {
        // Obtener el UserMain
        UserMain userMain = dao.findPreloadedData(identificationType, identification)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario no encontrado o inexistente"));

        // Verificar si el usuario está pre-registrado
        if (Boolean.FALSE.equals(userMain.getStatusPreRegister())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El usuario no está pre-registrado para la afiliación como taxista independiente");
        }

        return Optional.of(convertToPreloadDTO(userMain));
    }

    private Affiliate convertToEntity(AffiliationTaxiDriverIndependentCreateDTO affiliationTaxiDriverIndependentCreateDTO) {
        return Affiliate.builder()
                .documentType(affiliationTaxiDriverIndependentCreateDTO.getIdentificationDocumentType())
                .documentNumber(affiliationTaxiDriverIndependentCreateDTO.getIdentificationDocumentNumber())
                .company(affiliationTaxiDriverIndependentCreateDTO.getCompanyName())
                .affiliationType(Constant.AFFILIATE_TIPY_TAXISTA) // Uso de la constante para el tipo de afiliación
                .affiliationStatus(Constant.AFFILIATION_STATUS_ACTIVE) // Uso de la constante para el estado de afiliación
                .affiliationDate(LocalDateTime.now())
                .coverageStartDate(LocalDate.now())
                .build();
    }

    private AffiliationTaxiDriverIndependentPreLoadDTO convertToPreloadDTO(UserMain userMain) {
        return AffiliationTaxiDriverIndependentPreLoadDTO.builder()
                .identificationDocumentType(userMain.getIdentificationType())
                .identificationDocumentNumber(userMain.getIdentification())
                .verificationDigit(userMain.getVerificationDigit() != null ? userMain.getVerificationDigit().toString() : null)
                .companyName(userMain.getCompanyName())
                .firstName(userMain.getFirstName())
                .secondName(userMain.getSecondName())
                .surname(userMain.getSurname())
                .secondSurname(userMain.getSecondSurname())
                .email(userMain.getEmail())
                .currentARL(userMain.getProfile())
                .build();
    }

}
