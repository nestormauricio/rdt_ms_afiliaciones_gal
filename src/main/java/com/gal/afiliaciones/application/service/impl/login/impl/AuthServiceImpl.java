package com.gal.afiliaciones.application.service.impl.login.impl;

import com.gal.afiliaciones.config.ex.LoginException;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotRegisteredException;
import com.gal.afiliaciones.config.util.AffiliationProperties;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.jpa.domain.Specification;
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

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final RestTemplate restTemplate;
    private final AffiliationProperties affiliationProperties;
    private static final String ERROR_MSG = "Error in Login";
    private static final String USER_NOT_FOUND = "El usuario no está registrado en el sistema.";
    private static final String CLIENT_ID = "client_id";
    private static final String CLIENT_SECRET = "client_secret";
    private static final String USERNAME = "username";
    private static final String PASSWORD = "password";
    private static final String GRANT_TYPE = "grant_type";
    private final IUserPreRegisterRepository userPreRegisterRepository;
    private static final String NOT_GET_RESPONSE_SERVER = "No se pudo obtener respuesta del servidor de autenticación";

    public Map<String, Object> login(String username, String password) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
            map.add(CLIENT_ID, affiliationProperties.getClientId());
            map.add(CLIENT_SECRET, affiliationProperties.getClientSecret());
            map.add(USERNAME, username);
            map.add(PASSWORD, password);
            map.add(GRANT_TYPE, PASSWORD);

            HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(map, headers);


            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    affiliationProperties.getKeycloakUrl(),
                    HttpMethod.POST,
                    requestEntity,
                    new ParameterizedTypeReference<Map<String, Object>>() {}
            );
            Map<String, Object> tokenInfo = response.getBody();
            Specification<User> spec = UserSpecifications.byIdentification(username);
            Optional<User> user = userPreRegisterRepository.findOne(spec);

            if (tokenInfo != null) {
                if (user.isPresent()) {
                    tokenInfo.put("user_info", user.get());
                } else {
                    tokenInfo.put("user_info", Constant.USER_NOT_FOUND);
                }
            } else {
                tokenInfo = new HashMap<>();
                tokenInfo.put("error", NOT_GET_RESPONSE_SERVER);
            }
            return tokenInfo;
        } catch (HttpClientErrorException e) {
            log.error(ERROR_MSG, e);
            if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                throw new UserNotRegisteredException(USER_NOT_FOUND);
            }
            throw e;
        }
    }
}
