package com.gal.afiliaciones.infrastructure.controller.card;


import com.gal.afiliaciones.application.service.GenerateCardAffiliatedService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/consultcard")
@CrossOrigin(origins = "*")
@Tag(name = "Consult-card-affiliation", description = "Consular carnet API")
@AllArgsConstructor
public class GenerateCardAffiliatedController {

    private final GenerateCardAffiliatedService generateCardAffiliatedService;

    @GetMapping("/cosultcard/{numberDocument}/{typeDocument}")
    public ResponseEntity<?> consultCard(@PathVariable String numberDocument, @PathVariable String typeDocument){
        return generateCardAffiliatedService.consultCardAffiliated(numberDocument, typeDocument);
    }
}
