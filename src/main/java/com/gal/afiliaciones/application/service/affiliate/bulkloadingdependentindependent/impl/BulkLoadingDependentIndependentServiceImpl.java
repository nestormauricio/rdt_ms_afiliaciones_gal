package com.gal.afiliaciones.application.service.affiliate.bulkloadingdependentindependent.impl;

import com.gal.afiliaciones.application.service.affiliate.AffiliateService;
import com.gal.afiliaciones.application.service.affiliate.bulkloadingdependentindependent.BulkLoadingDependentIndependentService;
import com.gal.afiliaciones.application.service.affiliate.recordloadbulk.RecordLoadBulkService;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.excelprocessingdata.ExcelProcessingServiceData;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.RecordLoadBulk;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dto.ExportDocumentsDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationdependent.AffiliationDependentDTO;
import com.gal.afiliaciones.infrastructure.dto.bulkloadingdependentindependent.DataExcelDependentIndependentDTO;
import com.gal.afiliaciones.infrastructure.dto.bulkloadingdependentindependent.ErrorFileExcelDTO;
import com.gal.afiliaciones.infrastructure.dto.bulkloadingdependentindependent.ResponseServiceDTO;
import com.gal.afiliaciones.infrastructure.enums.FieldsExcelLoadDependent;
import com.gal.afiliaciones.infrastructure.enums.FieldsExcelLoadIndependent;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@AllArgsConstructor
public class BulkLoadingDependentIndependentServiceImpl implements BulkLoadingDependentIndependentService {

    private final FiledService filedService;
    private final CollectProperties properties;
    private final AlfrescoService alfrescoService;
    private final AffiliateService affiliateService;
    private final GenericWebClient genericWebClient; // salario minimo webClient.getSmlmvByYear
    private final AffiliateRepository affiliateRepository;
    private final RecordLoadBulkService recordLoadBulkService;
    private final AffiliationDependentRepository dependentRepository;
    private final ExcelProcessingServiceData excelProcessingServiceData;
    private final IUserPreRegisterRepository iUserPreRegisterRepository;

