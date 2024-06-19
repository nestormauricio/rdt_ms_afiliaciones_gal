package com.gal.afiliaciones.application.service.helper;




import com.gal.afiliaciones.domain.model.Affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.Affiliate.Certificate;
import com.gal.afiliaciones.infrastructure.dto.certificate.CertificateReportRequestDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
@Component
public class CertificateServiceHelper {

    public  CertificateReportRequestDTO transformToReportRequestStudend(Certificate certificate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();

        reportRequestDTO.setReportName(Constant.TYPE_AFFILIATE_STUDENT);
        reportRequestDTO.setIdReport(null);

        Map<String, String> parameters = new LinkedHashMap<>();
        parameters.put("nit", certificate.getNit());
        parameters.put("validatorCode", certificate.getValidatorCode());
        parameters.put("typeIdentification", certificate.getTypeDocument());
        parameters.put("identification",certificate.getIdentification());
        parameters.put("company", certificate.getCompany());
        parameters.put("name", certificate.getName());
        parameters.put("membershipDate", String.valueOf("affiliate.getAffiliationDate()"));
        parameters.put("coverageDate", String.valueOf(certificate.getCoverageDate()));
        parameters.put("status",certificate.getStatus());
        parameters.put("retirementDate", "sin retiro");
        parameters.put("vinculationType",certificate.getVinculationType());
        parameters.put("risk", certificate.getRisk());
        parameters.put("city", "XXXXX");
        parameters.put("expeditionDate", String.valueOf(certificate.getExpeditionDate()));
        parameters.put("nameSignatureARL", "XXXXX");
        parameters.put("nameARL", "XXXX");

        reportRequestDTO.setParameters(parameters);

        return reportRequestDTO;
    }
    public CertificateReportRequestDTO transformToNoAffiliateCertificate(Certificate certificate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName(Constant.TYPE_NOT_AFFILLATE);
        reportRequestDTO.setIdReport(null);

        Map<String, String> parameters = new LinkedHashMap<>();
        parameters.put("nit", "88977675");
        parameters.put("validatorCode", certificate.getValidatorCode());
        parameters.put("identification", certificate.getIdentification());
        parameters.put("city", certificate.getCity());
        parameters.put("expeditionDate", String.valueOf(certificate.getExpeditionDate()));
        parameters.put("nameSignatureARL", certificate.getNameSignatureARL());
        parameters.put("nameARL", certificate.getNameARL());

        reportRequestDTO.setParameters(parameters);
        return reportRequestDTO;
    }

    public CertificateReportRequestDTO transformToIndependentWorkerCertificate(Certificate certificate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName(Constant.TYPE_AFFILLATE_INDEPENDENT_WORKER);
        reportRequestDTO.setIdReport(null);

        Map<String, String> parameters = new LinkedHashMap<>();
        parameters.put("nit", certificate.getNit());
        parameters.put("name", certificate.getName());
        parameters.put("identification", certificate.getIdentification());
        parameters.put("nitContrator", certificate.getNitContrator());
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

    public CertificateReportRequestDTO transformToDependentWorkerCertificate(Certificate certificate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName(Constant.TYPE_AFFILLATE_DEPENDENT_WORKER);
        reportRequestDTO.setIdReport(null);

        Map<String, String> parameters = new LinkedHashMap<>();
        parameters.put("nit", certificate.getNit());
        parameters.put("validatorCode", certificate.getValidatorCode());
        parameters.put("typeIdentification", certificate.getTypeDocument());
        parameters.put("identification", certificate.getIdentification());
        parameters.put("company", certificate.getCompany());
        parameters.put("nitCompany", certificate.getNitContrator());
        parameters.put("name", certificate.getName());
        parameters.put("membershipDate", String.valueOf(certificate.getInitContractDate()));
        parameters.put("coverageDate", String.valueOf(certificate.getCoverageDate()));
        parameters.put("status", certificate.getStatus());
        parameters.put("retirementDate", certificate.getRetirementDate());
        parameters.put("vinculationType", certificate.getVinculationType());
        parameters.put("risk", certificate.getRisk());
        parameters.put("position", certificate.getPosition());
        parameters.put("city", certificate.getCity());
        parameters.put("expeditionDate", String.valueOf(certificate.getExpeditionDate()));
        parameters.put("nameSignatureARL", certificate.getNameSignatureARL());
        parameters.put("nameARL", certificate.getNameARL());

        reportRequestDTO.setParameters(parameters);
        return reportRequestDTO;
    }

    public CertificateReportRequestDTO transformToAffiliationsCertificate(Certificate certificate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName(Constant.TYPE_AFFILLATES);
        reportRequestDTO.setIdReport(null);

        Map<String, String> parameters = new LinkedHashMap<>();
        parameters.put("nit", certificate.getNit());
        parameters.put("validatorCode", certificate.getValidatorCode());
        parameters.put("nameSignatureARL", certificate.getNameSignatureARL());
        parameters.put("nameARL", certificate.getNameARL());

        reportRequestDTO.setParameters(parameters);
        return reportRequestDTO;
    }
    // Nueva función para "certificado afiliaciones empleador servicio doméstico"
    public CertificateReportRequestDTO transformToDomesticEmployerCertificate(Certificate certificate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName(Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC);
        reportRequestDTO.setIdReport(null);

        Map<String, String> parameters = new LinkedHashMap<>();
        parameters.put("nit", certificate.getNit());
        parameters.put("name", certificate.getName());
        parameters.put("identification", certificate.getIdentification());
        parameters.put("economyActivity", "222233001");
        parameters.put("nameActivity", certificate.getCompany());
        parameters.put("membershipDate", certificate.getExpeditionDate());
        parameters.put("vinculationType",certificate.getVinculationType());
        parameters.put("coverageDate", String.valueOf(certificate.getCoverageDate()));
        parameters.put("risk", certificate.getRisk());
        parameters.put("status", certificate.getStatus());
        parameters.put("city", certificate.getCity());
        parameters.put("expeditionDate", certificate.getExpeditionDate());
        parameters.put("validatorCode", certificate.getValidatorCode());
        parameters.put("nameSignatureARL", certificate.getNameSignatureARL());
        parameters.put("nameARL", certificate.getNameARL());

        reportRequestDTO.setParameters(parameters);
        return reportRequestDTO;
    }

    // Nueva función para "certificado afiliaciones procesos judiciales"
    public CertificateReportRequestDTO transformToJudicialProcessesCertificate(Certificate certificate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();
        reportRequestDTO.setReportName(Constant.TYPE_AFFILLATE_JUDICIAL_PROCESSES);
        reportRequestDTO.setIdReport(null);

        Map<String, String> parameters = new LinkedHashMap<>();
        parameters.put("nit", certificate.getNit());
        parameters.put("name", certificate.getName());
        parameters.put("identification", certificate.getIdentification());
        parameters.put("membershipDate", certificate.getExpeditionDate());
        parameters.put("inactivationDate", certificate.getEndContractDate());
        parameters.put("city", certificate.getCity());
        parameters.put("expeditionDate", certificate.getExpeditionDate());
        parameters.put("validatorCode", certificate.getValidatorCode());
        parameters.put("nameSignatureARL", certificate.getNameSignatureARL());
        parameters.put("nameARL", certificate.getNameARL());

        reportRequestDTO.setParameters(parameters);
        return reportRequestDTO;
    }
}