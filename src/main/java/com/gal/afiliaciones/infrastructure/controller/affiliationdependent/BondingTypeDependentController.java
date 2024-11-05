package com.gal.afiliaciones.infrastructure.controller.affiliationdependent;

import com.gal.afiliaciones.application.service.affiliationdependent.BondingTypeDependentService;
import com.gal.afiliaciones.domain.model.BondingTypeDependent;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/bondingtypedependent")
@RequiredArgsConstructor
@Tag(name = "TIPO_VINCULACION_DEPENDIENTES", description = "AFILIACIÓN_DEPENDIENTES")
@CrossOrigin("*")
public class BondingTypeDependentController {

    private final BondingTypeDependentService service;

    @GetMapping
    public ResponseEntity<List<BondingTypeDependent>> getAll() {
        List<BondingTypeDependent> bondingTypes = service.findAll();
        return ResponseEntity.ok(bondingTypes);
    }

}