    @Override
    public ResponseServiceDTO dataFile(MultipartFile file, String type, Long idUser) {

        try {

            validGeneral(file, type, idUser);

            List<ErrorFileExcelDTO> listErrors =  new ArrayList<>();
            List<DataExcelDependentIndependentDTO> listData = new ArrayList<>();
            List<Map<String, Object>> listDataMap = excelProcessingServiceData.converterExcelToMap(file);
            ResponseServiceDTO responseServiceDTO =  new ResponseServiceDTO();
            ExportDocumentsDTO  document = null;
            int recordError = 0;



            for(Map<String, Object> dataMap : listDataMap){

                List<ErrorFileExcelDTO> listTemError = new ArrayList<>();
                String id =String.valueOf(dataMap.get("ID REGISTRO"));


                for(Map.Entry<String, Object> data : dataMap.entrySet()) {

                    ErrorFileExcelDTO error = null;
                    String typeDocument;
                    String typeContract;
                    String gender;

                   if(type.equals(Constant.TYPE_AFFILLATE_DEPENDENT)){

                       typeDocument = String.valueOf(dataMap.get(FieldsExcelLoadDependent.DOCUMENT_TYPE_CODE.getDescription()));
                       typeContract = String.valueOf(dataMap.get(FieldsExcelLoadDependent.AFFILIATION_TYPE_CODE.getDescription()));
                       gender = String.valueOf(dataMap.get(FieldsExcelLoadDependent.GENDER_CODE.getDescription()));
                       FieldsExcelLoadDependent filedDependent = FieldsExcelLoadDependent.findByDescription(data.getKey());

                       if(filedDependent != null){

                           if(filedDependent.equals(FieldsExcelLoadDependent.DOCUMENT_NUMBER) || filedDependent.equals(FieldsExcelLoadDependent.BIRTH_DATE)) {

                               error = validStructDataDependent(filedDependent, String.valueOf(data.getValue()),typeDocument,id);

                           }else if(filedDependent.equals(FieldsExcelLoadDependent.CONTRACT_END_DATE)) {

                               error = validStructDataDependent(filedDependent, String.valueOf(data.getValue()),typeContract,id);

                           }else if(filedDependent.equals(FieldsExcelLoadDependent.GENDER)) {

                               error = validStructDataDependent(filedDependent,gender ,String.valueOf(data.getValue()),id);

                           }else if(filedDependent.equals(filedDependent.EPS_CODE)){

                               if(isRequested(String.valueOf(data.getValue()))){

                                   String nameEPS = validEPS(String.valueOf(data.getValue()));

                                   if(nameEPS != null){
                                       data.setValue(nameEPS);
                                   }else{

                                       error =  new ErrorFileExcelDTO();
                                       error.setLetterColumn(filedDependent.getDescription());
                                       error.setLetterColumn(filedDependent.getLetter());
                                       error.setError("Validar información del campo Código EPS trabajador; puedes apoyarte en la tabla EPS del documento guía para diligenciar el archivo.");
                                       error.setIdRecord(id);

                                   }
                               }

                           }else if(filedDependent.equals(filedDependent.AFP_CODE)){

                               if(isRequested(String.valueOf(data.getValue()))){

                                   String nameAFP = validAFP(String.valueOf(data.getValue()));

                                   if(nameAFP != null){
                                       data.setValue(nameAFP);
                                   }else{

                                       error =  new ErrorFileExcelDTO();
                                       error.setColumn(String.valueOf(filedDependent.getDescription()));
                                       error.setError("Validar información del campo Código AFP trabajador; puedes apoyarte en la tabla AFP del documento guía para diligenciar el archivo.");
                                       error.setIdRecord(id);
                                       error.setLetterColumn(String.valueOf(filedDependent.getLetter()));

                                   }
                               }

                           }else{

                               error = validStructDataDependent(filedDependent, String.valueOf(data.getValue()),null,id);

                           }

                       }

                   }else{

                       typeDocument = String.valueOf(dataMap.get(FieldsExcelLoadIndependent.DOCUMENT_TYPE_CODE.getDescription()));
                       typeContract = String.valueOf(dataMap.get(FieldsExcelLoadIndependent.AFFILIATION_TYPE_CODE.getDescription()));
                       gender = String.valueOf(dataMap.get(FieldsExcelLoadIndependent.GENDER_CODE.getDescription()));
                       FieldsExcelLoadIndependent filedIndependent = FieldsExcelLoadIndependent.findByDescription(data.getKey());

                       if(filedIndependent != null){


                           if(filedIndependent.equals(FieldsExcelLoadIndependent.DOCUMENT_NUMBER) || filedIndependent.equals(FieldsExcelLoadIndependent.BIRTH_DATE)) {

                               error = validStructDataIndependent(filedIndependent, String.valueOf(data.getValue()),typeDocument,id);

                           }else if(filedIndependent.equals(FieldsExcelLoadIndependent.CONTRACT_END_DATE)) {

                               error = validStructDataIndependent(filedIndependent, String.valueOf(data.getValue()),typeContract,id);

                           }else if(filedIndependent.equals(FieldsExcelLoadIndependent.GENDER)) {

                               error = validStructDataIndependent(filedIndependent,gender ,String.valueOf(data.getValue()),id);

                           }else if(filedIndependent.equals(filedIndependent.EPS_CODE)){

                               if(isRequested(String.valueOf(data.getValue()))){

                                   String nameEPS = validEPS(String.valueOf(data.getValue()));

                                   if(nameEPS != null){
                                       data.setValue(nameEPS);
                                   }else{

                                       error =  new ErrorFileExcelDTO();
                                       error.setLetterColumn(filedIndependent.getDescription());
                                       error.setLetterColumn(filedIndependent.getLetter());
                                       error.setError("Validar información del campo Código EPS trabajador; puedes apoyarte en la tabla EPS del documento guía para diligenciar el archivo.");
                                       error.setIdRecord(id);

                                   }
                               }

                           }else if(filedIndependent.equals(filedIndependent.AFP_CODE)){

                               if(isRequested(String.valueOf(data.getValue()))){

                                   String nameAFP = validAFP(String.valueOf(data.getValue()));

                                   if(nameAFP != null){
                                       data.setValue(nameAFP);
                                   }else{

                                       error =  new ErrorFileExcelDTO();
                                       error.setLetterColumn(filedIndependent.getDescription());
                                       error.setLetterColumn(filedIndependent.getLetter());
                                       error.setError("Validar información del campo Código AFP trabajador; puedes apoyarte en la tabla AFP del documento guía para diligenciar el archivo.");
                                       error.setIdRecord(id);

                                   }
                               }

                           }else{

                               error = validStructDataIndependent(filedIndependent, String.valueOf(data.getValue()),null,id);

                           }

                       }

                   }


                    if(error != null){
                        listTemError.add(error);
                    }

                }

                if(!listTemError.isEmpty()){
                    listErrors.addAll(listTemError);
                    recordError++;
                }

            }

            if(listErrors.isEmpty())
                listData = excelProcessingServiceData.converterMapToClass(listDataMap, DataExcelDependentIndependentDTO.class);

            listErrors.addAll(findDuplicateNumberIdentification(listData));

            if(!listErrors.isEmpty())
                document = excelProcessingServiceData.createDocumentExcelErrors(listErrors);

            boolean state = false;

            if(document == null){
                affiliateData(listData);
                state = true;
                ExportDocumentsDTO exportDocumentsDTO = new ExportDocumentsDTO();
                exportDocumentsDTO.setNombre(file.getOriginalFilename());
                document = exportDocumentsDTO;
            }else{
                document.setNombre(file.getOriginalFilename());
            }

            responseServiceDTO.setTotalRecord(String.valueOf(listDataMap.size()));
            responseServiceDTO.setRecordError(String.valueOf(recordError));
            responseServiceDTO.setDocument(document);
            responseServiceDTO.setRecordSuccessful(String.valueOf((listDataMap.size() - recordError)));

            Long idRecordLoadBulk = bulkCargoTraceability(idUser, type, state, file.getOriginalFilename());

            if(!state)
                excelProcessingServiceData.saveDetailRecordLoadBulk(listErrors, idRecordLoadBulk);

        return responseServiceDTO;

        }catch (AffiliationError affiliation){
            throw affiliation;
        }catch (Exception e){
            throw new AffiliationError("Error al leer el documento cargado.");
        }
    }

