package com.gal.afiliaciones.infrastructure.controller.certificate;

import com.gal.afiliaciones.application.service.CertificateService;
import com.gal.afiliaciones.application.service.CodeValidCertificationService;
import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.config.ex.certificate.CertificateNotFoundException;
import com.gal.afiliaciones.config.ex.validationpreregister.ErrorCodeValidationExpired;
import com.gal.afiliaciones.domain.model.affiliate.Certificate;
import com.gal.afiliaciones.domain.model.affiliate.FindAffiliateReqDTO;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dto.certificate.CertificateReportRequestDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/certificates")
@CrossOrigin(origins = "*") // Permitir solicitudes desde cualquier origen
public class CertificateController {

    @Autowired
    private CertificateService certificateService;

    @Autowired
    private GenericWebClient genericWebClient;

    @Autowired
    private CodeValidCertificationService codeValidCertificationService;

    @PostMapping("/generate-create")

    public ResponseEntity<String> createAndGenerateCertificate(
           @RequestBody FindAffiliateReqDTO findAffiliateReqDTO) {
        try {
            String report = certificateService.createAndGenerateCertificate(findAffiliateReqDTO);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error generating certificate: " + e.getMessage());
        }
    }


    @PostMapping("/generate-certificate")
    public ResponseEntity<?> generateReportCertificate(@RequestParam String documentNumber, @RequestParam String validatorCode) {
        try {
            String response = certificateService.generateReportCertificate(documentNumber, validatorCode);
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

    @GetMapping("/validate")
    public ResponseEntity<?> validateCertificate(@RequestParam String validationCode) {
        try {
            String certificate = certificateService.getValidateCodeCerticate(validationCode);
            return ResponseEntity.ok(certificate);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ex.getMessage());
        } catch (AffiliateNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Constant.CERTIFICATE_CODE_VALIDATION_MESSAGE);
        }catch (ErrorCodeValidationExpired ex){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error occurred while validating the certificate: " + Constant.ERROR_CODE_VALIDATION_EXPIRED);
        }catch (Exception ex) {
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

    // Nuevo método para crear certificado de no afiliado
    @Operation(summary = "Create a non-affiliate certificate")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Certificate created successfully",
                    content = { @Content(mediaType = "application/json") }),
            @ApiResponse(responseCode = "400", description = "Bad request",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Affiliate not found",
                    content = @Content)
    })
    @PostMapping("/create-non-affiliate-certificate")
    public ResponseEntity<?> createNonAffiliateCertificate(@RequestParam String type ,@RequestParam String identification) {
        try {
            String response = generateNonAffiliateCertificate(identification, type);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error occurred while creating the certificate: " + ex.getMessage());
        }
    }

    private String generateNonAffiliateCertificate(String identification, String typeIdentification) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName("certificado no afiliado");
        reportRequestDTO.setIdReport(null);

        Map<String, String> parameters = new LinkedHashMap<>();
        parameters.put("validatorCode", codeValidCertificationService.consultCode(identification, typeIdentification, true));
        parameters.put("identification", identification);
        parameters.put("city", "Bogotá D.C.");
        parameters.put("expeditionDate", "6 días del mes de junio del 2024");
        parameters.put("nameSignatureARL", "Andrea Lozano");
        parameters.put("nameARL", "SURA");

        reportRequestDTO.setParameters(parameters);

        return genericWebClient.generateReportCertificate(reportRequestDTO);
    }
    @GetMapping("qr/{id}")
    public ResponseEntity<?> getQrCertificate(@PathVariable String id) {
        return new ResponseEntity<>(certificateService.getValidateCodeQR(id), HttpStatus.OK);
    }
}
