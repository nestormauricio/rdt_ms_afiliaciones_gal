package com.gal.afiliaciones.application.service.impl.certicate;

import com.gal.afiliaciones.application.service.CertificateService;
import com.gal.afiliaciones.application.service.CodeValidCertificationService;
import com.gal.afiliaciones.application.service.TrazabilityCertificateService;
import com.gal.afiliaciones.application.service.helper.CertificateServiceHelper;
import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.Affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.Affiliate.Certificate;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.CertificateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.certificate.CertificateReportRequestDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Optional;

@Service
public class CertificateServiceImpl implements CertificateService {

    @Autowired
    private CertificateRepository certificateRepository;

    @Autowired
    private CodeValidCertificationService codeValidCertificationService;

    @Autowired
    private AffiliateRepository affiliateRepository;

    @Autowired
    private  GenericWebClient genericWebClient;

    @Autowired
    private TrazabilityCertificateService trazabilityService;

    @Autowired
    private CertificateServiceHelper certificateServiceHelper;

    @Autowired

    private  IUserPreRegisterRepository iUserPreRegisterRepository;

    @Override
    public Certificate createCertificate(String documentNumber, String documentType) {
        Affiliate affiliate = affiliateRepository.findByDocumentTypeAndDocumentNumber(documentType, documentNumber);

        if (affiliate == null) {
            throw new AffiliateNotFoundException("Affiliate not found with document type: "
                    + documentType + " and document number: " + documentNumber);
        }

        Certificate certificate = new Certificate();
        certificate.setAffiliateId(affiliate.getId());
        certificate.setDocumentType(affiliate.getDocumentType());
        certificate.setDocumentNumber(affiliate.getDocumentNumber());
        certificate.setIssueDate(LocalDate.now());
        //certificate.setValidationCode("2024010151239325");
      certificate.setValidationCode(generateValidationCode(affiliate.getDocumentNumber(), affiliate.getDocumentType()));


        return certificate;
    }

    @Override
    public Certificate validateCertificate(String validationCode, String documentNumber) {
        return null;
    }


    @Override
    public Optional<Certificate> searchCertificate(String documentNumber, String documentType) {
        if (documentNumber == null || documentType == null || documentNumber.isEmpty() || documentType.isEmpty()) {
            throw new IllegalArgumentException("Document number and document type must not be null or empty");
        }

        Optional<Certificate> optionalCertificate = certificateRepository.findByDocumentNumberAndDocumentType(documentNumber, documentType);

        if (!optionalCertificate.isPresent()) {
            throw new IllegalStateException("No certificate found for the provided document number and document type");
        }

        return optionalCertificate;
    }


    @Override
    public String generateReportCertificate(String documentNumber, String documentType) {
        Affiliate optionalAffiliate = affiliateRepository.findByDocumentTypeAndDocumentNumber(documentType, documentNumber);
        Certificate optionalCertificate = createCertificate(documentNumber, documentType);

        CertificateReportRequestDTO certificateReport =certificateServiceHelper.transformToReportRequest(optionalCertificate,optionalAffiliate);
       String response = genericWebClient.generateReportCertificate(certificateReport);
        return response;
    }



    public Certificate getValidateCode(String validationCode, String documentNumber) {
        if (!StringUtils.hasText(validationCode)) {
            throw new IllegalArgumentException("Validation code must not be null or empty");
        }
        if (!StringUtils.hasText(documentNumber)) {
            throw new IllegalArgumentException("Document number must not be null or empty");
        }

        Certificate certificate = certificateRepository.findByValidationCodeAndDocumentNumber(validationCode, documentNumber);
        if (certificate == null) {
            throw new AffiliateNotFoundException("No certificate found for the provided validation code and document number");
        }

        return certificate;
    }


    private String generateValidationCode(String  numberDocument, String typeDocument) {

        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber(typeDocument, numberDocument);
        User user = iUserPreRegisterRepository.findOne(spec).orElseThrow(() -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));
         return  codeValidCertificationService.consultCode(numberDocument,typeDocument);
    }

}


