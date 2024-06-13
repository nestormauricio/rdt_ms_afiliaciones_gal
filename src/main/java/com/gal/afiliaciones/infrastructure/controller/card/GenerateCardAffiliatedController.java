package com.gal.afiliaciones.infrastructure.controller.card;


import com.gal.afiliaciones.application.service.GenerateCardAffiliatedService;
import com.gal.afiliaciones.infrastructure.dto.certificate.ValidCodeCertificateDTO;
import com.gal.afiliaciones.infrastructure.excepcion.CustomHttpException;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.mail.MessagingException;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/consultcard")
@CrossOrigin(origins = "*")
@Tag(name = "Consult-card-affiliation", description = "Consular carnet API")
@AllArgsConstructor
public class GenerateCardAffiliatedController {

    private final GenerateCardAffiliatedService generateCardAffiliatedService;

    @GetMapping("/cosultcard/{numberDocument}/{typeDocument}")
    public ResponseEntity<?> consultCard(@PathVariable String numberDocument, @PathVariable String typeDocument){
        return generateCardAffiliatedService.consultUserCard(numberDocument, typeDocument);
    }

    @PostMapping("/consultCard")
    public ResponseEntity<?> consultCard(@Validated @RequestBody ValidCodeCertificateDTO validateCodeDTO) throws MessagingException, IOException, IllegalAccessException, CustomHttpException {
        return ResponseEntity.ok(generateCardAffiliatedService.createCardUser(validateCodeDTO));
    }
}
