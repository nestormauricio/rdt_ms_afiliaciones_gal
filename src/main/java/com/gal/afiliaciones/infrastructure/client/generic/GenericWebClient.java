package com.gal.afiliaciones.infrastructure.client.generic;

import com.gal.afiliaciones.infrastructure.dto.UserDtoApiRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class GenericWebClient {
    private final WebClient webClient;
    @Value("${kong.balance.trasversal.url.identification}")
    private String getByIdentificationUrl;

    public Mono<UserDtoApiRegistry> getByIdentification(String identification) {
        return this.webClient.get()
                .uri(String.format(getByIdentificationUrl, identification))
                .retrieve()
                .bodyToMono(UserDtoApiRegistry.class);
                //.onErrorResume(Throwable.class, UserDtoApiRegistry::handleErrors);
    }


}
