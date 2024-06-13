package com.gal.afiliaciones.application.service.impl.login;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Service
public class AuthServiceImpl {
    private final RestTemplate restTemplate;
    private final String keycloakUrl;
    private final String clientId;
    private final String clientSecret;

    @Autowired
    public AuthServiceImpl(Environment env) {
        this.restTemplate = new RestTemplate();
        this.keycloakUrl = env.getProperty("keycloak.auth-server-integration") ;
        this.clientId = env.getProperty("keycloak.resource");
        this.clientSecret = env.getProperty("keycloak.CLIENT.SECRET");
    }

    public ResponseEntity<String> login(String username, String password) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        map.add("client_id", clientId);
        map.add("client_secret", clientSecret);
        map.add("username", username);
        map.add("password", password);
        map.add("grant_type", "password");

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);

        try {
            return restTemplate.postForEntity(keycloakUrl, request, String.class);
        } catch (HttpClientErrorException ex) {
            return ResponseEntity.status(ex.getStatusCode()).body(ex.getResponseBodyAsString());
        }
    }
}
