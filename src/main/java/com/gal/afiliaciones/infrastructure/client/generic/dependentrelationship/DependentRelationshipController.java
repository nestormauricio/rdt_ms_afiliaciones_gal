package com.gal.afiliaciones.infrastructure.client.generic.dependentrelationship;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/dependent-relationship")
@RequiredArgsConstructor
public class DependentRelationshipController {
    private final DependentRelationshipClient client;

    @PostMapping("/insert")
    public Mono<ResponseEntity<Object>> insert(
            @RequestBody DependentRelationshipRequest request) {
        return client.insert(request)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.badRequest().build());
    }
}
