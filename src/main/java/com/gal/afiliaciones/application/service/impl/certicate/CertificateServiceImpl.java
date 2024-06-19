package com.gal.afiliaciones.application.service.impl.certicate;

import com.gal.afiliaciones.application.service.CertificateService;
import com.gal.afiliaciones.application.service.CodeValidCertificationService;
import com.gal.afiliaciones.application.service.TrazabilityCertificateService;
import com.gal.afiliaciones.application.service.helper.CertificateServiceHelper;
import com.gal.afiliaciones.config.ex.certificate.CertificateNotFoundException;
import com.gal.afiliaciones.config.ex.validationpreregister.ErrorCodeValidationExpired;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.Affiliate.Certificate;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.CertificateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.certificate.CertificateReportRequestDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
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
    public Certificate createCertificate(Certificate certificate) {
        certificate.setValidatorCode(generateValidationCode(certificate.getNumberDocument(),certificate.getTypeDocument()));
        return certificateRepository.save(certificate);
    }



    @Override
    public List<Certificate> findByTypeDocumentAndNumberDocument(String typeDocument, String identification) {
        List<Certificate> certificates = certificateRepository.findByTypeDocumentAndNumberDocument(typeDocument, identification);
        if (certificates.isEmpty()) {
            throw new CertificateNotFoundException("No certificates found for typeDocument: " + typeDocument + " and identification: " + identification);
        }
        return certificates;
    }



    @Override
    public String generateReportCertificate(String documentNumber, String validatorCode) {

        Certificate certReponse=certificateRepository.findByNumberDocumentAndValidatorCode(documentNumber,validatorCode);
        if (certReponse == null) {
            throw new CertificateNotFoundException(Constant.AFFILATE_NOT_FOUND_CERTIFICATE);
        }
        CertificateReportRequestDTO certificateReport =certificateServiceHelper.transformToReportRequestStudend(certReponse);
        return genericWebClient.generateReportCertificate(certificateReport);
    }


    @Override
    public String getValidateCodeCerticate(String validationCode) {
        if (!StringUtils.hasText(validationCode)) {
            throw new CertificateNotFoundException(Constant.VALIDATION_CODE_INCORRECT);
        }

        Certificate certificate = certificateRepository.findByValidatorCode(validationCode );
        if (certificate == null) {
            throw new CertificateNotFoundException(Constant.VALIDATION_CODE_INCORRECT);
        }

        validDateCertificate(validationCode);

        CertificateReportRequestDTO certificateReport =certificateServiceHelper.transformToReportRequestStudend(certificate);
        String response = genericWebClient.generateReportCertificate(certificateReport);


        return generateTypeCertificate(certificate);
    }


    private String generateValidationCode(String  numberDocument, String typeDocument) {

        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber(typeDocument, numberDocument);
        User user = iUserPreRegisterRepository.findOne(spec).orElseThrow(() -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));
         return  codeValidCertificationService.consultCode(numberDocument,typeDocument);
    }


    public String generateTypeCertificate(Certificate certificate) {
        CertificateReportRequestDTO certificateReport;

        switch (certificate.getVinculationType()) {
            case Constant.TYPE_AFFILIATE_STUDENT:
                certificateReport = certificateServiceHelper.transformToReportRequestStudend(certificate);
                break;
            case  Constant.TYPE_NOT_AFFILLATE:
                certificateReport = certificateServiceHelper.transformToNoAffiliateCertificate(certificate);
                break;
            case Constant.TYPE_AFFILLATE_INDEPENDENT_WORKER:
                certificateReport = certificateServiceHelper.transformToIndependentWorkerCertificate(certificate);
                break;
            case Constant.TYPE_AFFILLATE_DEPENDENT_WORKER:
                certificateReport = certificateServiceHelper.transformToDependentWorkerCertificate(certificate);
                break;
            case "Empleador Servicio Doméstico":
                certificateReport = certificateServiceHelper.transformToDomesticEmployerCertificate(certificate);
                break;
            case Constant.TYPE_AFFILLATE_JUDICIAL_PROCESSES:
                certificateReport = certificateServiceHelper.transformToJudicialProcessesCertificate(certificate);
                break;
            default:
                throw new IllegalArgumentException("Tipo de vinculación no soportado: " + certificate.getVinculationType());
        }

        String response = genericWebClient.generateReportCertificate(certificateReport);
        return response;
    }
    private void validDateCertificate(String code){

        try {

            code = code.substring(2,10);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy");
            LocalDate localDate = LocalDate.parse(code, formatter);

            if(ChronoUnit.MONTHS.between(localDate, LocalDate.now()) >= 1){
                throw new ErrorCodeValidationExpired(Constant.ERROR_CODE_VALIDATION_EXPIRED);
            }

        }catch (ErrorCodeValidationExpired e){
            throw e;
        }catch (Exception ex){
            throw new IllegalStateException(Constant.ERROR_CALCULATE_TIME_EXPIRED_CERTIFICATION);
        }

    }

}


