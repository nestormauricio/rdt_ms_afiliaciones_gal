package com.gal.afiliaciones.application.service.impl.certicate;

import com.gal.afiliaciones.application.service.CertificateService;
import com.gal.afiliaciones.application.service.CodeValidCertificationService;
import com.gal.afiliaciones.application.service.TrazabilityCertificateService;
import com.gal.afiliaciones.application.service.helper.CertificateServiceHelper;
import com.gal.afiliaciones.config.ex.certificate.CertificateNotFoundException;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.Card;
import com.gal.afiliaciones.domain.model.QrDocument;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.Certificate;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.CertificateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.ICardRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IQrRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dto.certificate.QrDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class QrServiceTest {

    @Mock
    private IQrRepository iQrRepository;

    @Mock
    private ICardRepository iCardRepository;

    @Mock
    private AffiliateRepository affiliateRepository;

    @Mock
    private CertificateRepository certificateRepository;

    @InjectMocks
    private CertificateServiceImpl qrService;

    private QrDocument qrDocument;
    private Card card;
    private Affiliate affiliate;
    private Certificate certificate;

    @BeforeEach
    void setUp() {
        // Inicializar objetos de prueba
        qrDocument = new QrDocument();
        qrDocument.setId(UUID.randomUUID());
        qrDocument.setName("carné");
        qrDocument.setIdentificationNumber("12345");
        qrDocument.setIssueDate(LocalDateTime.now());

        card = new Card();
        card.setFullNameWorked("John Doe");
        card.setTypeDocumentWorker("CC");
        card.setNumberDocumentWorker("12345");
        card.setDateAffiliation(LocalDate.now());
        card.setAddressARL("Some Address");

        affiliate = new Affiliate();
        affiliate.setCompany("Some Company");
        affiliate.setNitCompany("98765");
        affiliate.setDocumentNumber("12345");
        affiliate.setCoverageStartDate(LocalDate.now());
        affiliate.setAffiliationStatus("Active");
        affiliate.setRisk("Low");

        certificate = new Certificate();
        certificate.setValidatorCode("54321");
        certificate.setName("Certificate Name");
        certificate.setTypeDocument("CC");
        certificate.setNumberDocument("12345");
        certificate.setCompany("Company");
        certificate.setNitContrator("98765");
    }

    @Test
    void testGetValidateCodeQRWithCarnet() {
        when(iQrRepository.findById(any(UUID.class))).thenReturn(Optional.of(qrDocument));
        when(iCardRepository.findByNumberDocumentWorker(anyString())).thenReturn(Optional.of(card));
        when(affiliateRepository.findByDocumentNumber(anyString())).thenReturn(Optional.of(affiliate));

        QrDTO qrDTO = qrService.getValidateCodeQR(qrDocument.getId().toString());

        assertNotNull(qrDTO);
        assertEquals("carnet", qrDTO.getType());
        assertEquals(qrDocument.getName(), qrDTO.getName());

        Map<String, String> data = qrDTO.getData();
        assertEquals(qrDocument.getIssueDate().toString(), data.get("fecha de emision"));
        assertEquals(card.getFullNameWorked(), data.get("Nombre_empleado"));
        assertEquals(card.getTypeDocumentWorker(), data.get("Tipo_Identificación"));
        assertEquals(card.getNumberDocumentWorker(), data.get("Número_documento"));
        assertEquals(card.getDateAffiliation().toString(), data.get("Fecha_afiliación"));
        assertEquals(affiliate.getCoverageStartDate().toString(), data.get("Fecha_inicio_cobertura"));
        assertEquals(affiliate.getAffiliationStatus(), data.get("Estado_afiliación"));
        assertEquals(card.getTypeAffiliation(), data.get("Tipo_vinculación"));
        assertEquals("operador", data.get("Cargo"));
        assertEquals(affiliate.getRisk(), data.get("clase_riesgo"));
        assertEquals("telecomunicaciones", data.get("Actividad económica"));
        assertEquals(affiliate.getCompany(), data.get("Nombre empresa"));
        assertEquals("NIT", data.get("Tipo_documento_empleador"));
        assertEquals(affiliate.getNitCompany(), data.get("Número_documento_empleador"));
        assertEquals(affiliate.getCompany(), data.get("Nombre_sede"));
        assertEquals("Bogota", data.get("Departamento sede"));
        assertEquals("Bogota", data.get("Ciudad-Municipio_sede"));
        assertEquals(card.getAddressARL(), data.get("Dirección_completa_sede"));
    }

    @Test
    void testGetValidateCodeQRWithCertificate() {
        qrDocument.setName("certificado");
        when(iQrRepository.findById(any(UUID.class))).thenReturn(Optional.of(qrDocument));
        when(certificateRepository.findByValidatorCode(anyString())).thenReturn(certificate);

        QrDTO qrDTO = qrService.getValidateCodeQR(qrDocument.getId().toString());

        assertNotNull(qrDTO);
        assertEquals("certificato", qrDTO.getType());
        assertEquals(qrDocument.getName(), qrDTO.getName());

        Map<String, String> data = qrDTO.getData();
        assertEquals(certificate.getValidatorCode(), data.get("cod_validacion"));
        assertEquals(qrDocument.getIssueDate().toString(), data.get("fecha_emision"));
        assertEquals(certificate.getName(), data.get("nombre"));
        assertEquals(certificate.getTypeDocument(), data.get("tipo_identificacion"));
        assertEquals(certificate.getNumberDocument(), data.get("numero_identificacion"));
        assertEquals(certificate.getCompany(), data.get("nombre_empleador"));
        assertEquals("NIT", data.get("tipo_identificaion_empleador"));
        assertEquals(certificate.getNitContrator(), data.get("numero_identificacion_empleador"));
    }

    @Test
    void testGetValidateCodeQRWithNonExistentQrDocument() {
        when(iQrRepository.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(CertificateNotFoundException.class, () -> {
            qrService.getValidateCodeQR(UUID.randomUUID().toString());
        });
    }

    @Test
    void testGetValidateCodeQRWithNonExistentCard() {
        when(iQrRepository.findById(any(UUID.class))).thenReturn(Optional.of(qrDocument));
        when(iCardRepository.findByNumberDocumentWorker(anyString())).thenReturn(Optional.empty());

        assertThrows(UserNotFoundInDataBase.class, () -> {
            qrService.getValidateCodeQR(qrDocument.getId().toString());
        });
    }

    @Test
    void testGetValidateCodeQRWithNonExistentAffiliate() {
        when(iQrRepository.findById(any(UUID.class))).thenReturn(Optional.of(qrDocument));
        when(iCardRepository.findByNumberDocumentWorker(anyString())).thenReturn(Optional.of(card));
        when(affiliateRepository.findByDocumentNumber(anyString())).thenReturn(Optional.empty());

        assertThrows(UserNotFoundInDataBase.class, () -> {
            qrService.getValidateCodeQR(qrDocument.getId().toString());
        });
    }
}