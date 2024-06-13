package com.gal.afiliaciones.infrastructure.controller.certificate;

import com.gal.afiliaciones.application.service.CertificateService;
import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.config.ex.certificate.CertificateNotFoundException;
import com.gal.afiliaciones.domain.model.Affiliate.Certificate;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dto.certificate.CertificateReportRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/certificates")
public class CertificateController {

    @Autowired
    private CertificateService certificateService;

    @Autowired
    private GenericWebClient genericWebClient;

    @PostMapping("/generateReport")
    public ResponseEntity<?> generateReportCertificate(@RequestParam String documentNumber, @RequestParam String validatorCode) {
        try {
            String response = certificateService.generateReportCertificate(documentNumber, validatorCode);
           // String response = genericWebClient.Error occurred while generating the reportError occurred while generating the reportError occurred while generating the reportError occurred while generating the reportError occurred while generating the reportError occurred while generating the reportError occurred while generating the reportError occurred while generating the reportError occurred while generating the reportgenerateReportCertificate(reportRequestDto);
            return ResponseEntity.ok(response);
        } catch (AffiliateNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Affiliate or Certificate not found for validatorCode : " + validatorCode + " and document number: " + documentNumber);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error occurred while generating the report: " + ex.getMessage());
        }
    }

    @Operation(summary = "Generate a new certificate for an affiliate")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Generated the certificate",
                    content = { @Content(mediaType = "application/json", schema = @Schema(implementation = Certificate.class)) }),
            @ApiResponse(responseCode = "400", description = "Bad request",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Affiliate not found",
                    content = @Content)
    })
    @PostMapping("/create")
    public ResponseEntity<?> createCertificate(@RequestBody Certificate certificate) {
        try {
            Certificate certificateResponse = certificateService.createCertificate(certificate);
            return ResponseEntity.ok(certificateResponse);
        } catch (AffiliateNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Affiliate not found for document type: ");
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error occurred while creating the certificate: " + ex.getMessage());
        }
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validateCertificate(@RequestParam String validationCode, @RequestParam String documentNumber) {
        try {
            Certificate certificate = certificateService.getValidateCode(validationCode, documentNumber);
            return ResponseEntity.ok(certificate);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ex.getMessage());
        } catch (AffiliateNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Certificate not found for validation code: " + validationCode + " and document number: " + documentNumber);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error occurred while validating the certificate: " + ex.getMessage());
        }
    }
    @Operation(summary = "Find certificates by type document and number document")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found the certificates",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Certificate.class)) }),
            @ApiResponse(responseCode = "404", description = "No certificates found",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content)
    })
    @GetMapping("/findByTypeAndNumber")
    public ResponseEntity<?> findByTypeDocumentAndNumberDocument(
            @Parameter(description = "Type of document (e.g., CC, NIT)", required = true)
            @RequestParam String typeDocument,
            @Parameter(description = "Number of document", required = true)
            @RequestParam String identification) {
        try {
            List<Certificate> certificates = certificateService.findByTypeDocumentAndNumberDocument(typeDocument, identification);
            return ResponseEntity.ok(certificates);
        } catch (CertificateNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No certificates found for typeDocument: " + typeDocument + " and identification: " + identification);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Internal server error: " + ex.getMessage());
        }
    }

}
