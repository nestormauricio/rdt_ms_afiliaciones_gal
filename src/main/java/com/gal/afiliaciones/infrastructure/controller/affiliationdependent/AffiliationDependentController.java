package com.gal.afiliaciones.infrastructure.controller.affiliationdependent;

import com.gal.afiliaciones.application.service.affiliationdependent.AffiliationDependentService;
import com.gal.afiliaciones.domain.model.BondingTypeDependent;
import com.gal.afiliaciones.infrastructure.dto.affiliationdependent.DependentWorkerDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/affiliationdependent")
@RequiredArgsConstructor
@Tag(name = "AFILIACION_DEPENDIENTES", description = "Servicios para afiliacion de trabajadores dependientes")
@CrossOrigin("*")
public class AffiliationDependentController {

    private final AffiliationDependentService service;

    @GetMapping("bondingTypes")
    public ResponseEntity<List<BondingTypeDependent>> getAll() {
        List<BondingTypeDependent> bondingTypes = service.findAll();
        return ResponseEntity.ok(bondingTypes);
    }

    @GetMapping("/search/{identificationType}/{identification}")
    public ResponseEntity<DependentWorkerDTO> consultUser(@PathVariable String identificationType, @PathVariable String identification) {
        DependentWorkerDTO dependentWorkerDTO = service.consultUser(identificationType, identification);
        return ResponseEntity.ok(dependentWorkerDTO);
    }

}
