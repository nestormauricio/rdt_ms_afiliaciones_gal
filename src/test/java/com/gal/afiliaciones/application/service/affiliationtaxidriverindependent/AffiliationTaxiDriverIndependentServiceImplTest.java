package com.gal.afiliaciones.application.service.affiliationtaxidriverindependent;

import com.gal.afiliaciones.application.service.affiliationtaxidriverindependent.impl.AffiliationTaxiDriverIndependentServiceImpl;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationIndependentTaxiDriverStep3DTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import java.math.BigDecimal;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.gal.afiliaciones.application.service.affiliate.AffiliateService;
import com.gal.afiliaciones.application.service.affiliate.MainOfficeService;
import com.gal.afiliaciones.application.service.affiliate.WorkCenterService;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IDataDocumentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentDAO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentCreateDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentPreLoadDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentUpdateDTO;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.anyLong;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AffiliationTaxiDriverIndependentServiceImplTest {

    @Mock
    private AffiliationTaxiDriverIndependentDAO dao;

    @Mock
    private AffiliateService affiliateService;

    @Mock
    private IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;

    @Mock
    private IDataDocumentRepository dataDocumentRepository;

    @Mock
    private AlfrescoService alfrescoService;

    @Mock
    private FiledService filedService;

    @Mock
    private MainOfficeService mainOfficeService;

    @Mock
    private WorkCenterService workCenterService;

    @InjectMocks
    private AffiliationTaxiDriverIndependentServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateAffiliationSuccess() {
        AffiliationTaxiDriverIndependentCreateDTO dto = new AffiliationTaxiDriverIndependentCreateDTO();
        dto.setIdentificationDocumentType("CC");
        dto.setIdentificationDocumentNumber("123456");

        UserMain userMain = new UserMain();  // Crea una instancia de UserMain para retornar

        when(dao.findPreloadedData(anyString(), anyString())).thenReturn(Collections.singletonList(userMain));

        service.createAffiliation(dto);

        verify(dao, times(1)).createAffiliation(any(Affiliation.class));
    }


    @Test
    void testCreateAffiliationUserNotFound() {
        AffiliationTaxiDriverIndependentCreateDTO dto = new AffiliationTaxiDriverIndependentCreateDTO();
        dto.setIdentificationDocumentType("CC");
        dto.setIdentificationDocumentNumber("123456");

        when(dao.findPreloadedData(anyString(), anyString())).thenReturn(Collections.emptyList());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> service.createAffiliation(dto));
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Usuario no encontrado para realizar la afiliación", exception.getReason());
    }

    @Test
    void testPreloadAffiliationDataSuccess() {
        String identificationType = "NI";
        String identification = "600123123";
        String independentType = "Taxista";
        String identificationTypeIndependent = "CC";
        String identificationIndependent = "123456";

        UserMain mockUserMain = new UserMain();  // Asegúrate de que este sea el tipo correcto
        when(dao.findPreloadedData(anyString(), anyString())).thenReturn(Collections.singletonList(mockUserMain));

        AffiliationTaxiDriverIndependentPreLoadDTO result = service.preloadAffiliationData(identificationType,
                identification, independentType, identificationTypeIndependent, identificationIndependent);

        assertNotNull(result);
        verify(dao, times(1)).findPreloadedData(anyString(), anyString());
    }


    @Test
    void testPreloadAffiliationDataUserNotPreRegistered() {
        String identificationType = "NI";
        String identification = "600111111";
        String independentType = "Taxista";
        String identificationTypeIndependent = "CC";
        String identificationIndependent = "123456";

        UserMain mockUserMain = new UserMain();
        mockUserMain.setStatusPreRegister(false); // Simulando que el usuario no está pre-registrado

        when(dao.findPreloadedData(anyString(), anyString())).thenReturn(Collections.singletonList(mockUserMain));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.preloadAffiliationData(identificationType, identification, independentType,
                        identificationTypeIndependent, identificationIndependent));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        assertEquals("El usuario no está pre-registrado para la afiliación como taxista independiente", exception.getReason());
    }


    @Test
    void testUpdateAffiliationSuccess() {
        AffiliationTaxiDriverIndependentUpdateDTO dto = new AffiliationTaxiDriverIndependentUpdateDTO();
        dto.setId(1L);

        Affiliation affiliation = new Affiliation();
        when(dao.findAffiliationById(anyLong())).thenReturn(Optional.of(affiliation));

        service.updateAffiliation(dto);

        verify(dao, times(1)).updateAffiliation(any(Affiliation.class));
    }

    @Test
    void testUpdateAffiliationNotFound() {
        AffiliationTaxiDriverIndependentUpdateDTO dto = new AffiliationTaxiDriverIndependentUpdateDTO();
        dto.setId(1L);

        when(dao.findAffiliationById(anyLong())).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> service.updateAffiliation(dto));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Afiliación no encontrada", exception.getReason());
    }



    @Test
    void testUploadDocumentsThrowsAffiliationError() throws Exception {
        AffiliationIndependentTaxiDriverStep3DTO dto = new AffiliationIndependentTaxiDriverStep3DTO();
        dto.setIdAffiliation(1L);
        dto.setRisk("1");
        dto.setOccupation("Test occupation");
        dto.setPrice(new BigDecimal(2000000));
        dto.setContractIbcValue(new BigDecimal(2000000).multiply(Constant.PERCENTAGE_40));

        MultipartFile mockFile = mock(MultipartFile.class);

        when(repositoryAffiliation.findById(dto.getIdAffiliation())).thenReturn(Optional.empty());

        assertThrows(AffiliationError.class, () -> {
            service.uploadDocuments(dto, Collections.singletonList(mockFile));
        });
    }

    @Test
    void testCalculateIBC() throws Exception {
        BigDecimal monthlyContractValue = new BigDecimal("3000000");

        // Usar la reflexión para acceder al método privado
        Method calculateIBCMethod = AffiliationTaxiDriverIndependentServiceImpl.class.getDeclaredMethod("calculateIBC", BigDecimal.class, String.class);
        calculateIBCMethod.setAccessible(true);

        BigDecimal result = (BigDecimal) calculateIBCMethod.invoke(service, monthlyContractValue, "Taxista");

        // Comparar el resultado esperado con el resultado real
        assertEquals(new BigDecimal("1200000.00"), result, "El valor calculado es incorrecto");
    }

    @Test
    void testCalculateIBCForServiceContract() throws Exception {
        BigDecimal monthlyContractValue = new BigDecimal("3000000");

        // Usar la reflexión para acceder al método privado
        Method calculateIBCMethod = AffiliationTaxiDriverIndependentServiceImpl.class.getDeclaredMethod("calculateIBC", BigDecimal.class, String.class);
        calculateIBCMethod.setAccessible(true);

        BigDecimal result = (BigDecimal) calculateIBCMethod.invoke(service, monthlyContractValue, "Contrato prestación de servicios");

        // La comparación correcta sin mensaje como primer parámetro
        assertEquals(new BigDecimal("1300000.00"), result, "El valor calculado es incorrecto"); // Ajustado al salario mínimo
    }


    @Test
    void testCalculateIBCForInvalidContractType() throws Exception {
        Method calculateIBCMethod = AffiliationTaxiDriverIndependentServiceImpl.class.getDeclaredMethod("calculateIBC", BigDecimal.class, String.class);
        calculateIBCMethod.setAccessible(true);

        assertThrows(IllegalArgumentException.class, () -> {
            calculateIBCMethod.invoke(service, new BigDecimal("3000000"), "InvalidType");
        });
    }

}
