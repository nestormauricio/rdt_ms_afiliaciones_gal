package com.gal.afiliaciones.infrastructure.controller.employer;

import com.gal.afiliaciones.application.service.employer.UpdateEmployerService;
import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.infrastructure.dto.affiliate.UpdateEmployerDataBasicDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/updateemployer")
@RequiredArgsConstructor
@Tag(name = "ACTUALIZACION_EMPLEADOR", description = "Actualiza los datos del empleador")
@CrossOrigin("*")
public class UpdateEmployerController {

    private final UpdateEmployerService service;

    @GetMapping("/searchEmployer/{identificationType}/{identification}/{affiliationSubtype}")
    public ResponseEntity<UpdateEmployerDataBasicDTO> consultEmployer(
            @PathVariable String identificationType, @PathVariable String identification,
            @PathVariable String affiliationSubtype) {
        UpdateEmployerDataBasicDTO employer = service.searchEmployerDataBasic(identificationType, identification, affiliationSubtype);
        return ResponseEntity.ok(employer);
    }

}