    @Override
    public String getTemplateByBondingType(String bondingType){
        if(bondingType.isEmpty())
            throw new AffiliationError("Tipo de vinculación requerido");

        String idDocument = "";
        if (bondingType.toUpperCase().contains("INDEPENDIENTE")) {
            idDocument = properties.getIdTemplateIndependent();
        } else if (bondingType.toUpperCase().contains("DEPENDIENTE")){
            idDocument = properties.getIdTemplateDependent();
        }

        return alfrescoService.getDocument(idDocument);
    }

    @Override
    public String downloadTemplateGuide(){
        String idDocument = properties.getIdTemplateGuide();
        return alfrescoService.getDocument(idDocument);
    }

    private void validGeneral(MultipartFile file, String type, Long id){

        if(!type.equals(Constant.TYPE_AFFILLATE_INDEPENDENT) && !type.equals(Constant.TYPE_AFFILLATE_DEPENDENT)) {
            throw new AffiliationError("Tipo de vinculacion erronea");
        }

        if(validDataUserMain(id)){
            throw new AffiliationError(Constant.USER_NOT_FOUND);
        }

        if ((file != null && !file.isEmpty()) && ("application/vnd.ms-excel".equals(file.getContentType()) ||
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet".equals(file.getContentType()))) {

            return;
        }

        throw new AffiliationError("Error al leer el documento");


    }

    private boolean validDataUserMain(Long idUser){

        UserMain user = findById(idUser).orElse(null);
        return user == null;
    }

    private ErrorFileExcelDTO validStructDataDependent( FieldsExcelLoadDependent filed, String data, String aux, String id){

        ErrorFileExcelDTO errorFileExcelDTO  = null;
        String error =  switch (filed) {
            case AFFILIATION_TYPE_CODE -> (isRequested(data) && (data.equals("1") || data.equals("2"))) ?
                       "" : "Validar información del campo tipo de vinculación; puedes apoyarte en la pestaña Tipo de vinculación.";
            case COVERAGE_START_DATE -> (isRequested(data) && validDateStartCoverage(data, LocalDate.now().minusDays(31))) ?
                    "" : "Validar información del campo fecha inicio de cobertura.";
            case DOCUMENT_TYPE_CODE -> (isRequested(data) && validTypeNumberIdentification(data)) ?
                    "" : "Validar información del campo Tipo documento identificación; puedes apoyarte en la pestaña Tipos DOC.";
            case DOCUMENT_NUMBER -> (isRequested(data) && isRequested(aux) && validNumberIdentification(data, aux)) ?
                    "" : "Validar información del campo Número documento identificación.";
            case FIRST_NAME -> (isRequested(data) && validName(data, 50)) ?
                    "" : "Validar información del campo nombre";
            case FIRST_SURNAME -> validName(data, 100) ?
                    "" : "Validar información del campo apellido";
            case BIRTH_DATE -> (isRequested(data) && isRequested(aux) && validDateBirtDate(data, aux)) ?
                    "" : "Validar información del campo Fecha de nacimiento.";
            case GENDER_CODE -> (isRequested(data) && List.of("F", "M", "T", "N", "O").contains(data)) ?
                    "" : "Validar información del campo Código Sexo; puedes apoyarte en la pestaña Sexo.";
            case GENDER -> !(isRequested(data) && data.equals("O") && isRequested(aux)) ?
                    "" : "Validar información del campo Sexo Otro; ya que no puede estar vacío.";
            case NATIONALITY -> (isRequested(data) && List.of("1", "2").contains(data)) ?
                    "" : "Validar información del campo Código nacionalidad; puedes apoyarte en la pestaña Nacionalidad.";
            case DEPARTMENT_CODE, DEPARTMENT -> (isRequested(data)) ?  // falta la validacion del codigo
                    "" : "Validar información del campo Código departamento; puedes apoyarte en la pestaña Código departamento.";
            case RESIDENCE_MUNICIPALITY_CODE -> (isRequested(data)) ?  // falta la validacion del codigo
                    "" : "Validar información del campo Código municipio; puedes apoyarte en la pestaña Código municipio.";
            case FULL_ADDRESS -> (isRequested(data)) ?  // falta la validacion del codigo
                    "" : "Validar información del campo Dirección";
            case PHONE -> (isRequested(data) && data.length() == 10 && validNumberPhone(data.substring(0, 3))) ?
                    "" : "Validar información del campo Celular o teléfono";
            case WORK_MODALITY_CODE -> (isRequested(data) && List.of("0", "1", "2", "3").contains(data)) ?
                    "" : "Validar información del campo Código modalidad de trabajo; puedes apoyarte en la pestaña Modo de trabajo";
            case SALARY -> (isRequested(data) && validSalary(data)) ?
                    "" : "Validar información del campo Salario";
            case OCCUPATION -> (isRequested(data)) ?  // falta la validacion del codigo
                    "" : "Validar información del campo Código cargo u ocupación;  puedes apoyarte en la pestaña Cargo-ocupación.";
            case CONTRACT_END_DATE -> (isRequested(aux) && isRequested(data)) ?  // revisar la HU para aplicar las validaciones
                    "" : "Validar información del campo Fecha fin de contrato.";
            case ARL_CODE -> (isRequested(data) && (validARL(String.valueOf(data)) != null)) ?
                    "" : "Validar información del campo Código ARL trabajador; puedes apoyarte en la tabla ARL del documento guía para diligenciar el archivo.";
            default -> "";
        };

        if(!error.isEmpty()){

            errorFileExcelDTO = new ErrorFileExcelDTO();
            errorFileExcelDTO.setColumn(String.valueOf(filed.getDescription()));
            errorFileExcelDTO.setError(error);
            errorFileExcelDTO.setIdRecord(String.valueOf(id));
            errorFileExcelDTO.setLetterColumn(String.valueOf(filed.getLetter()));
        }

        return errorFileExcelDTO;
    }

    private ErrorFileExcelDTO validStructDataIndependent(FieldsExcelLoadIndependent filed, String data, String aux, String id){

        ErrorFileExcelDTO errorFileExcelDTO  = null;
        String error =  switch (filed) {
            case AFFILIATION_TYPE_CODE ->  (isRequested(data) && data.equals("1")) ?
                        "" : "Validar información del campo tipo de vinculación; puedes apoyarte en la pestaña Tipo de vinculación.";
            case COVERAGE_START_DATE -> (isRequested(data) && validDateStartCoverage(data, LocalDate.now().minusDays(31))) ?
                    "" : "Validar información del campo fecha inicio de cobertura.";
            case DOCUMENT_TYPE_CODE -> (isRequested(data) && validTypeNumberIdentification(data)) ?
                    "" : "Validar información del campo Tipo documento identificación; puedes apoyarte en la pestaña Tipos DOC.";
            case DOCUMENT_NUMBER -> (isRequested(data) && isRequested(aux) && validNumberIdentification(data, aux)) ?
                    "" : "Validar información del campo Número documento identificación.";
            case FIRST_NAME -> (isRequested(data) && validName(data, 50)) ?
                    "" : "Validar información del campo nombre";
            case FIRST_SURNAME -> validName(data, 100) ?
                    "" : "Validar información del campo apellido";
            case BIRTH_DATE -> (isRequested(data) && isRequested(aux) && validDateBirtDate(data, aux)) ?
                    "" : "Validar información del campo Fecha de nacimiento.";
            case GENDER_CODE -> (isRequested(data) && List.of("F", "M", "T", "N", "O").contains(data)) ?
                    "" : "Validar información del campo Código Sexo; puedes apoyarte en la pestaña Sexo.";
            case GENDER -> !(isRequested(data) && data.equals("O") && isRequested(aux)) ?
                    "" : "Validar información del campo Sexo Otro; ya que no puede estar vacío.";
            case NATIONALITY -> (isRequested(data) && List.of("1", "1.0", "2").contains(data)) ?
                    "" : "Validar información del campo Código nacionalidad; puedes apoyarte en la pestaña Nacionalidad.";
            case DEPARTMENT_CODE -> (isRequested(data)) ?  // falta la validacion del codigo
                    "" : "Validar información del campo Código departamento; puedes apoyarte en la pestaña Código departamento.";
            case RESIDENCE_MUNICIPALITY_CODE -> (isRequested(data)) ?  // falta la validacion del codigo
                    "" : "Validar información del campo Código municipio; puedes apoyarte en la pestaña Código municipio.";
            case FULL_ADDRESS -> (isRequested(data)) ?  // falta la validacion del codigo
                    "" : "Validar información del campo Dirección";
            case PHONE -> (isRequested(data) && data.length() == 10 && validNumberPhone(data.substring(0, 3))) ?
                    "" : "Validar información del campo Celular o teléfono";
            case EMAIL -> (isRequested(data) && validEmail(data)) ?
                    "" : "Validar información del campo Correo electrónico";
            case OCCUPATION -> (isRequested(data)) ?  // falta la validacion del codigo
                    "" : "Validar información del campo Código cargo u ocupación;  puedes apoyarte en la pestaña Cargo-ocupación.";
            case CONTRACT_END_DATE -> (isRequested(aux) && isRequested(data)) ?  // revisar la HU para aplicar las validaciones
                    "" : "Validar información del campo Fecha fin de contrato.";
            default -> "";
        };

        if(!error.isEmpty()){

            errorFileExcelDTO = new ErrorFileExcelDTO();
            errorFileExcelDTO.setColumn(String.valueOf(filed.getDescription()));
            errorFileExcelDTO.setError(error);
            errorFileExcelDTO.setIdRecord(String.valueOf(id));
            errorFileExcelDTO.setLetterColumn(String.valueOf(filed.getLetter()));
        }

        return errorFileExcelDTO;
    }

    private boolean isRequested(String data){
        return (data != null && !data.isEmpty());
    }

    private boolean validDateBirtDate(String date, String type){

        LocalDate dateOld = LocalDate.of(1900, 1, 2);
        LocalDate dateCoverage = formatDate(date);
        return (dateCoverage != null && dateOld.isBefore(dateCoverage) && (type.equals("CC") && ChronoUnit.YEARS.between(dateCoverage, LocalDate.now()) >= 18));
    }

    private LocalDate formatDate(String date){
        try {

            return LocalDate.parse(date, DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        }catch (Exception e){
            return null;
        }
    }

    private boolean validTypeNumberIdentification(String typeNumber){
        return List.of("CC", "NI",  "CE", "TI", "RC", "PA", "CD", "PE", "SC", "PT").contains(typeNumber);
    }

    private boolean validNumberIdentification(String number, String type){

        return switch (type) {
            case "CC", "CE" -> (number.length() >= 3 && number.length() <= 10);
            case "NI" -> (number.length() >= 9 && number.length() <= 12);
            case "TI", "RC" -> (number.length() >= 10 && number.length() <= 11);
            case "PA" -> (number.length() >= 3 && number.length() <= 16);
            case "CD" -> (number.length() >= 3 && number.length() <= 11);
            case "PE" -> (number.length() == 15);
            case "SC" -> (number.length() == 9);
            case "PT" -> (number.length() >= 1 && number.length() <= 8);
            default -> false;
        };

    }

    private boolean validName(String name, int length){

        return (name.length() <= length && name.matches("^[a-zA-ZáéíóúÁÉÍÓÚüÜñÑ ]+$"));
    }

    private boolean validNumberPhone(String number){
        return List.of("601", "602", "604", "605", "606", "607", "608", "300", "301", "302", "303", "304", "305", "310", "311", "312", "313", "314", "315", "316", "317", "318", "319", "320", "321", "322", "323", "324", "333", "350", "351").contains(number);
    }

    private boolean validEmail(String email){
        return (email.length() <= 100 && email.matches("^[^\\s@]+@(?=[a-zA-Z\\-]+\\.[a-zA-Z]{2,})(?!-)[a-zA-Z\\-]+(?<!-)\\.[a-zA-Z]{2,}$"));
    }

    private boolean validDateStartCoverage(String date, LocalDate dateNow){

        LocalDate dateCoverage = formatDate(date);
        return (dateCoverage != null && dateNow.isBefore(dateCoverage) && LocalDate.now().plusDays(30).isBefore(dateCoverage));

    }

    private boolean validSalary(String data){

        try {

            long salary = Long.parseLong(data);
            return (salary >= properties.getSmlv() && salary < (properties.getSmlv() * 25));

        }catch (Exception e){
            return false;
        }
    }

    private Optional<UserMain> findById(Long idUser){

        return iUserPreRegisterRepository.findById(idUser);

    }

    private List<ErrorFileExcelDTO> findDuplicateNumberIdentification(List<DataExcelDependentIndependentDTO> data){

        return excelProcessingServiceData.findDataDuplicate(data, DataExcelDependentIndependentDTO::getIdentificationDocumentNumber, DataExcelDependentIndependentDTO::getIdRecord)
                .stream()
                .map(id ->{

                    DataExcelDependentIndependentDTO dataExcelDependentIndependentDTO = data
                            .stream()
                            .filter(recordData ->  recordData.getIdRecord().equals(id)).findFirst().orElse(null);

                    if(dataExcelDependentIndependentDTO != null){

                        FieldsExcelLoadDependent filed = FieldsExcelLoadDependent.findByDescription("NÚMERO DOCUMENTO IDENTIFICACIÓN");

                        if(filed == null){
                            return null;
                        }

                        ErrorFileExcelDTO errorFileExcelDTO =  new ErrorFileExcelDTO();

                        errorFileExcelDTO.setColumn(String.valueOf(filed.getDescription()));
                        errorFileExcelDTO.setError("Validar información del campo Número documento identificación.");
                        errorFileExcelDTO.setIdRecord(String.valueOf(id));
                        errorFileExcelDTO.setLetterColumn(String.valueOf(filed.getLetter()));

                        return errorFileExcelDTO;

                    }

                    return null;

                })
                .toList();

    }

    private void affiliateData(List<DataExcelDependentIndependentDTO> listDataExcelDependentIndependentDTO){

        try {

            listDataExcelDependentIndependentDTO.forEach(data -> {


                AffiliationDependent affiliationDependent =  new AffiliationDependent();

                BeanUtils.copyProperties(data, affiliationDependent);

                //Generar radicado
                String filedNumber = filedService.getNextFiledNumberAffiliation();

                affiliationDependent.setFiledNumber(filedNumber);

                affiliationDependent = dependentRepository.save(affiliationDependent);

                AffiliationDependentDTO dto = new AffiliationDependentDTO();

                BeanUtils.copyProperties(affiliationDependent, dto);

                saveAffiliate(dto, filedNumber);

            });

        }catch (Exception e){
            log.error(e.getMessage());
        }


    }

    private void saveAffiliate(AffiliationDependentDTO dto, String filedNumber){

        Specification<Affiliate> specAffiliation = AffiliateSpecification
                .findByEmployer(dto.getIdentificationNumberEmployer());
        List<Affiliate> affiliateList = affiliateRepository.findAll(specAffiliation);

        List<Affiliate> affiliatesEmployer = new ArrayList<>();
        if(!affiliateList.isEmpty()) {
            affiliatesEmployer = affiliateList.stream().filter(affiliate ->
                    affiliate.getAffiliationType().contains(Constant.TYPE_AFFILLATE_EMPLOYER)).toList();

            if(affiliatesEmployer.isEmpty())
                throw new AffiliationError("Se encontro informacion del empleador");
        }

        Affiliate newAffiliate = new Affiliate();
        newAffiliate.setDocumentType(dto.getWorker().getIdentificationDocumentType());
        newAffiliate.setCompany(affiliatesEmployer.get(0).getCompany());
        newAffiliate.setNitCompany(affiliatesEmployer.get(0).getNitCompany());
        newAffiliate.setDocumentNumber(dto.getWorker().getIdentificationDocumentNumber());
        newAffiliate.setAffiliationType(Constant.TYPE_AFFILLATE_DEPENDENT);
        newAffiliate.setAffiliationDate(LocalDateTime.now());
        newAffiliate.setAffiliationStatus(Constant.AFFILIATION_STATUS_ACTIVE);
        newAffiliate.setAffiliationCancelled(false);
        newAffiliate.setStatusDocument(false);
        newAffiliate.setFiledNumber(filedNumber);
        newAffiliate.setIdPolicy(affiliatesEmployer.get(0).getIdPolicy());
        affiliateService.createAffiliate(newAffiliate);
    }

    private Long bulkCargoTraceability(Long idUser, String typeAffiliation, boolean state, String fileName){

        RecordLoadBulk recordLoadBulk =  new RecordLoadBulk();
        recordLoadBulk.setDateLoad(LocalDateTime.now());
        recordLoadBulk.setIdUserLoad(idUser);
        recordLoadBulk.setTypeAffiliation(typeAffiliation);
        recordLoadBulk.setState(state);
        recordLoadBulk.setFileName(fileName);
         return recordLoadBulkService.save(recordLoadBulk).getId();

    }

    private String validEPS(String code) {

        List<LinkedHashMap<String, Object>> results = excelProcessingServiceData.findByallEPS();

        return results.stream()
                .filter(map -> code.equals(map.get("codeEPS"))) // Filtra por el código EPS
                .map(map -> (String) map.get("nameEPS")) // Extrae el nombre EPS
                .findFirst()
                .orElse(null); // Retorna null si no hay coincidencias
    }

    private String validAFP(String code){

        List<LinkedHashMap<String, Object>> results = excelProcessingServiceData.findByPension();

        return results.stream()
                .filter(map -> code.equals(map.get("codeAfp").toString())) // Filtrar por el código
                .map(map -> (String) map.get("nameAfp")) // Extraer el valor del nombre
                .findFirst() // Tomar el primer resultado
                .orElse(null); // Si no hay coincidencia, devolver null

    }

    private String validARL(String code){

        List<LinkedHashMap<String, Object>> results = excelProcessingServiceData.findByARL();

        return results.stream()
                .filter(map -> code.equals(map.get("codeARL").toString())) // Filtra por el código
                .map(map -> (String) map.get("codeARL")) // Obtiene el nombre
                .findFirst() // Toma el primer resultado
                .orElse(null); // Si no hay coincidencia, devuelve null
    }


}
