package com.gal.afiliaciones.config.webclient;

import io.netty.channel.ChannelOption;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;
import com.gal.afiliaciones.infrastructure.security.KeycloakTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class WebClientConfig implements WebMvcConfigurer {

    @Value("${kong.balance.transversal-url}")
    private String baseUrl;

    private final KeycloakTokenService keycloakTokenService;

    @Bean
    public WebClient webClient() {
        // Configurar el pool de conexiones
        ConnectionProvider connProvider = ConnectionProvider.builder("webclient-conn-pool")
                .maxIdleTime(Duration.ofSeconds(60))
                .maxLifeTime(Duration.ofSeconds(60))
                .evictInBackground(Duration.ofSeconds(60))
                .build();

        // Configurar HttpClient con timeouts
        HttpClient httpClient = HttpClient.create(connProvider)
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 60000)
                .responseTimeout(Duration.ofSeconds(60));

        // Calentar el HttpClient, evita demoras en la primera llamada
        httpClient.warmup().block();

        // Estrategia
        final int size = 20 * 1024 * 1024;
        final ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(codecs -> codecs.defaultCodecs().maxInMemorySize(size))
                .build();

        // Construir el WebClient
        WebClient webClient = WebClient.builder()
                .baseUrl(baseUrl) // si quieres que use el baseUrl en todas las llamadas
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .filter(addAuthorizationHeader())
                .filters(exchangeFilterFunctions -> exchangeFilterFunctions.add(logRequest()))
                .exchangeStrategies(strategies)
                .build();

        httpClient.warmup().block();
        return webClient;
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    private ExchangeFilterFunction logRequest() {
        return (request, next) -> {
            log.debug("Request: ".concat(request.method().name()).concat(" ").concat(request.url().toString()));
            request.headers().forEach(
                (name, values) -> values.forEach(value -> log.debug(name.concat(": ").concat(value))));
            return next.exchange(request);
        };
    }

    private ExchangeFilterFunction addAuthorizationHeader() {
        return (request, next) -> {
            if (request.url().toString().startsWith(baseUrl)) {
                String token = keycloakTokenService.getAccessToken();
                return next.exchange(
                    ClientRequest.from(request)
                        .header("Authorization", "Bearer ".concat(token))
                        .build()
                );
            }
            return next.exchange(request);
        };
    }

}