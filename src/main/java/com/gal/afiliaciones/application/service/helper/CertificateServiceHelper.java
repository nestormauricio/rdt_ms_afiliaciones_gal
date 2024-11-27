package com.gal.afiliaciones.application.service.helper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.domain.model.affiliate.Certificate;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dto.IdentificationTypeDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.CertificateReportRequestDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@AllArgsConstructor
public class CertificateServiceHelper {

    private final GenericWebClient webClient;

    public CertificateReportRequestDTO transformToReportRequestStudent(Certificate certificate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();

        reportRequestDTO.setReportName(Constant.TYPE_AFFILIATE_STUDENT);
        reportRequestDTO.setIdReport("3");

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(Constant.CONSECUTIVE_DOCUMENT, certificate.getFiledNumber());
        parameters.put(Constant.NIT, certificate.getNit());
        parameters.put(Constant.VALIDATOR_CODE, certificate.getValidatorCode());
        parameters.put(Constant.TYPE_IDENTIFICATION, certificate.getTypeDocument());
        parameters.put(Constant.IDENTIFICATION, certificate.getNumberDocument());
        parameters.put(Constant.COMPANY, certificate.getCompany());
        parameters.put(Constant.NAME, certificate.getName());
        parameters.put(Constant.MEMBERSHIP_DATE, certificate.getExpeditionDate());
        parameters.put(Constant.COVERAGE_DATE, String.valueOf(certificate.getCoverageDate()));
        parameters.put(Constant.STATUS_FIELD, certificate.getStatus());
        parameters.put(Constant.RETIREMENT_DATE, certificate.getRetirementDate());
        parameters.put(Constant.VINCULATION_TYPE, certificate.getVinculationType());
        parameters.put(Constant.RISK, certificate.getRisk());
        parameters.put(Constant.CITY,certificate.getCity());
        parameters.put(Constant.EXPEDITION_DATE, String.valueOf(certificate.getExpeditionDate()));
        parameters.put(Constant.NAME_SIGNATURE_ARL, certificate.getNameSignatureARL());
        parameters.put(Constant.NAME_ARL_LABEL, certificate.getNameARL());

        reportRequestDTO.setParameters(parameters);

        return reportRequestDTO;
    }

    public CertificateReportRequestDTO transformToNoAffiliateCertificate(Certificate certificate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName(Constant.TYPE_NOT_AFFILLATE);
        reportRequestDTO.setIdReport(null);

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(Constant.NIT, certificate.getNit());
        parameters.put(Constant.VALIDATOR_CODE, certificate.getValidatorCode());
        parameters.put(Constant.IDENTIFICATION, certificate.getNumberDocument());
        parameters.put(Constant.CITY, certificate.getCity());
        parameters.put(Constant.EXPEDITION_DATE, String.valueOf(certificate.getExpeditionDate()));
        parameters.put(Constant.NAME_SIGNATURE_ARL, certificate.getNameSignatureARL());
        parameters.put(Constant.NAME_ARL_LABEL, certificate.getNameARL());

        reportRequestDTO.setParameters(parameters);
        return reportRequestDTO;
    }

