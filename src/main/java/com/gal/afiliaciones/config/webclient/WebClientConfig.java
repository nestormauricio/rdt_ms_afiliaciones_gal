package com.gal.afiliaciones.config.webclient;

import io.netty.channel.ChannelOption;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;
import com.gal.afiliaciones.infrastructure.security.KeycloakTokenService;
import lombok.RequiredArgsConstructor;

import java.time.Duration;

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

        // Construir el WebClient
        return WebClient.builder()
                .baseUrl(baseUrl) // si quieres que use el baseUrl en todas las llamadas
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .filter(logRequest()) // Ejemplo si deseas logging
                .filter(addAuthorizationHeader())
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(20 * 1024 * 1024))
                .build();
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    // Si quisieras logRequest, escribe la lógica en vez de 'return null;'
    private ExchangeFilterFunction logRequest() {
        // Por ejemplo, un filtrador que loguea cada request.
        // Regresa null si no piensas usarlo,
        // o implementa tu logic de logs si hace falta.
        return (clientRequest, next) -> next.exchange(clientRequest);
    }

    private ExchangeFilterFunction addAuthorizationHeader() {
        return (request, next) -> {
            String token = keycloakTokenService.getAccessToken();
            return next.exchange(
                ClientRequest.from(request)
                    .header("Authorization", "Bearer ".concat(token))
                    .build()
            );
        };
    }
}