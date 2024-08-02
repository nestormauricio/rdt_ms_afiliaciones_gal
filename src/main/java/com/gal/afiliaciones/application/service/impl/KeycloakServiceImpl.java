package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.KeycloakService;
import com.gal.afiliaciones.config.ex.validationpreregister.ErrorCreateUserKeycloak;
import com.gal.afiliaciones.config.ex.validationpreregister.ErrorGetResourceKeycloak;
import com.gal.afiliaciones.config.ex.validationpreregister.ErrorUpdateUserKeycloak;
import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import com.gal.afiliaciones.infrastructure.utils.KeyCloakProvider;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.resource.GroupsResource;
import org.keycloak.admin.client.resource.RolesResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.GroupRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class KeycloakServiceImpl implements KeycloakService {
    private final KeyCloakProvider keyCloakProvider;

    @Override
    public List<UserRepresentation> searchUserByUsername(String username) {
        return Optional.ofNullable(keyCloakProvider.getRealmResource().users().searchByEmail(username, true))
                .orElse(Collections.emptyList());
    }

    @Override
    public Map<String, Object> updateUser(String userId, String password) {
        try {
            UserRepresentation userRepresentation = new UserRepresentation();

            userRepresentation.setCredentials(getCredentialRepresentations(password));

            UserRepresentation userKeycloak = searchUserByUsername(userId)
                    .stream()
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(Constant.USER_NOT_FOUND));

            userKeycloak.setRequiredActions(List.of());

            UserResource usersResource = keyCloakProvider.getUserResource().get(userKeycloak.getId());

            usersResource.update(userRepresentation);
            return Map.of("status", "200", "message", Constant.PASSWORD_CHANGE_SUCCESSFUL);
        } catch (Exception e) {
            String message = e.getMessage().equals(Constant.USER_NOT_FOUND) ? Constant.USER_NOT_FOUND : Constant.ERROR_UPDATE_USER_KEYCLOAK;

            throw new ErrorUpdateUserKeycloak(message);
        }
    }

    @Override
    public void createUser(UserPreRegisterDto userPreRegisterDto) {
        UsersResource usersResource = keyCloakProvider.getUserResource();
        UserRepresentation userRepresentation = getUserRepresentation(userPreRegisterDto);

        try (Response responseKeycloak = usersResource.create(userRepresentation)) {

            if (responseKeycloak.getStatus() != 201) {
                String message = "code: " + responseKeycloak.getStatusInfo().getStatusCode() + ", message: " + responseKeycloak.getStatusInfo().getReasonPhrase();
                log.error("Create User: {}", message);
                throw new ErrorCreateUserKeycloak(Constant.ERROR_CREATE_USER_KEYCLOAK);
            }

        } catch (Exception e) {
            throw new ErrorCreateUserKeycloak(Constant.ERROR_CREATE_USER_KEYCLOAK);
        }
    }

    @Override
    public List<RoleRepresentation> getAllRoles() {
        try {
            RolesResource rolesResource = keyCloakProvider.getRealmResource().roles();
            return rolesResource.list();
        } catch (Exception e) {
            log.error("Error getting all roles", e);
            throw new ErrorGetResourceKeycloak("Error getting all roles");
        }
    }

    @Override
    public List<GroupRepresentation> getAllGroups() {
        try {
            GroupsResource groupsResource = keyCloakProvider.getRealmResource().groups();
            return groupsResource.groups();
        } catch (Exception e) {
            log.error("Error getting all groups", e);
            throw new ErrorGetResourceKeycloak("Error getting all groups");
        }
    }

    private UserRepresentation getUserRepresentation(UserPreRegisterDto userPreRegisterDto) {
        UserRepresentation userRepresentation = new UserRepresentation();

        userRepresentation.setFirstName(userPreRegisterDto.getFirstName());
        userRepresentation.setLastName(userPreRegisterDto.getSurname());
        userRepresentation.setUsername(userPreRegisterDto.getIdentification());
        userRepresentation.setEmail(userPreRegisterDto.getEmail());
        userRepresentation.setEmailVerified(true);
        userRepresentation.setEnabled(true);
        userRepresentation.setRequiredActions(List.of());
        return userRepresentation;
    }

    private List<CredentialRepresentation> getCredentialRepresentations(String password) {
        CredentialRepresentation credentials = new CredentialRepresentation();

        credentials.setTemporary(false);
        credentials.setType(OAuth2Constants.PASSWORD);
        credentials.setValue(password);
        return Collections.singletonList(credentials);
    }

}
