package com.gal.afiliaciones.infrastructure.client.generic.independentrelationship;

import com.gal.afiliaciones.config.util.AffiliationProperties;
import com.gal.afiliaciones.application.service.positiva.PositivaLogService;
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
    private final PositivaLogService positivaLogService;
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
            Integer result = com.gal.afiliaciones.application.service.positiva.PositivaResultUtil.deriveResultCode(response);
            positivaLogService.save("IndependentContractRelationshipClient", "insert", request.getIdTipoDoc(), request.getIdPersona(), null, "Trabajador Independiente", null, null, null, null, responseBody, result);
            return response;
        } catch (Exception ex) {
            String code = ex instanceof WebClientResponseException wcre ? String.valueOf(wcre.getStatusCode().value()) : "EX";
            String message = ex instanceof WebClientResponseException wcre ? wcre.getResponseBodyAsString() : ex.getMessage();
            positivaLogService.save("IndependentContractRelationshipClient", "insert", request.getIdTipoDoc(), request.getIdPersona(), null, "Trabajador Independiente", null, null, code, message, null, -1);
            throw ex;
        }
    }

    private String toJson(Object response) {
        try {
            return response != null ? objectMapper.writeValueAsString(response) : null;
        } catch (Exception e) {
            return String.valueOf(response);
        }
    }
}
