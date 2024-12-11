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

    /*
     * Certificado básico de afiliación trabajador independiente voluntario
     * Certificado básico de afiliación trabajador independiente ops
     * Certificado básico de afiliación trabajador independiente 723
     **/
    public CertificateReportRequestDTO transformIndependentWorkerAffiliationCertificateOpsAnd723(
            Certificate certificate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName("certificado basico afiliacion trabajador independiente voluntario, ops y 723");
        reportRequestDTO.setIdReport("24");

        Map<String, Object> parameters = new HashMap<>();

        if(Constant.TYPE_AFFILLATE_INDEPENDENT.equals(certificate.getVinculationType()) ||
                Constant.BONDING_TYPE_INDEPENDENT.equals(certificate.getVinculationType())) {
            parameters.put(Constant.CONTRACTOR_DOCUMENT_TYPE, Constant.NIT.toUpperCase());
            parameters.put(Constant.CONTRACTOR_DOCUMENT_NUMBER, certificate.getNitContrator());
        }

        if (Constant.TYPE_AFFILIATE_EMPLOYER_OPS.equals(certificate.getVinculationType())) {
            parameters.put(Constant.CONTRACTOR_DOCUMENT_TYPE, certificate.getTypeDocument());
            parameters.put(Constant.CONTRACTOR_DOCUMENT_NUMBER, certificate.getNumberDocument());
        }

        parameters.put(Constant.NIT, certificate.getNit());
        parameters.put(Constant.VINCULATION_TYPE, certificate.getVinculationType());
        parameters.put(Constant.COVERAGE_DATE, String.valueOf(certificate.getCoverageDate()));
        parameters.put(Constant.STATUS_FIELD, certificate.getStatus());
        parameters.put(Constant.CITY, certificate.getCity());
        parameters.put(Constant.EXPEDITION_DATE, certificate.getExpeditionDate());
        parameters.put(Constant.VALIDATOR_CODE, certificate.getValidatorCode());
        parameters.put(Constant.NAME_SIGNATURE_ARL, certificate.getNameSignatureARL());
        parameters.put(Constant.NAME_ARL_LABEL, certificate.getNameARL());
        parameters.put(Constant.RISK, certificate.getRisk());
        parameters.put(Constant.INIT_CONTRACT_DATE, String.valueOf(certificate.getInitContractDate()));
        parameters.put(Constant.NAME_CONTRACTOR, certificate.getCompany());

        String endContractDate = "Sin fecha";
        if(certificate.getEndContractDate() != null)
            endContractDate = certificate.getEndContractDate();

        parameters.put(Constant.END_CONTRACT_DATE, endContractDate);
        parameters.put(Constant.RETIREMENT_DATE, certificate.getRetirementDate());
        String identificationTypeName = getIdentificationTypeName(certificate.getTypeDocument());
        parameters.put(Constant.IDENTIFICATION, identificationTypeName + ". " + certificate.getNumberDocument());
        parameters.put(Constant.NAME, certificate.getName());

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

    /*
     * Certificado básicos de afiliaciones empleador servicio doméstico
     * Certificado básicos de afiliaciones empleador
     **/

    public CertificateReportRequestDTO transformToBasicAffiliationCertificateEmployerAndDomesticService(
            Certificate certificate,
            EconomicActivity economicActivity) {

        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName("certificado basico afiliacion empleador y servicio domestico");
        reportRequestDTO.setIdReport("23");

        Map<String, Object> parameters = new HashMap<>();

        if (Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC.equals(certificate.getVinculationType())) {
            parameters.put(Constant.ECONOMY_ACTIVITY, Constant.CODE_MAIN_ECONOMIC_ACTIVITY_DOMESTIC);
            parameters.put(Constant.NAME_ACTIVITY, economicActivity.getDescription());
            parameters.put(Constant.MEMBERSHIP_DATE, String.valueOf(certificate.getMembershipDate()));
            parameters.put(Constant.RISK, economicActivity.getClassRisk());
            String identificationTypeName = getIdentificationTypeName(certificate.getTypeDocument());
            parameters.put(Constant.DOCUMENT_IDENTIFIER, identificationTypeName + ". " + certificate.getNumberDocument());
            parameters.put(Constant.NAME, certificate.getName());
        }

        if(Constant.TYPE_AFFILIATE_EMPLOYER.equals(certificate.getVinculationType()) ||
                Constant.NAME_CONTRIBUTOR_TYPE_EMPLOYER.equals(certificate.getVinculationType())) {
            parameters.put(Constant.ECONOMY_ACTIVITY, String.valueOf(certificate.getCodeActivityEconomicPrimary()));
            parameters.put(Constant.NAME_ACTIVITY, certificate.getNameActivityEconomic());
            parameters.put(Constant.MEMBERSHIP_DATE, certificate.getExpeditionDate());
            parameters.put(Constant.RISK, certificate.getRisk());
            parameters.put(Constant.DOCUMENT_IDENTIFIER, "N.I.T. " + certificate.getNumberDocument());
            parameters.put(Constant.NAME, certificate.getCompany());

            String endContractDate = "Sin fecha";
            if (certificate.getEndContractDate() != null)
                endContractDate = certificate.getEndContractDate();

            parameters.put(Constant.INACTIVATION_DATE, endContractDate);
        }

        parameters.put(Constant.NIT, certificate.getNit());
        parameters.put(Constant.VINCULATION_TYPE, certificate.getVinculationType());
        parameters.put(Constant.COVERAGE_DATE, String.valueOf(certificate.getCoverageDate()));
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