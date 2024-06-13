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

    public  CertificateReportRequestDTO transformToReportRequest(Certificate certificate, Affiliate affiliate) {
        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();

        reportRequestDTO.setReportName(Constant.TYPE_AFFILIATE_STUDENT);
        reportRequestDTO.setIdReport(null);

        Map<String, String> parameters = new LinkedHashMap<>();
        parameters.put("nit", "88977675");
        parameters.put("validatorCode", "2024010151239325");
        parameters.put("typeIdentification", affiliate.getDocumentType());
        parameters.put("identification", affiliate.getDocumentNumber());
        parameters.put("company", affiliate.getCompany());
        parameters.put("name", "XXXXXXX");
        parameters.put("membershipDate", String.valueOf(affiliate.getAffiliationDate()));
        parameters.put("coverageDate", String.valueOf(affiliate.getCoverageStartDate()));
        parameters.put("status",affiliate.getAffiliationStatus());
        parameters.put("retirementDate", "sin retiro");
        parameters.put("vinculationType",affiliate.getAffiliationType());
        parameters.put("risk", affiliate.getRisk());
        parameters.put("city", "XXXXX");
        parameters.put("expeditionDate", String.valueOf(certificate.getIssueDate()));
        parameters.put("nameSignatureARL", "XXXXX");
        parameters.put("nameARL", "XXXX");

        reportRequestDTO.setParameters(parameters);

        return reportRequestDTO;
    }
}
