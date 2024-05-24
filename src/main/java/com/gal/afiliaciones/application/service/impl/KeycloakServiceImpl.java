package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.KeycloakService;
import com.gal.afiliaciones.infrastructure.dto.UserKeycloakDTO;
import com.gal.afiliaciones.infrastructure.utils.Constantes;
import com.gal.afiliaciones.infrastructure.utils.KeyCloakProvider;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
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

@Service
public class KeycloakServiceImpl implements KeycloakService {

    @Override
    public List<UserRepresentation> searchUserByUsername(String username) {
        return KeyCloakProvider.getRealmResource().users().searchByUsername(username, true);
    }

    @Override
    public Map<String, Object> createrUser(UserKeycloakDTO userKeycloakDTO) {

        Map<String, Object> response = new HashMap<>();
        int status = 0;
        UsersResource usersResource = KeyCloakProvider.getUserResource();

        UserRepresentation userRepresentation = new UserRepresentation();
        userRepresentation.setFirstName(userKeycloakDTO.getFirsName());
        userRepresentation.setLastName(userKeycloakDTO.getLastName());
        userRepresentation.setUsername(userKeycloakDTO.getUsername());
        userRepresentation.setEmail(userKeycloakDTO.getEmail());
        userRepresentation.setEmailVerified(true);
        userRepresentation.setEnabled(true);

        try {

            Response responseKeycloak = usersResource.create(userRepresentation);

            status = responseKeycloak.getStatus();
            response.put("status", status);

            if(status == 201){


                String path = responseKeycloak.getLocation().getPath();
                String userId = path.substring(path.lastIndexOf("/") + 1);

                if(userKeycloakDTO.getPassword() != null){
                    CredentialRepresentation credentialRepresentation = new CredentialRepresentation();
                    credentialRepresentation.setTemporary(false);
                    credentialRepresentation.setType(OAuth2Constants.PASSWORD);
                    credentialRepresentation.setValue(userKeycloakDTO.getPassword());
                    usersResource.get(userId).resetPassword(credentialRepresentation);
                }

                response.put("error", null);
                response.put("userId", userId);

                return response;
            }

            response.put("error", responseKeycloak.getStatusInfo());
            response.put("userId", null);

        }catch (Exception e){
            System.out.println(e.getMessage());
            throw new IllegalStateException(Constantes.ERROR_REGISTER_USER_KEYCLOAK);
        }

        return response;
    }



    @Override
    public Map<String, Object> updateUser(String userId, String password) {

        Map<String, Object> response = new HashMap<>();

        CredentialRepresentation credentials = new CredentialRepresentation();
        credentials.setTemporary(false);
        credentials.setType(OAuth2Constants.PASSWORD);
        credentials.setValue(password);

        UserRepresentation user = new UserRepresentation();
        user.setCredentials(Collections.singletonList(credentials));

        try {

            UserResource usersResource = KeyCloakProvider.getUserResource().get(userId);
            usersResource.update(user);
            response.put("status", "200");
            response.put("message", Constantes.PASSWORD_CHANGE_SUCCESSFUL);
        } catch (Exception e) {
            throw new IllegalStateException(Constantes.ERROR_UPDATE_USER_KEYCLOAK);
        }

        return response;
    }

}
