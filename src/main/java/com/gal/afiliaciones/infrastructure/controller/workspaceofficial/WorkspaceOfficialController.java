package com.gal.afiliaciones.infrastructure.controller.workspaceofficial;

import com.gal.afiliaciones.application.service.workspaceofficial.WorkspaceOfficialService;
import com.gal.afiliaciones.infrastructure.dto.workspaceofficial.WorkspaceAddOptionDTO;
import com.gal.afiliaciones.infrastructure.dto.workspaceofficial.WorkspaceOptionResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/workspaceofficial")
@RequiredArgsConstructor
@Tag(name = "Options workspace official", description = "Opciones espacio de trabajo del funcionario")
@CrossOrigin(origins = "*")
public class WorkspaceOfficialController {

    private final WorkspaceOfficialService service;

    @GetMapping("findOptionsByOfficial")
    @Operation(summary = "find workspace options by official")
    public ResponseEntity<List<WorkspaceOptionResponseDTO>> findWorker(@RequestParam Long idUser) {
        return ResponseEntity.ok(service.consultOfficial(idUser));
    }

    @PostMapping("addOption")
    public ResponseEntity<WorkspaceOptionResponseDTO> addOption(@RequestBody WorkspaceAddOptionDTO workspaceAddOptionDTO){
        return ResponseEntity.ok(service.addOption(workspaceAddOptionDTO));
    }

}
