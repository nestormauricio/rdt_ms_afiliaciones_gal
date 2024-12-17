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
import com.gal.afiliaciones.infrastructure.dto.bulkloadingdependentindependent.DataExcelDependentDTO;
import com.gal.afiliaciones.infrastructure.dto.bulkloadingdependentindependent.DataExcelIndependentDTO;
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
import java.util.Objects;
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
    public ResponseServiceDTO dataFileWithNumber(MultipartFile file, String type, String documentNumber, String typeDocument, Long idOfficial) {

        Specification<Affiliate> specAffiliation = AffiliateSpecification.findByIdentificationTypeAndNumber(type,documentNumber);
        Optional<Affiliate> affiliateOptional =  affiliateRepository.findOne(specAffiliation);

        Affiliate affiliate;

        if(affiliateOptional.isEmpty()){

            specAffiliation = AffiliateSpecification.findByNit(documentNumber);
            affiliateOptional = affiliateRepository.findOne(specAffiliation);

        }

        if(affiliateOptional.isEmpty())
            throw  new AffiliationError(ERROR_NOT_FIND_AFFILIATION);

        affiliate = affiliateOptional.get();

        Specification<AffiliateMercantile> specAffiliationMercantile = AffiliateMercantileSpecification.findByFieldNumber(affiliate.getFiledNumber());
        Optional<AffiliateMercantile> optionalAffiliateMercantile = affiliateMercantileRepository.findOne(specAffiliationMercantile);

        Optional<UserMain> optionalUser;
        Long idUser = null;

        if(optionalAffiliateMercantile.isPresent() && optionalAffiliateMercantile.get().getStageManagement().equals(Constant.ACCEPT_AFFILIATION)){

            optionalUser = findUserByNumberAndTypeDocument(optionalAffiliateMercantile.get().getTypeDocumentPersonResponsible(), optionalAffiliateMercantile.get().getNumberDocumentPersonResponsible());

            if(optionalUser.isPresent())
                idUser = optionalUser.get().getId();
        }

        if(idUser != null)
            return validGeneral(file, type, idOfficial, affiliate);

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

        Specification<Affiliate> specAffiliation = AffiliateSpecification.findByIdentificationTypeAndNumber(type,number);
        Optional<Affiliate> affiliateOptional =  affiliateRepository.findOne(specAffiliation);

        Affiliate affiliate;

        if(affiliateOptional.isEmpty()){

            specAffiliation = AffiliateSpecification.findByNit(number);
            affiliateOptional = affiliateRepository.findOne(specAffiliation);

        }

        if(affiliateOptional.isEmpty())
            throw  new AffiliationError(ERROR_NOT_FIND_AFFILIATION);

        affiliate = affiliateOptional.get();

        Specification<AffiliateMercantile> specMercantile = AffiliateMercantileSpecification.findByFieldNumber(affiliate.getFiledNumber());
        Optional<AffiliateMercantile> optionalAffiliation = affiliateMercantileRepository.findOne(specMercantile);

        if(optionalAffiliation.isPresent()){

            AffiliateMercantile affiliateMercantile = optionalAffiliation.get();

            if(affiliateMercantile.getStageManagement().equals(Constant.ACCEPT_AFFILIATION)){
                return affiliateMercantile.getBusinessName();
            }

            throw new AffiliationError(Constant.ERROR_AFFILIATION);
        }

        throw new AffiliationError(Constant.AFFILIATE_NOT_FOUND);
    }

    private ResponseServiceDTO validGeneral(MultipartFile file, String type, Long idUser, Affiliate affiliate){

        try {

            List<ErrorFileExcelDTO> listErrors =  new ArrayList<>();
            List<Map<String, Object>> listDataMap;
            List<DataExcelDependentDTO> listDataExcelDependentDTO;
            List<DataExcelIndependentDTO> listDataExcelIndependentDTO;

            if(type.equals(Constant.TYPE_AFFILLATE_INDEPENDENT)){

                listDataMap = excelProcessingServiceData.converterExcelToMap(file,FieldsExcelLoadIndependent.getDescripcion());
                listDataExcelIndependentDTO = excelProcessingServiceData.converterMapToClass(listDataMap, DataExcelIndependentDTO.class);
                listDataExcelIndependentDTO.forEach(independent -> listErrors.addAll(validStructDataIndependent(independent, affiliate)));
                listErrors.addAll(findDuplicateNumberIdentification(null, listDataExcelIndependentDTO));
                listErrors.addAll(compareNumberDocumentsToDb(null, listDataExcelIndependentDTO));

                if(listErrors.isEmpty())
                    affiliateData(null, listDataExcelIndependentDTO, type, affiliate);

            }else{

                listDataMap = excelProcessingServiceData.converterExcelToMap(file,FieldsExcelLoadDependent.getDescripcion());
                listDataExcelDependentDTO = excelProcessingServiceData.converterMapToClass(listDataMap, DataExcelDependentDTO.class);
                listDataExcelDependentDTO.forEach(dependent -> listErrors.addAll(validStructDataDependent(dependent, affiliate)));
                listErrors.addAll(findDuplicateNumberIdentification(listDataExcelDependentDTO, null));
                listErrors.addAll(compareNumberDocumentsToDb(listDataExcelDependentDTO, null));

                if(listErrors.isEmpty())
                    affiliateData(listDataExcelDependentDTO, null, type, affiliate);

            }

            ResponseServiceDTO responseServiceDTO =  new ResponseServiceDTO();
            ExportDocumentsDTO  document = null;


            if(!listErrors.isEmpty()){
                document = excelProcessingServiceData.createDocumentExcelErrors(listErrors);
                document.setNombre(file.getOriginalFilename());
            }

            boolean state = false;
            long recordError = listErrors.stream().map(ErrorFileExcelDTO::getIdRecord).distinct().count();

            if(document == null) {

                state = true;
                ExportDocumentsDTO exportDocumentsDTO = new ExportDocumentsDTO();
                exportDocumentsDTO.setNombre(file.getOriginalFilename());
                document = exportDocumentsDTO;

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

    private List<ErrorFileExcelDTO> validStructDataDependent( DataExcelDependentDTO dependent , Affiliate affiliate){

        List<ErrorFileExcelDTO> listErrors =  new ArrayList<>();
        String idRecord = (String.valueOf(dependent.getIdRecord()));

        dependent.setHealthPromotingEntity(validArlOrAfpOrEps(dependent.getHealthPromotingEntity(), "codeEPS", "nameEPS", "health/allEPS"));
        dependent.setPensionFundAdministrator(validArlOrAfpOrEps(dependent.getPensionFundAdministrator(), "codeAfp", "nameAfp", "WS_Parametrica_AFP/fondoPensiones"));

        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getIdBondingType()) && List.of("1", "2").contains(dependent.getIdBondingType())) ? null :  "A"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getCoverageDate()) &&  validDateStartCoverage(dependent.getCoverageDate(), LocalDate.now().minusDays(31))) ? null :  "B"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getIdentificationDocumentType()) && validTypeNumberIdentification(dependent.getIdentificationDocumentType())) ? null :  "C"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getIdentificationDocumentNumber()) && validNumberIdentification(dependent.getIdentificationDocumentNumber(), dependent.getIdentificationDocumentType())) ? null :  "D"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getFirstName()) && validName(dependent.getFirstName(), 50)) ? null :  "E"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (validOptional(dependent.getSecondName(), 50)) ? null :  "F"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getSurname())  && validName(dependent.getSurname(), 50)) ? null :  "G"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (validOptional(dependent.getSecondSurname(), 50)) ? null :  "H"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getDateOfBirth()) && validDateBirtDate(dependent.getDateOfBirth(), dependent.getIdentificationDocumentType())) ? null :  "I"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getGender()) && List.of("F", "M", "T", "N", "O").contains(dependent.getGender())) ? null :  "J"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (!(dependent.getGender().equals("O") && isRequested(dependent.getOtherGender()))) ? null :  "K"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getNationality()) && List.of("1", "2").contains(dependent.getNationality())) ? null :  "L"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getHealthPromotingEntity())) ? null :  "M"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getPensionFundAdministrator())) ? null :  "N"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getOccupationalRiskManager()) && (validArlOrAfpOrEps(dependent.getOccupationalRiskManager(), "codeARL", "codeARL", "occupationriskadministrator/findAll") != null)) ? null :  "O"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getIdDepartment()) && validDepartment(dependent.getIdDepartment())) ? null :  "P"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getIdCity()) &&  validMunicipality(dependent.getIdCity())) ? null :  "Q"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getAddress())) ? null :  "R"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getPhone1()) && dependent.getPhone1().length() == 10 && validNumberPhone(dependent.getPhone1().substring(0, 3))) ? null :  "S"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getIdWorkModality()) && List.of("0", "1", "2", "3").contains(dependent.getIdWorkModality())) ? null :  "T"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getSalary()) && validSalary(dependent.getSalary())) ? null :  "U"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getIdOccupation())) ? null :  "V"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getEndDate())) ? null :  "W"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getEconomicActivityCode()) && validActivityEconomicDependent(dependent.getEconomicActivityCode(), affiliate)) ? null :  "X"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getIdDepartmentWorkCenter()) && validDepartments(dependent.getIdDepartmentWorkCenter(), affiliate)) ? null :  "Y"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getIdCityWorkCenter()) && validCityMunicipality(dependent.getIdCityWorkCenter(), affiliate)) ? null :  "Z"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getEmployerDocumentTypeCodeContractor()) && validEmployer(dependent.getEmployerDocumentNumber())) ? null :  "AA"));
        listErrors.add(
                errorDependent(
                        idRecord,
                        (isRequested(dependent.getEmployerDocumentNumber())) ? null :  "AB"));

        return listErrors.stream().filter(Objects::nonNull).toList();
    }

    private List<ErrorFileExcelDTO> validStructDataIndependent(DataExcelIndependentDTO independent, Affiliate affiliate){

        List<ErrorFileExcelDTO> listError =  new ArrayList<>();
        String idRecord = (String.valueOf(independent.getIdRecord()));

        independent.setHealthPromotingEntity(validArlOrAfpOrEps(independent.getHealthPromotingEntity(), "codeEPS", "nameEPS", "health/allEPS"));
        independent.setPensionFundAdministrator(validArlOrAfpOrEps(independent.getPensionFundAdministrator(), "codeAfp", "nameAfp", "WS_Parametrica_AFP/fondoPensiones"));


        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getIdBondingType()) && independent.getIdBondingType().equals("1")) ? null : "A"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getCoverageDate()) && validDateStartCoverage(independent.getCoverageDate(), LocalDate.now().minusDays(31))) ? null : "B"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getIdentificationDocumentType()) && validTypeNumberIdentification(independent.getIdentificationDocumentType())) ? null : "C"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getIdentificationDocumentNumber()) && validNumberIdentification(independent.getIdentificationDocumentNumber(), independent.getIdentificationDocumentType())) ? null : "D"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getFirstName()) && validName(independent.getFirstName(), 50)) ? null : "E"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (validOptional(independent.getSecondName(), 50)) ? null : "F"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getSurname()) && validName(independent.getSurname(), 100)) ? null : "G"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (validOptional(independent.getSecondSurname(), 100)) ? null : "H"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getDateOfBirth()) && validDateBirtDate(independent.getDateOfBirth(), independent.getIdentificationDocumentType())) ? null : "I"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getGender()) && List.of("F", "M", "T", "N", "O").contains(independent.getGender())) ? null : "J"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (!(independent.getGender().equals("O") && isRequested(independent.getOtherGender()))) ? null : "K"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getNationality())&& List.of("1", "1.0", "2").contains(independent.getNationality())) ? null : "L"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getHealthPromotingEntity())) ? null : "M"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getPensionFundAdministrator())) ? null : "N"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getIdDepartment()) && validDepartment(independent.getIdDepartment())) ? null : "O"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getIdCity()) && validMunicipality(independent.getIdCity())) ? null : "P"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getAddress())) ? null : "Q"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getPhone1()) && independent.getPhone1().length() == 10 && validNumberPhone(independent.getPhone1().substring(0, 3))) ? null : "R"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getEmail()) && validEmail(independent.getEmail())) ? null : "S"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getIdOccupation())) ? null : "T"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getContractQuality())) ? null : "U"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getContractType())) ? null : "V"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getTransportSupply())) ? null : "X"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getStartDate())) ? null : "Y"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getEndDate())) ? null : "Z"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getJourneyEstablished())) ? null : "AA"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getContractTotalValue())) ? null : "AB"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getCodeActivityContract())) ? null : "AC"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getCodeActivityEmployer()) &&  validActivityEconomicIndependent(independent.getCodeActivityEmployer())) ? null : "AD"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getIdDepartmentWorkCenter()) && validDepartments(independent.getIdDepartmentWorkCenter(), affiliate)) ? null : "AE"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getIdCityWorkCenter()) && validCityMunicipality(independent.getIdCityWorkCenter(), affiliate)) ? null : "AF"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getAddressWorkCenter())) ? null : "AG"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getEmployerDocumentTypeCodeContractor()) && validEmployer(independent.getEmployerDocumentNumber())) ? null : "AH"));

        listError.add(
                errorIndependent(
                        idRecord,
                        (isRequested(independent.getEmployerDocumentNumber())) ? null : "AI"));


        return listError.stream().filter(Objects::nonNull).toList();
    }

    private ErrorFileExcelDTO errorDependent(String id, String letter){

        if(letter == null)
            return null;

        ErrorFileExcelDTO errorFileExcelDTO = new ErrorFileExcelDTO();
        FieldsExcelLoadDependent filedDependent = FieldsExcelLoadDependent.findByLetter(letter);

        if(filedDependent == null)
            return null;

       errorFileExcelDTO.setColumn(filedDependent.getDescription());
       errorFileExcelDTO.setLetterColumn(filedDependent.getLetter());
       errorFileExcelDTO.setError(filedDependent.getError());
       errorFileExcelDTO.setIdRecord(String.valueOf(id));

       return errorFileExcelDTO;

    }

    private ErrorFileExcelDTO errorIndependent(String id, String letter){

        if(letter == null)
            return null;

        ErrorFileExcelDTO errorFileExcelDTO = new ErrorFileExcelDTO();
        FieldsExcelLoadIndependent filedIndependent = FieldsExcelLoadIndependent.findByLetter(letter);

        if(filedIndependent == null)
            return null;

        errorFileExcelDTO.setColumn(filedIndependent.getDescription());
        errorFileExcelDTO.setLetterColumn(filedIndependent.getLetter());
        errorFileExcelDTO.setError(filedIndependent.getError());
        errorFileExcelDTO.setIdRecord(String.valueOf(id));

        return errorFileExcelDTO;

    }

    private boolean validDataUserMain(Long idUser){

        UserMain user = findById(idUser).orElse(null);
        return user == null;
    }

    private boolean isRequested(String data){
        return (data != null && !data.isEmpty());
    }

    private boolean validOptional(String data, int size){

        if(isRequested(data)){
            return validName(data, size);
        }

        return true;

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

    private List<ErrorFileExcelDTO> findDuplicateNumberIdentification(List<DataExcelDependentDTO> dataDependent, List<DataExcelIndependentDTO> dataIndependent){


        if(dataDependent != null) {

            return excelProcessingServiceData.findDataDuplicate(dataDependent, DataExcelDependentDTO::getIdentificationDocumentNumber, DataExcelDependentDTO::getIdRecord)
                    .stream()
                    .map(id -> dataDependent
                                .stream()
                                .filter(recordData -> recordData.getIdRecord().equals(id))
                                .findFirst()
                                .orElse(null) != null ? errorDependent(String.valueOf(id), "D") : null
                    )
                    .toList();
        }

        return excelProcessingServiceData.findDataDuplicate(dataIndependent, DataExcelIndependentDTO::getIdentificationDocumentNumber, DataExcelIndependentDTO::getIdRecord)
                .stream()
                .map(id -> dataIndependent
                            .stream()
                            .filter(recordData -> recordData.getIdRecord().equals(id))
                            .findFirst()
                            .orElse(null) != null ? errorIndependent(String.valueOf(id), "D") : null
                )
                .toList();


    }

    private void affiliateData(List<DataExcelDependentDTO> dataDependent, List<DataExcelIndependentDTO> dataIndependent, String type, Affiliate affiliate){

        try {

            UserMain user = findUserByNumberAndTypeDocument(affiliate.getDocumentType(), affiliate.getDocumentNumber()).orElseThrow( () -> new AffiliationError(Constant.USER_NOT_FOUND_IN_DATA_BASE));

           if(type.equals(Constant.TYPE_AFFILLATE_DEPENDENT)){
               dataDependent.forEach(data -> {

                   //crea la clase AffiliationDependent y la llena con la informacion de data
                   AffiliationDependent affiliationDependent =  convertDataAffiliationDependent(data, user);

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

                   saveAffiliate(dto, filedNumber, data.getIdBondingType());

               });
           }

            if(type.equals(Constant.TYPE_AFFILLATE_INDEPENDENT)){

                dataIndependent.forEach(data -> {

                    //crea la clase AffiliationDependent y la llena con la informacion de data
                    AffiliationDependent affiliationDependent =  convertDataAffiliationIndependent(data, user);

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

                    saveAffiliate(dto, filedNumber, data.getIdBondingType());

                });

            }



        }catch (Exception e){
            log.error(e.getMessage());
            throw new IllegalStateException(e);
        }

    }

    private void saveAffiliate(AffiliationDependentDTO dto, String filedNumber, String subType){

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
        newAffiliate.setAffiliationSubType(findSubType(subType));
        newAffiliate.setNoveltyType(Constant.NOVELTY_TYPE_AFFILIATION);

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

    private List<ErrorFileExcelDTO> compareNumberDocumentsToDb(List<DataExcelDependentDTO> dataDependent, List<DataExcelIndependentDTO> dataIndependent){

        if(dataDependent != null){

            //Realiza una consulta a la bd, teniendo como argumento una lista con los numeros de documento
            List<String> listDocumentAffiliationBD =  dependentRepository.findByIdentificationDocumentNumberIn(dataDependent.stream().map(DataExcelDependentDTO::getIdentificationDocumentNumber).toList());
            return dataDependent
                    .stream()
                    .filter(filter -> listDocumentAffiliationBD.contains(filter.getIdentificationDocumentNumber()))
                    .map(document ->  errorDependent(String.valueOf(document.getIdRecord()), "D")).toList();

        }

        //Realiza una consulta a la bd, teniendo como argumento una lista con los numeros de documento
        List<String> listDocumentAffiliationBD =  dependentRepository.findByIdentificationDocumentNumberIn(dataIndependent.stream().map(DataExcelIndependentDTO::getIdentificationDocumentNumber).toList());
        return dataIndependent
                .stream()
                .filter(filter -> listDocumentAffiliationBD.contains(filter.getIdentificationDocumentNumber()))
                .map(document ->  errorDependent(String.valueOf(document.getIdRecord()), "D")).toList();

    }

    private LocalDate converterDate(String date){
        return LocalDate.parse(date, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    private AffiliationDependent convertDataAffiliationDependent( DataExcelDependentDTO data, UserMain user){

        AffiliationDependent affiliationDependent = new AffiliationDependent();

        BeanUtils.copyProperties(data, affiliationDependent);

        affiliationDependent.setIdBondingType(Long.valueOf(data.getIdBondingType()));
        affiliationDependent.setCoverageDate(converterDate(data.getCoverageDate()).plusMonths(1));
        affiliationDependent.setDateOfBirth(converterDate(data.getDateOfBirth()));
        affiliationDependent.setIdDepartment(Long.valueOf(data.getIdDepartment()));
        affiliationDependent.setIdCity(findMunicipalityById(data.getIdCity()).orElseThrow().getIdMunicipality());
        affiliationDependent.setIdOccupation(Long.valueOf(data.getIdOccupation()));
        affiliationDependent.setIdDepartmentWorkCenter(Long.valueOf(data.getIdDepartmentWorkCenter()));
        affiliationDependent.setIdCityWorkCenter(findMunicipalityById(data.getIdCityWorkCenter()).orElseThrow().getIdMunicipality());
        affiliationDependent.setIdWorkModality(Long.valueOf(data.getIdWorkModality()));
        affiliationDependent.setSalary(new BigDecimal(data.getSalary()));
        affiliationDependent.setEndDate(converterDate(data.getEndDate()));
        affiliationDependent.setRisk(Integer.parseInt(findActivityEconomic(data.getEconomicActivityCode()).getClassRisk()));
        affiliationDependent.setIdHeadquarter(findActivityEconomic(data.getEconomicActivityCode()).getId());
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
        affiliationDependent.setContractIbcValue(affiliationDependent.getSalary());

        return affiliationDependent;
    }

    private AffiliationDependent convertDataAffiliationIndependent( DataExcelIndependentDTO data, UserMain user){

        AffiliationDependent affiliationDependent = new AffiliationDependent();

        BeanUtils.copyProperties(data, affiliationDependent);

        affiliationDependent.setIdBondingType(Long.valueOf(data.getIdBondingType()));
        affiliationDependent.setCoverageDate(converterDate(data.getCoverageDate()).plusMonths(1));
        affiliationDependent.setDateOfBirth(converterDate(data.getDateOfBirth()));
        affiliationDependent.setIdDepartment(Long.valueOf(data.getIdDepartment()));
        affiliationDependent.setIdCity(findMunicipalityById(data.getIdCity()).orElseThrow().getIdMunicipality());
        affiliationDependent.setIdOccupation(Long.valueOf(data.getIdOccupation()));
        affiliationDependent.setIdDepartmentWorkCenter(Long.valueOf(data.getIdDepartmentWorkCenter()));
        affiliationDependent.setIdCityWorkCenter(findMunicipalityById(data.getIdCityWorkCenter()).orElseThrow().getIdMunicipality());
        affiliationDependent.setTransportSupply(Boolean.valueOf(data.getTransportSupply()));
        affiliationDependent.setStartDate(converterDate(data.getStartDate()));
        affiliationDependent.setContractTotalValue(new BigDecimal(data.getContractTotalValue()));
        affiliationDependent.setEndDate(converterDate(data.getEndDate()));
        affiliationDependent.setSalary(calculateSalaryMouth(data.getContractTotalValue(), data.getEndDate(), data.getStartDate()));
        affiliationDependent.setRisk(calculateRisk(data.getCodeActivityEmployer(), data.getCodeActivityContract()));
        affiliationDependent.setEconomicActivityCode(String.valueOf(calculateRisk(data.getCodeActivityEmployer(), data.getCodeActivityContract())));
        affiliationDependent.setIdHeadquarter(findActivityEconomic(data.getCodeActivityContract()).getId());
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

        if(affiliationDependent.getSalary().compareTo(BigDecimal.ONE) > 0){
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

                if(!listActivity.contains(economicActivityWorker.getId())){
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

    private String findSubType(String number){

        return switch (number){
            case "1" -> Constant.BONDING_TYPE_DEPENDENT;
            case "2" -> Constant.BONDING_TYPE_STUDENT;
            case "3" -> Constant.BONDING_TYPE_APPRENTICE;
            case "4" -> Constant.BONDING_TYPE_INDEPENDENT;
            default -> "";
        };

    }

    private boolean validEmployer(String number){

        Specification<Affiliate> specAffiliation = AffiliateSpecification.findByNit(number);
        Optional<Affiliate> optionalAffiliate = affiliateRepository.findOne(specAffiliation);

        if(optionalAffiliate.isEmpty())
            return false;

        Affiliate affiliate = optionalAffiliate.get();

        Object optionalAffiliation = findAffiliation(affiliate.getFiledNumber());

        return affiliate.getAffiliationStatus().equals(Constant.AFFILIATION_STATUS_ACTIVE) &&
                       ((optionalAffiliation instanceof AffiliateMercantile affiliateMercantile && affiliateMercantile.getStageManagement().equals(Constant.ACCEPT_AFFILIATION)) ||
                        (optionalAffiliation instanceof Affiliation         affiliation         &&         affiliation.getStageManagement().equals(Constant.ACCEPT_AFFILIATION)));

    }

}
