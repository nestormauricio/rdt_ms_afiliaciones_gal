package com.gal.afiliaciones.application.service.affiliate.impl;

import com.gal.afiliaciones.application.service.affiliate.MercantileFormService;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.Department;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.MainOffice;
import com.gal.afiliaciones.domain.model.affiliate.WorkCenter;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.DepartmentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.MainOfficeRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.WorkCenterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.economicactivity.IEconomicActivityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateMercantileSpecification;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ConsultFiles;
import com.gal.afiliaciones.infrastructure.dto.alfresco.Entries;
import com.gal.afiliaciones.infrastructure.dto.alfresco.Entry;
import com.gal.afiliaciones.infrastructure.dto.certificate.CertificateReportRequestDTO;
import com.gal.afiliaciones.infrastructure.enums.ProcessType;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.apache.velocity.exception.ResourceNotFoundException;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class MercantileFormServiceImpl implements MercantileFormService {

    private final CollectProperties properties;
    private final AlfrescoService alfrescoService;
    private final GenericWebClient genericWebClient;
    private final AffiliateRepository affiliateRepository;
    private final MainOfficeRepository mainOfficeRepository;
    private final WorkCenterRepository workCenterRepository;
    private final DepartmentRepository departmentRepository;
    private final IUserPreRegisterRepository iUserPreRegisterRepository;
    private final IEconomicActivityRepository iEconomicActivityRepository;
    private final AffiliateMercantileRepository affiliateMercantileRepository;

    @Override
    public String reportPDF(Long idAffiliation){

        Affiliate affiliate =  affiliateRepository.findById(String.valueOf(idAffiliation)).orElseThrow(() -> new AffiliationError(Constant.AFFILIATE_NOT_FOUND));

        Specification<AffiliateMercantile> spec = AffiliateMercantileSpecification.findByFieldNumber(affiliate.getFiledNumber());

        AffiliateMercantile  affiliateMercantile = affiliateMercantileRepository.findOne(spec)
                .orElseThrow(() -> new AffiliationError(Constant.AFFILIATE_NOT_FOUND));

        // Parámetros para el reporte
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("codeRadicated", affiliateMercantile.getFiledNumber());

        //Datos de trámite
        processingData(parameters, affiliateMercantile);

        //Datos básicos del empleador
        basicEmployerData(parameters, affiliateMercantile);

        //Datos de sede principal
        MainOffice mainOffice = mainOfficeData(parameters, affiliateMercantile);

        //Afiliación
        affiliation(parameters, affiliateMercantile);

        //Sedes y Centros de trabajo
        headquartersWorkCenters(parameters, affiliateMercantile);

        //Traslado
        transfer(parameters);

        //Información sedes y centros de trabajo a trasladar
        parameters.put("centrosTrabajo1", getStringObjectMap(affiliateMercantile, mainOffice));
        parameters.put("centrosTrabajo2", new HashMap<>());
        parameters.put("centrosTrabajo3", new HashMap<>());
        parameters.put("centrosTrabajo4", new HashMap<>());
        parameters.put("centrosTrabajo5", new HashMap<>());
        parameters.put("centrosTrabajo6", new HashMap<>());

        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setIdReport("16");
        reportRequestDTO.setReportName("formulario afiliacion individual servicio domestico");
        reportRequestDTO.setParameters(parameters);

        // Exportar el reporte a PDF consumir el endpoint de transversales
        return genericWebClient.generateReportCertificate(reportRequestDTO);
    }

    private void processingData(Map<String, Object> parameters, AffiliateMercantile affiliation){
        parameters.put("radicado", affiliation.getFiledNumber());
        parameters.put("fechaInicioAfiliacion", dateFormatter(LocalDate.now().plusDays(1L).toString()).toString());
        parameters.put("fechaRadicado", dateFormatter(LocalDate.now().toString()).toString());
        parameters.put("fechaFinAfiliacion", "");

        parameters.put("tipotramite", ProcessType.findByValue(affiliation.getIdProcedureType()));
        parameters.put("naturalezaJuridicaEmpleador", "");
        parameters.put("naturalezaJuridicaEmpleadorCodigo", "");
        parameters.put("tipoAportante", "Empleador");
        parameters.put("tipoAportanteCodigo", "1");
    }

    private void basicEmployerData(Map<String, Object> parameters, AffiliateMercantile affiliation){

        UserMain userMain = findById(affiliation.getIdUserPreRegister());
        String fullNameRepresentativeLegal =
                userMain.getFirstName() + " " +
                        userMain.getSecondName() + " " +
                        userMain.getSurname() + " " +
                        userMain.getSecondSurname();

        parameters.put("nombresApellidosRazonSocial", affiliation.getBusinessName());
        parameters.put("tipoDocumentoIdentificacion", affiliation.getTypeDocumentIdentification());
        parameters.put("numeroDocumentoOnit", affiliation.getNumberIdentification());
        parameters.put("consecutivoNITDescentralizado",String.valueOf(affiliation.getDigitVerificationDV()));
        parameters.put("nombresApellidosRL", fullNameRepresentativeLegal);
        parameters.put("tipoDocumentoIdentificacionRL", affiliation.getTypeDocumentPersonResponsible());
        parameters.put("numeroDocumentoOnitRL", affiliation.getNumberDocumentPersonResponsible());
        parameters.put("correoElectronico", userMain.getEmail());


        String nodeId = findNodeIdSignature(affiliation.getNumberIdentification());
        String signatureBase64 = "";
        if(nodeId != null)
            signatureBase64 = genericWebClient.getFileBase64(nodeId).block();

        parameters.put("firmaEmpleador", signatureBase64);
    }

    private MainOffice mainOfficeData(Map<String, Object> parameters, AffiliateMercantile affiliation){
        MainOffice mainOffice = mainOfficeRepository.findById(affiliation.getIdMainHeadquarter()).orElseThrow(() -> new AffiliationError("No se encontro la sede principal"));

        String fullNameOfficeManager =
                mainOffice.getOfficeManager().getFirstName() + " " +
                        mainOffice.getOfficeManager().getSecondName() + " " +
                        mainOffice.getOfficeManager().getSurname() + " " +
                        mainOffice.getOfficeManager().getSecondSurname();

        parameters.put("codigoDC", String.valueOf(mainOffice.getCode()));
        parameters.put("nombreSedePrincipal", mainOffice.getMainOfficeName());
        parameters.put("direccionDedePrincipal", mainOffice.getAddress());
        parameters.put("departamentoDC", mainOffice.getMainOfficeDepartment());
        parameters.put("municipioDistritoDC", mainOffice.getMainOfficeCity());
        parameters.put("localidadComunaDC","");
        parameters.put("zonaDC", mainOffice.getMainOfficeZone());
        parameters.put("numeroTelefonoDC", mainOffice.getMainOfficePhoneNumber());
        parameters.put("correoElectronicoDC", mainOffice.getMainOfficeEmail());
        parameters.put("nombresApellidosResponsableSedePrincipal", fullNameOfficeManager);
        parameters.put("tipodocumentoDC", mainOffice.getOfficeManager().getIdentificationType());
        parameters.put("numeroDocumentoOnitDC", mainOffice.getOfficeManager().getIdentification());
        parameters.put("correoElectronicoRSP", mainOffice.getOfficeManager().getEmail());

        return mainOffice;
    }

    private void affiliation(Map<String, Object> parameters, AffiliateMercantile affiliation){

        EconomicActivity economicActivity = iEconomicActivityRepository.findById(affiliation.getActivityEconomicPrimary()).orElseThrow(() -> new AffiliationError("No Se encontro la actividad enconomica"));
        String codeMainEconomicActivity = economicActivity.getClassRisk() + economicActivity.getCodeCIIU() + economicActivity.getAdditionalCode();

        parameters.put("nombreActividadEconómicaPrincipal", economicActivity.getDescription());
        parameters.put("codigoA", codeMainEconomicActivity);
        parameters.put("claseRiesgo", economicActivity.getClassRisk());
    }

    private void headquartersWorkCenters(Map<String, Object> parameters, AffiliateMercantile affiliation){

        Long num = numberWorkers(affiliation);
        parameters.put("numeroSedes","1");
        parameters.put("numeroCentrosTrabajo", String.valueOf(num));
        parameters.put("numeroInicialTrabajadores", String.valueOf(affiliation.getNumberWorkers()));
        parameters.put("valorTotalNomina","$ 0");
    }

    private void transfer(Map<String, Object> parameters){
        parameters.put("arlTraslado","");
        parameters.put("numeroTotalTrabajadoresOestudiantes","");
        parameters.put("montoTotalCotizacion","");
    }

    private Map<String, Object> getStringObjectMap(AffiliateMercantile affiliation, MainOffice mainOffice) {

        Map<String, Object> workCenter = new HashMap<>();

        ArrayList<String> economicArray = new ArrayList<>();
        ArrayList<String> codeWorkCenterArray = new ArrayList<>();
        ArrayList<String> activityEconomicArray = new ArrayList<>();
        ArrayList<String> classRisk = new ArrayList<>();
        ArrayList<String> numberTotalWorks = new ArrayList<>();

        if(affiliation.getIdWorkCenter1() != null) {
            WorkCenter workCenter1 = workCenterRepository.findById(affiliation.getIdWorkCenter1()).orElse(null);
            EconomicActivity economicActivity = iEconomicActivityRepository.findById(affiliation.getIdWorkCenter1()).orElse(null);

            if(economicActivity != null && economicActivity.getDescription() != null){
                economicArray.add(economicActivity.getDescription());
            }else{
                economicArray.add("");
            }

            if(workCenter1 != null){

                numberTotalWorks.add(String.valueOf(workCenter1.getTotalWorkers()));
                codeWorkCenterArray.add(workCenter1.getCode());
                activityEconomicArray.add(workCenter1.getEconomicActivityCode());
                classRisk.add( workCenter1.getRiskClass());
            }else{
                classRisk.add("");
                codeWorkCenterArray.add("");
                numberTotalWorks.add("");
                activityEconomicArray.add("");
            }

        }else{
            economicArray.add("");
            classRisk.add("");
            codeWorkCenterArray.add("");
            numberTotalWorks.add("");
            activityEconomicArray.add("");
        }

        if(affiliation.getIdWorkCenter2() != null) {
            WorkCenter workCenter2 = workCenterRepository.findById(affiliation.getIdWorkCenter2()).orElse(null);
            EconomicActivity economicActivity = iEconomicActivityRepository.findById(affiliation.getIdWorkCenter1()).orElse(null);

            if(economicActivity != null && economicActivity.getDescription() != null){
                economicArray.add(economicActivity.getDescription());
            }else{
                economicArray.add("");
            }

            if(workCenter2 != null){

                numberTotalWorks.add(String.valueOf(workCenter2.getTotalWorkers()));
                codeWorkCenterArray.add(workCenter2.getCode());
                activityEconomicArray.add(workCenter2.getEconomicActivityCode());
                classRisk.add( workCenter2.getRiskClass());
            }else{
                classRisk.add("");
                codeWorkCenterArray.add("");
                numberTotalWorks.add("");
                activityEconomicArray.add("");
            }
        }else{
            economicArray.add("");
            classRisk.add("");
            codeWorkCenterArray.add("");
            numberTotalWorks.add("");
            activityEconomicArray.add("");
        }

        if(affiliation.getIdWorkCenter3() != null) {
            WorkCenter workCenter3 = workCenterRepository.findById(affiliation.getIdWorkCenter3()).orElse(null);
            EconomicActivity economicActivity = iEconomicActivityRepository.findById(affiliation.getIdWorkCenter1()).orElse(null);

            if(economicActivity != null && economicActivity.getDescription() != null){
                economicArray.add(economicActivity.getDescription());
            }else{
                economicArray.add("");
            }

            if(workCenter3 != null){

                numberTotalWorks.add(String.valueOf(workCenter3.getTotalWorkers()));
                codeWorkCenterArray.add(workCenter3.getCode());
                activityEconomicArray.add(workCenter3.getEconomicActivityCode());
                classRisk.add( workCenter3.getRiskClass());
            }else{
                classRisk.add("");
                codeWorkCenterArray.add("");
                numberTotalWorks.add("");
                activityEconomicArray.add("");
            }
        }else{
            economicArray.add("");
            classRisk.add("");
            codeWorkCenterArray.add("");
            numberTotalWorks.add("");
            activityEconomicArray.add("");
        }

        if(affiliation.getIdWorkCenter4() != null) {
            WorkCenter workCenter4 = workCenterRepository.findById(affiliation.getIdWorkCenter4()).orElse(null);
            EconomicActivity economicActivity = iEconomicActivityRepository.findById(affiliation.getIdWorkCenter1()).orElse(null);

            if(economicActivity != null && economicActivity.getDescription() != null){
                economicArray.add(economicActivity.getDescription());
            }else{
                economicArray.add("");
                classRisk.add("");
            }

            if(workCenter4 != null){

                numberTotalWorks.add(String.valueOf(workCenter4.getTotalWorkers()));
                codeWorkCenterArray.add(workCenter4.getCode());
                activityEconomicArray.add(workCenter4.getEconomicActivityCode());
                classRisk.add( workCenter4.getRiskClass());

            }else{
                classRisk.add("");
                codeWorkCenterArray.add("");
                numberTotalWorks.add("");
                activityEconomicArray.add("");
            }
        }else{
            economicArray.add("");
            classRisk.add("");
            codeWorkCenterArray.add("");
            numberTotalWorks.add("");
            activityEconomicArray.add("");
        }

        if(affiliation.getIdWorkCenter5() != null) {
            WorkCenter workCenter5 = workCenterRepository.findById(affiliation.getIdWorkCenter5()).orElse(null);
            EconomicActivity economicActivity = iEconomicActivityRepository.findById(affiliation.getIdWorkCenter1()).orElse(null);

            if(economicActivity != null && economicActivity.getDescription() != null){
                economicArray.add(economicActivity.getDescription());
            }else{
                economicArray.add("");
                classRisk.add("");
            }

            if(workCenter5 != null){

                numberTotalWorks.add(String.valueOf(workCenter5.getTotalWorkers()));
                codeWorkCenterArray.add(workCenter5.getCode());
                activityEconomicArray.add(workCenter5.getEconomicActivityCode());
                classRisk.add( workCenter5.getRiskClass());
            }else{
                classRisk.add("");
                codeWorkCenterArray.add("");
                numberTotalWorks.add("");
                activityEconomicArray.add("");
            }
        }else{
            economicArray.add("");
            classRisk.add("");
            codeWorkCenterArray.add("");
            numberTotalWorks.add("");
            activityEconomicArray.add("");
        }


        String fullNameOfficeManager = mainOffice.getOfficeManager().getFirstName() + " " +
                        mainOffice.getOfficeManager().getSecondName() + " " +
                        mainOffice.getOfficeManager().getSurname() + " " +
                        mainOffice.getOfficeManager().getSecondSurname();
        Integer idDeparment = findDeparmentByName(mainOffice.getMainOfficeDepartment());

        workCenter.put("codigoSede", String.valueOf(mainOffice.getCode()));
        workCenter.put("nombreSede", mainOffice.getMainOfficeName());
        workCenter.put("departamentoSede", mainOffice.getMainOfficeDepartment());
        workCenter.put("departamentoCodigoSede", String.valueOf(idDeparment));
        workCenter.put("municipioSede", mainOffice.getMainOfficeCity());
        workCenter.put("municipioCodigoSede", "");
        workCenter.put("zonaSede", mainOffice.getMainOfficeZone());
        workCenter.put("direccionSedePrincipal", mainOffice.getAddress());
        workCenter.put("numeroTelefonoSede", mainOffice.getMainOfficePhoneNumber());
        workCenter.put("correoElectronicoSede", mainOffice.getMainOfficeEmail());
        workCenter.put("responsableSede", fullNameOfficeManager);
        workCenter.put("tipoDocumentoIdentificacionSede", mainOffice.getOfficeManager().getIdentificationType());
        workCenter.put("numerodedocumentoOnitSede", mainOffice.getOfficeManager().getIdentification());
        workCenter.put("correoelectronicoRSede", mainOffice.getOfficeManager().getEmail());

        workCenter.put("codigoCentroTrabajo",codeWorkCenterArray);
        workCenter.put("nombreActividadEconomica",economicArray);
        workCenter.put("codigoActividadEconomica",activityEconomicArray);
        workCenter.put("numeroTotalTrabajadores",numberTotalWorks);
        workCenter.put("claseRiesgo",classRisk);
        workCenter.put("montoCotizacion", Arrays.asList("","","",""));

        return workCenter;
    }

    private StringBuilder dateFormatter(String date){
        date = date.substring(0,10);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        return new StringBuilder().append(LocalDate.parse(date).format(formatter));
    }

    private UserMain findById(Long id){
        return iUserPreRegisterRepository.findById(id).orElseThrow(() -> new AffiliationError(Constant.USER_NOT_FOUND));
    }

    private Long numberWorkers(AffiliateMercantile affiliateMercantile){

        Long num = 0L;

        if(affiliateMercantile.getIdWorkCenter1() != null)
            num++;

        if(affiliateMercantile.getIdWorkCenter2() != null)
            num++;

        if(affiliateMercantile.getIdWorkCenter3() != null)
            num++;

        if(affiliateMercantile.getIdWorkCenter4() != null)
            num++;

        if(affiliateMercantile.getIdWorkCenter5() != null)
            num++;

        return num;

    }

    private Integer findDeparmentByName(String name){
        Department department = departmentRepository.findByDepartmentName(name.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Department cannot exists"));

        return department.getIdDepartment();
    }

    private String findNodeIdSignature(String identificationNumber){
        List<Entries> entriesList = new ArrayList<>();
        List<Entries> entriesByUser = new ArrayList<>();
        String idFolder = null;

        Optional<ConsultFiles> optionalFiles = alfrescoService.getIdDocumentsFolder(properties.getNodeFirmas());

        if(optionalFiles.isPresent())
            entriesList = optionalFiles.get().getList().getEntries();

        if(!entriesList.isEmpty())
            entriesByUser = entriesList.stream().filter(entry -> entry.getEntry().getName().equals(identificationNumber)).toList();

        Optional<Entries> optionalEntries = entriesByUser.stream().findFirst();

        if(optionalEntries.isPresent()){
            List<Entries> entriesSignList = new ArrayList<>();
            Entries entrySignByUser = new Entries();
            Entry entry = optionalEntries.get().getEntry();

            Optional<ConsultFiles> optionalSignatures = alfrescoService.getIdDocumentsFolder(entry.getId());

            if(optionalSignatures.isPresent())
                entriesSignList = optionalSignatures.get().getList().getEntries();

            if(!entriesSignList.isEmpty())
                entrySignByUser = entriesSignList.get(0);

            if(entrySignByUser != null){
                Entry entrySignature = entrySignByUser.getEntry();
                idFolder = entrySignature.getId();
            }
        }

        return idFolder;
    }


}
