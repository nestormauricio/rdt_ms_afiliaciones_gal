package com.gal.afiliaciones.application.service.impl.certicate;

import com.gal.afiliaciones.application.service.CertificateService;
import com.gal.afiliaciones.application.service.CodeValidCertificationService;
import com.gal.afiliaciones.application.service.helper.CertificateServiceHelper;
import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.config.ex.certificate.CertificateNotFoundException;
import com.gal.afiliaciones.config.ex.validationpreregister.ErrorCodeValidationExpired;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.Certificate;
import com.gal.afiliaciones.domain.model.Card;
import com.gal.afiliaciones.domain.model.QrDocument;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.domain.model.affiliate.FindAffiliateReqDTO;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.CertificateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.ICardRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IQrRepository;
import com.gal.afiliaciones.infrastructure.dto.certificate.CertificateReportRequestDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.QrDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CertificateServiceImpl implements CertificateService {

    private final CertificateRepository certificateRepository;
    private final CodeValidCertificationService codeValidCertificationService;
    private final AffiliateRepository affiliateRepository;
    private  final GenericWebClient genericWebClient;
    private final CertificateServiceHelper certificateServiceHelper;
    private final IQrRepository iQrRepository;
    private final ICardRepository iCardRepository;

    public String createAndGenerateCertificate(FindAffiliateReqDTO findAffiliateReqDTO) {
        Affiliate affiliate = affiliateRepository.findByIdAffiliateAndDocumentTypeAndDocumentNumberAndAffiliationType(
                findAffiliateReqDTO.getIdAffiliate(),
                findAffiliateReqDTO.getDocumentType(),
                findAffiliateReqDTO.getDocumentNumber(),
                findAffiliateReqDTO.getAffiliationType()
        ).orElseThrow(() -> new UserNotFoundInDataBase("Affiliate not found"));


        Certificate savedCertificate = createCertificate(affiliate);

     return generateReportCertificate(savedCertificate.getNumberDocument(),savedCertificate.getValidatorCode());
    }




    @Override
    public Certificate createCertificate(Affiliate affiliate) {

        Certificate certificate = new Certificate();
        certificate.setNumberDocument(affiliate.getDocumentNumber());

        certificate.setTypeDocument(affiliate.getDocumentType());
        certificate.setName(affiliate.getCompany());  // Assuming company is the name for the certificate
        certificate.setVinculationType(affiliate.getAffiliationType());
        certificate.setCompany(affiliate.getCompany());
        certificate.setNitContrator(affiliate.getNitCompany());
        certificate.setRisk(affiliate.getRisk());
        certificate.setRetirementDate(String.valueOf(affiliate.getRetirementDate()));
        certificate.setCoverageDate(affiliate.getCoverageStartDate());
        certificate.setStatus(affiliate.getAffiliationStatus());
        certificate.setValidatorCode(generateValidationCode(affiliate.getDocumentNumber(), affiliate.getDocumentType()));
        certificate.setExpeditionDate(String.valueOf(LocalDate.now()));
        certificate.setPosition(affiliate.getPosition());
        certificate.setInitContractDate(affiliate.getAffiliationDate());

        Certificate savedCertificate = certificateRepository.save(certificate);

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

        return  generateTypeCertificate(certReponse);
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

        CertificateReportRequestDTO certificateReport =certificateServiceHelper.transformToReportRequestStudent(certificate);
        String response = genericWebClient.generateReportCertificate(certificateReport);

        return generateTypeCertificate(certificate);
    }


    private String generateValidationCode(String numberDocument, String typeDocument) {
        String validationCode = codeValidCertificationService.consultCode(numberDocument, typeDocument);

        if (validationCode == null || validationCode.isEmpty()) {
            return "El usuario no está validado"; // Mensaje cuando el usuario no está validado
        }

        return validationCode;
    }


    private String generateTypeCertificate(Certificate certificate) {
        CertificateReportRequestDTO certificateReport;

        switch (certificate.getVinculationType()) {
            case Constant.TYPE_AFFILIATE_STUDENT:
                certificateReport = certificateServiceHelper.transformToReportRequestStudent(certificate);
                break;
            case Constant.TYPE_NOT_AFFILLATE:
                certificateReport = certificateServiceHelper.transformToNoAffiliateCertificate(certificate);
                break;
            case Constant.TYPE_AFFILLATE_DEPENDENT_WORKER:
                certificateReport = certificateServiceHelper.transformToDependentWorkerCertificate(certificate);
                break;
            case Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC:
                certificateReport = certificateServiceHelper.transformToDomesticEmployerCertificate(certificate);
                break;
            case Constant.TYPE_AFFILLATE_JUDICIAL_PROCESSES:
                certificateReport = certificateServiceHelper.transformToJudicialProcessesCertificate(certificate);
                break;
            case Constant.TYPE_AFFILIATE_EMPLOYER: // Nuevo caso para empleador
                certificateReport = certificateServiceHelper.transformToEmployerCertificate(certificate);
                break;
            case Constant.TYPE_AFFILIATE_INDEPENDENT_WORKER: // Nuevo caso para trabajador independiente
                certificateReport = certificateServiceHelper.transformToIndependentWorkerCertificate(certificate);
                break;
            default:
                throw new IllegalArgumentException("Tipo de vinculación no soportado: " + certificate.getVinculationType());
        }

        return genericWebClient.generateReportCertificate(certificateReport);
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

    @Override
    public QrDTO getValidateCodeQR(String idCode) {
        QrDocument qrDocument = iQrRepository.findById(UUID.fromString(idCode))
                .orElseThrow(() -> new CertificateNotFoundException("No existe en id de Qr"));
        QrDTO qrDTO = new QrDTO();

        if (qrDocument.getName().contains("carné") || qrDocument.getName().contains("carnet")) {
            Card card = iCardRepository.findByNumberDocumentWorker(qrDocument.getIdentificationNumber())
                    .orElseThrow(() -> new UserNotFoundInDataBase("No se encontro carnet"));
            Affiliate affiliate = affiliateRepository.findByDocumentNumber(qrDocument.getIdentificationNumber())
                    .orElseThrow(() -> new UserNotFoundInDataBase("No se encontro afilicacion"));

            qrDTO.setName(qrDocument.getName());
            qrDTO.setType("carnet");
            Map<String, String> data = new HashMap<>();
            data.put("fecha de emision", qrDocument.getIssueDate().toString());
            data.put("Nombre_empleado", card.getFullNameWorked());
            data.put("Tipo_Identificación", card.getTypeDocumentWorker());
            data.put("Número_documento", card.getNumberDocumentWorker());
            data.put("Fecha_afiliación", card.getDateAffiliation().toString());
            data.put("Fecha_inicio_cobertura", affiliate.getCoverageStartDate().toString());
            data.put("Estado_afiliación", affiliate.getAffiliationStatus());
            data.put("Tipo_vinculación", card.getTypeAffiliation());
            data.put("Cargo", "operador");
            data.put("clase_riesgo", affiliate.getRisk());
            data.put("Actividad económica", "telecomunicaciones");
            data.put("Nombre empresa", affiliate.getCompany());
            data.put("Tipo_documento_empleador", "NIT");
            data.put("Número_documento_empleador", affiliate.getNitCompany());
            data.put("Nombre_sede", affiliate.getCompany());
            data.put("Departamento sede", "Bogota");
            data.put("Ciudad-Municipio_sede", "Bogota");
            data.put("Dirección_completa_sede", card.getAddressARL());
            data.put("Telefono_cede", "##");

            qrDTO.setData(data);
        } else if (qrDocument.getName().contains("certificado")) {
            Certificate certificate = certificateRepository.findByValidatorCode(qrDocument.getIdentificationNumber());

            if (certificate == null && qrDocument.getName().contains("certificado no afiliado")) {
                qrDTO.setName(qrDocument.getName());
                qrDTO.setType("certificato");
                Map<String, String> data = new HashMap<>();
                data.put("cod_validacion", qrDocument.getIdentificationNumber());
                data.put("fecha_emision", qrDocument.getIssueDate().toString());
                data.put("nombre", qrDocument.getName());
                data.put("tipo_identificacion", "CC");
                data.put("numero_identificacion", certificate.getNumberDocument());
                data.put("nombre_empleador", certificate.getCompany());
                data.put("tipo_identificaion_empleador",certificate.getNitContrator());
                data.put("numero_identificacion_empleador", certificate.getNitContrator());
                qrDTO.setData(data);
            } else if (certificate == null) {
                throw new UserNotFoundInDataBase("No se encontro certificado");
            } else {
                qrDTO.setName(qrDocument.getName());
                qrDTO.setType("certificato");
                Map<String, String> data = new HashMap<>();
                data.put("cod_validacion", certificate.getValidatorCode());
                data.put("fecha_emision", qrDocument.getIssueDate().toString());
                data.put("nombre", certificate.getName());
                data.put("tipo_identificacion", certificate.getTypeDocument());
                data.put("numero_identificacion", certificate.getNumberDocument());
                data.put("nombre_empleador", certificate.getCompany());
                data.put("tipo_identificaion_empleador", "NIT");
                data.put("numero_identificacion_empleador", certificate.getNitContrator());
                qrDTO.setData(data);
            }
        }

        return qrDTO;
    }

}


