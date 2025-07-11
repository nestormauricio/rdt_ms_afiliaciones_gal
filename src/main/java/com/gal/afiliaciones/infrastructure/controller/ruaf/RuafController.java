package com.gal.afiliaciones.infrastructure.controller.ruaf;

import com.gal.afiliaciones.application.service.ruaf.RuafService;
import com.gal.afiliaciones.config.BodyResponseConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("ruaf")
@CrossOrigin
@RequiredArgsConstructor
public class RuafController {

    private final RuafService service;

    @PostMapping("generate")
    public ResponseEntity<BodyResponseConfig<String>> generateFiles() {
        return ResponseEntity.ok(new BodyResponseConfig<>(service.generateFiles(), ""));
    }

}
