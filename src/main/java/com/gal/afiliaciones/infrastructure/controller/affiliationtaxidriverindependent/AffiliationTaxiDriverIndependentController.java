package com.gal.afiliaciones.infrastructure.controller.affiliationtaxidriverindependent;

import com.gal.afiliaciones.application.service.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentCreateDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentPreLoadDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentUpdateDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/affiliation-taxi-driver-independent")
@RequiredArgsConstructor
@Tag(name = "Afiliación Independientes Taxista", description = "Operaciones de Afiliación de Independientes para Taxistas")
@CrossOrigin("*")
public class AffiliationTaxiDriverIndependentController {

    private final AffiliationTaxiDriverIndependentService service;

    @GetMapping("/preload")
    public ResponseEntity<AffiliationTaxiDriverIndependentPreLoadDTO> preloadAffiliationData(
            @RequestParam String identificationType,
            @RequestParam String identification) {

        return service.preloadAffiliationData(identificationType, identification)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping("/create")
    public ResponseEntity<Void> createAffiliation(@RequestBody AffiliationTaxiDriverIndependentCreateDTO dto) {
        service.createAffiliation(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/update")
    public ResponseEntity<Void> updateAffiliation(@RequestBody AffiliationTaxiDriverIndependentUpdateDTO dto) {
        service.updateAffiliation(dto);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PutMapping(value = "/upload-documents/{idAffiliation}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Affiliation> uploadDocuments(
            @PathVariable("idAffiliation") Long idAffiliation,
            @RequestParam(name = "documents") List<MultipartFile> documents) {
        try {
            // Pasar la lista completa de documentos al servicio
            Affiliation response = service.uploadDocuments(idAffiliation, documents);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (AffiliationError ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error al subir los documentos para la afiliación", ex);
        }
    }

}
