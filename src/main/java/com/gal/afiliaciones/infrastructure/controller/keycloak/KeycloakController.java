package com.gal.afiliaciones.infrastructure.controller.keycloak;

import com.gal.afiliaciones.application.service.KeycloakService;
import com.gal.afiliaciones.config.BodyResponseConfig;
import lombok.RequiredArgsConstructor;
import org.keycloak.representations.idm.GroupRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/keycloak")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class KeycloakController {

    private final KeycloakService service;

    @GetMapping("/roles")
    public ResponseEntity<BodyResponseConfig<List<RoleRepresentation>>> getAllRoles() {
        return ResponseEntity.ok(new BodyResponseConfig<>(service.getAllRoles(), "Get All roles"));
    }

    @GetMapping("/groups")
    public ResponseEntity<BodyResponseConfig<List<GroupRepresentation>>> getAllGroups() {
        return ResponseEntity.ok(new BodyResponseConfig<>(service.getAllGroups(), "Get All groups"));
    }
}
