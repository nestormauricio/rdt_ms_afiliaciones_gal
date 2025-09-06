package com.gal.afiliaciones.infrastructure.client.generic.independentrelationship;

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
public class IndependentContractRelationshipClient {
    private final BusTokenService busTokenService;
    private final AffiliationProperties properties;
    private final PositivaInsertionLogRepository positivaInsertionLogRepository;
    private final ObjectMapper objectMapper;

    public Object insert(IndependentContractRelationshipRequest request) {
        try {
            Object response = busTokenService.exchange(
                    HttpMethod.POST,
                    properties.getIndependentContractRelationshipUrl(),
                    request,
                    Object.class
            ).block();
            String responseBody = toJson(response);
            saveLog("IndependentContractRelationshipClient", "insert", request.getIdTipoDoc(), request.getIdPersona(), null, "Trabajador Independiente", null, null, null, null, responseBody);
            return response;
        } catch (Exception ex) {
            String code = ex instanceof WebClientResponseException wcre ? String.valueOf(wcre.getStatusCode().value()) : "EX";
            String message = ex instanceof WebClientResponseException wcre ? wcre.getResponseBodyAsString() : ex.getMessage();
            saveLog("IndependentContractRelationshipClient", "insert", request.getIdTipoDoc(), request.getIdPersona(), null, "Trabajador Independiente", null, null, code, message, null);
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

    private String toJson(Object response) {
        try {
            return response != null ? objectMapper.writeValueAsString(response) : null;
        } catch (Exception e) {
            return String.valueOf(response);
        }
    }
}
