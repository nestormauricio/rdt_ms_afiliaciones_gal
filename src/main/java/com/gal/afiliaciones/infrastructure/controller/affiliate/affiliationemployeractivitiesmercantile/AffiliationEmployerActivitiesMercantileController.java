package com.gal.afiliaciones.infrastructure.controller.affiliate.affiliationemployeractivitiesmercantile;

import com.gal.afiliaciones.application.service.affiliate.ScheduleInterviewWebService;
import com.gal.afiliaciones.application.service.affiliate.affiliationemployeractivitiesmercantile.AffiliationEmployerActivitiesMercantileService;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.infrastructure.dto.affiliate.DateInterviewWebDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.AffiliateMercantileDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.DataBasicCompanyDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.DataLegalRepresentativeDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.DocumentsDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.StateAffiliation;
import com.gal.afiliaciones.infrastructure.dto.typeemployerdocument.DocumentRequestDTO;
import lombok.AllArgsConstructor;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/affiliationemployeractivitiesmercantile")
@CrossOrigin(origins = "*")
@AllArgsConstructor
public class AffiliationEmployerActivitiesMercantileController {

    private final AffiliationEmployerActivitiesMercantileService affiliationEmployerActivitiesMercantileService;
    private final ScheduleInterviewWebService scheduleInterviewWebService;

    @GetMapping("/validationsStepOne/{numberDocument}/{typeDocument}/{dv}")
    public ResponseEntity<DataBasicCompanyDTO> validationsStepOne(@PathVariable String numberDocument, @PathVariable String typeDocument, @PathVariable String dv){
        return ResponseEntity.ok().body(affiliationEmployerActivitiesMercantileService.validationsStepOne(numberDocument, typeDocument, dv));
    }

    @PostMapping("/stepone")
    public ResponseEntity<AffiliateMercantile> stepOne(@RequestBody DataBasicCompanyDTO dataBasicCompanyDTO){
        return ResponseEntity.ok().body(affiliationEmployerActivitiesMercantileService.stepOne(dataBasicCompanyDTO));
    }

    @PostMapping("/findUser")
    public ResponseEntity<DataLegalRepresentativeDTO> findUser(@RequestBody AffiliateMercantile affiliateMercantile){
        return ResponseEntity.ok().body(affiliationEmployerActivitiesMercantileService.findUser(affiliateMercantile));
    }

    @PostMapping("/steptwo")
    public ResponseEntity<AffiliateMercantile> stepTwo(@RequestBody DataLegalRepresentativeDTO dataLegalRepresentativeDTO){
        return ResponseEntity.ok().body(affiliationEmployerActivitiesMercantileService.stepTwo(dataLegalRepresentativeDTO));
    }

    @PutMapping(value = "/stepthree/{idAffiliation}/{idTypeEmployer}/{idSubTypeEmployer}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AffiliateMercantileDTO> stepThree(@PathVariable Long idAffiliation , @PathVariable Long idTypeEmployer , @PathVariable Long idSubTypeEmployer , @RequestBody List<DocumentRequestDTO> files){
        return ResponseEntity.ok().body(affiliationEmployerActivitiesMercantileService.stepThree(idAffiliation, idTypeEmployer, idSubTypeEmployer,  files));
    }

    @PutMapping("/statedocuments/{idAffiliate}")
    public void stateDocuments(@RequestBody List<DocumentsDTO> listDocumentsDTOS, @PathVariable Long idAffiliate){
        affiliationEmployerActivitiesMercantileService.stateDocuments(listDocumentsDTOS, idAffiliate);
    }

    @PostMapping("/stateaffiliation")
    public void stateAffiliation(@RequestBody StateAffiliation stateAffiliation){
        affiliationEmployerActivitiesMercantileService.stateAffiliation(stateAffiliation);
    }

    @PostMapping("/scheduleinterviewweb")
    public ResponseEntity<Boolean> scheduleInterviewWeb(@RequestBody DateInterviewWebDTO dateInterviewWebDTO){
        return Boolean.TRUE.equals(affiliationEmployerActivitiesMercantileService.scheduleInterviewWeb(dateInterviewWebDTO)) ? ResponseEntity.ok().build() :
                ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }

    @GetMapping("/viewinterview")
    public ResponseEntity<Map<String, DateInterviewWebDTO>> viewInterview(){
        return ResponseEntity.ok().body(scheduleInterviewWebService.listScheduleInterviewWeb());
    }

    @GetMapping("/meshTimetable/{date}")
    public ResponseEntity<List<Map<String, LocalDateTime>>> meshTimetable(@PathVariable LocalDate date){
        return ResponseEntity.ok().body(scheduleInterviewWebService.meshTimetable(date));
    }


}
