package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.KeycloakService;
import com.gal.afiliaciones.config.ex.validationpreregister.ErrorUpdateUserKeycloak;
import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import com.gal.afiliaciones.infrastructure.utils.KeyCloakProvider;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class KeycloakServiceImpl implements KeycloakService {

    private final KeyCloakProvider keyCloakProvider;
    Map<String, Object> response = new HashMap<>();

    @Override
    public List<UserRepresentation> searchUserByUsername(String username) {
        return keyCloakProvider.getRealmResource().users().searchByEmail(username, true);
    }

    @Override
    public Map<String, Object> updateUser(String userId, String password) {
        Map<String, Object> response = new HashMap<>();

        CredentialRepresentation credentials = createCredentials(password);

        UserRepresentation user = new UserRepresentation();
        user.setCredentials(Collections.singletonList(credentials));

        try {

            List<UserRepresentation> listUserKeycloak = this.searchUserByUsername(userId);

            if (listUserKeycloak == null || listUserKeycloak.isEmpty()) {
                throw new IllegalStateException(Constant.USER_NOT_FOUND);
            }

            UserRepresentation userKeycloak = listUserKeycloak.get(0);

            userKeycloak.setRequiredActions(List.of());
            UserResource usersResource = keyCloakProvider.getUserResource().get(userKeycloak.getId());
            usersResource.update(user);

            response.put("status", "200");
            response.put("message", Constant.PASSWORD_CHANGE_SUCCESSFUL);

        } catch (Exception e) {
            String message = e.getMessage().equals(Constant.USER_NOT_FOUND) ? Constant.USER_NOT_FOUND : Constant.ERROR_UPDATE_USER_KEYCLOAK;
            throw new ErrorUpdateUserKeycloak(message);

        }

        return response;
    }

    public void createUser(UserPreRegisterDto userPreRegisterDto) {

        UsersResource usersResource = keyCloakProvider.getUserResource();


        UserRepresentation userRepresentation = getUserRepresentation(userPreRegisterDto);
        try (Response responseKeycloak = usersResource.create(userRepresentation)){

            int status = responseKeycloak.getStatus();
            response.put("status", status);
            response.put("error", responseKeycloak.getStatusInfo());
            response.put("userId", null);

        }catch (Exception e){

            response.put("error", Constant.ERROR_REGISTER_USER_KEYCLOAK);
            response.put("userId", null);

        }

    }

    private static @NotNull UserRepresentation getUserRepresentation(UserPreRegisterDto userPreRegisterDto) {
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

    private CredentialRepresentation createCredentials(String password){

        CredentialRepresentation credentials = new CredentialRepresentation();
        credentials.setTemporary(false);
        credentials.setType(OAuth2Constants.PASSWORD);
        credentials.setValue(password);
        return credentials;
    }

}
