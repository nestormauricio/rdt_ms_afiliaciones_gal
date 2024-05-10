package com.gal.afiliaciones;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gal.afiliaciones.application.service.impl.RegistrarUsuarioServiceImpl;
import com.gal.afiliaciones.infrastructure.dto.RegistrarContraseniaDTO;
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
public class ApplicationTests {

   @Autowired
   private MockMvc mockMvc;

   @Autowired
   private ObjectMapper objectMapper;

   @InjectMocks
   private RegistrarUsuarioServiceImpl iRegistrarUsuario;

    @Test
    public void validarContrasenia() throws Exception {

        RegistrarContraseniaDTO registrarContrasenia = new RegistrarContraseniaDTO();
        registrarContrasenia.setNumeroDocumento("1010");
        registrarContrasenia.setTipoDocumento("CC");

        registrarContrasenia.setContrasenia("Hfm1*");
        String requestBody = objectMapper.writeValueAsString(registrarContrasenia);
        String responseBody = solicitud(requestBody, status().isNotFound(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instancia("404", Constantes.TAMANIO_CONTRASENA, new Date().toString()), mapear(responseBody));

        registrarContrasenia.setContrasenia("jshgauncmj1*");
        requestBody = objectMapper.writeValueAsString(registrarContrasenia);
        responseBody = solicitud(requestBody, status().isNotFound(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instancia("404", Constantes.CONTENER_LETRAS_MAYUSCULAS, new Date().toString()), mapear(responseBody));

        registrarContrasenia.setContrasenia("HMISHANLIS1*");
        requestBody = objectMapper.writeValueAsString(registrarContrasenia);
        responseBody = solicitud(requestBody, status().isNotFound(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instancia("404", Constantes.CONTENER_LETRAS_MINUSCULAS, new Date().toString()), mapear(responseBody));

        registrarContrasenia.setContrasenia("HjISHANLIS1");
        requestBody = objectMapper.writeValueAsString(registrarContrasenia);
        responseBody = solicitud(requestBody, status().isNotFound(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instancia("404", Constantes.CONTENER_CARACTERES_ESPECIALES, new Date().toString()), mapear(responseBody));

        registrarContrasenia.setContrasenia("HjISHANLIS*");
        requestBody = objectMapper.writeValueAsString(registrarContrasenia);
        responseBody = solicitud(requestBody, status().isNotFound(), MediaType.APPLICATION_JSON);
        assertEquals(Error.instancia("404", Constantes.CONTENER_NUMEROS, new Date().toString()), mapear(responseBody));


    }

    @Test
    public void validarContraseniaDatosPersonales() throws Exception {

        RegistrarContraseniaDTO registrarContrasenia = new RegistrarContraseniaDTO();
        registrarContrasenia.setNumeroDocumento("1010");
        registrarContrasenia.setTipoDocumento("CC");
        registrarContrasenia.setContrasenia("HjISH1010IS1*");

        String requestBody = objectMapper.writeValueAsString(registrarContrasenia);
        String responseBody = solicitud(requestBody, status().isBadRequest(),MediaType.APPLICATION_JSON);
        assertEquals("Error al registrar la contraseña: La contraseña no debe tener el nombre, apellido o numero de documento", responseBody);


    }

    @Test
    public void contraseniaCorrecta() throws Exception {

        RegistrarContraseniaDTO registrarContrasenia = new RegistrarContraseniaDTO();
        registrarContrasenia.setNumeroDocumento("1010");
        registrarContrasenia.setTipoDocumento("CC");
        registrarContrasenia.setContrasenia("HjISH101IS1*");

        String requestBody = objectMapper.writeValueAsString(registrarContrasenia);
        String responseBody = solicitud(requestBody, status().isOk(),MediaType.APPLICATION_JSON);
        assertEquals("Cambio de contraseña exitoso. Por favor, dirígete al inicio de sesión para acceder al portal con tu nueva contraseña", responseBody);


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
