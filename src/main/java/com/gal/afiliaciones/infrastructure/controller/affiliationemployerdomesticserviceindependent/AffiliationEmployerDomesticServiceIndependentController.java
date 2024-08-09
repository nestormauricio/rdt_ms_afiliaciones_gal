package com.gal.afiliaciones.infrastructure.controller.affiliationemployerdomesticserviceindependent;

import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.AffiliationEmployerDomesticServiceIndependentService;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.domain.model.affiliate.DomesticServiceAffiliationDTO;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.ManagementDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.VisualizationPendingPerformDTO;
import com.gal.afiliaciones.infrastructure.dto.alfresco.AlfrescoUploadResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/AffiliationEmployerDomesticServiceIndependentController")
@CrossOrigin(origins = "*")
@Tag(name = "Affiliation-Employer-Domestic-Service-Independent-Controller", description = "GESTIÓN DE AFILIACIONES PROCESO EMPLEADOR SERVICIO DOMÉSTICO E INDEPENDIENTES")
@AllArgsConstructor
public class AffiliationEmployerDomesticServiceIndependentController {

    private final AffiliationEmployerDomesticServiceIndependentService affiliationEmployerDomesticServiceIndependentService;

    private final AlfrescoService alfrescoService;

    @GetMapping("/pending")
    public ResponseEntity<VisualizationPendingPerformDTO> visualizationPendingPerform(){
        return ResponseEntity.status(HttpStatus.FOUND).body(affiliationEmployerDomesticServiceIndependentService.visualizationPendingPerform());
    }

    @GetMapping("/managementaffiliation")
    public ResponseEntity<Map<String, Object>> managementAffiliation
            (@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(defaultValue = "") String search){

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.status(HttpStatus.FOUND).body(affiliationEmployerDomesticServiceIndependentService.managementAffiliation(pageable, search));
    }

    @GetMapping("/requestdocuments/{id}")
    public ResponseEntity<ManagementDTO> management(@Valid @PathVariable Long id){
        return ResponseEntity.status(HttpStatus.FOUND).body(affiliationEmployerDomesticServiceIndependentService.management(id));
    }

    @GetMapping("/consultdocument/{id}")
    public ResponseEntity<String> consultDocument(String id){
        return ResponseEntity.ok().body(affiliationEmployerDomesticServiceIndependentService.consultDocument(id));
    }

    @PostMapping("/stateaffiliation")
    public void stateAffiliation(@RequestBody ManagementDTO managementDTO){

        affiliationEmployerDomesticServiceIndependentService.stateAffiliation(managementDTO);
    }

    @PostMapping(value = "/createaffiliation", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Affiliation> createAffiliation(DomesticServiceAffiliationDTO dto,
                                                         @RequestParam(name = "documents",required = false)
                                                         List<MultipartFile> documents) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                affiliationEmployerDomesticServiceIndependentService.createAffiliation(dto));
    }

    @GetMapping("/createfile/{idParent}/{nameFile}")
    public ResponseEntity<AlfrescoUploadResponse> createFile(@PathVariable String idParent, @PathVariable String nameFile){

        return ResponseEntity.status(HttpStatus.CREATED).body(alfrescoService.createFolder(idParent, nameFile));
    }

    @GetMapping("/sing/{numberDocument}/{typeDocument}")
    public void sing(@PathVariable String numberDocument, @PathVariable String typeDocument){
        affiliationEmployerDomesticServiceIndependentService.sing(numberDocument, typeDocument);
    }

}
