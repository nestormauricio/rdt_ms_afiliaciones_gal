package com.gal.afiliaciones.application.service.login.impl;

import com.gal.afiliaciones.application.service.login.AuthService;
import com.gal.afiliaciones.config.ex.LoginException;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotRegisteredException;
import com.gal.afiliaciones.config.util.AffiliationProperties;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.Optional;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final RestTemplate restTemplate;
    private final AffiliationProperties affiliationProperties;
    private final IUserPreRegisterRepository userPreRegisterRepository;
    private static final String ERROR_MSG = "Error in Login";
    private static final String USER_NOT_FOUND = "El usuario no está registrado en el sistema.";
    private static final String CLIENT_ID = "client_id";
    private static final String CLIENT_SECRET = "client_secret";
    private static final String USERNAME = "username";
    private static final String PASSWORD = "password";
    private static final String GRANT_TYPE = "grant_type";
    private static final String USER_INFO = "user_info";

    public Map<String, Object> login(String username, String password) {
        try {
            HttpHeaders headers = new HttpHeaders();
            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();

            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            map.add(CLIENT_ID, affiliationProperties.getClientId());
            map.add(CLIENT_SECRET, affiliationProperties.getClientSecret());
            map.add(USERNAME, username);
            map.add(PASSWORD, password);
            map.add(GRANT_TYPE, PASSWORD);

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    affiliationProperties.getKeycloakUrl(),
                    HttpMethod.POST,
                    new HttpEntity<>(map, headers),
                    new ParameterizedTypeReference<>() {
                    }
            );
            Map<String, Object> tokenInfo = response.getBody();

            if (tokenInfo != null) {
                userPreRegisterRepository.findOne(UserSpecifications.byIdentification(username))
                        .ifPresent(value -> tokenInfo.put(USER_INFO, value));
            }

            return tokenInfo;
        } catch (HttpClientErrorException e) {
            log.error(ERROR_MSG, e);

            if (HttpStatus.UNAUTHORIZED.equals(e.getStatusCode())) {
                throw new UserNotRegisteredException(USER_NOT_FOUND);
            }

            throw new LoginException(Optional.ofNullable(e.getMessage()).orElse(ERROR_MSG));
        } catch (Exception ex) {
            log.error(ERROR_MSG, ex);
            throw new LoginException(Optional.ofNullable(ex.getMessage()).orElse(ERROR_MSG));
        }
    }
}
