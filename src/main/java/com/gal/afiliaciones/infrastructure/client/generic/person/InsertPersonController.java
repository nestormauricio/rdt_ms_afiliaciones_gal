package com.gal.afiliaciones.infrastructure.client.generic.person;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/person")
@RequiredArgsConstructor
public class InsertPersonController {

    private final InsertPersonClient insertPersonClient;

    @PostMapping("/insert")
    public Mono<ResponseEntity<Object>> insertarPersona(@RequestBody PersonRequest request) {
        return insertPersonClient.insertPerson(request)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.badRequest().build());
    }
}
