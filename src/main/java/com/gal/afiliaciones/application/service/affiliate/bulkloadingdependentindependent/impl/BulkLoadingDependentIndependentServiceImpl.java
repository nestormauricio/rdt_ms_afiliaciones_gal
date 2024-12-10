package com.gal.afiliaciones.application.service.affiliate.bulkloadingdependentindependent.impl;

import com.gal.afiliaciones.application.service.affiliate.AffiliateService;
import com.gal.afiliaciones.application.service.affiliate.bulkloadingdependentindependent.BulkLoadingDependentIndependentService;
import com.gal.afiliaciones.application.service.affiliate.recordloadbulk.RecordLoadBulkService;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.economicactivity.IEconomicActivityService;
import com.gal.afiliaciones.application.service.excelprocessingdata.ExcelProcessingServiceData;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.application.service.risk.RiskFeeService;
import com.gal.afiliaciones.application.service.workingday.WorkingDayService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.economicactivity.CodeCIIUShorterLength;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.Department;
import com.gal.afiliaciones.domain.model.Municipality;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.WorkingDay;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.RecordLoadBulk;
import com.gal.afiliaciones.domain.model.affiliate.WorkCenter;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.DepartmentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.MunicipalityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.WorkCenterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateMercantileSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliationEmployerDomesticServiceIndependentSpecifications;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.ExportDocumentsDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationdependent.AffiliationDependentDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationdependent.DependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.bulkloadingdependentindependent.DataExcelDependentIndependentDTO;
import com.gal.afiliaciones.infrastructure.dto.bulkloadingdependentindependent.ErrorFileExcelDTO;
import com.gal.afiliaciones.infrastructure.dto.bulkloadingdependentindependent.ResponseServiceDTO;
import com.gal.afiliaciones.infrastructure.dto.economicactivity.EconomicActivityDTO;
import com.gal.afiliaciones.infrastructure.dto.salary.SalaryDTO;
import com.gal.afiliaciones.infrastructure.enums.FieldsExcelLoadDependent;
import com.gal.afiliaciones.infrastructure.enums.FieldsExcelLoadIndependent;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@AllArgsConstructor
public class BulkLoadingDependentIndependentServiceImpl implements BulkLoadingDependentIndependentService {

    private final FiledService filedService;
    private final CollectProperties properties;
    private final RiskFeeService riskFeeService;
    private final AlfrescoService alfrescoService;
    private final AffiliateService affiliateService;
    private final GenericWebClient genericWebClient;
    private final WorkingDayService workingDayService;
    private final AffiliateRepository affiliateRepository;
    private final WorkCenterRepository workCenterRepository;
    private final DepartmentRepository departmentRepository;
    private final RecordLoadBulkService recordLoadBulkService;
    private final MunicipalityRepository municipalityRepository;
    private final IEconomicActivityService iEconomicActivityService;
    private final AffiliationDependentRepository dependentRepository;
    private final ExcelProcessingServiceData excelProcessingServiceData;
    private final IUserPreRegisterRepository iUserPreRegisterRepository;
    private final AffiliateMercantileRepository affiliateMercantileRepository;
    private final IAffiliationEmployerDomesticServiceIndependentRepository domesticServiceIndependentRepository;

    private static final String ERROR_NOT_FIND_AFFILIATION = "No se econtro la afiliacion del empleador";

