package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
import org.keycloak.representations.idm.GroupRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;

import java.util.List;
import java.util.Map;

public interface KeycloakService {
    Map<String, Object> updateUser(String userId, String password);

    List<UserRepresentation> searchUserByUsername(String username);

    void createUser(UserPreRegisterDto userPreRegisterDto);

    List<RoleRepresentation> getAllRoles();

    List<GroupRepresentation> getAllGroups();

}
