package com.gal.afiliaciones.infrastructure.controller.affiliationindependentcouncillor;

import com.gal.afiliaciones.application.service.affiliationindependentcouncillor.AffiliationIndependentCouncillorService;
import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.config.ex.Error.Type;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationAlreadyExistsError;
import com.gal.afiliaciones.domain.model.mayoraltydependence.MayoraltyDependenceBogota;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentcouncillor.AffiliationCouncillorStep1DTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/affiliationindependentcouncillorcontroller")
@Tag(name = "Affiliation-Independent-Councillor-Controller", description = "AFILIACIONES TRABAJADORES INDEPENDIENTES CONCEJAL/EDIL")
@CrossOrigin(origins = "*")
@AllArgsConstructor
public class AffiliationIndependentCouncillorController {

    private final AffiliationIndependentCouncillorService service;

    @PostMapping("/createaffiliation/step1")
    public ResponseEntity<AffiliationCouncillorStep1DTO> createAffiliationStep1(@RequestBody AffiliationCouncillorStep1DTO dto) {
        try{
            AffiliationCouncillorStep1DTO response = service.createAffiliationStep1(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }catch (AffiliationAlreadyExistsError ex){
            throw new AffiliationAlreadyExistsError(Type.ERROR_AFFILIATION_ALREADY_EXISTS);
        }
    }

    @GetMapping("/findAllMayoraltyDependencies/{nit}/{dv}")
    public ResponseEntity<BodyResponseConfig<List<MayoraltyDependenceBogota>>> findAllMayoraltyDependencies(
            @PathVariable String nit, @PathVariable int dv) {
        try {
            List<MayoraltyDependenceBogota> response = service.findMayoraltyDependenceBogota(nit, dv);
            return ResponseEntity.ok(new BodyResponseConfig<>(response, "Get data mayoralty dependencies"));
        }catch (ResponseStatusException ex){
            BodyResponseConfig<List<MayoraltyDependenceBogota>> responseError = new BodyResponseConfig<>();
            responseError.setData(new ArrayList<>());
            responseError.setMessage(ex.getReason());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseError);
        }
    }

}
