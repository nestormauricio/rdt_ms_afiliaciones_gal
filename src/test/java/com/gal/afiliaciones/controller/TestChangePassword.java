package com.gal.afiliaciones.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gal.afiliaciones.application.service.impl.RegistrarUsuarioServiceImpl;
import com.gal.afiliaciones.infrastructure.dto.UpdatePasswordDTO;
import com.gal.afiliaciones.infrastructure.utils.Constantes;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
        import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
public class TestChangePassword {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @InjectMocks
    private RegistrarUsuarioServiceImpl iRegistrarUsuario;

    @Test
    public void validatePassword() throws Exception {

        UpdatePasswordDTO registerPassword = new UpdatePasswordDTO();
        registerPassword.setNumberDocument("1010");
        registerPassword.setTypeDocument("CC");

        registerPassword.setPassword("Hfm1*");
        String requestBody = objectMapper.writeValueAsString(registerPassword);
        String responseBody = request(requestBody, status().isNotFound(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instance("404", Constantes.SIZE_PASSWORD, new Date().toString()), maper(responseBody));

        registerPassword.setPassword("jshgauncmj1*");
        requestBody = objectMapper.writeValueAsString(registerPassword);
        responseBody = request(requestBody, status().isNotFound(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instance("404", Constantes.CONTAIN_LETTERS_CAPITAL, new Date().toString()), maper(responseBody));

        registerPassword.setPassword("HMISHANLIS1*");
        requestBody = objectMapper.writeValueAsString(registerPassword);
        responseBody = request(requestBody, status().isNotFound(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instance("404", Constantes.CONTAIN_LETTERS_LOWERCASE, new Date().toString()), maper(responseBody));

        registerPassword.setPassword("HjISHANLIS1");
        requestBody = objectMapper.writeValueAsString(registerPassword);
        responseBody = request(requestBody, status().isNotFound(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instance("404", Constantes.CONTAIN_CHARACTERISTICS_SPECIAL, new Date().toString()), maper(responseBody));

        registerPassword.setPassword("HjISHANLIS*");
        requestBody = objectMapper.writeValueAsString(registerPassword);
        responseBody = request(requestBody, status().isNotFound(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instance("404", Constantes.CONTAIN_NUMBERS, new Date().toString()), maper(responseBody));


    }

    @Test
    public void validatePasswordPersonalInformation() throws Exception {

        UpdatePasswordDTO registrarContrasenia = new UpdatePasswordDTO();
        registrarContrasenia.setNumberDocument("1010");
        registrarContrasenia.setTypeDocument("CC");
        registrarContrasenia.setPassword("HjISH1010IS1*");

        String requestBody = objectMapper.writeValueAsString(registrarContrasenia);
        String responseBody = request(requestBody, status().isBadRequest(),MediaType.APPLICATION_JSON);
        assertEquals("Error al registrar la contraseña: " + Constantes.NOT_CONTAIN_DATA_PERSONAL, responseBody);


    }

    @Test
    public void validateFieldsDTO() throws Exception {

        UpdatePasswordDTO registrarContrasenia = new UpdatePasswordDTO();
        registrarContrasenia.setNumberDocument("");
        registrarContrasenia.setTypeDocument("CC");
        registrarContrasenia.setPassword("HjISH1010IS1*");

        String requestBody = objectMapper.writeValueAsString(registrarContrasenia);
        String responseBody = request(requestBody, status().is4xxClientError(),MediaType.APPLICATION_JSON);
        assertEquals("Error al registrar la contraseña: " + Constantes.CAMPO_NULO, responseBody);


    }

    @Test
    public void correctPassword() throws Exception {

        UpdatePasswordDTO registrarContrasenia = new UpdatePasswordDTO();
        registrarContrasenia.setNumberDocument("1010");
        registrarContrasenia.setTypeDocument("CC");
        registrarContrasenia.setPassword("HjISH101IS1*");

        String requestBody = objectMapper.writeValueAsString(registrarContrasenia);
        String responseBody = request(requestBody, status().isOk(),MediaType.APPLICATION_JSON);
        assertEquals(Constantes.PASSWORD_CHANGE_SUCCESSFUL, responseBody);


    }

    public String request(String requestBody, ResultMatcher status, MediaType mediaType) throws Exception {

        MvcResult respuesta = mockMvc.perform(MockMvcRequestBuilders
                        .put("/api/usuarios/registrarcontrasenia")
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
        private  String error;
        private  String date;

        public Error(){};

        public static Error instance(String statusEsperado, String errorEsperado, String dateEsperado){
            return new Error(statusEsperado, errorEsperado, dateEsperado);

        }
    }

}

