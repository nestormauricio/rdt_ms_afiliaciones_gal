package com.gal.afiliaciones.infrastructure.controller.novelty;

import com.gal.afiliaciones.application.service.novelty.PermanentNoveltyService;
import com.gal.afiliaciones.domain.model.novelty.PermanentNovelty;
import com.gal.afiliaciones.infrastructure.dto.novelty.CreatePermanentNoveltyDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/novelty")
@Tag(name = "Permanent-Novelty-Controller", description = "Novedades permanentes")
@CrossOrigin(origins = "*")
@AllArgsConstructor
public class PermanentNoveltyController {

    private final PermanentNoveltyService service;

    @PostMapping("/createNovelty")
    @Operation(summary = "Crear novedad")
    public ResponseEntity<Boolean> createNovelty(@RequestBody CreatePermanentNoveltyDTO dto) {
        PermanentNovelty response = service.createPermanentNovelty(dto);
        return ResponseEntity.ok(response!=null);
    }

}
