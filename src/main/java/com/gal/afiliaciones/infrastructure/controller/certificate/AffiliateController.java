package com.gal.afiliaciones.infrastructure.controller.certificate;

import com.gal.afiliaciones.application.service.AffiliateService;
import com.gal.afiliaciones.domain.model.Affiliate.Affiliate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/affiliates")
public class AffiliateController {

    @Autowired
    private AffiliateService affiliateService;

    @GetMapping("/{id}")
    public ResponseEntity<Affiliate> getAffiliateById(@PathVariable String id) {
        return affiliateService.getAffiliateById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Affiliate> createAffiliate(@RequestBody Affiliate affiliate) {
        try {
            Affiliate createdAffiliate = affiliateService.createAffiliate(affiliate);
            return ResponseEntity.ok(createdAffiliate);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
}