    public CertificateReportRequestDTO transformToIndependentWorkerCertificate(Certificate certificate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName(Constant.TYPE_AFFILLATE_INDEPENDENT_WORKER);
        reportRequestDTO.setIdReport(null);

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(Constant.CONSECUTIVE_DOCUMENT, certificate.getFiledNumber());
        parameters.put(Constant.NIT, certificate.getNit());
        parameters.put(Constant.NAME, certificate.getName());
        String identificationTypeName = getIdentificationTypeName(certificate.getTypeDocument());
        parameters.put(Constant.IDENTIFICATION_TYPE_NAME,  identificationTypeName);
        parameters.put(Constant.IDENTIFICATION, certificate.getNumberDocument());
        parameters.put(Constant.NIT_CONTRACTOR, certificate.getNitContrator());
        parameters.put(Constant.NAME_CONTRACTOR, certificate.getCompany());
        parameters.put(Constant.TYPE_DOCUMENT_CONTRACTOR, Constant.NIT.toUpperCase());
        parameters.put(Constant.NUMBER_DOCUMENT_CONTRACTOR, certificate.getNitContrator());
        parameters.put(Constant.RETIREMENT_DATE, certificate.getRetirementDate());
        parameters.put(Constant.INIT_CONTRACT_DATE, String.valueOf(certificate.getInitContractDate()));
        parameters.put(Constant.COVERAGE_DATE, String.valueOf(certificate.getCoverageDate()));
        String endContractDate = "Sin fecha";
        if(certificate.getEndContractDate() != null)
            endContractDate = certificate.getEndContractDate();
        parameters.put(Constant.END_CONTRACT_DATE, endContractDate);
        parameters.put(Constant.STATUS_FIELD, certificate.getStatus());
        parameters.put(Constant.VINCULATION_TYPE, certificate.getVinculationType());
        parameters.put(Constant.POSITION, certificate.getPosition());
        parameters.put(Constant.RISK, certificate.getRisk());
        parameters.put(Constant.CITY, certificate.getCity());
        parameters.put(Constant.EXPEDITION_DATE, String.valueOf(certificate.getExpeditionDate()));
        parameters.put(Constant.VALIDATOR_CODE, certificate.getValidatorCode());
        parameters.put(Constant.NAME_SIGNATURE_ARL, certificate.getNameSignatureARL());
        parameters.put(Constant.NAME_ARL_LABEL, certificate.getNameARL());

        reportRequestDTO.setParameters(parameters);
        return reportRequestDTO;
    }

    public CertificateReportRequestDTO transformToDependentWorkerCertificate(Certificate certificate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName(Constant.TYPE_AFFILLATE_DEPENDENT_WORKER);
        reportRequestDTO.setIdReport(null);

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(Constant.CONSECUTIVE_DOCUMENT, certificate.getFiledNumber());
        parameters.put(Constant.NIT, certificate.getNit());
        parameters.put(Constant.VALIDATOR_CODE, certificate.getValidatorCode());
        parameters.put(Constant.TYPE_IDENTIFICATION, certificate.getTypeDocument());
        parameters.put(Constant.IDENTIFICATION,  certificate.getNumberDocument());
        parameters.put(Constant.COMPANY, certificate.getCompany());
        parameters.put(Constant.NIT_CONTRACTOR, certificate.getNitContrator());
        parameters.put(Constant.NAME, certificate.getName());
        parameters.put(Constant.MEMBERSHIP_DATE, String.valueOf(certificate.getInitContractDate()));
        parameters.put(Constant.COVERAGE_DATE, String.valueOf(certificate.getCoverageDate()));
        parameters.put(Constant.STATUS_FIELD, certificate.getStatus());
        parameters.put(Constant.RETIREMENT_DATE, certificate.getRetirementDate());
        parameters.put(Constant.VINCULATION_TYPE, certificate.getVinculationType());
        parameters.put(Constant.RISK, certificate.getRisk());
        parameters.put(Constant.POSITION, certificate.getPosition());
        parameters.put(Constant.CITY, certificate.getCity());
        parameters.put(Constant.EXPEDITION_DATE, String.valueOf(certificate.getExpeditionDate()));
        parameters.put(Constant.NAME_SIGNATURE_ARL, certificate.getNameSignatureARL());
        parameters.put(Constant.NAME_ARL_LABEL, certificate.getNameARL());

        reportRequestDTO.setParameters(parameters);
        return reportRequestDTO;
    }

    public CertificateReportRequestDTO transformToAffiliationsCertificate(Certificate certificate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName(Constant.TYPE_AFFILLATES);
        reportRequestDTO.setIdReport(null);

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(Constant.NIT, certificate.getNit());
        parameters.put(Constant.VALIDATOR_CODE, certificate.getValidatorCode());
        parameters.put(Constant.NAME_SIGNATURE_ARL, certificate.getNameSignatureARL());
        parameters.put(Constant.NAME_ARL_LABEL, certificate.getNameARL());

        reportRequestDTO.setParameters(parameters);
        return reportRequestDTO;
    }

