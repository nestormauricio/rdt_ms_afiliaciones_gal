package com.gal.afiliaciones.infrastructure.controller.consultationform;


import com.gal.afiliaciones.application.service.consultationform.ConsultationFormService;
import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.infrastructure.dto.consultationform.InfoConsultDTO;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/consultationForm")
@CrossOrigin(origins = "*")
@AllArgsConstructor
public class ConsultationFormController {


    private final ConsultationFormService service;


    @Operation(description = "Consultar formulario de afiliacion trabajdor o empleador")
    @GetMapping("getInfo")
    public ResponseEntity<BodyResponseConfig<InfoConsultDTO>> getInfo(@Param("identification") String identification) {
        return new ResponseEntity<>(
                new BodyResponseConfig<>(service.getInfo(identification), "info"), HttpStatus.OK);
    }



}
