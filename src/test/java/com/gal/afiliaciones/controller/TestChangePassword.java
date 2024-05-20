package com.gal.afiliaciones.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gal.afiliaciones.application.service.IUserRegisterService;
import com.gal.afiliaciones.application.service.impl.KeycloakServiceImpl;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dto.UpdatePasswordDTO;
import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@AutoConfigureMockMvc
public class TestChangePassword {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Mock
    private IUserPreRegisterRepository iUserPreRegisterRepository;

    @MockBean
    private IUserRegisterService iUserRegisterService;

    @MockBean
    private KeycloakServiceImpl keycloakService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void validatePassword() throws Exception {

        UpdatePasswordDTO registerPassword = new UpdatePasswordDTO();
        registerPassword.setNumberDocument("1121");
        registerPassword.setTypeDocument(DocumentTypeEnumExclNI.CC);

        registerPassword.setPassword("Hfm1*");
        String requestBody = objectMapper.writeValueAsString(registerPassword);
        String responseBody = request(requestBody, status().isBadRequest(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instance("BAD_REQUEST", 400, "Validation error" , Map.of("password",Constant.PASSWORD_SIZE)), maper(responseBody));


        registerPassword.setPassword("jshgauncmj1*");
        requestBody = objectMapper.writeValueAsString(registerPassword);
        responseBody = request(requestBody, status().isBadRequest(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instance("BAD_REQUEST", 400, "Validation error" ,Map.of("password",Constant.PASSWORD_NOT_CONTAIN_LETTERS_CAPITAL)), maper(responseBody));


        registerPassword.setPassword("HMISHANLIS1*");
        requestBody = objectMapper.writeValueAsString(registerPassword);
        responseBody = request(requestBody, status().isBadRequest(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instance("BAD_REQUEST", 400, "Validation error" , Map.of("password",Constant.PASSWORD_NOT_CONTAIN_LETTERS_LOWERCASE)), maper(responseBody));

        registerPassword.setPassword("HjISHANLIS1");
        requestBody = objectMapper.writeValueAsString(registerPassword);
        responseBody = request(requestBody, status().isBadRequest(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instance("BAD_REQUEST", 400, "Validation error" , Map.of("password",Constant.PASSWORD_NOT_CONTAIN_CHARACTERISTICS_SPECIAL)), maper(responseBody));


        registerPassword.setPassword("HjISHANLIS*");
        requestBody = objectMapper.writeValueAsString(registerPassword);
        responseBody = request(requestBody, status().isBadRequest(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instance("BAD_REQUEST", 400, "Validation error" , Map.of("password",Constant.PASSWORD_NOT_CONTAIN_NUMBERS)), maper(responseBody));

    }

    @Test
    public void validatePasswordPersonalInformation() throws Exception {

        UpdatePasswordDTO registerPasword = new UpdatePasswordDTO();
        registerPasword.setNumberDocument("1121");
        registerPasword.setTypeDocument(DocumentTypeEnumExclNI.CC);
        registerPasword.setPassword("Aftg1010*");

        Mockito.doThrow(new IllegalStateException(Constant.PASSWORD_NOT_CONTAIN_DATA_PERSONAL))
                .when(iUserRegisterService).registerPassword(Mockito.any(UpdatePasswordDTO.class));

        String requestBody = objectMapper.writeValueAsString(registerPasword);
        String responseBody = request(requestBody, status().isBadRequest(),MediaType.APPLICATION_JSON);
        assertEquals(Constant.PASSWORD_NOT_CONTAIN_DATA_PERSONAL, responseBody);


    }

    @Test
    public void validateFieldsDTO() throws Exception {

        UpdatePasswordDTO registerPassword = new UpdatePasswordDTO();

        registerPassword.setNumberDocument("1121");
        registerPassword.setPassword("HjISH1010IS1*");
        String requestBody = objectMapper.writeValueAsString(registerPassword);
        String responseBody = request(requestBody, status().is4xxClientError(),MediaType.APPLICATION_JSON);
        assertEquals(Error.instance("BAD_REQUEST", 400, "Validation error" , Map.of("typeDocument",Constant.NULL_FIELD)), maper(responseBody));

        UpdatePasswordDTO registerPassword2 = new UpdatePasswordDTO();

        registerPassword2.setTypeDocument(DocumentTypeEnumExclNI.CC);
        registerPassword2.setPassword("HjISH1010IS1*");
        requestBody = objectMapper.writeValueAsString(registerPassword2);
        responseBody = request(requestBody, status().is4xxClientError(),MediaType.APPLICATION_JSON);
        assertEquals(Error.instance("BAD_REQUEST", 400, "Validation error" , Map.of("numberDocument",Constant.NULL_FIELD)), maper(responseBody));

        UpdatePasswordDTO registerPassword3 = new UpdatePasswordDTO();

        registerPassword3.setTypeDocument(DocumentTypeEnumExclNI.CC);
        registerPassword.setNumberDocument("1121");
        requestBody = objectMapper.writeValueAsString(registerPassword3);
        responseBody = request(requestBody, status().is4xxClientError(),MediaType.APPLICATION_JSON);
        assertEquals(Error.instance("BAD_REQUEST", 400, "Validation error" , Map.of("password",Constant.NULL_FIELD,"numberDocument",Constant.NULL_FIELD)), maper(responseBody));
    }

    @Test
    public void correctPassword() throws Exception {

        UpdatePasswordDTO registerPassword = new UpdatePasswordDTO();
        registerPassword.setNumberDocument("1121");
        registerPassword.setTypeDocument(DocumentTypeEnumExclNI.CC);
        registerPassword.setPassword("Aftg1582*");

        User user = new User();
        user.setDocumentNumber("1121");
        user.setDocumentType(DocumentTypeEnumExclNI.CC);

        when(iUserPreRegisterRepository.findByDocumentTypeAndDocumentNumber(
                registerPassword.getTypeDocument(), registerPassword.getNumberDocument()))
                .thenReturn(Optional.of(user));

        Map<String, Object> responseKeycloak = new HashMap<>();
        responseKeycloak.put("status", "200");
        responseKeycloak.put("message", Constant.PASSWORD_CHANGE_SUCCESSFUL);

        when(keycloakService.updateUser(user.getDocumentNumber(), registerPassword.getPassword()))
                .thenReturn(responseKeycloak);

        when(iUserRegisterService.registerPassword(registerPassword)).thenReturn(responseKeycloak);

        String requestBody = objectMapper.writeValueAsString(registerPassword);
        String responseBody = request(requestBody, status().isOk(),MediaType.APPLICATION_JSON);
        assertEquals(objectMapper.writeValueAsString(responseKeycloak), responseBody);

    }

    @Test
    public void errorUserNotFound() throws Exception {

        UpdatePasswordDTO registerPassword = new UpdatePasswordDTO();
        registerPassword.setNumberDocument("1121");
        registerPassword.setTypeDocument(DocumentTypeEnumExclNI.CC);
        registerPassword.setPassword("Aftg1582*");

        User user = new User();
        user.setDocumentNumber("1121");
        user.setDocumentType(DocumentTypeEnumExclNI.CC);

        IllegalStateException illegalStateException = new IllegalStateException(Constant.USER_NOT_FOUND);

        when(iUserPreRegisterRepository.findByDocumentTypeAndDocumentNumber(
                registerPassword.getTypeDocument(), registerPassword.getNumberDocument()))
                .thenReturn(Optional.of(user));

        Map<String, Object> responseKeycloak = new HashMap<>();
        responseKeycloak.put("status", "200");
        responseKeycloak.put("message", Constant.PASSWORD_CHANGE_SUCCESSFUL);

        when(keycloakService.updateUser(user.getDocumentNumber(), registerPassword.getPassword()))
                .thenThrow(illegalStateException);

        when(iUserRegisterService.registerPassword(registerPassword)).thenReturn(responseKeycloak);

        String requestBody = objectMapper.writeValueAsString(registerPassword);
        String responseBody = request(requestBody, status().isOk(),MediaType.APPLICATION_JSON);
        assertEquals(objectMapper.writeValueAsString(responseKeycloak), responseBody);

    }

    public String request(String requestBody, ResultMatcher status, MediaType mediaType) throws Exception {

        MvcResult respuesta = mockMvc.perform(MockMvcRequestBuilders
                        .put("/api/users/registerpassword")
                        .contentType(mediaType)
                        .content(requestBody))
                .andExpect(status)
                .andReturn();
        MockHttpServletResponse response = respuesta.getResponse();
        return response.getContentAsString(StandardCharsets.UTF_8);
    }

    private Error maper(String json) throws JsonProcessingException {

        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(json, Error.class);
    }

    @Data
    @AllArgsConstructor
    private static class Error{

        private  String status;
        private int codeStatus;
        private  String message;
        private Map<String, String> object;

        public Error(){};

        public static Error instance(String statusEsperado, int codeStatusEsperado, String messageEsperado, Map<String, String> objectEsperado){
            return new Error(statusEsperado, codeStatusEsperado, messageEsperado, objectEsperado);

        }
    }


}

