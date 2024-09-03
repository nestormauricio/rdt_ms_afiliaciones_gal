package com.gal.afiliaciones.infrastructure.controller.affiliationindependentvolunteer;

import com.gal.afiliaciones.application.service.affiliationindependentvolunteer.AffiliationIndependentVolunteerService;
import com.gal.afiliaciones.config.ex.Error.Type;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationAlreadyExistsError;
import com.gal.afiliaciones.domain.model.affiliate.Danger;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.AffiliationIndependentVolunteerStep1DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.AffiliationIndependentVolunteerStep2DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.AffiliationIndependentVolunteerStep3DTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/AffiliationIndependentVolunteerController")
@Tag(name = "Affiliation-Independent-Volunteer-Controller", description = "AFILIACIONES TRABAJADORES INDEPENDIENTES SIN CONTRATO (VOLUNTARIO)")
@CrossOrigin(origins = "*")
@AllArgsConstructor
public class AffiliationIndependentVolunteerController {

    private final AffiliationIndependentVolunteerService service;

    @PostMapping("/createaffiliation/step1")
    public ResponseEntity<Affiliation> createAffiliationStep1(@RequestBody AffiliationIndependentVolunteerStep1DTO dto) {
        try{
            Affiliation response = service.createAffiliationStep1(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }catch (AffiliationAlreadyExistsError ex){
            throw new AffiliationAlreadyExistsError(Type.ERROR_AFFILIATION_ALREADY_EXISTS);
        }
    }

    @PostMapping("/createaffiliation/step2")
    public ResponseEntity<Danger> createAffiliationStep2(@RequestBody AffiliationIndependentVolunteerStep2DTO dto) {
        try{
            Danger response = service.createAffiliationStep2(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }catch (AffiliationAlreadyExistsError ex){
            throw new AffiliationAlreadyExistsError(Type.ERROR_AFFILIATION_ALREADY_EXISTS);
        }
    }

    @PutMapping(value = "/createaffiliation/step3/{idAffiliation}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Affiliation> createAffiliationStep3(@PathVariable("idAffiliation") Long idAffiliation,
                                                              @RequestParam(name = "occupation") String occupation,
                                                              @RequestParam(name = "risk")  String risk,
                                                              @RequestParam(name = "price") BigDecimal price,
                                                              @RequestParam(name = "baseIncome") BigDecimal baseIncome,
                                                              @RequestParam(name = "files") List<MultipartFile> files) {
        try{
            AffiliationIndependentVolunteerStep3DTO dto = new AffiliationIndependentVolunteerStep3DTO(occupation, risk,
                    price, baseIncome);
            Affiliation response = service.createAffiliationStep3(idAffiliation, dto, files);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }catch (AffiliationAlreadyExistsError ex){
            throw new AffiliationAlreadyExistsError(Type.ERROR_AFFILIATION_ALREADY_EXISTS);
        }
    }

}
