package com.gal.afiliaciones.infrastructure.client.generic;

import com.gal.afiliaciones.config.ex.BusException;
import com.gal.afiliaciones.config.ex.Error;
import com.gal.afiliaciones.infrastructure.dto.UserDtoApiRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class GenericWebClient {
    private final WebClient webClient;
    @Value("${kong.balance.trasversal.identification-url}")
    private String getByIdentificationUrl;
    public static final String ERROR_MSG = "Error Calling bus API for get user for identification";

    public Mono<UserDtoApiRegistry> getByIdentification(String identification) {
        return this.webClient.get()
                .uri(String.format(getByIdentificationUrl, identification))
                .retrieve()
                .bodyToMono(UserDtoApiRegistry.class)
                .onErrorResume(Throwable.class, GenericWebClient::handleErrors);
    }
    private static <T> Mono<T> handleErrors(Throwable ex) {
        log.error(ERROR_MSG, ex);
        return Mono.error(new BusException(ERROR_MSG));
    }

}
