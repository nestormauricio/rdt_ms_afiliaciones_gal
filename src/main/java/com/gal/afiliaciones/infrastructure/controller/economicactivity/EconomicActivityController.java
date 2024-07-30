package com.gal.afiliaciones.infrastructure.controller.economicactivity;

import com.gal.afiliaciones.application.service.economicactivity.EconomicActivityService;
import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.domain.model.PreEmploymentExamSite;
import com.gal.afiliaciones.infrastructure.dto.preemploymentexamsite.PreEmploymentExamSiteDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/economicactivity")
@Tag(name = "Actividades economicas afiliaciones")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class EconomicActivityController {

    private final EconomicActivityService service;

    @Operation(description = "Buscar todas las actividades economincas")
    @GetMapping("findAll")
    public ResponseEntity<BodyResponseConfig<List<EconomicActivity>>> findAllEconomicActivities() {
        List<EconomicActivity> economicActivities = service.findAll();
        return ResponseEntity.ok(new BodyResponseConfig<>(economicActivities, "get all economic activities"));
    }

}
