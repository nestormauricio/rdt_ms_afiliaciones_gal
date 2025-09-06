package com.gal.afiliaciones.infrastructure.client.generic.legalrepresentative;

import com.gal.afiliaciones.config.util.AffiliationProperties;
import com.gal.afiliaciones.domain.model.PositivaInsertionLog;
import com.gal.afiliaciones.infrastructure.dao.repository.positiva.PositivaInsertionLogRepository;
import com.gal.afiliaciones.infrastructure.security.BusTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class InsertLegalRepresentativeClient {

    private final BusTokenService busTokenService;
    private final AffiliationProperties properties;
    private final PositivaInsertionLogRepository positivaInsertionLogRepository;
    private final ObjectMapper objectMapper;

    public Object insertLegalRepresentative(LegalRepresentativeRequest request) {
        String url = properties.getLegalRepresentativeUrl();
        try {
            Object response = busTokenService
                    .exchange(HttpMethod.POST, url, request, Object.class).block();
            String responseBody = toJson(response);
            saveLog("InsertLegalRepresentativeClient", "insertLegalRepresentative", request.getIdTipoDoc(), request.getIdPersona(), buildFullName(request), null, null, null, null, null, responseBody);
            return response;
        } catch (Exception ex) {
            String code = ex instanceof WebClientResponseException wcre ? String.valueOf(wcre.getStatusCode().value()) : "EX";
            String message = ex instanceof WebClientResponseException wcre ? wcre.getResponseBodyAsString() : ex.getMessage();
            saveLog("InsertLegalRepresentativeClient", "insertLegalRepresentative", request.getIdTipoDoc(), request.getIdPersona(), buildFullName(request), null, null, null, code, message, null);
            throw ex;
        }
    }

    private void saveLog(String serviceName, String operation, String docType, String docNumber, String fullName,
                         String affiliationType, String affiliationSubtype, String filedNumber,
                         String errorCode, String errorMessage, String responseBody) {
        PositivaInsertionLog log = PositivaInsertionLog.builder()
                .serviceName(serviceName)
                .operation(operation)
                .documentType(docType)
                .documentNumber(docNumber)
                .fullName(fullName)
                .affiliationType(affiliationType)
                .affiliationSubtype(affiliationSubtype)
                .filedNumber(filedNumber)
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .responseBody(responseBody)
                .build();
        positivaInsertionLogRepository.save(log);
    }

    private String buildFullName(LegalRepresentativeRequest request) {
        String nombre1 = request.getNombre1() != null ? request.getNombre1() : "";
        String nombre2 = request.getNombre2() != null ? request.getNombre2() : "";
        String apellido1 = request.getApellido1() != null ? request.getApellido1() : "";
        String apellido2 = request.getApellido2() != null ? request.getApellido2() : "";
        String fullName = (nombre1 + " " + nombre2 + " " + apellido1 + " " + apellido2).trim();
        return fullName.isEmpty() ? null : fullName.replaceAll("\\s+", " ");
    }

    private String toJson(Object response) {
        try {
            return response != null ? objectMapper.writeValueAsString(response) : null;
        } catch (Exception e) {
            return String.valueOf(response);
        }
    }

}
