package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.KeycloakService;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import com.gal.afiliaciones.infrastructure.utils.KeyCloakProvider;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class KeycloakServiceImpl implements KeycloakService {

    @Autowired
    private  KeyCloakProvider keyCloakProvider;

    @Override
    public List<UserRepresentation> searchUserByUsername(String username) {
        return keyCloakProvider.getRealmResource().users().searchByUsername(username, true);
    }



    @Override
    public Map<String, Object> updateUser(String userId, String password) {

        Map<String, Object> response = new HashMap<>();

        CredentialRepresentation credentials = createCredentials(password);

        UserRepresentation user = new UserRepresentation();
        user.setCredentials(Collections.singletonList(credentials));

        try {

            List<UserRepresentation> listUserKeycloak = this.searchUserByUsername(userId);

            if(listUserKeycloak == null || listUserKeycloak.isEmpty()){
                throw new IllegalStateException(Constant.USER_NOT_FOUND);
            }

            UserRepresentation userKeycloak = listUserKeycloak.get(0);

            UserResource usersResource = keyCloakProvider.getUserResource().get(userKeycloak.getId());
            usersResource.update(user);

            response.put("status", "200");
            response.put("message", Constant.PASSWORD_CHANGE_SUCCESSFUL);

        } catch (Exception e) {

            throw new IllegalStateException(Constant.ERROR_UPDATE_USER_KEYCLOAK);

        }

        return response;
    }

    private CredentialRepresentation createCredentials(String password){

        CredentialRepresentation credentials = new CredentialRepresentation();
        credentials.setTemporary(false);
        credentials.setType(OAuth2Constants.PASSWORD);
        credentials.setValue(password);
        return credentials;
    }

}
