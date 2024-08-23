package com.gal.afiliaciones.infrastructure.controller.affiliate;

import com.gal.afiliaciones.application.service.affiliate.AffiliateService;
import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.infrastructure.dto.affiliate.DataStatusAffiliationDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.RequestSignatureDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/affiliates")
@CrossOrigin(origins = "*")
@Tag(name = "Affiliate", description = "Affiliate Management API")
@AllArgsConstructor
public class AffiliateController {

    private final AffiliateService affiliateService;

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

    @GetMapping("/dataStatusAffiliation/{numberDocument}/{typeDocument}")
    public List<DataStatusAffiliationDTO> getDataStatusAffiliations(@PathVariable String numberDocument,
                                                                    @PathVariable String typeDocument){
        return affiliateService.getDataStatusAffiliations(numberDocument, typeDocument);
    }

    @PostMapping("signature")
    public void signature(@RequestBody RequestSignatureDTO request){
        affiliateService.sing(request.getNumberDocument(), request.getTypeDocument());
    }

}
