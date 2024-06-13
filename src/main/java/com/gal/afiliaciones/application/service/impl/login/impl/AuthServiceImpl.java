package com.gal.afiliaciones.application.service.impl.login.impl;

import com.gal.afiliaciones.config.ex.LoginException;
import com.gal.afiliaciones.config.util.AffiliationProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final RestTemplate restTemplate;
    private final AffiliationProperties affiliationProperties;
    private static final String ERROR_MSG = "Error in Login";
    private static final String CLIENT_ID = "client_id";
    private static final String CLIENT_SECRET = "client_secret";
    private static final String USERNAME = "username";
    private static final String PASSWORD = "password";
    private static final String GRANT_TYPE = "grant_type";

    public String login(String username, String password) {
        HttpHeaders headers = new HttpHeaders();
        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();

        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        map.add(CLIENT_ID, affiliationProperties.getClientId());
        map.add(CLIENT_SECRET, affiliationProperties.getClientSecret());
        map.add(USERNAME, username);
        map.add(PASSWORD, password);
        map.add(GRANT_TYPE, PASSWORD);

        try {
            return restTemplate.postForEntity(affiliationProperties.getKeycloakUrl(), new HttpEntity<>(map, headers), String.class).getBody();
        } catch (HttpClientErrorException ex) {
            log.error(ERROR_MSG, ex);
            throw new LoginException(ex.getResponseBodyAsString());
        } catch (Exception ex) {
            log.error(ERROR_MSG, ex);
            throw new LoginException(Optional.ofNullable(ex.getMessage()).orElse(ERROR_MSG));
        }
    }
}
