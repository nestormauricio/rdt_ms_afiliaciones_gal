package com.gal.afiliaciones.infrastructure.controller.certificate;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/consult")
@CrossOrigin(origins = "*")
@Tag(name = "Consult-certificate-affiliation", description = "Consular cartificado API")
@AllArgsConstructor
public class ConsultCertificateController {

    @GetMapping("/consultuser")
    public ResponseEntity<?> consultUser(){
        return null;
    }

    @GetMapping("consultcodevalidation")
    public ResponseEntity<?> consultCodeValidate(){
        return null;
    }

    @GetMapping("/responsecertification")
    public ResponseEntity<?> certificateAfiliation(){
        return null;
    }
}
