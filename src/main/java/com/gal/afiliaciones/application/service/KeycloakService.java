package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.infrastructure.dto.UserKeycloakDTO;
import org.keycloak.representations.idm.UserRepresentation;

import java.util.List;
import java.util.Map;

public interface KeycloakService {

    List<UserRepresentation> searchUserByUsername(String username);
    Map<String, Object> createrUser(UserKeycloakDTO userKeycloakDTO);
    Map<String, Object> updateUser(String userId, String password);
}
