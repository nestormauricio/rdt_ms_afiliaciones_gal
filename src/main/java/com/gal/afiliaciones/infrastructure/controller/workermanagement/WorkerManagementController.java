package com.gal.afiliaciones.infrastructure.controller.workermanagement;

import com.gal.afiliaciones.application.service.workermanagement.WorkerManagementService;
import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.infrastructure.dto.workermanagement.FiltersWorkerManagementDTO;
import com.gal.afiliaciones.infrastructure.dto.workermanagement.WorkerManagementDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/workersmanagement")
@Tag(name = "Workers-Management-Controller", description = "GESTIÓN DE TRABAJADORES")
@CrossOrigin(origins = "*")
@AllArgsConstructor
public class WorkerManagementController {

    private final WorkerManagementService service;

    @PostMapping("/getworkersbyfilters")
    @Operation(summary = "Obtener los trabajadores dependientes de un empleador por filtros")
    public ResponseEntity<List<WorkerManagementDTO>> getWorkersByEmployer(@RequestBody FiltersWorkerManagementDTO filters) {
        try {
            List<WorkerManagementDTO> workers = service.findWorkersByEmployer(filters);
            return ResponseEntity.ok(workers);
        } catch (AffiliateNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ArrayList<>());
        }
    }

}