    public CertificateReportRequestDTO transformToDomesticEmployerCertificate(Certificate certificate,
                                                                              EconomicActivity economicActivity) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName(Constant.CERTIFICATE_AFFILLATE_EMPLOYER_DOMESTIC);
        reportRequestDTO.setIdReport(null);

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(Constant.NIT, certificate.getNit());
        parameters.put(Constant.NAME, certificate.getName());
        String identificationTypeName = getIdentificationTypeName(certificate.getTypeDocument());
        parameters.put(Constant.TYPE_IDENTIFICATION_NAME,  identificationTypeName);
        parameters.put(Constant.IDENTIFICATION,  certificate.getNumberDocument());
        parameters.put(Constant.ECONOMY_ACTIVITY, Constant.CODE_MAIN_ECONOMIC_ACTIVITY_DOMESTIC);
        parameters.put(Constant.NAME_ACTIVITY, economicActivity.getDescription());
        parameters.put(Constant.MEMBERSHIP_DATE, String.valueOf(certificate.getMembershipDate()));
        parameters.put(Constant.VINCULATION_TYPE, certificate.getVinculationType());
        parameters.put(Constant.COVERAGE_DATE, String.valueOf(certificate.getCoverageDate()));
        parameters.put(Constant.RISK, economicActivity.getClassRisk());
        parameters.put(Constant.STATUS_FIELD, certificate.getStatus());
        parameters.put(Constant.CITY, certificate.getCity());
        parameters.put(Constant.EXPEDITION_DATE, certificate.getExpeditionDate());
        parameters.put(Constant.VALIDATOR_CODE, certificate.getValidatorCode());
        parameters.put(Constant.NAME_SIGNATURE_ARL, certificate.getNameSignatureARL());
        parameters.put(Constant.NAME_ARL_LABEL, certificate.getNameARL());

