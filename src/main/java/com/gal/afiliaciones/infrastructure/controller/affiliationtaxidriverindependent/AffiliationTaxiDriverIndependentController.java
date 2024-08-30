package com.gal.afiliaciones.infrastructure.controller.affiliationtaxidriverindependent;

import com.gal.afiliaciones.application.service.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentService;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentCreateDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentPreLoadDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentUpdateDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/affiliation-taxi-driver-independent")
@RequiredArgsConstructor
@Tag(name = "Afiliación Independientes Taxista", description = "Operaciones de Afiliación de Independientes para Taxistas")
@CrossOrigin("*")
public class AffiliationTaxiDriverIndependentController {

    private final AffiliationTaxiDriverIndependentService service;

    @GetMapping("/preload")
    public ResponseEntity<AffiliationTaxiDriverIndependentPreLoadDTO> preloadAffiliationData(
            @RequestParam String identificationType,
            @RequestParam String identification) {

        return service.preloadAffiliationData(identificationType, identification)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping("/create")
    public ResponseEntity<Void> createAffiliation(@RequestBody AffiliationTaxiDriverIndependentCreateDTO dto) {
        service.createAffiliation(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/update")
    public ResponseEntity<Void> updateAffiliation(@RequestBody AffiliationTaxiDriverIndependentUpdateDTO dto) {
        service.updateAffiliation(dto);
        return ResponseEntity.status(HttpStatus.OK).build();
    }


}
