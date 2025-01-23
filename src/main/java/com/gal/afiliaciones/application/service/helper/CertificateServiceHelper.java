package com.gal.afiliaciones.application.service.helper;

import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.domain.model.affiliate.Certificate;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dto.certificate.CertificateReportRequestDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Component
@AllArgsConstructor
public class CertificateServiceHelper {

    private final GenericWebClient webClient;
    private static final String FORMAT_DATE_DDMMYYYY = "dd/MM/yyyy";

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
        parameters.put(Constant.MEMBERSHIP_DATE, localDateToDateFormatter(certificate.getMembershipDate()));
        parameters.put(Constant.COVERAGE_DATE, localDateToDateFormatter(certificate.getInitContractDate()));
        parameters.put(Constant.STATUS_FIELD, certificate.getStatus());
        parameters.put(Constant.RETIREMENT_DATE,stringToDateFormatter(certificate.getRetirementDate()));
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
        parameters.put(Constant.COVERAGE_DATE, localDateToDateFormatter(certificate.getCoverageDate()));
        parameters.put(Constant.STATUS_FIELD, certificate.getStatus());
        parameters.put(Constant.CITY, certificate.getCity());
        parameters.put(Constant.EXPEDITION_DATE, certificate.getExpeditionDate());
        parameters.put(Constant.VALIDATOR_CODE, certificate.getValidatorCode());
        parameters.put(Constant.NAME_SIGNATURE_ARL, certificate.getNameSignatureARL());
        parameters.put(Constant.NAME_ARL_LABEL, certificate.getNameARL());
        parameters.put(Constant.RISK, certificate.getRisk());
        parameters.put(Constant.INIT_CONTRACT_DATE, localDateToDateFormatter(certificate.getInitContractDate()));
        parameters.put(Constant.NAME_CONTRACTOR, certificate.getCompany());
        parameters.put(Constant.CONSECUTIVE_DOCUMENT, certificate.getFiledNumber());

        if(certificate.getEndContractDate() == null)
            parameters.put(Constant.END_CONTRACT_DATE, "Sin fecha");
        else
            parameters.put(Constant.END_CONTRACT_DATE, stringToDateFormatter(certificate.getEndContractDate()));

        parameters.put(Constant.RETIREMENT_DATE, stringToDateFormatter(certificate.getRetirementDate()));
        parameters.put(Constant.IDENTIFICATION, certificate.getTypeDocument() + ". " + certificate.getNumberDocument());
        parameters.put(Constant.NAME, certificate.getName());

        reportRequestDTO.setParameters(parameters);
        return reportRequestDTO;
    }

    /*
     * Certificado básico de afiliación trabajador dependiente
     **/
    public CertificateReportRequestDTO transformToDependentWorkerCertificate(Certificate certificate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName("certificado basico afiliacion trabajador dependiente");
        reportRequestDTO.setIdReport("25");

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(Constant.NIT, certificate.getNit());
        parameters.put(Constant.COMPANY_NAME, certificate.getCompany());
        parameters.put(Constant.COMPANY_NIT, Constant.NIT.toUpperCase());
        parameters.put(Constant.COMPANY_NUMBER, certificate.getNitContrator());
        parameters.put(Constant.IDENTIFICATION,  certificate.getTypeDocument() + ". " + certificate.getNumberDocument());
        parameters.put(Constant.MEMBERSHIP_DATE, localDateToDateFormatter(certificate.getMembershipDate()));
        parameters.put(Constant.COVERAGE_DATE, localDateToDateFormatter(certificate.getInitContractDate()));
        parameters.put(Constant.RISK, certificate.getRisk());
        parameters.put(Constant.NAME, certificate.getName());
        parameters.put(Constant.STATUS_FIELD, certificate.getStatus());
        parameters.put(Constant.VINCULATION_TYPE, certificate.getVinculationType());
        parameters.put(Constant.RETIREMENT_DATE, stringToDateFormatter(certificate.getRetirementDate()));
        parameters.put(Constant.CITY, certificate.getCity());
        parameters.put(Constant.EXPEDITION_DATE, String.valueOf(certificate.getExpeditionDate()));
        parameters.put(Constant.VALIDATOR_CODE, certificate.getValidatorCode());
        parameters.put(Constant.NAME_SIGNATURE_ARL, certificate.getNameSignatureARL());
        parameters.put(Constant.NAME_ARL_LABEL, certificate.getNameARL());
        parameters.put(Constant.CONSECUTIVE_DOCUMENT, certificate.getFiledNumber());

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
            parameters.put(Constant.NAME_ACTIVITY, trimText(economicActivity.getDescription()));

            parameters.put(Constant.RISK, economicActivity.getClassRisk());
            parameters.put(Constant.DOCUMENT_IDENTIFIER, certificate.getTypeDocument() + ". " + certificate.getNumberDocument());
            parameters.put(Constant.NAME, certificate.getName());
        }

        if(Constant.TYPE_AFFILIATE_EMPLOYER.equals(certificate.getVinculationType()) ||
                Constant.NAME_CONTRIBUTOR_TYPE_EMPLOYER.equals(certificate.getVinculationType())) {
            parameters.put(Constant.ECONOMY_ACTIVITY, String.valueOf(certificate.getCodeActivityEconomicPrimary()));
            parameters.put(Constant.NAME_ACTIVITY, trimText(certificate.getNameActivityEconomic()));
            parameters.put(Constant.RISK, certificate.getRisk());
            parameters.put(Constant.DOCUMENT_IDENTIFIER, "N.I.T. " + certificate.getNitContrator());
            parameters.put(Constant.NAME, certificate.getCompany());
        }

        if (certificate.getEndContractDate() == null)
            parameters.put(Constant.INACTIVATION_DATE, "No registra");
        else
            parameters.put(Constant.INACTIVATION_DATE, stringToDateFormatter(certificate.getEndContractDate()));

        parameters.put(Constant.MEMBERSHIP_DATE, localDateToDateFormatter(certificate.getMembershipDate()));
        parameters.put(Constant.CONSECUTIVE_DOCUMENT, certificate.getFiledNumber());
        parameters.put(Constant.NIT, certificate.getNit());
        parameters.put(Constant.VINCULATION_TYPE, certificate.getVinculationType());
        parameters.put(Constant.COVERAGE_DATE, localDateToDateFormatter(certificate.getInitContractDate()));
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


    private String stringToDateFormatter(String originalDate) {
        if(originalDate.equals("Sin retiro"))
            return originalDate;
        
        LocalDate localDate = LocalDate.parse(originalDate);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(FORMAT_DATE_DDMMYYYY);

        return localDate.format(formatter);
    }

    private String localDateToDateFormatter(LocalDate originalDate) {
        if(originalDate == null)  return "";

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(FORMAT_DATE_DDMMYYYY);

        return originalDate.format(formatter);
    }

    //Se limita el nombre de la actividad economica si supera los 135 caracteres
    private static String trimText(String text) {
        if (text == null || text.length() <= 135) {
            return text;
        }

        return text.substring(0, 135) + "...";
    }
}