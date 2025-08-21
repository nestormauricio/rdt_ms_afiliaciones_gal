package com.gal.afiliaciones.infrastructure.client.generic.legalrepresentative;

import com.gal.afiliaciones.config.util.AffiliationProperties;
import com.gal.afiliaciones.infrastructure.client.generic.employer.EmployerRequest;
import com.gal.afiliaciones.infrastructure.security.BusTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class InsertLegalRepresentativeClient {

    private final BusTokenService busTokenService;
    private final AffiliationProperties properties;

    public Mono<Object> insertLegalRepresentative(LegalRepresentativeRequest request) {
        String url = properties.getLegalRepresentativeUrl();
        return busTokenService
                .exchange(HttpMethod.POST, url, request, Object.class);
    }

}
