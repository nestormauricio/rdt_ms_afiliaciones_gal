package com.gal.afiliaciones.infrastructure.utils;

import org.jboss.resteasy.client.jaxrs.internal.ResteasyClientBuilderImpl;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class KeyCloakProvider {

    @Value("${keycloak.SERVER.URL}")
    private  String SERVER_URL;
    @Value("${keycloak.REALM.NAME}")
    private  String REALM_NAME ;
    @Value("${keycloak.REALM.MASTER}")
    private  String REALM_MASTER ;
    @Value("${keycloak.ADMIN.CLI}")
    private  String ADMIN_CLI;
    @Value("${keycloak.USER.CONSOLE}")
    private  String USER_CONSOLE ;
    @Value("${keycloak.PASSWORD.CONSOLE}")
    private  String PASSWORD_CONSOLE ;
    @Value("${keycloak.CLIENT.SECRET}")
    private  String CLIENT_SECRET ;



    public  RealmResource getRealmResource(){

        Keycloak keycloak = KeycloakBuilder.builder()
                .serverUrl(SERVER_URL)
                .realm(REALM_MASTER)
                .clientId(ADMIN_CLI)
                .username(USER_CONSOLE)
                .password(PASSWORD_CONSOLE)
                .clientSecret(CLIENT_SECRET)
                .resteasyClient(new ResteasyClientBuilderImpl()
                        .connectionPoolSize(10)
                        .build())
                .build();

        return keycloak.realm(REALM_NAME);
    }

    public  UsersResource getUserResource(){
        RealmResource realmResource = getRealmResource();
        return  realmResource.users();
    }

}
