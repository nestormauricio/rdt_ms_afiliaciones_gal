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
    public void validarContrasenia() throws Exception {

        UpdatePasswordDTO registrarContrasenia = new UpdatePasswordDTO();
        registrarContrasenia.setNumeroDocumento("1010");
        registrarContrasenia.setTipoDocumento("CC");

        registrarContrasenia.setContrasenia("Hfm1*");
        String requestBody = objectMapper.writeValueAsString(registrarContrasenia);
        String responseBody = solicitud(requestBody, status().isNotFound(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instancia("404", Constantes.SIZE_PASSWORD, new Date().toString()), mapear(responseBody));

        registrarContrasenia.setContrasenia("jshgauncmj1*");
        requestBody = objectMapper.writeValueAsString(registrarContrasenia);
        responseBody = solicitud(requestBody, status().isNotFound(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instancia("404", Constantes.CONTAIN_LETTERS_CAPITAL, new Date().toString()), mapear(responseBody));

        registrarContrasenia.setContrasenia("HMISHANLIS1*");
        requestBody = objectMapper.writeValueAsString(registrarContrasenia);
        responseBody = solicitud(requestBody, status().isNotFound(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instancia("404", Constantes.CONTAIN_LETTERS_LOWERCASE, new Date().toString()), mapear(responseBody));

        registrarContrasenia.setContrasenia("HjISHANLIS1");
        requestBody = objectMapper.writeValueAsString(registrarContrasenia);
        responseBody = solicitud(requestBody, status().isNotFound(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instancia("404", Constantes.CONTAIN_CHARACTERISTICS_SPECIAL, new Date().toString()), mapear(responseBody));

        registrarContrasenia.setContrasenia("HjISHANLIS*");
        requestBody = objectMapper.writeValueAsString(registrarContrasenia);
        responseBody = solicitud(requestBody, status().isNotFound(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instancia("404", Constantes.CONTAIN_NUMBERS, new Date().toString()), mapear(responseBody));


    }

    @Test
    public void validarContraseniaDatosPersonales() throws Exception {

        UpdatePasswordDTO registrarContrasenia = new UpdatePasswordDTO();
        registrarContrasenia.setNumeroDocumento("1010");
        registrarContrasenia.setTipoDocumento("CC");
        registrarContrasenia.setContrasenia("HjISH1010IS1*");

        String requestBody = objectMapper.writeValueAsString(registrarContrasenia);
        String responseBody = solicitud(requestBody, status().isBadRequest(),MediaType.APPLICATION_JSON);
        assertEquals("Error al registrar la contraseña: " + Constantes.NOT_CONTAIN_DATA_PERSONAL, responseBody);


    }

    @Test
    public void contraseniaCorrecta() throws Exception {

        UpdatePasswordDTO registrarContrasenia = new UpdatePasswordDTO();
        registrarContrasenia.setNumeroDocumento("1010");
        registrarContrasenia.setTipoDocumento("CC");
        registrarContrasenia.setContrasenia("HjISH101IS1*");

        String requestBody = objectMapper.writeValueAsString(registrarContrasenia);
        String responseBody = solicitud(requestBody, status().isOk(),MediaType.APPLICATION_JSON);
        assertEquals(Constantes.PASSWORD_CHANGE_SUCCESSFUL, responseBody);


    }

    public String solicitud(String requestBody, ResultMatcher status, MediaType mediaType) throws Exception {

        MvcResult respuesta = mockMvc.perform(MockMvcRequestBuilders
                        .put("/api/usuarios/registrarcontrasenia")
                        .contentType(mediaType)
                        .content(requestBody))
                .andExpect(status)
                .andReturn();
        MockHttpServletResponse response = respuesta.getResponse();
        return response.getContentAsString(StandardCharsets.UTF_8);
    }


    private Error mapear(String json) throws JsonProcessingException {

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

        public static Error instancia(String statusEsperado, String errorEsperado, String dateEsperado){
            return new Error(statusEsperado, errorEsperado, dateEsperado);

        }
    }

}

