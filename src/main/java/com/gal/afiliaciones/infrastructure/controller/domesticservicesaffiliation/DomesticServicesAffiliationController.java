package com.gal.afiliaciones.infrastructure.controller.domesticservicesaffiliation;

import com.gal.afiliaciones.application.service.domesticservicesaffiliation.DomesticServicesAffiliationService;
import lombok.AllArgsConstructor;
import net.sf.jasperreports.engine.JRException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/domesticServiceAffiliationForm")
@CrossOrigin(origins = "*")
@AllArgsConstructor
public class DomesticServicesAffiliationController {

    private final DomesticServicesAffiliationService domesticServicesAffiliationService;

    @PostMapping("/download/{idAffiliate}")
    public ResponseEntity<String> generatePdfReport(@PathVariable Long idAffiliate) throws JRException {
        return ResponseEntity.ok(domesticServicesAffiliationService.generatePdfReport(idAffiliate));
    }
}