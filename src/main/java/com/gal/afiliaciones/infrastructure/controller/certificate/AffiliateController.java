package com.gal.afiliaciones.infrastructure.controller.certificate;

import com.gal.afiliaciones.application.service.AffiliateService;
import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.domain.model.Affiliate.Affiliate;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.NotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;

@RestController
@RequestMapping("/api/affiliates")
@CrossOrigin(origins = "*")
@Tag(name = "Affiliate", description = "Affiliate Management API")
@AllArgsConstructor
public class AffiliateController {

    @Autowired
    private AffiliateService affiliateService;



    @Operation(summary = "Get an affiliate by document type and number", description = "Retrieve an affiliate using their document type and number")
    @GetMapping("/validate")
    @CrossOrigin(origins = "*")
    public ResponseEntity<?> getAffiliateByDocument(@RequestParam String documentType, @RequestParam String documentNumber) {
        try {
            Affiliate affiliate = affiliateService.getAffiliateByDocument(documentType, documentNumber);
            return ResponseEntity.ok(affiliate);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Invalid request: " + e.getMessage()));
        } catch (AffiliateNotFoundException e) {
            return ResponseEntity.status(404).body(Collections.singletonMap("error", "Affiliate not found: " + e.getMessage()));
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
