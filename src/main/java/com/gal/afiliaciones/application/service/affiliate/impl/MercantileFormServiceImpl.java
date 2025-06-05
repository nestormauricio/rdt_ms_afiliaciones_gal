package com.gal.afiliaciones.application.service.affiliate.impl;

import com.gal.afiliaciones.application.service.affiliate.MercantileFormService;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.Department;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.domain.model.Municipality;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.MainOffice;
import com.gal.afiliaciones.domain.model.affiliate.WorkCenter;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.legalnature.LegalNature;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.DepartmentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.MunicipalityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.MainOfficeRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.WorkCenterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.domesticservicesaffiliation.economicactivity.AffiliationEconomicActivityDao;
import com.gal.afiliaciones.infrastructure.dao.repository.economicactivity.IEconomicActivityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.legalnature.LegalNatureRepository;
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
    private final MunicipalityRepository municipalityRepository;
    private final AffiliationEconomicActivityDao affiliationEconomicActivityDao;
    private final LegalNatureRepository legalNatureRepository;
    private final FiledService filedService;

    @Override
    public String reportPDF(Long idAffiliation){

        Affiliate affiliate =  affiliateRepository.findById(String.valueOf(idAffiliation)).orElseThrow(() -> new AffiliationError(Constant.AFFILIATE_NOT_FOUND));

        Specification<AffiliateMercantile> spec = AffiliateMercantileSpecification.findByFieldNumber(affiliate.getFiledNumber());

        AffiliateMercantile  affiliateMercantile = affiliateMercantileRepository.findOne(spec)
                .orElseThrow(() -> new AffiliationError(Constant.AFFILIATE_NOT_FOUND));

        String consecutiveDoc = filedService.getNextFiledNumberForm();

        // Parámetros para el reporte
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("codeRadicated", affiliateMercantile.getFiledNumber());
        parameters.put("consecutivoDoc", consecutiveDoc);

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
        parameters.put("centrosTrabajo2", workCenterEmpty());
        parameters.put("centrosTrabajo3", workCenterEmpty());
        parameters.put("centrosTrabajo4", workCenterEmpty());
        parameters.put("centrosTrabajo5", workCenterEmpty());
        parameters.put("centrosTrabajo6", workCenterEmpty());

        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setIdReport("16");
        reportRequestDTO.setReportName("formulario afiliacion individual servicio domestico");
        reportRequestDTO.setParameters(parameters);

        // Exportar el reporte a PDF consumir el endpoint de transversales
        return genericWebClient.generateReportCertificate(reportRequestDTO);
    }

    private void processingData(Map<String, Object> parameters, AffiliateMercantile affiliation){
        parameters.put("radicado", defaultIfNullOrEmpty(affiliation.getFiledNumber()));
        parameters.put("fechaInicioAfiliacion", defaultIfNullOrEmpty(dateFormatter(LocalDate.now().plusDays(1L).toString()).toString()));
        parameters.put("fechaRadicado", defaultIfNullOrEmpty(dateFormatter(LocalDate.now().toString()).toString()));
        parameters.put("fechaFinAfiliacion", defaultIfNullOrEmpty(""));

        LegalNature optionalLegalNature = legalNatureRepository.findByDescription(affiliation.getLegalStatus());
        String legalNature = "";

        if(optionalLegalNature != null)
            legalNature = optionalLegalNature.getId().toString();

        parameters.put("tipotramite",defaultIfNullOrEmpty(ProcessType.findByValue(affiliation.getIdProcedureType())));
        parameters.put("naturalezaJuridicaEmpleador", defaultIfNullOrEmpty(affiliation.getLegalStatus()));
        parameters.put("naturalezaJuridicaEmpleadorCodigo", defaultIfNullOrEmpty(legalNature));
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

        parameters.put("nombresApellidosRazonSocial", defaultIfNullOrEmpty(affiliation.getBusinessName()));
        parameters.put("tipoDocumentoIdentificacion", defaultIfNullOrEmpty(affiliation.getTypeDocumentIdentification()));
        parameters.put("numeroDocumentoOnit", defaultIfNullOrEmpty(affiliation.getNumberIdentification()));
        parameters.put("consecutivoNITDescentralizado",defaultIfNullOrEmpty(String.valueOf(affiliation.getDigitVerificationDV())));
        parameters.put("nombresApellidosRL", defaultIfNullOrEmpty(fullNameRepresentativeLegal));
        parameters.put("tipoDocumentoIdentificacionRL", defaultIfNullOrEmpty(affiliation.getTypeDocumentPersonResponsible()));
        parameters.put("numeroDocumentoOnitRL", defaultIfNullOrEmpty(affiliation.getNumberDocumentPersonResponsible()));
        parameters.put("correoElectronico", defaultIfNullOrEmpty(userMain.getEmail()));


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

        parameters.put("codigoDC", defaultIfNullOrEmpty(String.valueOf(mainOffice.getCode())));
        parameters.put("nombreSedePrincipal", defaultIfNullOrEmpty(mainOffice.getMainOfficeName()));
        parameters.put("direccionDedePrincipal", defaultIfNullOrEmpty(mainOffice.getAddress()));
        parameters.put("departamentoDC",defaultIfNullOrEmpty(capitalize(findDepartmentById(mainOffice.getIdDepartment()).getDepartmentName())));
        parameters.put("municipioDistritoDC", defaultIfNullOrEmpty(capitalize(findMunicipalityById(mainOffice.getIdCity()).getMunicipalityName())));
        parameters.put("localidadComunaDC","N/A");
        parameters.put("zonaDC", defaultIfNullOrEmpty(mainOffice.getMainOfficeZone()));
        parameters.put("numeroTelefonoDC", defaultIfNullOrEmpty(mainOffice.getMainOfficePhoneNumber()));
        parameters.put("correoElectronicoDC", defaultIfNullOrEmpty(mainOffice.getMainOfficeEmail()));
        parameters.put("nombresApellidosResponsableSedePrincipal", defaultIfNullOrEmpty(fullNameOfficeManager));
        parameters.put("tipodocumentoDC", defaultIfNullOrEmpty(mainOffice.getOfficeManager().getIdentificationType()));
        parameters.put("numeroDocumentoOnitDC", defaultIfNullOrEmpty(mainOffice.getOfficeManager().getIdentification()));
        parameters.put("correoElectronicoRSP", defaultIfNullOrEmpty(mainOffice.getOfficeManager().getEmail()));

        return mainOffice;
    }

    private void affiliation(Map<String, Object> parameters, AffiliateMercantile affiliation){

        EconomicActivity economicActivity = iEconomicActivityRepository.findById(affiliation.getActivityEconomicPrimary()).orElseThrow(() -> new AffiliationError("No Se encontro la actividad enconomica"));
        String codeMainEconomicActivity = economicActivity.getClassRisk() + economicActivity.getCodeCIIU() + economicActivity.getAdditionalCode();

        parameters.put("nombreActividadEconómicaPrincipal", defaultIfNullOrEmpty(economicActivity.getDescription()));
        parameters.put("codigoA", defaultIfNullOrEmpty(codeMainEconomicActivity));
        parameters.put(Constant.FIELD_CLASE_RIESGO, defaultIfNullOrEmpty(economicActivity.getClassRisk()));
    }

    private void headquartersWorkCenters(Map<String, Object> parameters, AffiliateMercantile affiliation){

        Long num = numberWorkers(affiliation);
        parameters.put("numeroSedes","1");
        parameters.put("numeroCentrosTrabajo", defaultIfNullOrEmpty(String.valueOf(num)));
        parameters.put("numeroInicialTrabajadores", defaultIfNullOrEmpty(String.valueOf(affiliation.getNumberWorkers())));
        parameters.put("valorTotalNomina","$ 0");
    }

    private void transfer(Map<String, Object> parameters){
        parameters.put("arlTraslado ","N/A");
        parameters.put("numeroTotalTrabajadoresOestudiantes","N/A");
        parameters.put("montoTotalCotizacion","N/A");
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
            EconomicActivity economicActivity = affiliationEconomicActivityDao.findEconomicActivity(
                    workCenter1.getEconomicActivityCode());

            if(economicActivity != null && economicActivity.getDescription() != null){
                economicArray.add(economicActivity.getDescription());
            }else{
                economicArray.add(defaultIfNullOrEmpty(""));
            }

            if(workCenter1 != null){

                numberTotalWorks.add(String.valueOf(workCenter1.getTotalWorkers()));
                codeWorkCenterArray.add(workCenter1.getCode());
                activityEconomicArray.add(workCenter1.getEconomicActivityCode());
                classRisk.add( workCenter1.getRiskClass());
            }else{
                classRisk.add(defaultIfNullOrEmpty(""));
                codeWorkCenterArray.add(defaultIfNullOrEmpty(""));
                numberTotalWorks.add(defaultIfNullOrEmpty(""));
                activityEconomicArray.add(defaultIfNullOrEmpty(""));
            }

        }else{
            economicArray.add(defaultIfNullOrEmpty(""));
            classRisk.add(defaultIfNullOrEmpty(""));
            codeWorkCenterArray.add(defaultIfNullOrEmpty(""));
            numberTotalWorks.add(defaultIfNullOrEmpty(""));
            activityEconomicArray.add(defaultIfNullOrEmpty(""));
        }

        if(affiliation.getIdWorkCenter2() != null) {
            WorkCenter workCenter2 = workCenterRepository.findById(affiliation.getIdWorkCenter2()).orElse(null);
            EconomicActivity economicActivity = affiliationEconomicActivityDao.findEconomicActivity(
                    workCenter2.getEconomicActivityCode());

            if(economicActivity != null && economicActivity.getDescription() != null){
                economicArray.add(economicActivity.getDescription());
            }else{
                economicArray.add(defaultIfNullOrEmpty(""));
            }

            if(workCenter2 != null){

                numberTotalWorks.add(String.valueOf(workCenter2.getTotalWorkers()));
                codeWorkCenterArray.add(workCenter2.getCode());
                activityEconomicArray.add(workCenter2.getEconomicActivityCode());
                classRisk.add( workCenter2.getRiskClass());
            }else{
                classRisk.add(defaultIfNullOrEmpty(""));
                codeWorkCenterArray.add(defaultIfNullOrEmpty(""));
                numberTotalWorks.add(defaultIfNullOrEmpty(""));
                activityEconomicArray.add(defaultIfNullOrEmpty(""));
            }
        }else{
            economicArray.add(defaultIfNullOrEmpty(""));
            classRisk.add(defaultIfNullOrEmpty(""));
            codeWorkCenterArray.add(defaultIfNullOrEmpty(""));
            numberTotalWorks.add(defaultIfNullOrEmpty(""));
            activityEconomicArray.add(defaultIfNullOrEmpty(""));
        }

        if(affiliation.getIdWorkCenter3() != null) {
            WorkCenter workCenter3 = workCenterRepository.findById(affiliation.getIdWorkCenter3()).orElse(null);
            EconomicActivity economicActivity = affiliationEconomicActivityDao.findEconomicActivity(
                    workCenter3.getEconomicActivityCode());

            if(economicActivity != null && economicActivity.getDescription() != null){
                economicArray.add(economicActivity.getDescription());
            }else{
                economicArray.add(defaultIfNullOrEmpty(""));
            }

            if(workCenter3 != null){

                numberTotalWorks.add(String.valueOf(workCenter3.getTotalWorkers()));
                codeWorkCenterArray.add(workCenter3.getCode());
                activityEconomicArray.add(workCenter3.getEconomicActivityCode());
                classRisk.add( workCenter3.getRiskClass());
            }else{
                classRisk.add(defaultIfNullOrEmpty(""));
                codeWorkCenterArray.add(defaultIfNullOrEmpty(""));
                numberTotalWorks.add(defaultIfNullOrEmpty(""));
                activityEconomicArray.add(defaultIfNullOrEmpty(""));
            }
        }else{
            economicArray.add(defaultIfNullOrEmpty(""));
            classRisk.add(defaultIfNullOrEmpty(""));
            codeWorkCenterArray.add(defaultIfNullOrEmpty(""));
            numberTotalWorks.add(defaultIfNullOrEmpty(""));
            activityEconomicArray.add(defaultIfNullOrEmpty(""));
        }

        if(affiliation.getIdWorkCenter4() != null) {
            WorkCenter workCenter4 = workCenterRepository.findById(affiliation.getIdWorkCenter4()).orElse(null);
            EconomicActivity economicActivity = affiliationEconomicActivityDao.findEconomicActivity(
                    workCenter4.getEconomicActivityCode());

            if(economicActivity != null && economicActivity.getDescription() != null){
                economicArray.add(economicActivity.getDescription());
            }else{
                economicArray.add(defaultIfNullOrEmpty(""));
                classRisk.add(defaultIfNullOrEmpty(""));
            }

            if(workCenter4 != null){

                numberTotalWorks.add(String.valueOf(workCenter4.getTotalWorkers()));
                codeWorkCenterArray.add(workCenter4.getCode());
                activityEconomicArray.add(workCenter4.getEconomicActivityCode());
                classRisk.add( workCenter4.getRiskClass());

            }else{
                classRisk.add(defaultIfNullOrEmpty(""));
                codeWorkCenterArray.add(defaultIfNullOrEmpty(""));
                numberTotalWorks.add(defaultIfNullOrEmpty(""));
                activityEconomicArray.add(defaultIfNullOrEmpty(""));
            }
        }else{
            economicArray.add(defaultIfNullOrEmpty(""));
            classRisk.add(defaultIfNullOrEmpty(""));
            codeWorkCenterArray.add(defaultIfNullOrEmpty(""));
            numberTotalWorks.add(defaultIfNullOrEmpty(""));
            activityEconomicArray.add(defaultIfNullOrEmpty(""));
        }

        if(affiliation.getIdWorkCenter5() != null) {
            WorkCenter workCenter5 = workCenterRepository.findById(affiliation.getIdWorkCenter5()).orElse(null);
            EconomicActivity economicActivity = affiliationEconomicActivityDao.findEconomicActivity(
                    workCenter5.getEconomicActivityCode());

            if(economicActivity != null && economicActivity.getDescription() != null){
                economicArray.add(economicActivity.getDescription());
            }else{
                economicArray.add(defaultIfNullOrEmpty(""));
                classRisk.add(defaultIfNullOrEmpty(""));
            }

            if(workCenter5 != null){

                numberTotalWorks.add(String.valueOf(workCenter5.getTotalWorkers()));
                codeWorkCenterArray.add(workCenter5.getCode());
                activityEconomicArray.add(workCenter5.getEconomicActivityCode());
                classRisk.add( workCenter5.getRiskClass());
            }else{
                classRisk.add(defaultIfNullOrEmpty(""));
                codeWorkCenterArray.add(defaultIfNullOrEmpty(""));
                numberTotalWorks.add(defaultIfNullOrEmpty(""));
                activityEconomicArray.add(defaultIfNullOrEmpty(""));
            }
        }else{
            economicArray.add(defaultIfNullOrEmpty(""));
            classRisk.add(defaultIfNullOrEmpty(""));
            codeWorkCenterArray.add(defaultIfNullOrEmpty(""));
            numberTotalWorks.add(defaultIfNullOrEmpty(""));
            activityEconomicArray.add(defaultIfNullOrEmpty(""));
        }


        String fullNameOfficeManager = mainOffice.getOfficeManager().getFirstName() + " " +
                        mainOffice.getOfficeManager().getSecondName() + " " +
                        mainOffice.getOfficeManager().getSurname() + " " +
                        mainOffice.getOfficeManager().getSecondSurname();
        workCenter.put("codigoSede", defaultIfNullOrEmpty(String.valueOf(mainOffice.getCode())));
        workCenter.put("nombreSede", defaultIfNullOrEmpty(mainOffice.getMainOfficeName()));
        workCenter.put("departamentoSede", defaultIfNullOrEmpty(capitalize(findDepartmentById(mainOffice.getIdDepartment()).getDepartmentName())));
        workCenter.put("departamentoCodigoSede", defaultIfNullOrEmpty(String.valueOf(mainOffice.getIdDepartment())));
        workCenter.put("municipioSede", defaultIfNullOrEmpty(capitalize(findMunicipalityById(mainOffice.getIdCity()).getMunicipalityName())));
        workCenter.put("municipioCodigoSede", defaultIfNullOrEmpty(findMunicipalityById(mainOffice.getIdCity()).getDivipolaCode()));
        workCenter.put("zonaSede", defaultIfNullOrEmpty(mainOffice.getMainOfficeZone()));
        workCenter.put("direccionSedePrincipal", defaultIfNullOrEmpty(mainOffice.getAddress()));
        workCenter.put("numeroTelefonoSede", defaultIfNullOrEmpty(mainOffice.getMainOfficePhoneNumber()));
        workCenter.put("correoElectronicoSede", defaultIfNullOrEmpty(mainOffice.getMainOfficeEmail()));
        workCenter.put("responsableSede", defaultIfNullOrEmpty(fullNameOfficeManager));
        workCenter.put("tipoDocumentoIdentificacionSede", defaultIfNullOrEmpty(mainOffice.getOfficeManager().getIdentificationType()));
        workCenter.put("numerodedocumentoOnitSede", defaultIfNullOrEmpty(mainOffice.getOfficeManager().getIdentification()));
        workCenter.put("correoelectronicoRSede",defaultIfNullOrEmpty( mainOffice.getOfficeManager().getEmail()));

        workCenter.put("codigoCentroTrabajo",codeWorkCenterArray);
        workCenter.put("nombreActividadEconomica",economicArray);
        workCenter.put("codigoActividadEconomica",activityEconomicArray);
        workCenter.put("numeroTotalTrabajadores",numberTotalWorks);
        workCenter.put(Constant.FIELD_CLASE_RIESGO,classRisk);
        workCenter.put("montoCotizacion",  Arrays.asList("N/A","N/A","N/A","N/A"));

        workCenter.put("departamento", "N/A");
        workCenter.put("codigo", "N/A");
        workCenter.put("municipio", "N/A");
        workCenter.put("codigo1", "N/A");
        workCenter.put("zona", "N/A");

        workCenter.put("responsableCentro", "N/A");
        workCenter.put("tipoDocumentoIdentificacionCentro", "N/A");
        workCenter.put("numerodedocumentoOnitCentro", "N/A");
        workCenter.put("correoelectronicoCentro", "N/A");

        return workCenter;
    }

    private Municipality findMunicipalityById(Long idMunicipality){
        return municipalityRepository.findById(idMunicipality)
                .orElseThrow(() -> new ResourceNotFoundException("Municipality cannot exists"));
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

    private Department findDepartmentById(Long idDepartment){
        return departmentRepository.findById(idDepartment)
                .orElseThrow(() -> new ResourceNotFoundException("Department cannot exists"));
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

    private Map<String, Object> workCenterEmpty() {
        Map<String, Object> workCenter = new HashMap<>();

        workCenter.put("codigoSede", "N/A");
        workCenter.put("nombreSede", "N/A");
        workCenter.put("departamentoSede", "N/A");
        workCenter.put("departamentoCodigoSede", "N/A");
        workCenter.put("municipioSede", "N/A");
        workCenter.put("municipioCodigoSede", "N/A");
        workCenter.put("zonaSede", "N/A");
        workCenter.put("direccionSedePrincipal", "N/A");
        workCenter.put("numeroTelefonoSede", "N/A");
        workCenter.put("correoElectronicoSede", "N/A");
        workCenter.put("responsableSede", "N/A");
        workCenter.put("tipoDocumentoIdentificacionSede", "N/A");
        workCenter.put("numerodedocumentoOnitSede", "N/A");
        workCenter.put("correoelectronicoRSede", "N/A");

        workCenter.put("codigoCentroTrabajo",
                Arrays.asList(
                        "N/A",
                        "N/A",
                        "N/A",
                        "N/A"
                )
        );
        workCenter.put("codigoActividadEconomica",
                Arrays.asList(
                        "N/A",
                        "N/A",
                        "N/A",
                        "N/A"
                )
        );

        workCenter.put(
                "nombreActividadEconomica",
                Arrays.asList(
                        "N/A",
                        "N/A",
                        "N/A",
                        "N/A"
                )
        );

        workCenter.put("numeroTotalTrabajadores",
                Arrays.asList(
                        "N/A",
                        "N/A",
                        "N/A",
                        "N/A"
                )
        );

        workCenter.put(Constant.FIELD_CLASE_RIESGO,
                Arrays.asList(
                        "N/A",
                        "N/A",
                        "N/A",
                        "N/A"
                )
        );

        workCenter.put("montoCotizacion", Arrays.asList("N/A", "N/A", "N/A", "N/A"));

        workCenter.put("departamento", "N/A");
        workCenter.put("codigo", "N/A");
        workCenter.put("municipio", "N/A");
        workCenter.put("codigo1", "N/A");
        workCenter.put("zona", "N/A");

        workCenter.put("responsableCentro", "N/A");
        workCenter.put("tipoDocumentoIdentificacionCentro", "N/A");
        workCenter.put("numerodedocumentoOnitCentro", "N/A");
        workCenter.put("correoelectronicoCentro", "N/A");

        return workCenter;
    }

    public static String defaultIfNullOrEmpty(String value) {
        return (value == null || value.isEmpty()) ? "N/A" : value;
    }

    public static String capitalize(String inputString) {

        if(inputString!=null && !inputString.isEmpty()) {
            return inputString.substring(0,1).toUpperCase() + inputString.substring(1).toLowerCase();
        }
        return "";

    }

}
