package com.gal.afiliaciones.application.service.login.impl;

import com.gal.afiliaciones.application.service.RolesUserService;
import com.gal.afiliaciones.application.service.inactiveusers.IInactiveUsersService;
import com.gal.afiliaciones.application.service.login.AuthService;
import com.gal.afiliaciones.config.ex.AffiliationsExceptionBase;
import com.gal.afiliaciones.config.ex.LoginException;
import com.gal.afiliaciones.config.ex.validationpreregister.*;
import com.gal.afiliaciones.config.util.AffiliationProperties;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.ResponseUserDTO;
import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
import com.gal.afiliaciones.infrastructure.dto.login.RoleResponseLoginDTO;
import com.gal.afiliaciones.infrastructure.dto.otp.OTPRequestDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional(noRollbackFor = AffiliationsExceptionBase.class)
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    public static final String ROLES = "roles";
    private final RestTemplate restTemplate;
    private final AffiliationProperties affiliationProperties;
    private final IUserPreRegisterRepository userPreRegisterRepository;
    private final RolesUserService rolesUserService;
    private final CollectProperties properties;
    private final HttpServletRequest request;

    @Value("${keycloak.SERVER.URL}")
    private String keycloakAuthServerUrl;

    @Value("${keycloak.REALM.NAME}")
    private String realm;

    @Value("${keycloak.ADMIN.CLI}")
    private String clientId;

    @Value("${keycloak.CLIENT.SECRET}")
    private String clientSecret;

    public Map<String, Object> login(String username, String password) {
        try {
            UserMain user = userPreRegisterRepository.findOne(UserSpecifications.byIdentification(username))
                    .orElseThrow(() -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_LOGIN));

            if (user.getLockoutTime() != null && user.getLockoutTime().isAfter(LocalDateTime.now())) {
                throw new LoginAttemptsError(Constant.LOCKOUT_MESSAGE);
            }

            if (user.getLastUpdate() != null && ChronoUnit.MONTHS.between(user.getLastUpdate(), LocalDateTime.now()) >= 6) {
                throw new LastUpdatedException(Constant.LAST_UPDATE_DATA);
            }

            if(Boolean.TRUE.equals(user.getInactiveByPendingAffiliation())) {
                OTPRequestDTO otpRequestDTO = OTPRequestDTO.builder()
                        .cedula(user.getIdentification())
                        .destinatario(user.getEmail())
                        .nombre(user.getFirstName() + " " + user.getSecondName())
                        .build();
                throw new PendingAffiliationError(Constant.USER_INACTIVE_PENDING_AFFILIATION, otpRequestDTO);
            }

            HttpHeaders headers = new HttpHeaders();
            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();

            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            map.add(Constant.CLIENT_ID, affiliationProperties.getClientId());
            map.add(Constant.CLIENT_SECRET, affiliationProperties.getClientSecret());
            map.add(Constant.USERNAME, username);
            map.add(Constant.PASSWORD, password);
            map.add(Constant.GRANT_TYPE, Constant.PASSWORD);

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    affiliationProperties.getKeycloakUrl(),
                    HttpMethod.POST,
                    new HttpEntity<>(map, headers),
                    new ParameterizedTypeReference<>() {
                    }
            );
            user.setLoginAttempts(0);
            user.setLockoutTime(null);
            userPreRegisterRepository.save(user);
            Map<String, Object> tokenInfo = response.getBody();
            if (Boolean.FALSE.equals(user.getStatusActive())) {
                throw new InactiveStatusError(Constant.USER_INACTIVE);
            }
            if (tokenInfo != null) {
                Optional<UserMain> userConsult = userPreRegisterRepository.findOne(UserSpecifications.byIdentification(username));
                if (userConsult.isPresent()) {
                    ResponseUserDTO responseUserDTO = new ResponseUserDTO();
                    AddressDTO addressDTO = new AddressDTO();
                    BeanUtils.copyProperties(userConsult.get(), addressDTO);
                    BeanUtils.copyProperties(userConsult.get(), responseUserDTO);
                    responseUserDTO.setAddress(addressDTO);
                    responseUserDTO.setPhone2(userConsult.get().getPhoneNumber2());
                    tokenInfo.put(Constant.USER_INFO, responseUserDTO);
                    if(rolesUserService.getRolesByUser(user.getId()).isEmpty()){
                        tokenInfo.put(ROLES, getTokenRoles(rolesUserService.getRolesByRoleName("Pre registrado")));

                    }else{
                        tokenInfo.put(ROLES, getTokenRoles(rolesUserService.getRolesByUser(user.getId())));

                    }
                }
            }

            return tokenInfo;
        } catch (HttpClientErrorException e) {
            log.error(Constant.PASSWORD_INCORRECT, e);
            if (HttpStatus.UNAUTHORIZED.equals(e.getStatusCode())) {
                UserMain user = userPreRegisterRepository.findOne(UserSpecifications.byIdentification(username)).orElseThrow(() -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_LOGIN));
                user.setLoginAttempts(user.getLoginAttempts() + 1);
                if (user.getLoginAttempts() >= Constant.MAX_LOGIN_ATTEMPTS) {
                    user.setLockoutTime(LocalDateTime.now().plusHours(12));
                }
                userPreRegisterRepository.save(user);

                throw new UserNotRegisteredException(Constant.PASSWORD_INCORRECT);
            }
            throw new LoginException(Optional.ofNullable(e.getMessage()).orElse(Constant.PASSWORD_INCORRECT));
        }
    }

    private Boolean validatePasswordExpired(UserMain userMain){
        LocalDate lastPasswordUpdate = LocalDate.now();
        if(userMain.getLastPasswordUpdate()!=null)
            lastPasswordUpdate = userMain.getLastPasswordUpdate().toLocalDate();

        LocalDate expiredPasswordDate = lastPasswordUpdate.plusMonths(properties.getMonthsForcedUpdatePassword());
        Long daysBefore = ChronoUnit.DAYS.between(LocalDate.now(), expiredPasswordDate);
        if(!userMain.getIsPasswordExpired() && daysBefore < properties.getDaysAlertBeforeExpiredPassword())
            return false;

        return true;
    }

    private String getTokenRoles(List<RoleResponseLoginDTO> roles){
        HashMap<String, Object> extraClaims = new HashMap<>();

        extraClaims.put(ROLES, roles);
        return Jwts
                .builder()
                .setClaims(extraClaims)
                .signWith(Keys.secretKeyFor(SignatureAlgorithm.HS256))
                .compact();
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void passwordExpired() {
        List<UserMain> userMainList = userPreRegisterRepository.findAll();
        LocalDate today = LocalDate.now();
        LocalDate todayLastMonth = today.minusMonths(properties.getMonthsForcedUpdatePassword());
        userMainList.stream()
                .filter(userMain -> todayLastMonth.equals(userMain.getLastPasswordUpdate().toLocalDate()))
                .forEach(userMain -> {
                    userMain.setIsPasswordExpired(true);
                    userPreRegisterRepository.save(userMain);
                });
    }

    public String logout(String refreshToken){
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        // Construir la URL de logout
        String logoutUrl = String.format(
                "%s/realms/%s/protocol/openid-connect/logout",
                keycloakAuthServerUrl, realm
        );

        // Parámetros del cuerpo
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("refresh_token", refreshToken);
        body.add("client_secret", clientSecret);
        body.add("client_id", clientId);

        // Crear la solicitud HTTP
        HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(body, headers);

        // Realizar la solicitud con RestTemplate
        ResponseEntity<String> response = restTemplate.exchange(logoutUrl, HttpMethod.POST, requestEntity, String.class);

        // Invalidar la sesión local
        request.getSession().invalidate();
        SecurityContextHolder.clearContext();

        // Handle Keycloak's response
        if (response.getStatusCode().is2xxSuccessful()) {
            return "Logout successful";
        } else {
            return "Logout failed: " + response.getBody();
        }
    }

    private String obtenerIdToken(String token) {
        Authentication authToken = SecurityContextHolder.getContext().getAuthentication();
        Map<String, Object> attributes = Collections.emptyMap();
        attributes = ((JwtAuthenticationToken) authToken).getTokenAttributes();
        String userName = (String) attributes.get(token);
        return userName;
    }
}
