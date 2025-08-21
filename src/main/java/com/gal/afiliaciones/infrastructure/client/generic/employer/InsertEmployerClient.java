package com.gal.afiliaciones.infrastructure.client.generic.employer;

import com.gal.afiliaciones.config.util.AffiliationProperties;
import com.gal.afiliaciones.infrastructure.client.generic.person.PersonRequest;
import com.gal.afiliaciones.infrastructure.security.BusTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class InsertEmployerClient {

    private final BusTokenService busTokenService;
    private final AffiliationProperties properties;

    public Mono<Object> insertEmployer(EmployerRequest request) {
        String url = properties.getBusUrlEmployer();
        return busTokenService
                .exchange(HttpMethod.POST, url, request, Object.class);
    }
}
