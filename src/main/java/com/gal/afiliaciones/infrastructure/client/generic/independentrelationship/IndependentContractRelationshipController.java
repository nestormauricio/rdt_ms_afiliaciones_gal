package com.gal.afiliaciones.infrastructure.client.generic.independentrelationship;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/independent-relationship")
@RequiredArgsConstructor
public class IndependentContractRelationshipController {

    private final IndependentContractRelationshipClient client;

    @PostMapping("/contract/insert")
    public Mono<ResponseEntity<Object>> insert(
            @RequestBody IndependentContractRelationshipRequest request) {
        return client.insert(request)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.badRequest().build());
    }
}