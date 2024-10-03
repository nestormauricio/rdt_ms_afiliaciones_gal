package com.gal.afiliaciones.infrastructure.controller.affiliationindependentcouncillor;

import com.gal.afiliaciones.application.service.affiliationindependentcouncillor.AffiliationIndependentCouncillorService;
import com.gal.afiliaciones.config.ex.Error.Type;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationAlreadyExistsError;
import com.gal.afiliaciones.domain.model.Occupation;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentCreateDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/affiliationindependentcouncillorcontroller")
@Tag(name = "Affiliation-Independent-Councillor-Controller", description = "AFILIACIONES TRABAJADORES INDEPENDIENTES CONCEJAL/EDIL")
@CrossOrigin(origins = "*")
@AllArgsConstructor
public class AffiliationIndependentCouncillorController {

    private final AffiliationIndependentCouncillorService service;

    @PostMapping("/createaffiliation/step1")
    public ResponseEntity<AffiliationTaxiDriverIndependentCreateDTO> createAffiliationStep1(@RequestBody AffiliationTaxiDriverIndependentCreateDTO dto) {
        try{
            AffiliationTaxiDriverIndependentCreateDTO response = service.createAffiliationStep1(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }catch (AffiliationAlreadyExistsError ex){
            throw new AffiliationAlreadyExistsError(Type.ERROR_AFFILIATION_ALREADY_EXISTS);
        }
    }

    @GetMapping("/findAllOccupationsCouncillor")
    public ResponseEntity<List<Occupation>> findOccupationsCouncillor() {
        return ResponseEntity.ok(service.findOccupationsCouncillor());
    }

}
