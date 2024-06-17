//package com.gal.afiliaciones.controller;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.gal.afiliaciones.application.service.IUserRegisterService;
//import com.gal.afiliaciones.config.ex.validationpreregister.ErrorContainDataPersonal;
//import com.gal.afiliaciones.infrastructure.dto.UpdatePasswordDTO;
//import com.gal.afiliaciones.infrastructure.utils.Constant;
//import org.json.JSONException;
//import org.json.JSONObject;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.MockitoAnnotations;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.http.MediaType;
//import org.springframework.mock.web.MockHttpServletResponse;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.MvcResult;
//import org.springframework.test.web.servlet.ResultMatcher;
//import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
//
//import java.nio.charset.StandardCharsets;
//import java.util.Map;
//
//import static org.mockito.Mockito.when;
//
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
//import static org.junit.jupiter.api.Assertions.assertEquals;
//
//@SpringBootTest
//@AutoConfigureMockMvc
//class TestChangePassword {
//
//    private static final Logger log = LoggerFactory.getLogger(TestChangePassword.class);
//    @Autowired
//    private MockMvc mockMvc;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    @MockBean
//    private IUserRegisterService iUserRegisterService;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//    }
//
//    @Test
//    void validatePassword() throws Exception {
//
//        UpdatePasswordDTO registerPassword = new UpdatePasswordDTO();
//        registerPassword.setDocumentNumber("1121");
//        registerPassword.setDocumentType("CC");
//
//        registerPassword.setPassword("Hfm1*");
//        String requestBody = objectMapper.writeValueAsString(registerPassword);
//        String responseBody = request(requestBody, status().isBadRequest());
//        assertEquals(Constant.PASSWORD_SIZE, message(responseBody,"object", "password"));
//
//        registerPassword.setPassword("jshgauncmj1*");
//        requestBody = objectMapper.writeValueAsString(registerPassword);
//        responseBody = request(requestBody, status().isBadRequest());
//        assertEquals(Constant.PASSWORD_NOT_CONTAIN_LETTERS_CAPITAL, message(responseBody,"object", "password"));
//
//        registerPassword.setPassword("HMISHANLIS1*");
//        requestBody = objectMapper.writeValueAsString(registerPassword);
//        responseBody = request(requestBody, status().isBadRequest());
//        assertEquals(Constant.PASSWORD_NOT_CONTAIN_LETTERS_LOWERCASE, message(responseBody,"object", "password"));
//
//        registerPassword.setPassword("HjISHANLIS1");
//        requestBody = objectMapper.writeValueAsString(registerPassword);
//        responseBody = request(requestBody, status().isBadRequest());
//        assertEquals(Constant.PASSWORD_NOT_CONTAIN_CHARACTERISTICS_SPECIAL, message(responseBody,"object", "password"));
//
//        registerPassword.setPassword("HjISHANLIS*");
//        requestBody = objectMapper.writeValueAsString(registerPassword);
//        responseBody = request(requestBody, status().isBadRequest());
//        assertEquals(Constant.PASSWORD_NOT_CONTAIN_NUMBERS, message(responseBody,"object", "password"));
//
//
//    }
//
//    @Test
//    void validatePasswordPersonalInformation() throws Exception {
//
//        UpdatePasswordDTO registrarContrasenia = new UpdatePasswordDTO();
//        registrarContrasenia.setDocumentNumber("1110");
//        registrarContrasenia.setDocumentType("CC");
//        registrarContrasenia.setPassword("HjISH1110IS1*");
//
//        when(iUserRegisterService.registerPassword(registrarContrasenia)).thenThrow(new ErrorContainDataPersonal(Constant.PASSWORD_NOT_CONTAIN_DATA_PERSONAL));
//
//        String requestBody = objectMapper.writeValueAsString(registrarContrasenia);
//        String responseBody = request(requestBody, status().isBadRequest());
//
//        assertEquals(Constant.PASSWORD_NOT_CONTAIN_DATA_PERSONAL, message(responseBody, "error" ,"message"));
//
//    }
//
//    @Test
//    void validateFieldsDTO() throws Exception {
//
//        UpdatePasswordDTO registerPassword = new UpdatePasswordDTO();
//
//        registerPassword.setDocumentNumber("1121");
//        registerPassword.setPassword("HjISH1010IS1*");
//        String requestBody = objectMapper.writeValueAsString(registerPassword);
//        String responseBody = request(requestBody, status().is4xxClientError());
//        assertEquals("This field cannot be null", message(responseBody,"object", "documentType"));
//        UpdatePasswordDTO registerPassword2 = new UpdatePasswordDTO();
//
//        registerPassword2.setDocumentType("CC");
//        registerPassword2.setPassword("HjISH1010IS1*");
//        requestBody = objectMapper.writeValueAsString(registerPassword2);
//        responseBody = request(requestBody, status().is4xxClientError());
//        assertEquals(Constant.NULL_FIELD, message(responseBody,"object", "documentNumber"));
//        UpdatePasswordDTO registerPassword3 = new UpdatePasswordDTO();
//
//        registerPassword3.setDocumentType("CC");
//        registerPassword.setDocumentNumber("1121");
//        requestBody = objectMapper.writeValueAsString(registerPassword3);
//        responseBody = request(requestBody, status().is4xxClientError());
//        assertEquals(Constant.NULL_FIELD, message(responseBody,"object", "documentNumber"));
//    }
//
//    @Test
//    void correctPassword() throws Exception {
//
//        UpdatePasswordDTO registrarContrasenia = new UpdatePasswordDTO();
//        registrarContrasenia.setDocumentNumber("1110");
//        registrarContrasenia.setDocumentType("CC");
//        registrarContrasenia.setPassword("Aftg1582*");
//
//        when(iUserRegisterService.registerPassword(registrarContrasenia)).thenReturn(Map.of("message",Constant.PASSWORD_CHANGE_SUCCESSFUL));
//
//        String requestBody = objectMapper.writeValueAsString(registrarContrasenia);
//        String responseBody = request(requestBody, status().isOk());
//        assertEquals(Constant.PASSWORD_CHANGE_SUCCESSFUL, message(responseBody,"message", null));
//
//
//    }
//
//    private String request(String requestBody, ResultMatcher status) throws Exception {
//
//        MvcResult respuesta = mockMvc.perform(MockMvcRequestBuilders
//                        .put("/api/users/registerpassword")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(requestBody))
//                .andExpect(status)
//                .andReturn();
//        MockHttpServletResponse response = respuesta.getResponse();
//        return response.getContentAsString(StandardCharsets.UTF_8);
//    }
//
//    private String message(String message, String nameArray1, String nameArray2){
//
//        try {
//            JSONObject jsonObject = new JSONObject(message);
//            message = nameArray2 == null ?
//                    jsonObject.getString(nameArray1) :
//                    jsonObject.getJSONObject(nameArray1).getString(nameArray2);
//        } catch (JSONException e) {
//            log.error(e.getMessage());
//        }
//        return message;
//    }
//
//}
//
