package com.gal.afiliaciones.infrastructure.controller.certificate;

import com.gal.afiliaciones.application.service.AffiliateService;
import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/affiliates")
@CrossOrigin(origins = "*")
@Tag(name = "Affiliate", description = "Affiliate Management API")
@AllArgsConstructor
public class AffiliateController {

    @Autowired
    private AffiliateService affiliateService;

    @GetMapping("/by-type-and-number")
    @Operation(summary = "Obtener afiliaciones por tipo y número de documento")
    public ResponseEntity<?> getAffiliationsByTypeAndNumber(
            @Parameter(description  = "Tipo de documento", example = "CC", required = true)
            @RequestParam("documentType") String documentType,

            @Parameter(description = "Número de documento", example = "123456789", required = true)
            @RequestParam("documentNumber") String documentNumber) {
        try {
            List<Affiliate> affiliations = affiliateService.findAffiliationsByTypeAndNumber(documentType, documentNumber);
            return ResponseEntity.ok(affiliations);
        } catch (AffiliateNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No found afiliaciones");
        }
    }



    @Operation(summary = "Create a new affiliate", description = "Create a new affiliate record in the system")
    @PostMapping
    @CrossOrigin(origins = "*")
    public ResponseEntity<Affiliate> createAffiliate(@RequestBody Affiliate affiliate) {
        try {
            Affiliate createdAffiliate = affiliateService.createAffiliate(affiliate);
            return ResponseEntity.ok(createdAffiliate);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
}
