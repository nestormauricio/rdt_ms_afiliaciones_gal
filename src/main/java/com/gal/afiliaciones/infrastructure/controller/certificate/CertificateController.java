package com.gal.afiliaciones.infrastructure.controller.certificate;

import com.gal.afiliaciones.application.service.CertificateService;
import com.gal.afiliaciones.domain.model.Affiliate.Certificate;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/certificates")
public class CertificateController {

    @Autowired
    private CertificateService certificateService;

    @Operation(summary = "Validate a certificate by its validation code")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found the certificate",
                    content = { @Content(mediaType = "application/json", schema = @Schema(implementation = Certificate.class)) }),
            @ApiResponse(responseCode = "404", description = "Certificate not found",
                    content = @Content)
    })
    @GetMapping("/validate")
    public ResponseEntity<Certificate> validateCertificate(@RequestParam String validationCode) {
        Optional<Certificate> certificate = certificateService.validateCertificate(validationCode);
        return certificate.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Generate a new certificate for an affiliate")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Generated the certificate",
                    content = { @Content(mediaType = "application/json", schema = @Schema(implementation = Certificate.class)) })
    })
    @PostMapping("/generate")
    public ResponseEntity<Certificate> generateCertificate(@RequestParam String affiliateId) {
        Certificate createdCertificate = certificateService.generateCertificate(affiliateId);
        return ResponseEntity.ok(createdCertificate);
    }
}