        reportRequestDTO.setParameters(parameters);
        return reportRequestDTO;
    }

    // Nueva función para "certificado afiliaciones procesos judiciales"
    public CertificateReportRequestDTO transformToJudicialProcessesCertificate(Certificate certificate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName(Constant.TYPE_AFFILLATE_JUDICIAL_PROCESSES);
        reportRequestDTO.setIdReport(null);

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(Constant.NIT, certificate.getNit());
        parameters.put(Constant.NAME, certificate.getName());
        parameters.put(Constant.IDENTIFICATION,  certificate.getNumberDocument());
        parameters.put(Constant.MEMBERSHIP_DATE, certificate.getExpeditionDate());
        parameters.put(Constant.INACTIVATION_DATE, certificate.getEndContractDate());
        parameters.put(Constant.CITY, certificate.getCity());
        parameters.put(Constant.EXPEDITION_DATE, certificate.getExpeditionDate());
        parameters.put(Constant.VALIDATOR_CODE, certificate.getValidatorCode());
        parameters.put(Constant.NAME_SIGNATURE_ARL, certificate.getNameSignatureARL());
        parameters.put(Constant.NAME_ARL_LABEL, certificate.getNameARL());

        reportRequestDTO.setParameters(parameters);
        return reportRequestDTO;
    }
    public CertificateReportRequestDTO transformToEmployerCertificate(Certificate certificate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName(Constant.TYPE_AFFILIATE_EMPLOYER);
        reportRequestDTO.setIdReport(null);

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(Constant.NIT, certificate.getNit());
        parameters.put(Constant.COMPANY, certificate.getCompany());
        parameters.put(Constant.ECONOMY_ACTIVITY, String.valueOf(certificate.getCodeActivityEconomicPrimary()));
        parameters.put(Constant.NAME_ACTIVITY, certificate.getNameActivityEconomic());
        parameters.put(Constant.MEMBERSHIP_DATE, certificate.getExpeditionDate());
        parameters.put(Constant.VINCULATION_TYPE, certificate.getVinculationType());
        parameters.put(Constant.COVERAGE_DATE, String.valueOf(certificate.getCoverageDate()));
        parameters.put(Constant.RISK, certificate.getRisk());
        parameters.put(Constant.STATUS_FIELD, certificate.getStatus());
        parameters.put(Constant.CITY, certificate.getCity());
        parameters.put(Constant.EXPEDITION_DATE, certificate.getExpeditionDate());
        parameters.put(Constant.VALIDATOR_CODE, certificate.getValidatorCode());
        parameters.put(Constant.NAME_SIGNATURE_ARL, certificate.getNameSignatureARL());
        parameters.put(Constant.NAME_ARL_LABEL, certificate.getNameARL());

        String endContractDate = "Sin fecha";
        if(certificate.getEndContractDate() != null)
            endContractDate = certificate.getEndContractDate();
        parameters.put(Constant.INACTIVATION_DATE, endContractDate);

        reportRequestDTO.setParameters(parameters);
        return reportRequestDTO;
    }

    public CertificateReportRequestDTO transformTEmployerOPSCertificate(Certificate certificate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName(Constant.TYPE_AFFILIATE_EMPLOYER_OPS);
        reportRequestDTO.setIdReport(null);


        Map<String, Object> parameters = new HashMap<>();
        parameters.put(Constant.NIT, certificate.getNit());
        parameters.put(Constant.NAME, certificate.getName());
        parameters.put(Constant.IDENTIFICATION,  certificate.getNumberDocument());
        parameters.put(Constant.COMPANY, certificate.getCompany());
        parameters.put(Constant.TYPE_IDENTIFICATION, certificate.getTypeDocument());
        parameters.put(Constant.IDENTIFICATION, certificate.getNumberDocument());
        parameters.put(Constant.RETIREMENT_DATE, certificate.getRetirementDate());
        parameters.put(Constant.INIT_CONTRACT_DATE, String.valueOf(certificate.getInitContractDate()));
        parameters.put(Constant.COVERAGE_DATE, String.valueOf(certificate.getCoverageDate()));
        parameters.put(Constant.END_CONTRACT_DATE, certificate.getEndContractDate());
        parameters.put(Constant.STATUS, certificate.getStatus());
        parameters.put(Constant.VINCULATION_TYPE, certificate.getVinculationType());
        parameters.put(Constant.POSITION, certificate.getPosition());
        parameters.put(Constant.RISK, certificate.getRisk());
        parameters.put(Constant.CITY, certificate.getCity());
        parameters.put(Constant.EXPEDITION_DATE, certificate.getExpeditionDate());
        parameters.put(Constant.VALIDATOR_CODE, certificate.getValidatorCode());
        parameters.put(Constant.NAME_SIGNATURE_ARL, certificate.getNameSignatureARL());
        parameters.put(Constant.NAME_ARL_LABEL, certificate.getNameARL());


        reportRequestDTO.setParameters(parameters);
        return reportRequestDTO;
    }

    public CertificateReportRequestDTO transformToOPSWorkerCertificate(Certificate certificate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName("certificado afiliaciones trabajador ops");
        reportRequestDTO.setIdReport(null);

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("nit", certificate.getNit());
        parameters.put("name", certificate.getName());
        parameters.put("identification", certificate.getNumberDocument());
        parameters.put("companyName", certificate.getCompany());
        parameters.put("typeDocument", certificate.getTypeDocument());
        parameters.put("numberDocument", certificate.getNumberDocument());
        parameters.put("retirementDate", certificate.getRetirementDate());
        parameters.put("initContractDate", String.valueOf(certificate.getInitContractDate()));
        parameters.put("coverageDate", String.valueOf(certificate.getCoverageDate()));
        parameters.put("endContractDate", certificate.getEndContractDate());
        parameters.put("status", certificate.getStatus());
        parameters.put("vinculationType", certificate.getVinculationType());
        parameters.put("position", certificate.getPosition());
        parameters.put("risk", certificate.getRisk());
        parameters.put("city", certificate.getCity());
        parameters.put("expeditionDate", String.valueOf(certificate.getExpeditionDate()));
        parameters.put("validatorCode", certificate.getValidatorCode());
        parameters.put("nameSignatureARL", certificate.getNameSignatureARL());
        parameters.put("nameARL", certificate.getNameARL());

        reportRequestDTO.setParameters(parameters);

        return reportRequestDTO;
    }

    public List<IdentificationTypeDTO> getAllIdentificationTypes(){
        BodyResponseConfig<List<IdentificationTypeDTO>> identificationTypesResponse = webClient.getAllIdentificationTypes();

        ObjectMapper mapper = new ObjectMapper();
        return mapper.convertValue(identificationTypesResponse.getData(),
                new TypeReference<List<IdentificationTypeDTO>>() {
                });
    }

    private String getIdentificationTypeName(String identificationType){
        String name = "";

        List<IdentificationTypeDTO> idTypes = getAllIdentificationTypes().stream().filter(i -> i.getIdType().equals(identificationType)).toList();
        if(!idTypes.isEmpty()) {
            String originalName = idTypes.get(0).getNameType();
            name = originalName.substring(0,1).toUpperCase() + originalName.substring(1).toLowerCase();
        }

        return name;
    }

}