    @Override
    public ResponseServiceDTO dataFile(MultipartFile file, String type, Long idUser) {

        if(!type.equals(Constant.TYPE_AFFILLATE_INDEPENDENT) && !type.equals(Constant.TYPE_AFFILLATE_DEPENDENT)) {
            throw new AffiliationError("Tipo de vinculacion erronea");
        }

        if(validDataUserMain(idUser)){
            throw new AffiliationError(Constant.USER_NOT_FOUND);
        }

        if ((file != null && !file.isEmpty()) && ("application/vnd.ms-excel".equals(file.getContentType()) ||
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet".equals(file.getContentType()))) {

            Affiliate affiliate = findAffiliateWithNumberUser(idUser);

            return validGeneral(file, type, idUser, affiliate);
        }

        throw new AffiliationError("Solo se permiten documentos EXCEL");


    }

    @Override
    public ResponseServiceDTO dataFileWithNumber(MultipartFile file, String type, String document) {

        Specification<Affiliate> specAffiliate = AffiliateSpecification.findMercantileByLegalRepresentative(document);
        Affiliate affiliate =  affiliateRepository.findOne(specAffiliate).orElseThrow(() -> new AffiliationError(ERROR_NOT_FIND_AFFILIATION));

        Specification<Affiliation> specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.hasFiledNumber(affiliate.getFiledNumber());
        Specification<AffiliateMercantile> specAffiliationMercantile = AffiliateMercantileSpecification.findByFieldNumber(affiliate.getFiledNumber());

        Optional<Affiliation> optionalAffiliation = domesticServiceIndependentRepository.findOne(specAffiliation);
        Optional<AffiliateMercantile> optionalAffiliateMercantile = affiliateMercantileRepository.findOne(specAffiliationMercantile);

        Optional<UserMain> optionalUser;
        Long idUser = null;

        if(optionalAffiliation.isPresent()){

            optionalUser = findUserByNumberAndTypeDocument(optionalAffiliation.get().getIdentificationDocumentType(), optionalAffiliation.get().getIdentificationDocumentNumber());

            if(optionalUser.isPresent())
                idUser = optionalUser.get().getId();
        }


        if(optionalAffiliateMercantile.isPresent()){

            optionalUser = findUserByNumberAndTypeDocument(optionalAffiliateMercantile.get().getTypeDocumentPersonResponsible(), optionalAffiliateMercantile.get().getNumberDocumentPersonResponsible());

            if(optionalUser.isPresent())
                idUser = optionalUser.get().getId();
        }

        if(idUser != null)
            return validGeneral(file, type, idUser, affiliate);

        throw new AffiliationError("No se encontraron los datos del representante legal o responsable.");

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

    @Override
    public String consultAffiliation(String type, String number) {

        Specification<Affiliate> specAffiliation = AffiliateSpecification.findMercantileByLegalRepresentative(number);
        Affiliate affiliate =  affiliateRepository.findOne(specAffiliation).orElseThrow(() -> new AffiliationError(ERROR_NOT_FIND_AFFILIATION));

        Object affiliation = findAffiliation(affiliate.getFiledNumber());

        if(affiliation == null)
            throw new AffiliationError(ERROR_NOT_FIND_AFFILIATION);

        if(affiliation instanceof AffiliateMercantile affiliateMercantile){

            if(affiliateMercantile.getStageManagement().equals(Constant.AFFILIATION_STATUS_ACTIVE)){
                return affiliateMercantile.getBusinessName();
            }

            throw new AffiliationError(Constant.ERROR_AFFILIATION);
        }

        if(affiliation instanceof Affiliation affiliationDomestic) {

            if(affiliationDomestic.getStageManagement().equals(Constant.AFFILIATION_STATUS_ACTIVE)){
                return affiliationDomestic.getCompanyName();
            }

            throw new AffiliationError(Constant.ERROR_AFFILIATION);
        }

        throw new AffiliationError(Constant.AFFILIATE_NOT_FOUND);
    }

    private ResponseServiceDTO validGeneral(MultipartFile file, String type, Long idUser, Affiliate affiliate){

        try {

            List<ErrorFileExcelDTO> listErrors =  new ArrayList<>();
            List<DataExcelDependentIndependentDTO> listData = new ArrayList<>();
            List<Map<String, Object>> listDataMap;

            if(type.equals(Constant.TYPE_AFFILLATE_INDEPENDENT)){
                listDataMap = excelProcessingServiceData.converterExcelToMap(file,FieldsExcelLoadIndependent.getDescripcion());
            }else{
                listDataMap = excelProcessingServiceData.converterExcelToMap(file,FieldsExcelLoadDependent.getDescripcion());            }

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

                                error = validStructDataDependent(filedDependent, String.valueOf(data.getValue()),typeDocument,id, affiliate);

                            }else if(filedDependent.equals(FieldsExcelLoadDependent.CONTRACT_END_DATE)) {

                                error = validStructDataDependent(filedDependent, String.valueOf(data.getValue()),typeContract,id, affiliate);

                            }else if(filedDependent.equals(FieldsExcelLoadDependent.GENDER)) {

                                error = validStructDataDependent(filedDependent,gender ,String.valueOf(data.getValue()),id, affiliate);

                            }else if(filedDependent.equals(filedDependent.EPS_CODE)){

                                if(isRequested(String.valueOf(data.getValue()))){

                                    String nameEPS = validArlOrAfpOrEps(String.valueOf(data.getValue()), "codeEPS", "nameEPS", "health/allEPS");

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

                                    String nameAFP = validArlOrAfpOrEps(String.valueOf(data.getValue()), "codeAfp", "nameAfp", "WS_Parametrica_AFP/fondoPensiones");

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

                                error = validStructDataDependent(filedDependent, String.valueOf(data.getValue()),null,id, affiliate);

                            }

                        }

                    }else{

                        typeDocument = String.valueOf(dataMap.get(FieldsExcelLoadIndependent.DOCUMENT_TYPE_CODE.getDescription()));
                        typeContract = String.valueOf(dataMap.get(FieldsExcelLoadIndependent.AFFILIATION_TYPE_CODE.getDescription()));
                        gender = String.valueOf(dataMap.get(FieldsExcelLoadIndependent.GENDER_CODE.getDescription()));
                        FieldsExcelLoadIndependent filedIndependent = FieldsExcelLoadIndependent.findByDescription(data.getKey());

                        if(filedIndependent != null){

                            if(filedIndependent.equals(FieldsExcelLoadIndependent.DOCUMENT_NUMBER) || filedIndependent.equals(FieldsExcelLoadIndependent.BIRTH_DATE)) {

                                error = validStructDataIndependent(filedIndependent, String.valueOf(data.getValue()),typeDocument,id, affiliate);

                            }else if(filedIndependent.equals(FieldsExcelLoadIndependent.CONTRACT_END_DATE)) {

                                error = validStructDataIndependent(filedIndependent, String.valueOf(data.getValue()),typeContract,id, affiliate);

                            }else if(filedIndependent.equals(FieldsExcelLoadIndependent.GENDER)) {

                                error = validStructDataIndependent(filedIndependent,gender ,String.valueOf(data.getValue()),id, affiliate);

                            }else if(filedIndependent.equals(filedIndependent.EPS_CODE)){

                                if(isRequested(String.valueOf(data.getValue()))){

                                    String nameEPS = validArlOrAfpOrEps(String.valueOf(data.getValue()), "codeEPS", "nameEPS", "health/allEPS");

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

                                    String nameAFP = validArlOrAfpOrEps(String.valueOf(data.getValue()), "codeAfp", "nameAfp", "WS_Parametrica_AFP/fondoPensiones");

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

                                error = validStructDataIndependent(filedIndependent, String.valueOf(data.getValue()),null,id, affiliate);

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

            listData = excelProcessingServiceData.converterMapToClass(listDataMap, DataExcelDependentIndependentDTO.class);
            listErrors.addAll(findDuplicateNumberIdentification(listData));
            listErrors.addAll(compareNumberDocumentsToDb(listData));

            if(!listErrors.isEmpty())
                document = excelProcessingServiceData.createDocumentExcelErrors(listErrors);

            boolean state = false;

            if(document == null){
                affiliateData(listData, idUser, type);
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

    private boolean validDataUserMain(Long idUser){

        UserMain user = findById(idUser).orElse(null);
        return user == null;
    }

    private ErrorFileExcelDTO validStructDataDependent( FieldsExcelLoadDependent filed, String data, String aux, String id, Affiliate affiliate){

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
            case DEPARTMENT_CODE -> (isRequestedOnlyNumbers(data) && validDepartment(data)) ?  // falta la validacion del codigo
                    "" : "Validar información del campo Código departamento; puedes apoyarte en la pestaña Código departamento.";
            case RESIDENCE_MUNICIPALITY_CODE -> (isRequestedOnlyNumbers(data) && validMunicipality(data)) ?  // falta la validacion del codigo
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
            case ARL_CODE -> (isRequested(data) && (validArlOrAfpOrEps(String.valueOf(data), "codeARL", "codeARL", "occupationriskadministrator/findAll") != null)) ?
                    "" : "Validar información del campo Código ARL trabajador; puedes apoyarte en la tabla ARL del documento guía para diligenciar el archivo.";
            case ECONOMIC_ACTIVITY_CODE -> (isRequested(data) && data.length() == 7 && validActivityEconomicDependent(data, affiliate)) ?
                    "" : "Validar información del campo Actividad económica; puedes apoyarte en la tabla Actividades Económicas del documento guía para diligenciar el archivo";
            case DEPARTMENT -> (isRequested(data) && validDepartments(data, affiliate)) ?
                    "" : "Validar información del campo Código departamento sede y Código municipio sede ya que no existe sede del empleador en el lugar en donde labora el trabajador;  puedes apoyarte en las tablas Departamento y Municipios y dirección completa del documento guía para diligenciar el archivo.";
            case MUNICIPALITY_HEADQUARTERS_CODE -> (isRequested(data) && validCityMunicipality(data, affiliate)) ?
                    "" : "Validar información del campo Código departamento sede y Código municipio sede ya que no existe sede del empleador en el lugar en donde labora el trabajador;  puedes apoyarte en las tablas Departamento y Municipios y dirección completa del documento guía para diligenciar el archivo.";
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

    private ErrorFileExcelDTO validStructDataIndependent(FieldsExcelLoadIndependent filed, String data, String aux, String id, Affiliate affiliate){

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
            case DEPARTMENT_CODE -> (isRequestedOnlyNumbers(data) && validDepartment(data)) ?  // falta la validacion del codigo
                    "" : "Validar información del campo Código departamento; puedes apoyarte en la pestaña Código departamento.";
            case RESIDENCE_MUNICIPALITY_CODE -> (isRequestedOnlyNumbers(data) && validMunicipality(data)) ?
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
            case ECONOMIC_ACTIVITY_CODE_CONTRACT, CODE_CONTRACTING_ECONOMIC_ACTIVITY -> (isRequested(data) && data.length() == 7 && validActivityEconomicIndependent(data)) ?
                    "" : "Validar información del campo Actividad económica; puedes apoyarte en la tabla Actividades Económicas del documento guía para diligenciar el archivo.";
            case DEPARTMENT -> (isRequested(data) && validDepartments(data, affiliate)) ?
                    "" : "Validar información del campo Código departamento sede y Código municipio sede ya que no existe sede del empleador en el lugar en donde labora el trabajador;  puedes apoyarte en las tablas Departamento y Municipios y dirección completa del documento guía para diligenciar el archivo.";
            case MUNICIPALITY_HEADQUARTERS_CODE -> (isRequested(data) && validCityMunicipality(data, affiliate)) ?
                    "" : "Validar información del campo Código departamento sede y Código municipio sede ya que no existe sede del empleador en el lugar en donde labora el trabajador;  puedes apoyarte en las tablas Departamento y Municipios y dirección completa del documento guía para diligenciar el archivo.";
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

    private boolean isRequestedOnlyNumbers(String data){
        return (data != null && !data.isEmpty() && data.matches("\\d+"));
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
            SalaryDTO smlv = genericWebClient.getSmlmvByYear(LocalDate.now().getYear());
            return (salary >= smlv.getValue() && salary < (smlv.getValue() * 25));

        }catch (Exception e){
            return false;
        }
    }

    private Optional<UserMain> findById(Long idUser){

        return iUserPreRegisterRepository.findById(idUser);

    }

    private Optional<UserMain> findUserByNumberAndTypeDocument(String type, String number){

        Specification<UserMain> spec = UserSpecifications.hasDocumentTypeAndNumber(type, number);
        return iUserPreRegisterRepository.findOne(spec);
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

    private void affiliateData(List<DataExcelDependentIndependentDTO> listDataExcelDependentIndependentDTO, Long idUser, String type){

        try {

            UserMain user = findById(idUser).orElseThrow( () -> new AffiliationError(Constant.USER_NOT_FOUND_IN_DATA_BASE));

            listDataExcelDependentIndependentDTO.forEach(data -> {

                //crea la clase AffiliationDependent y la llena con la informacion de data
                AffiliationDependent affiliationDependent =  convertDataAffiliationDependent(data, user, type);

                //Generar radicado
                String filedNumber = filedService.getNextFiledNumberAffiliation();
                affiliationDependent.setFiledNumber(filedNumber);

                affiliationDependent = dependentRepository.save(affiliationDependent);

                AffiliationDependentDTO dto = new AffiliationDependentDTO();
                DependentWorkerDTO dependentWorkerDTO =  new DependentWorkerDTO();

                dto.setIdentificationNumberEmployer(user.getIdentification());
                dto.setIdentificationTypeEmployer(user.getIdentificationType());

                BeanUtils.copyProperties(affiliationDependent, dto);
                BeanUtils.copyProperties(affiliationDependent, dependentWorkerDTO);
                dto.setWorker(dependentWorkerDTO);
                dto.setCoverageDate(affiliationDependent.getCoverageDate());

                saveAffiliate(dto, filedNumber);

            });

        }catch (Exception e){
            log.error(e.getMessage());
            throw new IllegalStateException(e);
        }

    }

    private void saveAffiliate(AffiliationDependentDTO dto, String filedNumber){

        Specification<Affiliate> specAffiliation = AffiliateSpecification.findByEmployer(dto.getIdentificationNumberEmployer());

        Affiliate affiliatesEmployer = affiliateRepository.findAll(specAffiliation)
                .stream()
                .filter(affiliate -> affiliate.getAffiliationType().contains(Constant.TYPE_AFFILLATE_EMPLOYER))
                .findFirst()
                .orElseThrow(() -> new AffiliationError("Se encontro informacion del empleador"));

        Affiliate newAffiliate = new Affiliate();

        if(dto.getPracticeEndDate() != null){
            newAffiliate.setRetirementDate(dto.getPracticeEndDate());
        }

        newAffiliate.setDocumentType(dto.getWorker().getIdentificationDocumentType());
        newAffiliate.setCompany(affiliatesEmployer.getCompany());
        newAffiliate.setNitCompany(affiliatesEmployer.getNitCompany());
        newAffiliate.setDocumentNumber(dto.getWorker().getIdentificationDocumentNumber());
        newAffiliate.setAffiliationType(Constant.TYPE_AFFILLATE_DEPENDENT);
        newAffiliate.setAffiliationDate(LocalDateTime.now());
        newAffiliate.setAffiliationStatus(Constant.AFFILIATION_STATUS_ACTIVE);
        newAffiliate.setAffiliationCancelled(false);
        newAffiliate.setStatusDocument(false);
        newAffiliate.setFiledNumber(filedNumber);
        newAffiliate.setIdPolicy(affiliatesEmployer.getIdPolicy());
        newAffiliate.setCoverageStartDate(dto.getCoverageDate());
        newAffiliate.setRisk(String.valueOf(dto.getRisk()));
        newAffiliate.setAffiliationType(Constant.TYPE_AFFILLATE_DEPENDENT);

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

    private String validArlOrAfpOrEps(String code, String codeKey, String nameKey, String url) {

        return  excelProcessingServiceData.findByPensionOrEpsOrArl(url).stream()
                .filter(map -> code.equals(map.get(codeKey).toString()))
                .map(map -> (String) map.get(nameKey))
                .findFirst()
                .orElse(null);
    }

    private List<ErrorFileExcelDTO> compareNumberDocumentsToDb(List<DataExcelDependentIndependentDTO> data){

        //Realiza una consulta a la bd, teniendo como argumento una lista con los numeros de documento,
        List<String> listDocumentAffiliationBD =  dependentRepository.findByIdentificationDocumentNumberIn(
                //Convierte la lista DataExcelDependentIndependentDTO, en una lista de strings para pasar la como parametro
                data.
                        stream().
                        map(DataExcelDependentIndependentDTO::getIdentificationDocumentNumber)
                        .toList());

        return data
                .stream()
                .filter(filter -> listDocumentAffiliationBD.contains(filter.getIdentificationDocumentNumber()))
                .map(document -> {

                    FieldsExcelLoadDependent filed = FieldsExcelLoadDependent.findByDescription("NÚMERO DOCUMENTO IDENTIFICACIÓN");

                    if (filed == null) {
                        return null;
                    }

                    ErrorFileExcelDTO errorFileExcelDTO = new ErrorFileExcelDTO();

                    errorFileExcelDTO.setColumn(String.valueOf(filed.getDescription()));
                    errorFileExcelDTO.setError("Validar información del campo Número documento identificación.");
                    errorFileExcelDTO.setIdRecord(String.valueOf(document.getIdRecord()));
                    errorFileExcelDTO.setLetterColumn(String.valueOf(filed.getLetter()));

                    return errorFileExcelDTO;
                }).toList();

    }

    private LocalDate converterDate(String date){
        return LocalDate.parse(date, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    private AffiliationDependent convertDataAffiliationDependent( DataExcelDependentIndependentDTO data, UserMain user, String type){

        AffiliationDependent affiliationDependent = new AffiliationDependent();

        BeanUtils.copyProperties(data, affiliationDependent);

        if(data.getIdBondingType() != null)
            affiliationDependent.setIdBondingType(Long.valueOf(data.getIdBondingType()));

        if(data.getCoverageDate() != null)
            affiliationDependent.setCoverageDate(converterDate(data.getCoverageDate()).plusMonths(1));

        if(data.getDateOfBirth() != null)
            affiliationDependent.setDateOfBirth(converterDate(data.getDateOfBirth()));

        if(data.getIdDepartment() != null)
            affiliationDependent.setIdDepartment(Long.valueOf(data.getIdDepartment()));

        if(data.getIdCity() != null)
            affiliationDependent.setIdCity(findMunicipalityById(data.getIdCity()).orElseThrow().getIdMunicipality());

        if(data.getIdOccupation() != null)
            affiliationDependent.setIdOccupation(Long.valueOf(data.getIdOccupation()));

        if(data.getIdDepartmentWorkCenter() != null)
            affiliationDependent.setIdDepartmentWorkCenter(Long.valueOf(data.getIdDepartmentWorkCenter()));

        if(data.getIdCityWorkCenter() != null)
            affiliationDependent.setIdCityWorkCenter(findMunicipalityById(data.getIdCityWorkCenter()).orElseThrow().getIdMunicipality());

        if(data.getIdWorkModality() != null)
            affiliationDependent.setIdWorkModality(Long.valueOf(data.getIdWorkModality()));

        if(data.getSalary() != null)
            affiliationDependent.setSalary(new BigDecimal(data.getSalary()));

        if(data.getTransportSupply() != null)
            affiliationDependent.setTransportSupply(Boolean.valueOf(data.getTransportSupply()));

        if(data.getStartDate() != null)
            affiliationDependent.setStartDate(converterDate(data.getStartDate()));

        if(data.getContractTotalValue() != null)
            affiliationDependent.setContractTotalValue(new BigDecimal(data.getContractTotalValue()));

        if(data.getEndDate() != null)
            affiliationDependent.setEndDate(converterDate(data.getEndDate()));

        if(data.getEndDate() != null && data.getContractTotalValue() != null && data.getStartDate() != null)
            affiliationDependent.setSalary(calculateSalaryMouth(data.getContractTotalValue(), data.getEndDate(), data.getStartDate()));


        if(data.getEconomicActivityCode() != null){
            affiliationDependent.setRisk(Integer.parseInt(findActivityEconomic(data.getEconomicActivityCode()).getClassRisk()));
        }

        if(data.getCodeActivityEmployer() != null || data.getCodeActivityContract() != null){
            affiliationDependent.setRisk(calculateRisk(data.getCodeActivityEmployer(), data.getCodeActivityContract()));
            affiliationDependent.setEconomicActivityCode(String.valueOf(calculateRisk(data.getCodeActivityEmployer(), data.getCodeActivityContract())));
        }

        if(data.getEconomicActivityCode() != null)
            affiliationDependent.setIdHeadquarter(findActivityEconomic(data.getEconomicActivityCode()).getId());

        if(data.getCodeActivityContract() != null)
            affiliationDependent.setIdHeadquarter(findActivityEconomic(data.getCodeActivityContract()).getId());

        if(data.getJourneyEstablished() != null)
            affiliationDependent.setJourneyEstablished(findNameWorkingDayByCode(Long.valueOf(data.getJourneyEstablished())));

        affiliationDependent.setIdentificationDocumentTypeSignatory(user.getIdentificationType());
        affiliationDependent.setIdentificationDocumentNumberSignatory(user.getIdentification());
        affiliationDependent.setFirstNameSignatory(user.getFirstName());
        affiliationDependent.setSecondNameSignatory(user.getSecondName());
        affiliationDependent.setSurnameSignatory(user.getSurname());
        affiliationDependent.setSecondSurnameSignatory(user.getSecondSurname());
        affiliationDependent.setAge(calculateAge(formatDate(data.getDateOfBirth())));
        affiliationDependent.setNationality(nacionalityName(data.getNationality()));
        affiliationDependent.setOccupationalRiskManager(Constant.CODE_ARL);
        affiliationDependent.setPriceRisk(riskFeeService.getFeeByRisk(String.valueOf(affiliationDependent.getRisk())));


        if(type.equals(Constant.TYPE_AFFILLATE_DEPENDENT)){
            affiliationDependent.setContractIbcValue(affiliationDependent.getSalary());
        }else if(affiliationDependent.getSalary() != null && affiliationDependent.getSalary().compareTo(BigDecimal.ONE) > 0){
            affiliationDependent.setContractIbcValue((affiliationDependent.getSalary().multiply(new BigDecimal("0.4"))));
        }

        return affiliationDependent;
    }

    private boolean validActivityEconomicDependent(String codeActivity, Affiliate affiliate){

        try{

            EconomicActivityDTO economicActivityWorker = findActivityEconomic(codeActivity);

            Object affiliation = findAffiliation(affiliate.getFiledNumber());
            List<Long> listActivity = new ArrayList<>();

            Long code = Long.valueOf(economicActivityWorker.getClassRisk().concat(economicActivityWorker.getCodeCIIU()).concat(economicActivityWorker.getAdditionalCode()));

            if(affiliation == null)
                throw new AffiliationError(ERROR_NOT_FIND_AFFILIATION);

            if(affiliation instanceof AffiliateMercantile affiliateMercantile){

                listActivity.add(affiliateMercantile.getActivityEconomicPrimary());
                listActivity.add(affiliateMercantile.getActivityEconomicSecondaryOne());
                listActivity.add(affiliateMercantile.getActivityEconomicSecondaryTwo());
                listActivity.add(affiliateMercantile.getActivityEconomicSecondaryThree());
                listActivity.add(affiliateMercantile.getActivityEconomicSecondaryFour());

                if(!listActivity.contains(code)){
                    throw new CodeCIIUShorterLength("");
                }

                return true;

            }

            if(affiliation instanceof Affiliation affiliationDomestic) {

                listActivity.add(Long.valueOf(affiliationDomestic.getCodeMainEconomicActivity()));
                listActivity.add(affiliationDomestic.getActivityEconomicSecondaryOne());
                listActivity.add(affiliationDomestic.getActivityEconomicSecondaryTwo());
                listActivity.add(affiliationDomestic.getActivityEconomicSecondaryThree());
                listActivity.add(affiliationDomestic.getActivityEconomicSecondaryFour());

                if (!listActivity.contains(code)) {
                    throw new CodeCIIUShorterLength("");
                }

                return true;
            }

            throw new AffiliationError(ERROR_NOT_FIND_AFFILIATION);

        }catch (CodeCIIUShorterLength exception){

            return false;
        }

    }

    private boolean validActivityEconomicIndependent(String codeActivity){

        try{

            return (List.of("4","5").contains(findActivityEconomic(codeActivity).getClassRisk()));

        }catch (CodeCIIUShorterLength exception){
            return false;
        }

    }

    private boolean validDepartments(String idDepartment, Affiliate affiliate){

        try{

            Long departmentId = Long.valueOf(idDepartment);

            Department department = findDepartmentById(departmentId).orElseThrow(() -> new CodeCIIUShorterLength(""));

            Object affiliation = findAffiliation(affiliate.getFiledNumber());
            List<Long> listIdsWorkCenter = new ArrayList<>();
            List<WorkCenter> listWorkCenters;

            if(affiliation == null)
                throw new AffiliationError(ERROR_NOT_FIND_AFFILIATION);

            if(affiliation instanceof AffiliateMercantile affiliateMercantile){

                listIdsWorkCenter.add(affiliateMercantile.getIdWorkCenter1());
                listIdsWorkCenter.add(affiliateMercantile.getIdWorkCenter2());
                listIdsWorkCenter.add(affiliateMercantile.getIdWorkCenter3());
                listIdsWorkCenter.add(affiliateMercantile.getIdWorkCenter4());
                listIdsWorkCenter.add(affiliateMercantile.getIdWorkCenter5());

                listWorkCenters = findWorkCenters(listIdsWorkCenter);

                List<String> departmentList = listWorkCenters.stream().map(WorkCenter::getWorkCenterDepartment).map(String::toUpperCase).toList();

                if(!departmentList.contains(department.getDepartmentName().toUpperCase())){
                    throw new CodeCIIUShorterLength("");
                }

                return true;

            }

            if(affiliation instanceof Affiliation affiliationDomestic) {

                listIdsWorkCenter.add(affiliationDomestic.getIdWorkCenter1());
                listIdsWorkCenter.add(affiliationDomestic.getIdWorkCenter2());
                listIdsWorkCenter.add(affiliationDomestic.getIdWorkCenter3());
                listIdsWorkCenter.add(affiliationDomestic.getIdWorkCenter4());

                listWorkCenters = findWorkCenters(listIdsWorkCenter);

                List<String> departmentList = listWorkCenters.stream().map(WorkCenter::getWorkCenterDepartment).map(String::toUpperCase).toList();

                if(!departmentList.contains(department.getDepartmentName().toUpperCase())){
                    throw new CodeCIIUShorterLength("");
                }
                return true;
            }

            throw new AffiliationError(ERROR_NOT_FIND_AFFILIATION);

        }catch (CodeCIIUShorterLength exception){

            return false;
        }

    }

    private boolean validCityMunicipality(String idCityMunicipality, Affiliate affiliate){

        try{

            Municipality municipality = findMunicipalityById(idCityMunicipality).orElseThrow(() -> new CodeCIIUShorterLength(""));

            Object affiliation = findAffiliation(affiliate.getFiledNumber());
            List<Long> listIdsWorkCenter = new ArrayList<>();
            List<WorkCenter> listWorkCenters;

            if(affiliation == null)
                throw new AffiliationError(ERROR_NOT_FIND_AFFILIATION);

            if(affiliation instanceof AffiliateMercantile affiliateMercantile){

                listIdsWorkCenter.add(affiliateMercantile.getIdWorkCenter1());
                listIdsWorkCenter.add(affiliateMercantile.getIdWorkCenter2());
                listIdsWorkCenter.add(affiliateMercantile.getIdWorkCenter3());
                listIdsWorkCenter.add(affiliateMercantile.getIdWorkCenter4());
                listIdsWorkCenter.add(affiliateMercantile.getIdWorkCenter5());

                listWorkCenters = findWorkCenters(listIdsWorkCenter);

                List<String> cityList = listWorkCenters.stream().map(WorkCenter::getWorkCenterCity).map(String::toUpperCase).toList();

                if(!cityList.contains(municipality.getMunicipalityName().toUpperCase())){
                    throw new CodeCIIUShorterLength("");
                }

                return true;

            }

            if(affiliation instanceof Affiliation affiliationDomestic) {

                listIdsWorkCenter.add(affiliationDomestic.getIdWorkCenter1());
                listIdsWorkCenter.add(affiliationDomestic.getIdWorkCenter2());
                listIdsWorkCenter.add(affiliationDomestic.getIdWorkCenter3());
                listIdsWorkCenter.add(affiliationDomestic.getIdWorkCenter4());

                listWorkCenters = findWorkCenters(listIdsWorkCenter);

                List<String> cityList = listWorkCenters.stream().map(WorkCenter::getWorkCenterCity).map(String::toUpperCase).toList();

                if(!cityList.contains(municipality.getMunicipalityName().toUpperCase())){
                    throw new CodeCIIUShorterLength("");
                }
                return true;
            }

            throw new AffiliationError(ERROR_NOT_FIND_AFFILIATION);

        }catch (CodeCIIUShorterLength exception){

            return false;
        }
    }

    private EconomicActivityDTO findActivityEconomic(String code){
        return iEconomicActivityService.getEconomicActivityByCode(code);
    }

    private Object findAffiliation(String filedNumber){

        Specification<AffiliateMercantile> specMercantile = AffiliateMercantileSpecification.findByFieldNumber(filedNumber);
        Specification<Affiliation> specAffiliation = AffiliationEmployerDomesticServiceIndependentSpecifications.hasFiledNumber(filedNumber);

        Optional<AffiliateMercantile> optionalAffiliation = affiliateMercantileRepository.findOne(specMercantile);
        Optional<Affiliation> optionalAffiliate =  domesticServiceIndependentRepository.findOne(specAffiliation);

        if(optionalAffiliation.isPresent())
            return optionalAffiliation.get();

        return optionalAffiliate.orElse(null);

    }

    private int calculateRisk(String codeOne, String codeTwo){

        int riskOne = -1;
        int riskTwo = -1;

        if(codeOne != null){
            riskOne = Integer.parseInt(findActivityEconomic(codeOne).getClassRisk());
        }

        if(codeTwo != null){
            riskTwo = Integer.parseInt(findActivityEconomic(codeTwo).getClassRisk());
        }

        if(riskOne == -1)
            return riskTwo;


        if(riskTwo == -1)
            return riskOne;

        return Math.max(riskOne, riskTwo);
    }

    private List<WorkCenter> findWorkCenters(List<Long> ids){

        return workCenterRepository.findByIdIn(ids);

    }

    private boolean validDepartment(String code){

        try{
            Long idDepartment = Long.valueOf(code);
            return findDepartmentById(idDepartment).isPresent();
        }catch (Exception e){
            return false;
        }
    }

    private boolean validMunicipality(String code){

        try{
            return findMunicipalityById(code).isPresent();
        }catch (Exception e){
            return false;
        }
    }

    private Optional<Department> findDepartmentById(Long id){
        return departmentRepository.findById(id);
    }

    private Optional<Municipality> findMunicipalityById(String id){
        return municipalityRepository.findByDivipolaCode(id);
    }

    private Integer calculateAge(LocalDate date){

        return Integer.parseInt(String.valueOf(ChronoUnit.YEARS.between(date, LocalDate.now())));
    }

    private String nacionalityName(String id){

        return id.equals("1") ? "Colombiano" : "Extranjero";
    }

    private String findNameWorkingDayByCode(Long code){

        WorkingDay workingDay = workingDayService.findByCode(code);

        if(workingDay != null)
            return workingDay.getNameWorking();

        return null;
    }

    private BigDecimal calculateSalaryMouth(String salary, String dateEndContract, String dateStartContract){

        try{

            LocalDate dateEnd = formatDate(dateEndContract);
            LocalDate dateStart = formatDate(dateStartContract);
            BigDecimal number = new BigDecimal(salary);

            if(dateEnd != null && dateStart != null){
                Period period = Period.between(dateStart, dateEnd);

                if(period.getMonths() >= 1)
                    return number.divide(new BigDecimal(period.getMonths()), RoundingMode.HALF_UP);

                return null;
            }

            return null;

        }catch (Exception e){
            return null;
        }

    }

    private Affiliate findAffiliateWithNumberUser(Long idUser){

        UserMain user = findById(idUser).orElseThrow(() -> new AffiliationError(Constant.USER_NOT_FOUND));
        Specification<Affiliate> specAffiliation = AffiliateSpecification.findByEmployer(user.getIdentification());
        return  affiliateRepository.findOne(specAffiliation).orElseThrow(() -> new AffiliationError(ERROR_NOT_FIND_AFFILIATION));

    }

}
