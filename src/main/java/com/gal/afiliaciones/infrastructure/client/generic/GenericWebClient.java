package com.gal.afiliaciones.infrastructure.client.generic;

import com.gal.afiliaciones.infrastructure.dto.UserDtoApiRegistry;
import com.gal.afiliaciones.infrastructure.dto.certificate.CertificateReportRequestDTO;
import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.infrastructure.dto.UserDtoApiRegistry;
import com.gal.afiliaciones.infrastructure.dto.municipality.MunicipalityDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class GenericWebClient {

    private final WebClient webClient;
    @Value("${kong.balance.trasversal.identification-url}")
    private String getByIdentificationUrl;

    @Value("${report.service.url}")
    private String reportServiceUrl;
    public static final String ERROR_MSG = "Error Calling bus API for get user for identification";


    @Value("${kong.balance.trasversal.municipalities-url}")
    private String getMunicipalitiesUrl;
    @Value("${kong.balance.trasversal.municipalitiesByName-url}")
    private String getMunicipalitiesByNameUrl;

    public Optional<UserDtoApiRegistry> getByIdentification(String identification) {
        return this.webClient.get()
                .uri(String.format(getByIdentificationUrl, identification))
                .retrieve()
                .bodyToMono(UserDtoApiRegistry.class)
                .onErrorResume(Throwable.class, GenericWebClient::handleErrors).blockOptional();
    }

    public String generateReportCertificate(CertificateReportRequestDTO reportRequestDto) {
        return this.webClient.post()
                .uri(reportServiceUrl)
                .header("Content-Type", "application/json")
                .body(Mono.just(reportRequestDto), CertificateReportRequestDTO.class)
                .retrieve()
                .bodyToMono(String.class)
                .onErrorResume(Throwable.class, throwable -> {
                    if (throwable instanceof WebClientResponseException) {
                        WebClientResponseException ex = (WebClientResponseException) throwable;
                        return Mono.just("Error: " + ex.getStatusCode() + " - " + ex.getResponseBodyAsString());
                    } else {
                        return Mono.just("Error: " + throwable.getMessage());
                    }
                })
                .blockOptional()
                .orElse("Error: Report generation failed");
    }

    public BodyResponseConfig<List<MunicipalityDTO>> getMunicipalities() {
        return webClient
                .get()
                .uri(getMunicipalitiesUrl)
                .retrieve()
                .bodyToMono(BodyResponseConfig.class).block();
    }

    public BodyResponseConfig<List<MunicipalityDTO>> getMunicipalitiesByName(String name) {
        if (name != null && !name.isEmpty()) {
            String url = String.format(getMunicipalitiesByNameUrl, name);
            return webClient
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(BodyResponseConfig.class).block();
        }
        return getMunicipalities();
    }

    private static <T> Mono<T> handleErrors(Throwable ex) {
        log.error(ERROR_MSG, ex);
        return Mono.empty();
    }

}
