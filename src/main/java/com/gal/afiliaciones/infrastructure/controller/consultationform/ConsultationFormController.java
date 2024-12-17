package com.gal.afiliaciones.infrastructure.controller.consultationform;


import com.gal.afiliaciones.application.service.consultationform.ConsultationFormService;
import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.infrastructure.dto.consultationform.ConsultUpdatesDTO;
import com.gal.afiliaciones.infrastructure.dto.consultationform.HistoryAffiliationsWithdrawalsDTO;
import com.gal.afiliaciones.infrastructure.dto.consultationform.InfoConsultDTO;
import com.gal.afiliaciones.infrastructure.dto.consultationform.JobRelationShipDTO;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/consultationForm")
@CrossOrigin(origins = "*")
@AllArgsConstructor
public class ConsultationFormController {


    private final ConsultationFormService service;


    @Operation(description = "Consultar formulario de afiliacion trabajdor o empleador")
    @GetMapping("getInfo")
    public ResponseEntity<BodyResponseConfig<InfoConsultDTO>> getInfo(@Param("identification") String identification) {
        return new ResponseEntity<>(
                new BodyResponseConfig<>(service.getInfo(identification), "info"), HttpStatus.OK);
    }

    @GetMapping("getJobRelatedInfo")
    public ResponseEntity<BodyResponseConfig<List<JobRelationShipDTO>>> getJobRelatedInfo(
            @Param("identification") String identification, @Param("typeIdentification") String typeIdentification) {

        return new ResponseEntity<>(
                new BodyResponseConfig<>(
                        service.getJobRelatedInfo(typeIdentification, identification), "info"), HttpStatus.OK);
    }


    @GetMapping("historyAffiliationsWithdrawals")
    public ResponseEntity<BodyResponseConfig<List<HistoryAffiliationsWithdrawalsDTO>>> historyAffiliationsWithdrawals(
            @Param("identification") String identification, @Param("typeIdentification") String typeIdentification) {

        return new ResponseEntity<>(
                new BodyResponseConfig<>(
                        service.getHistoryAffiliationsWithdrawals(typeIdentification, identification), "info history retirement"), HttpStatus.OK);
    }

    @GetMapping("getUpdatesWorker")
    public ResponseEntity<BodyResponseConfig<List<ConsultUpdatesDTO>>> consultUpdates(
            @Param("identification") String identification, @Param("typeIdentification") String typeIdentification) {

        return new ResponseEntity<>(
                new BodyResponseConfig<>(
                        service.consultUpdates(typeIdentification, identification), "info updates employee"), HttpStatus.OK);
    }
}
