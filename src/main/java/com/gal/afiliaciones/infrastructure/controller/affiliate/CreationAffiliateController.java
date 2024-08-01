package com.gal.afiliaciones.infrastructure.controller.affiliate;

import com.gal.afiliaciones.application.service.CreationAffiliateService;
import com.gal.afiliaciones.domain.model.affiliate.DomesticServiceAffiliationDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/affiliations")
@Tag(name = "Afiliaciones de Servicio Doméstico", description = "Operaciones relacionadas con las afiliaciones de servicio doméstico")
@CrossOrigin(origins = "*")
public class CreationAffiliateController {
    @Autowired
    private CreationAffiliateService affiliationService;

    @Operation(summary = "Crear una afiliación de servicio doméstico", description = "Crear una nueva afiliación de servicio doméstico.")
    @PostMapping("/domestic-service")
    public ResponseEntity<DomesticServiceAffiliationDTO> createDomesticServiceAffiliation(@RequestBody DomesticServiceAffiliationDTO dto) {
        DomesticServiceAffiliationDTO createdDto = affiliationService.createDomesticServiceAffiliation(dto);
        return ResponseEntity.ok(createdDto);
    }
}
