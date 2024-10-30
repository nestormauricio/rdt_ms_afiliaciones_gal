package com.gal.afiliaciones.infrastructure.client.generic;

import com.gal.afiliaciones.application.service.sat.AffiliationWorkerIndependentArlDTO;
import com.gal.afiliaciones.application.service.sat.EmployerTransferResponseDTO;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.Occupation;
import com.gal.afiliaciones.infrastructure.dto.IdentificationTypeDTO;
import com.gal.afiliaciones.infrastructure.dto.UserDtoApiRegistry;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ConsultIndependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ResponseConsultWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.CertificateReportRequestDTO;
import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.infrastructure.dto.consecutive.ConsecutiveRequestDTO;
import com.gal.afiliaciones.infrastructure.dto.economicactivity.OccupationDecree1563DTO;
import com.gal.afiliaciones.infrastructure.dto.municipality.MunicipalityDTO;
import com.gal.afiliaciones.infrastructure.dto.salary.SalaryDTO;
import com.gal.afiliaciones.infrastructure.dto.user.UserDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import javax.ws.rs.NotFoundException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class GenericWebClient {

    private final WebClient webClient;
    @Value("${kong.balance.transversal.identification-url}")
    private String getByIdentificationUrl;

    @Value("${report.service.url}")
    private String reportServiceUrl;

    public static final String ERROR_MSG = "Error Calling bus API for get user for identification";

    @Value("${kong.balance.transversal.municipalities-url}")
    private String getMunicipalitiesUrl;
    @Value("${kong.balance.transversal.municipalitiesByName-url}")
    private String getMunicipalitiesByNameUrl;

    private final WebClient.Builder webClientBuilder;
    private final CollectProperties properties;

    private static final String CONTENT_TYPE_LABEL = "Content-Type";
    private static final String CONTENT_TYPE_JSON = "application/json";
    private static final String URL_NODE = "%s/nodes/%s/content";
    private static final String HEADER = "Authorization";
    private static final String TYPE = "Basic ";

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
                .header(CONTENT_TYPE_LABEL, CONTENT_TYPE_JSON)
                .body(Mono.just(reportRequestDto), CertificateReportRequestDTO.class)
                .retrieve()
                .bodyToMono(String.class)
                .onErrorResume(Throwable.class, throwable -> {
                    if (throwable instanceof WebClientResponseException ex) {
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

    public static <T> Mono<T> handleErrors(Throwable ex) {
        log.error(ERROR_MSG, ex);
        return Mono.empty();
    }

    public Mono<byte[]> getWithHeadersBytesArray(String url, Map<String, String> headers){
        WebClient.RequestHeadersSpec<?> request = webClientBuilder.build()
                .get()
                .uri(url);
        headers.forEach(request::header);

        return request.retrieve().bodyToMono(byte[].class);
    }

    public Mono<String> getWithHeaders(String url, Map<String, String> headers) {
        WebClient.RequestHeadersSpec<?> request = webClientBuilder.build()
                .get()
                .uri(url);
        request.headers(httpHeaders -> headers.forEach(httpHeaders::add));
        request.headers(httpHeaders -> httpHeaders.add("accept", CONTENT_TYPE_JSON));

        return request.retrieve().bodyToMono(String.class);
    }

    public BodyResponseConfig<UserDTO> createUser(UserDTO request) {
        return this.webClient.post()
                .uri(properties.getCreateUserServiceUrl())
                .header(CONTENT_TYPE_LABEL, CONTENT_TYPE_JSON)
                .body(Mono.just(request), UserDTO.class)
                .retrieve()
                .bodyToMono(BodyResponseConfig.class)
                .block();
    }

    public String getConsecutiveAffiliation(ConsecutiveRequestDTO request) {
        return this.webClient.post()
                .uri(properties.getGetConsecutive())
                .header(CONTENT_TYPE_LABEL, CONTENT_TYPE_JSON)
                .body(Mono.just(request), ConsecutiveRequestDTO.class)
                .retrieve()
                .bodyToMono(String.class)
                .onErrorResume(Throwable.class, throwable -> {
                    if (throwable instanceof WebClientResponseException ex) {
                        return Mono.just("Error: " + ex.getStatusCode() + " - " + ex.getResponseBodyAsString());
                    } else {
                        return Mono.just("Error: " + throwable.getMessage());
                    }
                })
                .blockOptional()
                .orElse("Error: Get consecutive affiliations");
    }

    public String generateFormAffiliate(Long idAffiliate) {
        return this.webClient.post()
                .uri(String.format(properties.getAffiliateFormDownloadUrl(),idAffiliate))
                .header(CONTENT_TYPE_LABEL, CONTENT_TYPE_JSON)
                .retrieve()
                .bodyToMono(String.class)
                .onErrorResume(Throwable.class, throwable -> {
                    if (throwable instanceof WebClientResponseException ex) {
                        return Mono.just("Error: " + ex.getStatusCode() + " - " + ex.getResponseBodyAsString());
                    } else {
                        return Mono.just("Error: " + throwable.getMessage());
                    }
                })
                .blockOptional()
                .orElse("Error: Affiliate form generation failed");
    }

    public BodyResponseConfig<List<IdentificationTypeDTO>> getAllIdentificationTypes() {
        return webClient
                .get()
                .uri(properties.getListAllIdentificationTypesUrl())
                .retrieve()
                .bodyToMono(BodyResponseConfig.class).block();
    }

    public ResponseConsultWorkerDTO consultWorkerDTO(ConsultIndependentWorkerDTO request) {
        return this.webClient.post()
                .uri(properties.getConsultIndependentWorkerUrl())
                .header(CONTENT_TYPE_LABEL, CONTENT_TYPE_JSON)
                .body(Mono.just(request), ConsultIndependentWorkerDTO.class)
                .retrieve()
                .bodyToMono(ResponseConsultWorkerDTO.class)
                .onErrorResume(WebClientResponseException.class, ex -> {
                    // Log del error o cualquier otra acción necesaria
                    log.error("Error en la llamada WebClient: " + ex.getMessage());
                    return Mono.empty(); // Devuelve un Mono vacío en caso de error
                })
                .block();
    }

    public SalaryDTO getSmlmvByYear(int year) {
        return this.webClient.get()
                .uri(String.format(properties.getUrlSalary(), year))
                .retrieve()
                .bodyToMono(SalaryDTO.class)
                .onErrorResume(Throwable.class, GenericWebClient::handleErrors).blockOptional()
                .orElseThrow(() -> new NotFoundException("Error consulting the smlmv"));
    }

    public EmployerTransferResponseDTO sendAffiliationIndependentToSat(AffiliationWorkerIndependentArlDTO request) {
        return this.webClient.post()
                .uri(properties.getAffiliationIndependentSat())
                .header(CONTENT_TYPE_LABEL, CONTENT_TYPE_JSON)
                .body(Mono.just(request), AffiliationWorkerIndependentArlDTO.class)
                .retrieve()
                .bodyToMono(EmployerTransferResponseDTO.class)
                .onErrorResume(WebClientResponseException.class, ex -> {
                    // Log del error o cualquier otra acción necesaria
                    log.error("Error enviando la afiliacion de independiente a SAT: " + ex.getMessage());
                    return Mono.empty(); // Devuelve un Mono vacío en caso de error
                })
                .block();
    }

    public BodyResponseConfig<List<OccupationDecree1563DTO>> getOccupationsByVolunteer() {
        return webClient
                    .get()
                    .uri(properties.getOccupationsDecree1563Url())
                    .retrieve()
                    .bodyToMono(BodyResponseConfig.class).block();
    }

    public List<Occupation> getAllOccupations() {
        return webClient
                .get()
                .uri(properties.getAllOccupationsUrl())
                .retrieve()
                .bodyToMono(List.class).block();
    }

    public Mono<String> getFileBase64(String documentId) {
        String url = String.format(URL_NODE, properties.getAlfrescoUrl(), documentId);

        String authStr = properties.getUsernameAlfresco() + ":" + properties.getPasswordAlfresco();
        String base64Creds = Base64.getEncoder().encodeToString(authStr.getBytes(StandardCharsets.UTF_8));
        Map<String,String> headers = new HashMap<>();
        headers.put(HEADER, TYPE + base64Creds);
        return getWithHeadersBytesArray(url,headers).map(bytes -> Base64.getEncoder().encodeToString(bytes));
    }

}
