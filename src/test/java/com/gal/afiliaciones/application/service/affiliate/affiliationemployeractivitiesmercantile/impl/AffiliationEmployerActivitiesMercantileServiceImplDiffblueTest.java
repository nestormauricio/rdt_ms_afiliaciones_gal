package com.gal.afiliaciones.application.service.affiliate.affiliationemployeractivitiesmercantile.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gal.afiliaciones.application.service.IUserRegisterService;
import com.gal.afiliaciones.application.service.RolesUserService;
import com.gal.afiliaciones.application.service.affiliate.ScheduleInterviewWebService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.alfresco.ErrorFindDocumentsAlfresco;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.DataDocumentAffiliate;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationCancellationTimerRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IDataDocumentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.DateInterviewWebDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.AffiliateMercantileDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.DataBasicCompanyDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.DataContactCompanyDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.DataLegalRepresentativeDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.DocumentsDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.StateAffiliation;
import com.gal.afiliaciones.infrastructure.dto.wsconfecamaras.RecordResponseDTO;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

@ContextConfiguration(classes = {AffiliationEmployerActivitiesMercantileServiceImpl.class})
@ExtendWith(SpringExtension.class)
@DisabledInAotMode
class AffiliationEmployerActivitiesMercantileServiceImplDiffblueTest {
    @MockBean
    private IAffiliationCancellationTimerRepository iAffiliationCancellationTimerRepository;

    @MockBean
    private RolesUserService rolesUserService;

    @MockBean
    private ScheduleInterviewWebService scheduleInterviewWebService;

    @MockBean
    private SendEmails sendEmails;

    @MockBean
    private AffiliateMercantileRepository affiliateMercantileRepository;

    @MockBean
    private AffiliateRepository affiliateRepository;

    @Autowired
    private AffiliationEmployerActivitiesMercantileServiceImpl affiliationEmployerActivitiesMercantileServiceImpl;

    @MockBean
    private AlfrescoService alfrescoService;

    @MockBean
    private CollectProperties collectProperties;

    @MockBean
    private IAffiliationEmployerDomesticServiceIndependentRepository iAffiliationEmployerDomesticServiceIndependentRepository;

    @MockBean
    private IDataDocumentRepository iDataDocumentRepository;

    @MockBean
    private IUserPreRegisterRepository iUserPreRegisterRepository;

    @MockBean
    private IUserRegisterService iUserRegisterService;

    @MockBean
    private WebClient webClient;

    @MockBean
    private FiledService filedService;

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#validationsStepOne(String, String, String)}
     */
    @Test
    void testValidationsStepOne() {
        // Arrange, Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.validationsStepOne("42", "Type Document", "Dv"));
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.validationsStepOne("42", "TI", "Dv"));
        assertThrows(IllegalArgumentException.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.validationsStepOne(null, "Type Document", "Dv"));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#validationsStepOne(String, String, String)}
     */
    @Test
    void testValidationsStepOne2() {
        // Arrange
        when(iUserRegisterService.calculateModulo11DV(Mockito.<String>any())).thenReturn(1);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.validationsStepOne("42", "NI", "Dv"));
        verify(iUserRegisterService).calculateModulo11DV(eq("42"));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#validationsStepOne(String, String, String)}
     */
    @Test
    void testValidationsStepOne3() {
        // Arrange
        WebClient.ResponseSpec responseSpec = mock(WebClient.ResponseSpec.class);
        Flux<RecordResponseDTO> fromIterableResult = Flux.fromIterable(new ArrayList<>());
        when(responseSpec.bodyToFlux(Mockito.<Class<RecordResponseDTO>>any())).thenReturn(fromIterableResult);
        WebClient.RequestBodySpec requestBodySpec = mock(WebClient.RequestBodySpec.class);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        WebClient.RequestHeadersUriSpec<WebClient.RequestBodySpec> requestHeadersUriSpec = mock(
                WebClient.RequestHeadersUriSpec.class);
        when(requestHeadersUriSpec.uri(Mockito.<String>any(), isA(Object[].class))).thenReturn(requestBodySpec);
        Mockito.<WebClient.RequestHeadersUriSpec<?>>when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(collectProperties.getUrlTransversal()).thenReturn("https://example.org/example");
        when(iUserRegisterService.isEmployerPersonJuridica(anyLong())).thenReturn(true);
        when(iUserRegisterService.calculateModulo11DV(Mockito.<String>any())).thenReturn(1);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.validationsStepOne("42", "NI", "1"));
        verify(iUserRegisterService).calculateModulo11DV(eq("42"));
        verify(iUserRegisterService).isEmployerPersonJuridica(eq(42L));
        verify(collectProperties).getUrlTransversal();
        verify(webClient).get();
        verify(requestBodySpec).retrieve();
        verify(responseSpec).bodyToFlux(isA(Class.class));
        verify(requestHeadersUriSpec).uri(eq("https://example.org/examplews_confecamaras?nit=42&dv=1"),
                isA(Object[].class));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#validationsStepOne(String, String, String)}
     */
    @Test
    void testValidationsStepOne4() {
        // Arrange
        WebClient.ResponseSpec responseSpec = mock(WebClient.ResponseSpec.class);
        when(responseSpec.bodyToFlux(Mockito.<Class<RecordResponseDTO>>any()))
                .thenThrow(new AffiliationError("Not all who wander are lost"));
        WebClient.RequestBodySpec requestBodySpec = mock(WebClient.RequestBodySpec.class);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        WebClient.RequestHeadersUriSpec<WebClient.RequestBodySpec> requestHeadersUriSpec = mock(
                WebClient.RequestHeadersUriSpec.class);
        when(requestHeadersUriSpec.uri(Mockito.<String>any(), isA(Object[].class))).thenReturn(requestBodySpec);
        Mockito.<WebClient.RequestHeadersUriSpec<?>>when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(collectProperties.getUrlTransversal()).thenReturn("https://example.org/example");
        when(iUserRegisterService.isEmployerPersonJuridica(anyLong())).thenReturn(true);
        when(iUserRegisterService.calculateModulo11DV(Mockito.<String>any())).thenReturn(1);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.validationsStepOne("42", "NI", "1"));
        verify(iUserRegisterService).calculateModulo11DV(eq("42"));
        verify(iUserRegisterService).isEmployerPersonJuridica(eq(42L));
        verify(collectProperties).getUrlTransversal();
        verify(webClient).get();
        verify(requestBodySpec).retrieve();
        verify(responseSpec).bodyToFlux(isA(Class.class));
        verify(requestHeadersUriSpec).uri(eq("https://example.org/examplews_confecamaras?nit=42&dv=1"),
                isA(Object[].class));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#validationsStepOne(String, String, String)}
     */
    @Test
    void testValidationsStepOne5() {
        // Arrange
        WebClient.ResponseSpec responseSpec = mock(WebClient.ResponseSpec.class);
        when(responseSpec.bodyToFlux(Mockito.<Class<RecordResponseDTO>>any()))
                .thenThrow(new ErrorFindDocumentsAlfresco("Not all who wander are lost"));
        WebClient.RequestBodySpec requestBodySpec = mock(WebClient.RequestBodySpec.class);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        WebClient.RequestHeadersUriSpec<WebClient.RequestBodySpec> requestHeadersUriSpec = mock(
                WebClient.RequestHeadersUriSpec.class);
        when(requestHeadersUriSpec.uri(Mockito.<String>any(), isA(Object[].class))).thenReturn(requestBodySpec);
        Mockito.<WebClient.RequestHeadersUriSpec<?>>when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(collectProperties.getUrlTransversal()).thenReturn("https://example.org/example");
        when(iUserRegisterService.isEmployerPersonJuridica(anyLong())).thenReturn(true);
        when(iUserRegisterService.calculateModulo11DV(Mockito.<String>any())).thenReturn(1);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.validationsStepOne("42", "NI", "1"));
        verify(iUserRegisterService).calculateModulo11DV(eq("42"));
        verify(iUserRegisterService).isEmployerPersonJuridica(eq(42L));
        verify(collectProperties).getUrlTransversal();
        verify(webClient).get();
        verify(requestBodySpec).retrieve();
        verify(responseSpec).bodyToFlux(isA(Class.class));
        verify(requestHeadersUriSpec).uri(eq("https://example.org/examplews_confecamaras?nit=42&dv=1"),
                isA(Object[].class));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#validationsStepOne(String, String, String)}
     */
    @Test
    void testValidationsStepOne6() {
        // Arrange
        ArrayList<RecordResponseDTO> it = new ArrayList<>();
        it.add(new RecordResponseDTO());
        Flux<RecordResponseDTO> fromIterableResult = Flux.fromIterable(it);
        WebClient.ResponseSpec responseSpec = mock(WebClient.ResponseSpec.class);
        when(responseSpec.bodyToFlux(Mockito.<Class<RecordResponseDTO>>any())).thenReturn(fromIterableResult);
        WebClient.RequestBodySpec requestBodySpec = mock(WebClient.RequestBodySpec.class);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        WebClient.RequestHeadersUriSpec<WebClient.RequestBodySpec> requestHeadersUriSpec = mock(
                WebClient.RequestHeadersUriSpec.class);
        when(requestHeadersUriSpec.uri(Mockito.<String>any(), isA(Object[].class))).thenReturn(requestBodySpec);
        Mockito.<WebClient.RequestHeadersUriSpec<?>>when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(collectProperties.getUrlTransversal()).thenReturn("https://example.org/example");
        when(iUserRegisterService.isEmployerPersonJuridica(anyLong())).thenReturn(true);
        when(iUserRegisterService.calculateModulo11DV(Mockito.<String>any())).thenReturn(1);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.validationsStepOne("42", "NI", "1"));
        verify(iUserRegisterService).calculateModulo11DV(eq("42"));
        verify(iUserRegisterService).isEmployerPersonJuridica(eq(42L));
        verify(collectProperties).getUrlTransversal();
        verify(webClient).get();
        verify(requestBodySpec).retrieve();
        verify(responseSpec).bodyToFlux(isA(Class.class));
        verify(requestHeadersUriSpec).uri(eq("https://example.org/examplews_confecamaras?nit=42&dv=1"),
                isA(Object[].class));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stepOne(DataBasicCompanyDTO)}
     */
    @Test
    void testStepOne() {
        // Arrange, Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.stepOne(new DataBasicCompanyDTO()));
        assertThrows(AffiliationError.class, () -> affiliationEmployerActivitiesMercantileServiceImpl.stepOne(null));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stepOne(DataBasicCompanyDTO)}
     */
    @Test
    void testStepOne2() {
        // Arrange
        AddressDTO addressDTO = AddressDTO.builder()
                .idCardinalPoint2(1L)
                .idCardinalPointMainStreet(1L)
                .idCity(1L)
                .idDepartment(1L)
                .idHorizontalProperty1(1L)
                .idHorizontalProperty2(1L)
                .idHorizontalProperty3(1L)
                .idHorizontalProperty4(1L)
                .idLetter1MainStreet(1L)
                .idLetter2MainStreet(1L)
                .idLetterSecondStreet(1L)
                .idMainStreet(1L)
                .idNum1SecondStreet(1L)
                .idNum2SecondStreet(1L)
                .idNumHorizontalProperty1(1L)
                .idNumHorizontalProperty2(1L)
                .idNumHorizontalProperty3(1L)
                .idNumHorizontalProperty4(1L)
                .idNumberMainStreet(1L)
                .build();

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl
                        .stepOne(new DataBasicCompanyDTO(1L, "Error, datos incompletos!!", "42", 1L, "Error, datos incompletos!!",
                                "Error, datos incompletos!!", 1L, "Error, datos incompletos!!", "Error, datos incompletos!!", "Oxford",
                                "6625550144", "6625550144", "jane.doe@example.org", "42", "Error, datos incompletos!!", addressDTO,
                                true, new DataContactCompanyDTO(), "Error, datos incompletos!!")));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stepOne(DataBasicCompanyDTO)}
     */
    @Test
    void testStepOne3() {
        // Arrange
        DataBasicCompanyDTO dataBasicCompanyDTO = mock(DataBasicCompanyDTO.class);
        when(dataBasicCompanyDTO.getAddressDTO()).thenThrow(new AffiliationError("Not all who wander are lost"));
        when(dataBasicCompanyDTO.getDataContactCompanyDTO()).thenReturn(new DataContactCompanyDTO());
        when(dataBasicCompanyDTO.getNumberWorkers()).thenReturn(1L);
        when(dataBasicCompanyDTO.getBusinessName()).thenReturn("Business Name");
        when(dataBasicCompanyDTO.getCityMunicipality()).thenReturn("Oxford");
        when(dataBasicCompanyDTO.getDepartment()).thenReturn("Department");
        when(dataBasicCompanyDTO.getEmail()).thenReturn("jane.doe@example.org");
        when(dataBasicCompanyDTO.getNumberDocumentPersonResponsible()).thenReturn("42");
        when(dataBasicCompanyDTO.getNumberIdentification()).thenReturn("42");
        when(dataBasicCompanyDTO.getPhoneOne()).thenReturn("6625550144");
        when(dataBasicCompanyDTO.getPhoneTwo()).thenReturn("6625550144");
        when(dataBasicCompanyDTO.getTypeDocumentIdentification()).thenReturn("Type Document Identification");
        when(dataBasicCompanyDTO.getTypeDocumentPersonResponsible()).thenReturn("Type Document Person Responsible");
        when(dataBasicCompanyDTO.getTypePerson()).thenReturn("Type Person");
        when(dataBasicCompanyDTO.getZoneLocationEmployer()).thenReturn("Zone Location Employer");

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.stepOne(dataBasicCompanyDTO));
        verify(dataBasicCompanyDTO).getAddressDTO();
        verify(dataBasicCompanyDTO).getBusinessName();
        verify(dataBasicCompanyDTO).getCityMunicipality();
        verify(dataBasicCompanyDTO).getDataContactCompanyDTO();
        verify(dataBasicCompanyDTO).getDepartment();
        verify(dataBasicCompanyDTO).getEmail();
        verify(dataBasicCompanyDTO).getNumberDocumentPersonResponsible();
        verify(dataBasicCompanyDTO).getNumberIdentification();
        verify(dataBasicCompanyDTO).getNumberWorkers();
        verify(dataBasicCompanyDTO).getPhoneOne();
        verify(dataBasicCompanyDTO).getPhoneTwo();
        verify(dataBasicCompanyDTO).getTypeDocumentIdentification();
        verify(dataBasicCompanyDTO).getTypeDocumentPersonResponsible();
        verify(dataBasicCompanyDTO).getTypePerson();
        verify(dataBasicCompanyDTO).getZoneLocationEmployer();
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stepOne(DataBasicCompanyDTO)}
     */
    @Test
    void testStepOne4() {
        // Arrange
        DataBasicCompanyDTO dataBasicCompanyDTO = mock(DataBasicCompanyDTO.class);
        when(dataBasicCompanyDTO.getAddressDTO()).thenThrow(new ErrorFindDocumentsAlfresco("Not all who wander are lost"));
        when(dataBasicCompanyDTO.getDataContactCompanyDTO()).thenReturn(new DataContactCompanyDTO());
        when(dataBasicCompanyDTO.getNumberWorkers()).thenReturn(1L);
        when(dataBasicCompanyDTO.getBusinessName()).thenReturn("Business Name");
        when(dataBasicCompanyDTO.getCityMunicipality()).thenReturn("Oxford");
        when(dataBasicCompanyDTO.getDepartment()).thenReturn("Department");
        when(dataBasicCompanyDTO.getEmail()).thenReturn("jane.doe@example.org");
        when(dataBasicCompanyDTO.getNumberDocumentPersonResponsible()).thenReturn("42");
        when(dataBasicCompanyDTO.getNumberIdentification()).thenReturn("42");
        when(dataBasicCompanyDTO.getPhoneOne()).thenReturn("6625550144");
        when(dataBasicCompanyDTO.getPhoneTwo()).thenReturn("6625550144");
        when(dataBasicCompanyDTO.getTypeDocumentIdentification()).thenReturn("Type Document Identification");
        when(dataBasicCompanyDTO.getTypeDocumentPersonResponsible()).thenReturn("Type Document Person Responsible");
        when(dataBasicCompanyDTO.getTypePerson()).thenReturn("Type Person");
        when(dataBasicCompanyDTO.getZoneLocationEmployer()).thenReturn("Zone Location Employer");

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.stepOne(dataBasicCompanyDTO));
        verify(dataBasicCompanyDTO).getAddressDTO();
        verify(dataBasicCompanyDTO).getBusinessName();
        verify(dataBasicCompanyDTO).getCityMunicipality();
        verify(dataBasicCompanyDTO).getDataContactCompanyDTO();
        verify(dataBasicCompanyDTO).getDepartment();
        verify(dataBasicCompanyDTO).getEmail();
        verify(dataBasicCompanyDTO).getNumberDocumentPersonResponsible();
        verify(dataBasicCompanyDTO).getNumberIdentification();
        verify(dataBasicCompanyDTO).getNumberWorkers();
        verify(dataBasicCompanyDTO).getPhoneOne();
        verify(dataBasicCompanyDTO).getPhoneTwo();
        verify(dataBasicCompanyDTO).getTypeDocumentIdentification();
        verify(dataBasicCompanyDTO).getTypeDocumentPersonResponsible();
        verify(dataBasicCompanyDTO).getTypePerson();
        verify(dataBasicCompanyDTO).getZoneLocationEmployer();
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stepOne(DataBasicCompanyDTO)}
     */
    @Test
    void testStepOne5() {
        // Arrange
        AffiliateMercantile affiliateMercantile = new AffiliateMercantile();
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");

        AffiliateMercantile affiliateMercantile2 = new AffiliateMercantile();
        affiliateMercantile2.setActivityEconomicPrimary(1L);
        affiliateMercantile2.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile2.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile2.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile2.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile2.setAddress("42 Main St");
        affiliateMercantile2.setAddressContactCompany("42 Main St");
        affiliateMercantile2.setAffiliationCancelled(true);
        affiliateMercantile2.setAffiliationStatus("Affiliation Status");
        affiliateMercantile2.setAfp("Afp");
        affiliateMercantile2.setBusinessName("Business Name");
        affiliateMercantile2.setCityMunicipality("Oxford");
        affiliateMercantile2.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile2.setDateRequest("2020-03-01");
        affiliateMercantile2.setDepartment("Department");
        affiliateMercantile2.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile2.setDigitVerificationDV(1);
        affiliateMercantile2.setEmail("jane.doe@example.org");
        affiliateMercantile2.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile2.setEps("Eps");
        affiliateMercantile2.setFiledNumber("42");
        affiliateMercantile2.setId(1L);
        affiliateMercantile2.setIdCardinalPoint2(1L);
        affiliateMercantile2.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile2.setIdCardinalPointMainStreet(1L);
        affiliateMercantile2.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile2.setIdCity(1L);
        affiliateMercantile2.setIdCityContactCompany(1L);
        affiliateMercantile2.setIdDepartment(1L);
        affiliateMercantile2.setIdDepartmentContactCompany(1L);
        affiliateMercantile2.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile2.setIdHorizontalProperty1(1L);
        affiliateMercantile2.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile2.setIdHorizontalProperty2(1L);
        affiliateMercantile2.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile2.setIdHorizontalProperty3(1L);
        affiliateMercantile2.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile2.setIdHorizontalProperty4(1L);
        affiliateMercantile2.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile2.setIdLetter1MainStreet(1L);
        affiliateMercantile2.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile2.setIdLetter2MainStreet(1L);
        affiliateMercantile2.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile2.setIdLetterSecondStreet(1L);
        affiliateMercantile2.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile2.setIdMainStreet(1L);
        affiliateMercantile2.setIdMainStreetContactCompany(1L);
        affiliateMercantile2.setIdNum1SecondStreet(1L);
        affiliateMercantile2.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile2.setIdNum2SecondStreet(1L);
        affiliateMercantile2.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile2.setIdNumHorizontalProperty1(1L);
        affiliateMercantile2.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile2.setIdNumHorizontalProperty2(1L);
        affiliateMercantile2.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile2.setIdNumHorizontalProperty3(1L);
        affiliateMercantile2.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile2.setIdNumHorizontalProperty4(1L);
        affiliateMercantile2.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile2.setIdNumberMainStreet(1L);
        affiliateMercantile2.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile2.setIdUserPreRegister(1L);
        affiliateMercantile2.setIsBis(true);
        affiliateMercantile2.setIsBisContactCompany(true);
        affiliateMercantile2.setNumberDocumentPersonResponsible("42");
        affiliateMercantile2.setNumberIdentification("42");
        affiliateMercantile2.setNumberWorkers(1L);
        affiliateMercantile2.setPhoneOne("6625550144");
        affiliateMercantile2.setPhoneOneContactCompany("6625550144");
        affiliateMercantile2.setPhoneTwo("6625550144");
        affiliateMercantile2.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile2.setStageManagement("Stage Management");
        affiliateMercantile2.setStatusDocument(true);
        affiliateMercantile2.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile2.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile2.setTypePerson("Type Person");
        affiliateMercantile2.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile2);
        when(affiliateMercantileRepository.save(Mockito.<AffiliateMercantile>any())).thenReturn(affiliateMercantile);
        when(affiliateMercantileRepository.findOne(Mockito.<Specification<AffiliateMercantile>>any())).thenReturn(ofResult);

        DataContactCompanyDTO dataContactCompanyDTO = new DataContactCompanyDTO();
        AddressDTO addressDTO = AddressDTO.builder()
                .idCardinalPoint2(1L)
                .idCardinalPointMainStreet(1L)
                .idCity(1L)
                .idDepartment(1L)
                .idHorizontalProperty1(1L)
                .idHorizontalProperty2(1L)
                .idHorizontalProperty3(1L)
                .idHorizontalProperty4(1L)
                .idLetter1MainStreet(1L)
                .idLetter2MainStreet(1L)
                .idLetterSecondStreet(1L)
                .idMainStreet(1L)
                .idNum1SecondStreet(1L)
                .idNum2SecondStreet(1L)
                .idNumHorizontalProperty1(1L)
                .idNumHorizontalProperty2(1L)
                .idNumHorizontalProperty3(1L)
                .idNumHorizontalProperty4(1L)
                .idNumberMainStreet(1L)
                .build();
        dataContactCompanyDTO.setAddressDTO(addressDTO);
        DataBasicCompanyDTO dataBasicCompanyDTO = mock(DataBasicCompanyDTO.class);
        AddressDTO buildResult = AddressDTO.builder()
                .idCardinalPoint2(1L)
                .idCardinalPointMainStreet(1L)
                .idCity(1L)
                .idDepartment(1L)
                .idHorizontalProperty1(1L)
                .idHorizontalProperty2(1L)
                .idHorizontalProperty3(1L)
                .idHorizontalProperty4(1L)
                .idLetter1MainStreet(1L)
                .idLetter2MainStreet(1L)
                .idLetterSecondStreet(1L)
                .idMainStreet(1L)
                .idNum1SecondStreet(1L)
                .idNum2SecondStreet(1L)
                .idNumHorizontalProperty1(1L)
                .idNumHorizontalProperty2(1L)
                .idNumHorizontalProperty3(1L)
                .idNumHorizontalProperty4(1L)
                .idNumberMainStreet(1L)
                .build();
        when(dataBasicCompanyDTO.getAddressDTO()).thenReturn(buildResult);
        when(dataBasicCompanyDTO.getDataContactCompanyDTO()).thenReturn(dataContactCompanyDTO);
        when(dataBasicCompanyDTO.getNumberWorkers()).thenReturn(1L);
        when(dataBasicCompanyDTO.getBusinessName()).thenReturn("Business Name");
        when(dataBasicCompanyDTO.getCityMunicipality()).thenReturn("Oxford");
        when(dataBasicCompanyDTO.getDepartment()).thenReturn("Department");
        when(dataBasicCompanyDTO.getEmail()).thenReturn("jane.doe@example.org");
        when(dataBasicCompanyDTO.getNumberDocumentPersonResponsible()).thenReturn("42");
        when(dataBasicCompanyDTO.getNumberIdentification()).thenReturn("42");
        when(dataBasicCompanyDTO.getPhoneOne()).thenReturn("6625550144");
        when(dataBasicCompanyDTO.getPhoneTwo()).thenReturn("6625550144");
        when(dataBasicCompanyDTO.getTypeDocumentIdentification()).thenReturn("Type Document Identification");
        when(dataBasicCompanyDTO.getTypeDocumentPersonResponsible()).thenReturn("Type Document Person Responsible");
        when(dataBasicCompanyDTO.getTypePerson()).thenReturn("Type Person");
        when(dataBasicCompanyDTO.getZoneLocationEmployer()).thenReturn("Zone Location Employer");

        // Act
        AffiliateMercantile actualStepOneResult = affiliationEmployerActivitiesMercantileServiceImpl
                .stepOne(dataBasicCompanyDTO);

        // Assert
        verify(dataBasicCompanyDTO).getAddressDTO();
        verify(dataBasicCompanyDTO).getBusinessName();
        verify(dataBasicCompanyDTO).getCityMunicipality();
        verify(dataBasicCompanyDTO, atLeast(1)).getDataContactCompanyDTO();
        verify(dataBasicCompanyDTO).getDepartment();
        verify(dataBasicCompanyDTO).getEmail();
        verify(dataBasicCompanyDTO).getNumberDocumentPersonResponsible();
        verify(dataBasicCompanyDTO).getNumberIdentification();
        verify(dataBasicCompanyDTO).getNumberWorkers();
        verify(dataBasicCompanyDTO).getPhoneOne();
        verify(dataBasicCompanyDTO).getPhoneTwo();
        verify(dataBasicCompanyDTO).getTypeDocumentIdentification();
        verify(dataBasicCompanyDTO).getTypeDocumentPersonResponsible();
        verify(dataBasicCompanyDTO).getTypePerson();
        verify(dataBasicCompanyDTO).getZoneLocationEmployer();
        verify(affiliateMercantileRepository).findOne(isA(Specification.class));
        verify(affiliateMercantileRepository).save(isA(AffiliateMercantile.class));
        assertSame(affiliateMercantile, actualStepOneResult);
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#findUser(AffiliateMercantile)}
     */
    @Test
    void testFindUser() {
        // Arrange
        UserMain userMain = new UserMain();
        userMain.setAcceptNotification(true);
        userMain.setAddress("42 Main St");
        userMain.setAge(1);
        userMain.setCompanyName("Company Name");
        userMain.setCreateDate(mock(Timestamp.class));
        LocalDate dateBirth = LocalDate.of(1970, 1, 1);
        userMain.setDateBirth(dateBirth);
        userMain.setEmail("jane.doe@example.org");
        userMain.setFirstName("Jane");
        userMain.setGenerateAttempts(1);
        userMain.setGenerateOutTime(LocalDate.of(1970, 1, 1).atStartOfDay());
        userMain.setId(1L);
        userMain.setIdCardinalPoint2(1L);
        userMain.setIdCardinalPointMainStreet(1L);
        userMain.setIdCity(1L);
        userMain.setIdDepartment(1L);
        userMain.setIdHorizontalProperty1(1L);
        userMain.setIdHorizontalProperty2(1L);
        userMain.setIdHorizontalProperty3(1L);
        userMain.setIdHorizontalProperty4(1L);
        userMain.setIdLetter1MainStreet(1L);
        userMain.setIdLetter2MainStreet(1L);
        userMain.setIdLetterSecondStreet(1L);
        userMain.setIdMainStreet(1L);
        userMain.setIdNum1SecondStreet(1L);
        userMain.setIdNum2SecondStreet(1L);
        userMain.setIdNumHorizontalProperty1(1L);
        userMain.setIdNumHorizontalProperty2(1L);
        userMain.setIdNumHorizontalProperty3(1L);
        userMain.setIdNumHorizontalProperty4(1L);
        userMain.setIdNumberMainStreet(1L);
        userMain.setIdentification("Identification");
        userMain.setIdentificationType("Identification Type");
        userMain.setIsBis(true);
        userMain.setLastAffiliationAttempt(LocalDate.of(1970, 1, 1).atStartOfDay());
        userMain.setLastUpdate(LocalDate.of(1970, 1, 1).atStartOfDay());
        userMain.setLockoutTime(LocalDate.of(1970, 1, 1).atStartOfDay());
        userMain.setLoginAttempts(1);
        userMain.setNationality("Nationality");
        userMain.setOtherSex("Other Sex");
        userMain.setPassword("iloveyou");
        userMain.setPhoneNumber("6625550144");
        userMain.setPhoneNumber2("6625550144");
        userMain.setPin("Pin");
        userMain.setProfile("Profile");
        userMain.setProfileImage("Profile Image");
        userMain.setSecondName("Second Name");
        userMain.setSecondSurname("Doe");
        userMain.setSex("Sex");
        userMain.setStatus(1L);
        userMain.setStatusActive(true);
        userMain.setStatusInactive(true);
        userMain.setStatusInactiveSince(LocalDate.of(1970, 1, 1).atStartOfDay());
        userMain.setStatusPreRegister(true);
        userMain.setStatusStartAfiiliate(true);
        userMain.setSurname("Doe");
        userMain.setUserType(1L);
        userMain.setValidAttempts(1);
        userMain.setValidOutTime(LocalDate.of(1970, 1, 1).atStartOfDay());
        userMain.setVerificationDigit(1);
        Optional<UserMain> ofResult = Optional.of(userMain);
        when(iUserPreRegisterRepository.findOne(Mockito.<Specification<UserMain>>any())).thenReturn(ofResult);

        AffiliateMercantile affiliateMercantile = new AffiliateMercantile();
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");

        // Act
        DataLegalRepresentativeDTO actualFindUserResult = affiliationEmployerActivitiesMercantileServiceImpl
                .findUser(affiliateMercantile);

        // Assert
        verify(iUserPreRegisterRepository).findOne(isA(Specification.class));
        LocalDate dateBirth2 = actualFindUserResult.getDateBirth();
        assertEquals("1970-01-01", dateBirth2.toString());
        AddressDTO addressDTO = actualFindUserResult.getAddressDTO();
        assertEquals("42 Main St", addressDTO.getAddress());
        assertEquals("42 Main St", actualFindUserResult.getAddress());
        assertEquals("Doe", actualFindUserResult.getSecondSurname());
        assertEquals("Doe", actualFindUserResult.getSurname());
        assertEquals("Identification Type", actualFindUserResult.getIdentificationType());
        assertEquals("Identification", actualFindUserResult.getIdentification());
        assertEquals("Jane", actualFindUserResult.getFirstName());
        assertEquals("Second Name", actualFindUserResult.getSecondName());
        assertEquals("Sex", actualFindUserResult.getSex());
        assertEquals("Type Person", actualFindUserResult.getTypePerson());
        assertEquals("jane.doe@example.org", actualFindUserResult.getEmail());
        assertNull(actualFindUserResult.getActivityEconomicPrimary());
        assertNull(actualFindUserResult.getActivityEconomicSecondaryFour());
        assertNull(actualFindUserResult.getActivityEconomicSecondaryOne());
        assertNull(actualFindUserResult.getActivityEconomicSecondaryThree());
        assertNull(actualFindUserResult.getActivityEconomicSecondaryTwo());
        assertNull(actualFindUserResult.getAfp());
        assertNull(actualFindUserResult.getEps());
        assertNull(actualFindUserResult.getNacionality());
        assertNull(actualFindUserResult.getPhoneOne());
        assertNull(actualFindUserResult.getPhoneTwo());
        assertEquals(1, actualFindUserResult.getAge());
        assertEquals(1L, addressDTO.getIdCardinalPoint2().longValue());
        assertEquals(1L, addressDTO.getIdCardinalPointMainStreet().longValue());
        assertEquals(1L, addressDTO.getIdCity().longValue());
        assertEquals(1L, addressDTO.getIdDepartment().longValue());
        assertEquals(1L, addressDTO.getIdHorizontalProperty1().longValue());
        assertEquals(1L, addressDTO.getIdHorizontalProperty2().longValue());
        assertEquals(1L, addressDTO.getIdHorizontalProperty3().longValue());
        assertEquals(1L, addressDTO.getIdHorizontalProperty4().longValue());
        assertEquals(1L, addressDTO.getIdLetter1MainStreet().longValue());
        assertEquals(1L, addressDTO.getIdLetter2MainStreet().longValue());
        assertEquals(1L, addressDTO.getIdLetterSecondStreet().longValue());
        assertEquals(1L, addressDTO.getIdMainStreet().longValue());
        assertEquals(1L, addressDTO.getIdNum1SecondStreet().longValue());
        assertEquals(1L, addressDTO.getIdNum2SecondStreet().longValue());
        assertEquals(1L, addressDTO.getIdNumHorizontalProperty1().longValue());
        assertEquals(1L, addressDTO.getIdNumHorizontalProperty2().longValue());
        assertEquals(1L, addressDTO.getIdNumHorizontalProperty3().longValue());
        assertEquals(1L, addressDTO.getIdNumHorizontalProperty4().longValue());
        assertEquals(1L, addressDTO.getIdNumberMainStreet().longValue());
        assertEquals(1L, actualFindUserResult.getIdAffiliationMercantile().longValue());
        assertEquals(1L, actualFindUserResult.getIdCity().longValue());
        assertEquals(1L, actualFindUserResult.getIdDepartment().longValue());
        assertTrue(addressDTO.getIsBis());
        assertSame(dateBirth, dateBirth2);
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stepTwo(DataLegalRepresentativeDTO)}
     */
    @Test
    void testStepTwo() {
        // Arrange
        UserMain userMain = new UserMain();
        userMain.setAcceptNotification(true);
        userMain.setAddress("42 Main St");
        userMain.setAge(1);
        userMain.setCompanyName("Company Name");
        userMain.setCreateDate(mock(Timestamp.class));
        userMain.setDateBirth(LocalDate.of(1970, 1, 1));
        userMain.setEmail("jane.doe@example.org");
        userMain.setFirstName("Jane");
        userMain.setGenerateAttempts(1);
        userMain.setGenerateOutTime(LocalDate.of(1970, 1, 1).atStartOfDay());
        userMain.setId(1L);
        userMain.setIdCardinalPoint2(1L);
        userMain.setIdCardinalPointMainStreet(1L);
        userMain.setIdCity(1L);
        userMain.setIdDepartment(1L);
        userMain.setIdHorizontalProperty1(1L);
        userMain.setIdHorizontalProperty2(1L);
        userMain.setIdHorizontalProperty3(1L);
        userMain.setIdHorizontalProperty4(1L);
        userMain.setIdLetter1MainStreet(1L);
        userMain.setIdLetter2MainStreet(1L);
        userMain.setIdLetterSecondStreet(1L);
        userMain.setIdMainStreet(1L);
        userMain.setIdNum1SecondStreet(1L);
        userMain.setIdNum2SecondStreet(1L);
        userMain.setIdNumHorizontalProperty1(1L);
        userMain.setIdNumHorizontalProperty2(1L);
        userMain.setIdNumHorizontalProperty3(1L);
        userMain.setIdNumHorizontalProperty4(1L);
        userMain.setIdNumberMainStreet(1L);
        userMain.setIdentification("Identification");
        userMain.setIdentificationType("Identification Type");
        userMain.setIsBis(true);
        userMain.setLastAffiliationAttempt(LocalDate.of(1970, 1, 1).atStartOfDay());
        userMain.setLastUpdate(LocalDate.of(1970, 1, 1).atStartOfDay());
        userMain.setLockoutTime(LocalDate.of(1970, 1, 1).atStartOfDay());
        userMain.setLoginAttempts(1);
        userMain.setNationality("Nationality");
        userMain.setOtherSex("Other Sex");
        userMain.setPassword("iloveyou");
        userMain.setPhoneNumber("6625550144");
        userMain.setPhoneNumber2("6625550144");
        userMain.setPin("Pin");
        userMain.setProfile("Profile");
        userMain.setProfileImage("Profile Image");
        userMain.setSecondName("Second Name");
        userMain.setSecondSurname("Doe");
        userMain.setSex("Sex");
        userMain.setStatus(1L);
        userMain.setStatusActive(true);
        userMain.setStatusInactive(true);
        userMain.setStatusInactiveSince(LocalDate.of(1970, 1, 1).atStartOfDay());
        userMain.setStatusPreRegister(true);
        userMain.setStatusStartAfiiliate(true);
        userMain.setSurname("Doe");
        userMain.setUserType(1L);
        userMain.setValidAttempts(1);
        userMain.setValidOutTime(LocalDate.of(1970, 1, 1).atStartOfDay());
        userMain.setVerificationDigit(1);
        Optional<UserMain> ofResult = Optional.of(userMain);
        when(iUserPreRegisterRepository.findOne(Mockito.<Specification<UserMain>>any())).thenReturn(ofResult);

        AffiliateMercantile affiliateMercantile = new AffiliateMercantile();
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult2 = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findById(Mockito.<Long>any())).thenReturn(ofResult2);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.stepTwo(new DataLegalRepresentativeDTO()));
        verify(iUserPreRegisterRepository).findOne(isA(Specification.class));
        verify(affiliateMercantileRepository).findById(isNull());
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stepTwo(DataLegalRepresentativeDTO)}
     */
    @Test
    void testStepTwo2() {
        // Arrange
        when(iUserPreRegisterRepository.findOne(Mockito.<Specification<UserMain>>any()))
                .thenThrow(new AffiliationError("Not all who wander are lost"));

        AffiliateMercantile affiliateMercantile = new AffiliateMercantile();
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.stepTwo(new DataLegalRepresentativeDTO()));
        verify(iUserPreRegisterRepository).findOne(isA(Specification.class));
        verify(affiliateMercantileRepository).findById(isNull());
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stepThree(Long,Long,Long, List)}
     */
    @Test
    void testStepThree() {
        // Arrange
        AffiliateMercantile affiliateMercantile = new AffiliateMercantile();
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act
        AffiliateMercantileDTO actualStepThreeResult = affiliationEmployerActivitiesMercantileServiceImpl.stepThree(1L,1L,1L,
                new ArrayList<>());

        // Assert
        verify(affiliateMercantileRepository).findById(eq(1L));
        assertEquals("2020-03-01", actualStepThreeResult.getDateRequest());
        assertEquals("42 Main St", actualStepThreeResult.getAddress());
        assertEquals("42 Main St", actualStepThreeResult.getAddressContactCompany());
        assertEquals("42", actualStepThreeResult.getFiledNumber());
        assertEquals("42", actualStepThreeResult.getNumberIdentification());
        assertEquals("6625550144", actualStepThreeResult.getPhoneOne());
        assertEquals("6625550144", actualStepThreeResult.getPhoneOneContactCompany());
        assertEquals("6625550144", actualStepThreeResult.getPhoneTwo());
        assertEquals("6625550144", actualStepThreeResult.getPhoneTwoContactCompany());
        assertEquals("Afp", actualStepThreeResult.getAfp());
        assertEquals("Business Name", actualStepThreeResult.getBusinessName());
        assertEquals("Department Contact Company", actualStepThreeResult.getDepartmentContactCompany());
        assertEquals("Department", actualStepThreeResult.getDepartment());
        assertEquals("Eps", actualStepThreeResult.getEps());
        assertEquals("Id Folder Alfresco", actualStepThreeResult.getIdFolderAlfresco());
        assertEquals("Oxford", actualStepThreeResult.getCityMunicipality());
        assertEquals("Oxford", actualStepThreeResult.getCityMunicipalityContactCompany());
        assertEquals("Stage Management", actualStepThreeResult.getStageManagement());
        assertEquals("Type Document Identification", actualStepThreeResult.getTypeDocumentIdentification());
        assertEquals("Type Person", actualStepThreeResult.getTypePerson());
        assertEquals("Zone Location Employer", actualStepThreeResult.getZoneLocationEmployer());
        assertEquals("jane.doe@example.org", actualStepThreeResult.getEmail());
        assertEquals("jane.doe@example.org", actualStepThreeResult.getEmailContactCompany());
        assertNull(actualStepThreeResult.getActivityEconomicPrimary());
        assertNull(actualStepThreeResult.getActivityEconomicSecondaryFour());
        assertNull(actualStepThreeResult.getActivityEconomicSecondaryOne());
        assertNull(actualStepThreeResult.getActivityEconomicSecondaryThree());
        assertNull(actualStepThreeResult.getActivityEconomicSecondaryTwo());
        assertEquals(1, actualStepThreeResult.getDigitVerificationDV().intValue());
        assertEquals(1L, actualStepThreeResult.getId().longValue());
        assertEquals(1L, actualStepThreeResult.getIdUserPreRegister().longValue());
        assertEquals(1L, actualStepThreeResult.getNumberWorkers().longValue());
        assertTrue(actualStepThreeResult.getAffiliationCancelled());
        assertTrue(actualStepThreeResult.getStatusDocument());
        assertTrue(actualStepThreeResult.getDocuments().isEmpty());
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stepThree(Long, Long, Long, List)}
     */
    @Test
    void testStepThree2() {
        // Arrange
        AffiliateMercantile affiliateMercantile = mock(AffiliateMercantile.class);
        when(affiliateMercantile.getAffiliationCancelled()).thenReturn(true);
        when(affiliateMercantile.getStatusDocument()).thenReturn(true);
        when(affiliateMercantile.getDigitVerificationDV()).thenReturn(1);
        when(affiliateMercantile.getId()).thenReturn(1L);
        when(affiliateMercantile.getIdUserPreRegister()).thenReturn(1L);
        when(affiliateMercantile.getNumberWorkers()).thenReturn(1L);
        when(affiliateMercantile.getAddress()).thenReturn("42 Main St");
        when(affiliateMercantile.getAddressContactCompany()).thenReturn("42 Main St");
        when(affiliateMercantile.getAfp()).thenReturn("Afp");
        when(affiliateMercantile.getBusinessName()).thenReturn("Business Name");
        when(affiliateMercantile.getCityMunicipality()).thenReturn("Oxford");
        when(affiliateMercantile.getCityMunicipalityContactCompany()).thenReturn("Oxford");
        when(affiliateMercantile.getDateRequest()).thenReturn("2020-03-01");
        when(affiliateMercantile.getDepartment()).thenReturn("Department");
        when(affiliateMercantile.getDepartmentContactCompany()).thenReturn("Department Contact Company");
        when(affiliateMercantile.getEmail()).thenReturn("jane.doe@example.org");
        when(affiliateMercantile.getEmailContactCompany()).thenReturn("jane.doe@example.org");
        when(affiliateMercantile.getEps()).thenReturn("Eps");
        when(affiliateMercantile.getIdFolderAlfresco()).thenReturn("Id Folder Alfresco");
        when(affiliateMercantile.getPhoneOne()).thenReturn("6625550144");
        when(affiliateMercantile.getPhoneOneContactCompany()).thenReturn("6625550144");
        when(affiliateMercantile.getPhoneTwo()).thenReturn("6625550144");
        when(affiliateMercantile.getPhoneTwoContactCompany()).thenReturn("6625550144");
        when(affiliateMercantile.getTypeDocumentIdentification()).thenReturn("Type Document Identification");
        when(affiliateMercantile.getTypePerson()).thenReturn("Type Person");
        when(affiliateMercantile.getZoneLocationEmployer()).thenReturn("Zone Location Employer");
        when(affiliateMercantile.getFiledNumber()).thenReturn("42");
        when(affiliateMercantile.getNumberIdentification()).thenReturn("42");
        when(affiliateMercantile.getStageManagement()).thenReturn("Stage Management");
        doNothing().when(affiliateMercantile).setActivityEconomicPrimary(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryFour(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryOne(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryThree(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryTwo(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setAddress(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAddressContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAffiliationCancelled(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setAffiliationStatus(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAfp(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setBusinessName(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipality(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipalityContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDateRequest(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartment(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartmentContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDigitVerificationDV(Mockito.<Integer>any());
        doNothing().when(affiliateMercantile).setEmail(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEmailContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEps(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setFiledNumber(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setId(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCity(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCityContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartment(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartmentContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdFolderAlfresco(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdUserPreRegister(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIsBis(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setIsBisContactCompany(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setNumberDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberWorkers(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setPhoneOne(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneOneContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwo(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwoContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStageManagement(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStatusDocument(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setTypeDocumentIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypeDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypePerson(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setZoneLocationEmployer(Mockito.<String>any());
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act
        AffiliateMercantileDTO actualStepThreeResult = affiliationEmployerActivitiesMercantileServiceImpl.stepThree(1L, 1L, 1L,
                new ArrayList<>());

        // Assert
        verify(affiliateMercantile).getAddress();
        verify(affiliateMercantile).getAddressContactCompany();
        verify(affiliateMercantile).getAffiliationCancelled();
        verify(affiliateMercantile).getAfp();
        verify(affiliateMercantile).getBusinessName();
        verify(affiliateMercantile).getCityMunicipality();
        verify(affiliateMercantile).getCityMunicipalityContactCompany();
        verify(affiliateMercantile).getDateRequest();
        verify(affiliateMercantile).getDepartment();
        verify(affiliateMercantile).getDepartmentContactCompany();
        verify(affiliateMercantile).getDigitVerificationDV();
        verify(affiliateMercantile).getEmail();
        verify(affiliateMercantile).getEmailContactCompany();
        verify(affiliateMercantile).getEps();
        verify(affiliateMercantile, atLeast(1)).getFiledNumber();
        verify(affiliateMercantile).getId();
        verify(affiliateMercantile).getIdFolderAlfresco();
        verify(affiliateMercantile).getIdUserPreRegister();
        verify(affiliateMercantile, atLeast(1)).getNumberIdentification();
        verify(affiliateMercantile).getNumberWorkers();
        verify(affiliateMercantile).getPhoneOne();
        verify(affiliateMercantile).getPhoneOneContactCompany();
        verify(affiliateMercantile).getPhoneTwo();
        verify(affiliateMercantile).getPhoneTwoContactCompany();
        verify(affiliateMercantile, atLeast(1)).getStageManagement();
        verify(affiliateMercantile).getStatusDocument();
        verify(affiliateMercantile).getTypeDocumentIdentification();
        verify(affiliateMercantile).getTypePerson();
        verify(affiliateMercantile).getZoneLocationEmployer();
        verify(affiliateMercantile).setActivityEconomicPrimary(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryFour(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryOne(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryThree(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryTwo(eq(1L));
        verify(affiliateMercantile).setAddress(eq("42 Main St"));
        verify(affiliateMercantile).setAddressContactCompany(eq("42 Main St"));
        verify(affiliateMercantile).setAffiliationCancelled(eq(true));
        verify(affiliateMercantile).setAffiliationStatus(eq("Affiliation Status"));
        verify(affiliateMercantile).setAfp(eq("Afp"));
        verify(affiliateMercantile).setBusinessName(eq("Business Name"));
        verify(affiliateMercantile).setCityMunicipality(eq("Oxford"));
        verify(affiliateMercantile).setCityMunicipalityContactCompany(eq("Oxford"));
        verify(affiliateMercantile).setDateRequest(eq("2020-03-01"));
        verify(affiliateMercantile).setDepartment(eq("Department"));
        verify(affiliateMercantile).setDepartmentContactCompany(eq("Department Contact Company"));
        verify(affiliateMercantile).setDigitVerificationDV(eq(1));
        verify(affiliateMercantile).setEmail(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEmailContactCompany(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEps(eq("Eps"));
        verify(affiliateMercantile).setFiledNumber(eq("42"));
        verify(affiliateMercantile).setId(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreet(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCity(eq(1L));
        verify(affiliateMercantile).setIdCityContactCompany(eq(1L));
        verify(affiliateMercantile).setIdDepartment(eq(1L));
        verify(affiliateMercantile).setIdDepartmentContactCompany(eq(1L));
        verify(affiliateMercantile).setIdFolderAlfresco(eq("Id Folder Alfresco"));
        verify(affiliateMercantile).setIdHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreet(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdMainStreet(eq(1L));
        verify(affiliateMercantile).setIdMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreet(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdUserPreRegister(eq(1L));
        verify(affiliateMercantile).setIsBis(eq(true));
        verify(affiliateMercantile).setIsBisContactCompany(eq(true));
        verify(affiliateMercantile).setNumberDocumentPersonResponsible(eq("42"));
        verify(affiliateMercantile).setNumberIdentification(eq("42"));
        verify(affiliateMercantile).setNumberWorkers(eq(1L));
        verify(affiliateMercantile).setPhoneOne(eq("6625550144"));
        verify(affiliateMercantile).setPhoneOneContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwo(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwoContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setStageManagement(eq("Stage Management"));
        verify(affiliateMercantile).setStatusDocument(eq(true));
        verify(affiliateMercantile).setTypeDocumentIdentification(eq("Type Document Identification"));
        verify(affiliateMercantile).setTypeDocumentPersonResponsible(eq("Type Document Person Responsible"));
        verify(affiliateMercantile).setTypePerson(eq("Type Person"));
        verify(affiliateMercantile).setZoneLocationEmployer(eq("Zone Location Employer"));
        verify(affiliateMercantileRepository).findById(eq(1L));
        assertEquals("2020-03-01", actualStepThreeResult.getDateRequest());
        assertEquals("42 Main St", actualStepThreeResult.getAddress());
        assertEquals("42 Main St", actualStepThreeResult.getAddressContactCompany());
        assertEquals("42", actualStepThreeResult.getFiledNumber());
        assertEquals("42", actualStepThreeResult.getNumberIdentification());
        assertEquals("6625550144", actualStepThreeResult.getPhoneOne());
        assertEquals("6625550144", actualStepThreeResult.getPhoneOneContactCompany());
        assertEquals("6625550144", actualStepThreeResult.getPhoneTwo());
        assertEquals("6625550144", actualStepThreeResult.getPhoneTwoContactCompany());
        assertEquals("Afp", actualStepThreeResult.getAfp());
        assertEquals("Business Name", actualStepThreeResult.getBusinessName());
        assertEquals("Department Contact Company", actualStepThreeResult.getDepartmentContactCompany());
        assertEquals("Department", actualStepThreeResult.getDepartment());
        assertEquals("Eps", actualStepThreeResult.getEps());
        assertEquals("Id Folder Alfresco", actualStepThreeResult.getIdFolderAlfresco());
        assertEquals("Oxford", actualStepThreeResult.getCityMunicipality());
        assertEquals("Oxford", actualStepThreeResult.getCityMunicipalityContactCompany());
        assertEquals("Stage Management", actualStepThreeResult.getStageManagement());
        assertEquals("Type Document Identification", actualStepThreeResult.getTypeDocumentIdentification());
        assertEquals("Type Person", actualStepThreeResult.getTypePerson());
        assertEquals("Zone Location Employer", actualStepThreeResult.getZoneLocationEmployer());
        assertEquals("jane.doe@example.org", actualStepThreeResult.getEmail());
        assertEquals("jane.doe@example.org", actualStepThreeResult.getEmailContactCompany());
        assertNull(actualStepThreeResult.getActivityEconomicPrimary());
        assertNull(actualStepThreeResult.getActivityEconomicSecondaryFour());
        assertNull(actualStepThreeResult.getActivityEconomicSecondaryOne());
        assertNull(actualStepThreeResult.getActivityEconomicSecondaryThree());
        assertNull(actualStepThreeResult.getActivityEconomicSecondaryTwo());
        assertEquals(1, actualStepThreeResult.getDigitVerificationDV().intValue());
        assertEquals(1L, actualStepThreeResult.getId().longValue());
        assertEquals(1L, actualStepThreeResult.getIdUserPreRegister().longValue());
        assertEquals(1L, actualStepThreeResult.getNumberWorkers().longValue());
        assertTrue(actualStepThreeResult.getAffiliationCancelled());
        assertTrue(actualStepThreeResult.getStatusDocument());
        assertTrue(actualStepThreeResult.getDocuments().isEmpty());
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stepThree(Long, Long, Long, List)}
     */
    @Test
    void testStepThree3() {
        // Arrange
        AffiliateMercantile affiliateMercantile = mock(AffiliateMercantile.class);
        when(affiliateMercantile.getAddress()).thenThrow(new IllegalArgumentException("firma"));
        when(affiliateMercantile.getFiledNumber()).thenReturn("42");
        when(affiliateMercantile.getNumberIdentification()).thenReturn("42");
        when(affiliateMercantile.getStageManagement()).thenReturn("Stage Management");
        doNothing().when(affiliateMercantile).setActivityEconomicPrimary(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryFour(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryOne(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryThree(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryTwo(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setAddress(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAddressContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAffiliationCancelled(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setAffiliationStatus(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAfp(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setBusinessName(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipality(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipalityContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDateRequest(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartment(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartmentContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDigitVerificationDV(Mockito.<Integer>any());
        doNothing().when(affiliateMercantile).setEmail(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEmailContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEps(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setFiledNumber(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setId(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCity(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCityContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartment(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartmentContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdFolderAlfresco(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdUserPreRegister(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIsBis(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setIsBisContactCompany(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setNumberDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberWorkers(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setPhoneOne(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneOneContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwo(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwoContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStageManagement(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStatusDocument(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setTypeDocumentIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypeDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypePerson(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setZoneLocationEmployer(Mockito.<String>any());
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.stepThree(1L, 1L, 1L, new ArrayList<>()));
        verify(affiliateMercantile).getAddress();
        verify(affiliateMercantile).getFiledNumber();
        verify(affiliateMercantile).getNumberIdentification();
        verify(affiliateMercantile, atLeast(1)).getStageManagement();
        verify(affiliateMercantile).setActivityEconomicPrimary(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryFour(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryOne(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryThree(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryTwo(eq(1L));
        verify(affiliateMercantile).setAddress(eq("42 Main St"));
        verify(affiliateMercantile).setAddressContactCompany(eq("42 Main St"));
        verify(affiliateMercantile).setAffiliationCancelled(eq(true));
        verify(affiliateMercantile).setAffiliationStatus(eq("Affiliation Status"));
        verify(affiliateMercantile).setAfp(eq("Afp"));
        verify(affiliateMercantile).setBusinessName(eq("Business Name"));
        verify(affiliateMercantile).setCityMunicipality(eq("Oxford"));
        verify(affiliateMercantile).setCityMunicipalityContactCompany(eq("Oxford"));
        verify(affiliateMercantile).setDateRequest(eq("2020-03-01"));
        verify(affiliateMercantile).setDepartment(eq("Department"));
        verify(affiliateMercantile).setDepartmentContactCompany(eq("Department Contact Company"));
        verify(affiliateMercantile).setDigitVerificationDV(eq(1));
        verify(affiliateMercantile).setEmail(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEmailContactCompany(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEps(eq("Eps"));
        verify(affiliateMercantile).setFiledNumber(eq("42"));
        verify(affiliateMercantile).setId(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreet(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCity(eq(1L));
        verify(affiliateMercantile).setIdCityContactCompany(eq(1L));
        verify(affiliateMercantile).setIdDepartment(eq(1L));
        verify(affiliateMercantile).setIdDepartmentContactCompany(eq(1L));
        verify(affiliateMercantile).setIdFolderAlfresco(eq("Id Folder Alfresco"));
        verify(affiliateMercantile).setIdHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreet(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdMainStreet(eq(1L));
        verify(affiliateMercantile).setIdMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreet(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdUserPreRegister(eq(1L));
        verify(affiliateMercantile).setIsBis(eq(true));
        verify(affiliateMercantile).setIsBisContactCompany(eq(true));
        verify(affiliateMercantile).setNumberDocumentPersonResponsible(eq("42"));
        verify(affiliateMercantile).setNumberIdentification(eq("42"));
        verify(affiliateMercantile).setNumberWorkers(eq(1L));
        verify(affiliateMercantile).setPhoneOne(eq("6625550144"));
        verify(affiliateMercantile).setPhoneOneContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwo(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwoContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setStageManagement(eq("Stage Management"));
        verify(affiliateMercantile).setStatusDocument(eq(true));
        verify(affiliateMercantile).setTypeDocumentIdentification(eq("Type Document Identification"));
        verify(affiliateMercantile).setTypeDocumentPersonResponsible(eq("Type Document Person Responsible"));
        verify(affiliateMercantile).setTypePerson(eq("Type Person"));
        verify(affiliateMercantile).setZoneLocationEmployer(eq("Zone Location Employer"));
        verify(affiliateMercantileRepository).findById(eq(1L));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stepThree(Long, Long, Long, List)}
     */
    @Test
    void testStepThree4() {
        // Arrange
        when(filedService.getNextFiledNumberAffiliation()).thenReturn("42");
        AffiliateMercantile affiliateMercantile = mock(AffiliateMercantile.class);
        when(affiliateMercantile.getFiledNumber()).thenReturn(null);
        when(affiliateMercantile.getNumberIdentification()).thenReturn("42");
        when(affiliateMercantile.getStageManagement()).thenReturn("Stage Management");
        doNothing().when(affiliateMercantile).setActivityEconomicPrimary(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryFour(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryOne(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryThree(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryTwo(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setAddress(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAddressContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAffiliationCancelled(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setAffiliationStatus(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAfp(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setBusinessName(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipality(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipalityContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDateRequest(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartment(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartmentContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDigitVerificationDV(Mockito.<Integer>any());
        doNothing().when(affiliateMercantile).setEmail(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEmailContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEps(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setFiledNumber(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setId(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCity(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCityContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartment(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartmentContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdFolderAlfresco(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdUserPreRegister(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIsBis(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setIsBisContactCompany(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setNumberDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberWorkers(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setPhoneOne(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneOneContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwo(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwoContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStageManagement(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStatusDocument(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setTypeDocumentIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypeDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypePerson(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setZoneLocationEmployer(Mockito.<String>any());
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.save(Mockito.<AffiliateMercantile>any()))
                .thenThrow(new AffiliationError("Not all who wander are lost"));
        when(affiliateMercantileRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.stepThree(1L, 1L, 1L, new ArrayList<>()));
        verify(filedService).getNextFiledNumberAffiliation();
        verify(affiliateMercantile).getFiledNumber();
        verify(affiliateMercantile).getNumberIdentification();
        verify(affiliateMercantile, atLeast(1)).getStageManagement();
        verify(affiliateMercantile).setActivityEconomicPrimary(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryFour(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryOne(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryThree(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryTwo(eq(1L));
        verify(affiliateMercantile).setAddress(eq("42 Main St"));
        verify(affiliateMercantile).setAddressContactCompany(eq("42 Main St"));
        verify(affiliateMercantile).setAffiliationCancelled(eq(true));
        verify(affiliateMercantile).setAffiliationStatus(eq("Affiliation Status"));
        verify(affiliateMercantile).setAfp(eq("Afp"));
        verify(affiliateMercantile).setBusinessName(eq("Business Name"));
        verify(affiliateMercantile).setCityMunicipality(eq("Oxford"));
        verify(affiliateMercantile).setCityMunicipalityContactCompany(eq("Oxford"));
        verify(affiliateMercantile).setDateRequest(eq("2020-03-01"));
        verify(affiliateMercantile).setDepartment(eq("Department"));
        verify(affiliateMercantile).setDepartmentContactCompany(eq("Department Contact Company"));
        verify(affiliateMercantile).setDigitVerificationDV(eq(1));
        verify(affiliateMercantile).setEmail(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEmailContactCompany(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEps(eq("Eps"));
        verify(affiliateMercantile, atLeast(1)).setFiledNumber(eq("42"));
        verify(affiliateMercantile).setId(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreet(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCity(eq(1L));
        verify(affiliateMercantile).setIdCityContactCompany(eq(1L));
        verify(affiliateMercantile).setIdDepartment(eq(1L));
        verify(affiliateMercantile).setIdDepartmentContactCompany(eq(1L));
        verify(affiliateMercantile).setIdFolderAlfresco(eq("Id Folder Alfresco"));
        verify(affiliateMercantile).setIdHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreet(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdMainStreet(eq(1L));
        verify(affiliateMercantile).setIdMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreet(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdUserPreRegister(eq(1L));
        verify(affiliateMercantile).setIsBis(eq(true));
        verify(affiliateMercantile).setIsBisContactCompany(eq(true));
        verify(affiliateMercantile).setNumberDocumentPersonResponsible(eq("42"));
        verify(affiliateMercantile).setNumberIdentification(eq("42"));
        verify(affiliateMercantile).setNumberWorkers(eq(1L));
        verify(affiliateMercantile).setPhoneOne(eq("6625550144"));
        verify(affiliateMercantile).setPhoneOneContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwo(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwoContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setStageManagement(eq("Stage Management"));
        verify(affiliateMercantile).setStatusDocument(eq(true));
        verify(affiliateMercantile).setTypeDocumentIdentification(eq("Type Document Identification"));
        verify(affiliateMercantile).setTypeDocumentPersonResponsible(eq("Type Document Person Responsible"));
        verify(affiliateMercantile).setTypePerson(eq("Type Person"));
        verify(affiliateMercantile).setZoneLocationEmployer(eq("Zone Location Employer"));
        verify(affiliateMercantileRepository).findById(eq(1L));
        verify(affiliateMercantileRepository).save(isA(AffiliateMercantile.class));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stepThree(Long, Long, Long,  List)}
     */
    @Test
    void testStepThree5() {
        // Arrange
        AffiliateMercantile affiliateMercantile = mock(AffiliateMercantile.class);
        when(affiliateMercantile.getNumberIdentification()).thenReturn("42");
        when(affiliateMercantile.getStageManagement()).thenReturn("firma");
        doNothing().when(affiliateMercantile).setActivityEconomicPrimary(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryFour(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryOne(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryThree(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryTwo(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setAddress(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAddressContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAffiliationCancelled(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setAffiliationStatus(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAfp(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setBusinessName(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipality(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipalityContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDateRequest(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartment(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartmentContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDigitVerificationDV(Mockito.<Integer>any());
        doNothing().when(affiliateMercantile).setEmail(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEmailContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEps(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setFiledNumber(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setId(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCity(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCityContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartment(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartmentContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdFolderAlfresco(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdUserPreRegister(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIsBis(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setIsBisContactCompany(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setNumberDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberWorkers(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setPhoneOne(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneOneContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwo(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwoContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStageManagement(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStatusDocument(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setTypeDocumentIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypeDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypePerson(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setZoneLocationEmployer(Mockito.<String>any());
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.stepThree(1L, 1L, 1L, new ArrayList<>()));
        verify(affiliateMercantile).getNumberIdentification();
        verify(affiliateMercantile).getStageManagement();
        verify(affiliateMercantile).setActivityEconomicPrimary(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryFour(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryOne(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryThree(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryTwo(eq(1L));
        verify(affiliateMercantile).setAddress(eq("42 Main St"));
        verify(affiliateMercantile).setAddressContactCompany(eq("42 Main St"));
        verify(affiliateMercantile).setAffiliationCancelled(eq(true));
        verify(affiliateMercantile).setAffiliationStatus(eq("Affiliation Status"));
        verify(affiliateMercantile).setAfp(eq("Afp"));
        verify(affiliateMercantile).setBusinessName(eq("Business Name"));
        verify(affiliateMercantile).setCityMunicipality(eq("Oxford"));
        verify(affiliateMercantile).setCityMunicipalityContactCompany(eq("Oxford"));
        verify(affiliateMercantile).setDateRequest(eq("2020-03-01"));
        verify(affiliateMercantile).setDepartment(eq("Department"));
        verify(affiliateMercantile).setDepartmentContactCompany(eq("Department Contact Company"));
        verify(affiliateMercantile).setDigitVerificationDV(eq(1));
        verify(affiliateMercantile).setEmail(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEmailContactCompany(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEps(eq("Eps"));
        verify(affiliateMercantile).setFiledNumber(eq("42"));
        verify(affiliateMercantile).setId(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreet(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCity(eq(1L));
        verify(affiliateMercantile).setIdCityContactCompany(eq(1L));
        verify(affiliateMercantile).setIdDepartment(eq(1L));
        verify(affiliateMercantile).setIdDepartmentContactCompany(eq(1L));
        verify(affiliateMercantile).setIdFolderAlfresco(eq("Id Folder Alfresco"));
        verify(affiliateMercantile).setIdHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreet(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdMainStreet(eq(1L));
        verify(affiliateMercantile).setIdMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreet(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdUserPreRegister(eq(1L));
        verify(affiliateMercantile).setIsBis(eq(true));
        verify(affiliateMercantile).setIsBisContactCompany(eq(true));
        verify(affiliateMercantile).setNumberDocumentPersonResponsible(eq("42"));
        verify(affiliateMercantile).setNumberIdentification(eq("42"));
        verify(affiliateMercantile).setNumberWorkers(eq(1L));
        verify(affiliateMercantile).setPhoneOne(eq("6625550144"));
        verify(affiliateMercantile).setPhoneOneContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwo(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwoContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setStageManagement(eq("Stage Management"));
        verify(affiliateMercantile).setStatusDocument(eq(true));
        verify(affiliateMercantile).setTypeDocumentIdentification(eq("Type Document Identification"));
        verify(affiliateMercantile).setTypeDocumentPersonResponsible(eq("Type Document Person Responsible"));
        verify(affiliateMercantile).setTypePerson(eq("Type Person"));
        verify(affiliateMercantile).setZoneLocationEmployer(eq("Zone Location Employer"));
        verify(affiliateMercantileRepository).findById(eq(1L));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stepThree(Long, Long, Long,  List)}
     */
    @Test
    void testStepThree6() {
        // Arrange
        AffiliateMercantile affiliateMercantile = mock(AffiliateMercantile.class);
        when(affiliateMercantile.getNumberIdentification()).thenReturn("42");
        when(affiliateMercantile.getStageManagement()).thenReturn("entrevista web");
        doNothing().when(affiliateMercantile).setActivityEconomicPrimary(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryFour(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryOne(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryThree(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryTwo(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setAddress(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAddressContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAffiliationCancelled(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setAffiliationStatus(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAfp(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setBusinessName(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipality(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipalityContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDateRequest(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartment(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartmentContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDigitVerificationDV(Mockito.<Integer>any());
        doNothing().when(affiliateMercantile).setEmail(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEmailContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEps(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setFiledNumber(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setId(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCity(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCityContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartment(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartmentContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdFolderAlfresco(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdUserPreRegister(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIsBis(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setIsBisContactCompany(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setNumberDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberWorkers(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setPhoneOne(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneOneContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwo(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwoContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStageManagement(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStatusDocument(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setTypeDocumentIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypeDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypePerson(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setZoneLocationEmployer(Mockito.<String>any());
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.stepThree(1L, 1L, 1L,  new ArrayList<>()));
        verify(affiliateMercantile).getNumberIdentification();
        verify(affiliateMercantile, atLeast(1)).getStageManagement();
        verify(affiliateMercantile).setActivityEconomicPrimary(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryFour(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryOne(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryThree(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryTwo(eq(1L));
        verify(affiliateMercantile).setAddress(eq("42 Main St"));
        verify(affiliateMercantile).setAddressContactCompany(eq("42 Main St"));
        verify(affiliateMercantile).setAffiliationCancelled(eq(true));
        verify(affiliateMercantile).setAffiliationStatus(eq("Affiliation Status"));
        verify(affiliateMercantile).setAfp(eq("Afp"));
        verify(affiliateMercantile).setBusinessName(eq("Business Name"));
        verify(affiliateMercantile).setCityMunicipality(eq("Oxford"));
        verify(affiliateMercantile).setCityMunicipalityContactCompany(eq("Oxford"));
        verify(affiliateMercantile).setDateRequest(eq("2020-03-01"));
        verify(affiliateMercantile).setDepartment(eq("Department"));
        verify(affiliateMercantile).setDepartmentContactCompany(eq("Department Contact Company"));
        verify(affiliateMercantile).setDigitVerificationDV(eq(1));
        verify(affiliateMercantile).setEmail(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEmailContactCompany(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEps(eq("Eps"));
        verify(affiliateMercantile).setFiledNumber(eq("42"));
        verify(affiliateMercantile).setId(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreet(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCity(eq(1L));
        verify(affiliateMercantile).setIdCityContactCompany(eq(1L));
        verify(affiliateMercantile).setIdDepartment(eq(1L));
        verify(affiliateMercantile).setIdDepartmentContactCompany(eq(1L));
        verify(affiliateMercantile).setIdFolderAlfresco(eq("Id Folder Alfresco"));
        verify(affiliateMercantile).setIdHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreet(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdMainStreet(eq(1L));
        verify(affiliateMercantile).setIdMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreet(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdUserPreRegister(eq(1L));
        verify(affiliateMercantile).setIsBis(eq(true));
        verify(affiliateMercantile).setIsBisContactCompany(eq(true));
        verify(affiliateMercantile).setNumberDocumentPersonResponsible(eq("42"));
        verify(affiliateMercantile).setNumberIdentification(eq("42"));
        verify(affiliateMercantile).setNumberWorkers(eq(1L));
        verify(affiliateMercantile).setPhoneOne(eq("6625550144"));
        verify(affiliateMercantile).setPhoneOneContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwo(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwoContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setStageManagement(eq("Stage Management"));
        verify(affiliateMercantile).setStatusDocument(eq(true));
        verify(affiliateMercantile).setTypeDocumentIdentification(eq("Type Document Identification"));
        verify(affiliateMercantile).setTypeDocumentPersonResponsible(eq("Type Document Person Responsible"));
        verify(affiliateMercantile).setTypePerson(eq("Type Person"));
        verify(affiliateMercantile).setZoneLocationEmployer(eq("Zone Location Employer"));
        verify(affiliateMercantileRepository).findById(eq(1L));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stepThree(Long, Long, Long, List)}
     */
    @Test
    void testStepThree7() {
        // Arrange
        AffiliateMercantile affiliateMercantile = mock(AffiliateMercantile.class);
        when(affiliateMercantile.getNumberIdentification()).thenReturn("42");
        when(affiliateMercantile.getStageManagement()).thenReturn(null);
        doNothing().when(affiliateMercantile).setActivityEconomicPrimary(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryFour(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryOne(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryThree(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryTwo(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setAddress(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAddressContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAffiliationCancelled(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setAffiliationStatus(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAfp(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setBusinessName(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipality(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipalityContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDateRequest(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartment(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartmentContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDigitVerificationDV(Mockito.<Integer>any());
        doNothing().when(affiliateMercantile).setEmail(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEmailContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEps(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setFiledNumber(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setId(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCity(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCityContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartment(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartmentContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdFolderAlfresco(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdUserPreRegister(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIsBis(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setIsBisContactCompany(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setNumberDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberWorkers(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setPhoneOne(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneOneContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwo(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwoContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStageManagement(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStatusDocument(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setTypeDocumentIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypeDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypePerson(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setZoneLocationEmployer(Mockito.<String>any());
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.stepThree(1L, 1L, 1L,  new ArrayList<>()));
        verify(affiliateMercantile).getNumberIdentification();
        verify(affiliateMercantile).getStageManagement();
        verify(affiliateMercantile).setActivityEconomicPrimary(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryFour(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryOne(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryThree(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryTwo(eq(1L));
        verify(affiliateMercantile).setAddress(eq("42 Main St"));
        verify(affiliateMercantile).setAddressContactCompany(eq("42 Main St"));
        verify(affiliateMercantile).setAffiliationCancelled(eq(true));
        verify(affiliateMercantile).setAffiliationStatus(eq("Affiliation Status"));
        verify(affiliateMercantile).setAfp(eq("Afp"));
        verify(affiliateMercantile).setBusinessName(eq("Business Name"));
        verify(affiliateMercantile).setCityMunicipality(eq("Oxford"));
        verify(affiliateMercantile).setCityMunicipalityContactCompany(eq("Oxford"));
        verify(affiliateMercantile).setDateRequest(eq("2020-03-01"));
        verify(affiliateMercantile).setDepartment(eq("Department"));
        verify(affiliateMercantile).setDepartmentContactCompany(eq("Department Contact Company"));
        verify(affiliateMercantile).setDigitVerificationDV(eq(1));
        verify(affiliateMercantile).setEmail(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEmailContactCompany(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEps(eq("Eps"));
        verify(affiliateMercantile).setFiledNumber(eq("42"));
        verify(affiliateMercantile).setId(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreet(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCity(eq(1L));
        verify(affiliateMercantile).setIdCityContactCompany(eq(1L));
        verify(affiliateMercantile).setIdDepartment(eq(1L));
        verify(affiliateMercantile).setIdDepartmentContactCompany(eq(1L));
        verify(affiliateMercantile).setIdFolderAlfresco(eq("Id Folder Alfresco"));
        verify(affiliateMercantile).setIdHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreet(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdMainStreet(eq(1L));
        verify(affiliateMercantile).setIdMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreet(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdUserPreRegister(eq(1L));
        verify(affiliateMercantile).setIsBis(eq(true));
        verify(affiliateMercantile).setIsBisContactCompany(eq(true));
        verify(affiliateMercantile).setNumberDocumentPersonResponsible(eq("42"));
        verify(affiliateMercantile).setNumberIdentification(eq("42"));
        verify(affiliateMercantile).setNumberWorkers(eq(1L));
        verify(affiliateMercantile).setPhoneOne(eq("6625550144"));
        verify(affiliateMercantile).setPhoneOneContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwo(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwoContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setStageManagement(eq("Stage Management"));
        verify(affiliateMercantile).setStatusDocument(eq(true));
        verify(affiliateMercantile).setTypeDocumentIdentification(eq("Type Document Identification"));
        verify(affiliateMercantile).setTypeDocumentPersonResponsible(eq("Type Document Person Responsible"));
        verify(affiliateMercantile).setTypePerson(eq("Type Person"));
        verify(affiliateMercantile).setZoneLocationEmployer(eq("Zone Location Employer"));
        verify(affiliateMercantileRepository).findById(eq(1L));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stateDocuments(List, Long)}
     */
    @Test
    void testStateDocuments() {
        // Arrange
        DataDocumentAffiliate dataDocumentAffiliate = new DataDocumentAffiliate();
        dataDocumentAffiliate.setDateUpload(LocalDate.of(1970, 1, 1).atStartOfDay());
        dataDocumentAffiliate.setId(1L);
        dataDocumentAffiliate.setIdAffiliate(1L);
        dataDocumentAffiliate.setIdAlfresco("Id Alfresco");
        dataDocumentAffiliate.setName("Name");
        dataDocumentAffiliate.setRevised(true);
        dataDocumentAffiliate.setState(true);
        Optional<DataDocumentAffiliate> ofResult = Optional.of(dataDocumentAffiliate);

        DataDocumentAffiliate dataDocumentAffiliate2 = new DataDocumentAffiliate();
        dataDocumentAffiliate2.setDateUpload(LocalDate.of(1970, 1, 1).atStartOfDay());
        dataDocumentAffiliate2.setId(1L);
        dataDocumentAffiliate2.setIdAffiliate(1L);
        dataDocumentAffiliate2.setIdAlfresco("Id Alfresco");
        dataDocumentAffiliate2.setName("Name");
        dataDocumentAffiliate2.setRevised(true);
        dataDocumentAffiliate2.setState(true);
        when(iDataDocumentRepository.save(Mockito.<DataDocumentAffiliate>any())).thenReturn(dataDocumentAffiliate2);
        when(iDataDocumentRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        ArrayList<DocumentsDTO> listDocumentsDTOS = new ArrayList<>();
        DocumentsDTO buildResult = DocumentsDTO.builder()
                .dateTime("2020-03-01")
                .id(1L)
                .idDocument("Id Document")
                .name("Name")
                .reject(true)
                .revised(true)
                .build();
        listDocumentsDTOS.add(buildResult);

        // Act
        affiliationEmployerActivitiesMercantileServiceImpl.stateDocuments(listDocumentsDTOS, 1L);

        // Assert
        verify(iDataDocumentRepository).findById(eq(1L));
        verify(iDataDocumentRepository).save(isA(DataDocumentAffiliate.class));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stateDocuments(List, Long)}
     */
    @Test
    void testStateDocuments2() {
        // Arrange
        DataDocumentAffiliate dataDocumentAffiliate = new DataDocumentAffiliate();
        dataDocumentAffiliate.setDateUpload(LocalDate.of(1970, 1, 1).atStartOfDay());
        dataDocumentAffiliate.setId(1L);
        dataDocumentAffiliate.setIdAffiliate(1L);
        dataDocumentAffiliate.setIdAlfresco("Id Alfresco");
        dataDocumentAffiliate.setName("Name");
        dataDocumentAffiliate.setRevised(true);
        dataDocumentAffiliate.setState(true);
        Optional<DataDocumentAffiliate> ofResult = Optional.of(dataDocumentAffiliate);
        when(iDataDocumentRepository.save(Mockito.<DataDocumentAffiliate>any()))
                .thenThrow(new AffiliationError("Not all who wander are lost"));
        when(iDataDocumentRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        ArrayList<DocumentsDTO> listDocumentsDTOS = new ArrayList<>();
        DocumentsDTO buildResult = DocumentsDTO.builder()
                .dateTime("2020-03-01")
                .id(1L)
                .idDocument("Id Document")
                .name("Name")
                .reject(true)
                .revised(true)
                .build();
        listDocumentsDTOS.add(buildResult);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.stateDocuments(listDocumentsDTOS, 1L));
        verify(iDataDocumentRepository).findById(eq(1L));
        verify(iDataDocumentRepository).save(isA(DataDocumentAffiliate.class));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stateDocuments(List, Long)}
     */
    @Test
    void testStateDocuments3() {
        // Arrange
        Optional<DataDocumentAffiliate> emptyResult = Optional.empty();
        when(iDataDocumentRepository.findById(Mockito.<Long>any())).thenReturn(emptyResult);

        ArrayList<DocumentsDTO> listDocumentsDTOS = new ArrayList<>();
        DocumentsDTO buildResult = DocumentsDTO.builder()
                .dateTime("2020-03-01")
                .id(1L)
                .idDocument("Id Document")
                .name("Name")
                .reject(true)
                .revised(true)
                .build();
        listDocumentsDTOS.add(buildResult);

        // Act and Assert
        assertThrows(ErrorFindDocumentsAlfresco.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.stateDocuments(listDocumentsDTOS, 1L));
        verify(iDataDocumentRepository).findById(eq(1L));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stateDocuments(List, Long)}
     */
    @Test
    void testStateDocuments4() {
        // Arrange
        DataDocumentAffiliate dataDocumentAffiliate = new DataDocumentAffiliate();
        dataDocumentAffiliate.setDateUpload(LocalDate.of(1970, 1, 1).atStartOfDay());
        dataDocumentAffiliate.setId(1L);
        dataDocumentAffiliate.setIdAffiliate(1L);
        dataDocumentAffiliate.setIdAlfresco("Id Alfresco");
        dataDocumentAffiliate.setName("Name");
        dataDocumentAffiliate.setRevised(true);
        dataDocumentAffiliate.setState(true);
        Optional<DataDocumentAffiliate> ofResult = Optional.of(dataDocumentAffiliate);

        DataDocumentAffiliate dataDocumentAffiliate2 = new DataDocumentAffiliate();
        dataDocumentAffiliate2.setDateUpload(LocalDate.of(1970, 1, 1).atStartOfDay());
        dataDocumentAffiliate2.setId(1L);
        dataDocumentAffiliate2.setIdAffiliate(1L);
        dataDocumentAffiliate2.setIdAlfresco("Id Alfresco");
        dataDocumentAffiliate2.setName("Name");
        dataDocumentAffiliate2.setRevised(true);
        dataDocumentAffiliate2.setState(true);
        when(iDataDocumentRepository.save(Mockito.<DataDocumentAffiliate>any())).thenReturn(dataDocumentAffiliate2);
        when(iDataDocumentRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        ArrayList<DocumentsDTO> listDocumentsDTOS = new ArrayList<>();
        DocumentsDTO buildResult = DocumentsDTO.builder()
                .dateTime("2020-03-01")
                .id(1L)
                .idDocument("Id Document")
                .name("Name")
                .reject(true)
                .revised(true)
                .build();
        listDocumentsDTOS.add(buildResult);
        DocumentsDTO buildResult2 = DocumentsDTO.builder()
                .dateTime("2020-03-01")
                .id(1L)
                .idDocument("Id Document")
                .name("Name")
                .reject(true)
                .revised(true)
                .build();
        listDocumentsDTOS.add(buildResult2);

        // Act
        affiliationEmployerActivitiesMercantileServiceImpl.stateDocuments(listDocumentsDTOS, 1L);

        // Assert
        verify(iDataDocumentRepository, atLeast(1)).findById(eq(1L));
        verify(iDataDocumentRepository, atLeast(1)).save(isA(DataDocumentAffiliate.class));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stateAffiliation(StateAffiliation)}
     */
    @Test
    void testStateAffiliation() {
        // Arrange
        AffiliateMercantile affiliateMercantile = new AffiliateMercantile();
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findOne(Mockito.<Specification<AffiliateMercantile>>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.stateAffiliation(new StateAffiliation()));
        verify(affiliateMercantileRepository).findOne(isA(Specification.class));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stateAffiliation(StateAffiliation)}
     */
    @Test
    void testStateAffiliation2() {
        // Arrange
        AffiliateMercantile affiliateMercantile = mock(AffiliateMercantile.class);
        when(affiliateMercantile.getAffiliationCancelled()).thenReturn(true);
        doNothing().when(affiliateMercantile).setActivityEconomicPrimary(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryFour(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryOne(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryThree(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryTwo(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setAddress(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAddressContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAffiliationCancelled(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setAffiliationStatus(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAfp(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setBusinessName(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipality(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipalityContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDateRequest(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartment(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartmentContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDigitVerificationDV(Mockito.<Integer>any());
        doNothing().when(affiliateMercantile).setEmail(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEmailContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEps(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setFiledNumber(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setId(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCity(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCityContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartment(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartmentContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdFolderAlfresco(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdUserPreRegister(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIsBis(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setIsBisContactCompany(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setNumberDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberWorkers(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setPhoneOne(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneOneContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwo(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwoContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStageManagement(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStatusDocument(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setTypeDocumentIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypeDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypePerson(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setZoneLocationEmployer(Mockito.<String>any());
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findOne(Mockito.<Specification<AffiliateMercantile>>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.stateAffiliation(new StateAffiliation()));
        verify(affiliateMercantile).getAffiliationCancelled();
        verify(affiliateMercantile).setActivityEconomicPrimary(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryFour(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryOne(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryThree(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryTwo(eq(1L));
        verify(affiliateMercantile).setAddress(eq("42 Main St"));
        verify(affiliateMercantile).setAddressContactCompany(eq("42 Main St"));
        verify(affiliateMercantile).setAffiliationCancelled(eq(true));
        verify(affiliateMercantile).setAffiliationStatus(eq("Affiliation Status"));
        verify(affiliateMercantile).setAfp(eq("Afp"));
        verify(affiliateMercantile).setBusinessName(eq("Business Name"));
        verify(affiliateMercantile).setCityMunicipality(eq("Oxford"));
        verify(affiliateMercantile).setCityMunicipalityContactCompany(eq("Oxford"));
        verify(affiliateMercantile).setDateRequest(eq("2020-03-01"));
        verify(affiliateMercantile).setDepartment(eq("Department"));
        verify(affiliateMercantile).setDepartmentContactCompany(eq("Department Contact Company"));
        verify(affiliateMercantile).setDigitVerificationDV(eq(1));
        verify(affiliateMercantile).setEmail(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEmailContactCompany(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEps(eq("Eps"));
        verify(affiliateMercantile).setFiledNumber(eq("42"));
        verify(affiliateMercantile).setId(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreet(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCity(eq(1L));
        verify(affiliateMercantile).setIdCityContactCompany(eq(1L));
        verify(affiliateMercantile).setIdDepartment(eq(1L));
        verify(affiliateMercantile).setIdDepartmentContactCompany(eq(1L));
        verify(affiliateMercantile).setIdFolderAlfresco(eq("Id Folder Alfresco"));
        verify(affiliateMercantile).setIdHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreet(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdMainStreet(eq(1L));
        verify(affiliateMercantile).setIdMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreet(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdUserPreRegister(eq(1L));
        verify(affiliateMercantile).setIsBis(eq(true));
        verify(affiliateMercantile).setIsBisContactCompany(eq(true));
        verify(affiliateMercantile).setNumberDocumentPersonResponsible(eq("42"));
        verify(affiliateMercantile).setNumberIdentification(eq("42"));
        verify(affiliateMercantile).setNumberWorkers(eq(1L));
        verify(affiliateMercantile).setPhoneOne(eq("6625550144"));
        verify(affiliateMercantile).setPhoneOneContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwo(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwoContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setStageManagement(eq("Stage Management"));
        verify(affiliateMercantile).setStatusDocument(eq(true));
        verify(affiliateMercantile).setTypeDocumentIdentification(eq("Type Document Identification"));
        verify(affiliateMercantile).setTypeDocumentPersonResponsible(eq("Type Document Person Responsible"));
        verify(affiliateMercantile).setTypePerson(eq("Type Person"));
        verify(affiliateMercantile).setZoneLocationEmployer(eq("Zone Location Employer"));
        verify(affiliateMercantileRepository).findOne(isA(Specification.class));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stateAffiliation(StateAffiliation)}
     */
    @Test
    void testStateAffiliation3() {
        // Arrange
        AffiliateMercantile affiliateMercantile = mock(AffiliateMercantile.class);
        when(affiliateMercantile.getAffiliationCancelled()).thenReturn(false);
        when(affiliateMercantile.getStatusDocument()).thenReturn(true);
        doNothing().when(affiliateMercantile).setActivityEconomicPrimary(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryFour(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryOne(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryThree(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryTwo(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setAddress(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAddressContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAffiliationCancelled(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setAffiliationStatus(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAfp(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setBusinessName(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipality(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipalityContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDateRequest(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartment(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartmentContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDigitVerificationDV(Mockito.<Integer>any());
        doNothing().when(affiliateMercantile).setEmail(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEmailContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEps(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setFiledNumber(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setId(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCity(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCityContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartment(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartmentContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdFolderAlfresco(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdUserPreRegister(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIsBis(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setIsBisContactCompany(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setNumberDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberWorkers(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setPhoneOne(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneOneContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwo(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwoContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStageManagement(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStatusDocument(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setTypeDocumentIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypeDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypePerson(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setZoneLocationEmployer(Mockito.<String>any());
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findOne(Mockito.<Specification<AffiliateMercantile>>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.stateAffiliation(new StateAffiliation()));
        verify(affiliateMercantile).getAffiliationCancelled();
        verify(affiliateMercantile).getStatusDocument();
        verify(affiliateMercantile).setActivityEconomicPrimary(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryFour(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryOne(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryThree(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryTwo(eq(1L));
        verify(affiliateMercantile).setAddress(eq("42 Main St"));
        verify(affiliateMercantile).setAddressContactCompany(eq("42 Main St"));
        verify(affiliateMercantile).setAffiliationCancelled(eq(true));
        verify(affiliateMercantile).setAffiliationStatus(eq("Affiliation Status"));
        verify(affiliateMercantile).setAfp(eq("Afp"));
        verify(affiliateMercantile).setBusinessName(eq("Business Name"));
        verify(affiliateMercantile).setCityMunicipality(eq("Oxford"));
        verify(affiliateMercantile).setCityMunicipalityContactCompany(eq("Oxford"));
        verify(affiliateMercantile).setDateRequest(eq("2020-03-01"));
        verify(affiliateMercantile).setDepartment(eq("Department"));
        verify(affiliateMercantile).setDepartmentContactCompany(eq("Department Contact Company"));
        verify(affiliateMercantile).setDigitVerificationDV(eq(1));
        verify(affiliateMercantile).setEmail(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEmailContactCompany(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEps(eq("Eps"));
        verify(affiliateMercantile).setFiledNumber(eq("42"));
        verify(affiliateMercantile).setId(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreet(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCity(eq(1L));
        verify(affiliateMercantile).setIdCityContactCompany(eq(1L));
        verify(affiliateMercantile).setIdDepartment(eq(1L));
        verify(affiliateMercantile).setIdDepartmentContactCompany(eq(1L));
        verify(affiliateMercantile).setIdFolderAlfresco(eq("Id Folder Alfresco"));
        verify(affiliateMercantile).setIdHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreet(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdMainStreet(eq(1L));
        verify(affiliateMercantile).setIdMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreet(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdUserPreRegister(eq(1L));
        verify(affiliateMercantile).setIsBis(eq(true));
        verify(affiliateMercantile).setIsBisContactCompany(eq(true));
        verify(affiliateMercantile).setNumberDocumentPersonResponsible(eq("42"));
        verify(affiliateMercantile).setNumberIdentification(eq("42"));
        verify(affiliateMercantile).setNumberWorkers(eq(1L));
        verify(affiliateMercantile).setPhoneOne(eq("6625550144"));
        verify(affiliateMercantile).setPhoneOneContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwo(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwoContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setStageManagement(eq("Stage Management"));
        verify(affiliateMercantile).setStatusDocument(eq(true));
        verify(affiliateMercantile).setTypeDocumentIdentification(eq("Type Document Identification"));
        verify(affiliateMercantile).setTypeDocumentPersonResponsible(eq("Type Document Person Responsible"));
        verify(affiliateMercantile).setTypePerson(eq("Type Person"));
        verify(affiliateMercantile).setZoneLocationEmployer(eq("Zone Location Employer"));
        verify(affiliateMercantileRepository).findOne(isA(Specification.class));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#scheduleInterviewWeb(DateInterviewWebDTO)}
     */
    @Test
    void testScheduleInterviewWeb() {
        // Arrange
        when(scheduleInterviewWebService.createScheduleInterviewWeb(Mockito.<DateInterviewWebDTO>any())).thenReturn(true);

        // Act
        Boolean actualScheduleInterviewWebResult = affiliationEmployerActivitiesMercantileServiceImpl
                .scheduleInterviewWeb(new DateInterviewWebDTO());

        // Assert
        verify(scheduleInterviewWebService).createScheduleInterviewWeb(isA(DateInterviewWebDTO.class));
        assertTrue(actualScheduleInterviewWebResult);
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#scheduleInterviewWeb(DateInterviewWebDTO)}
     */
    @Test
    void testScheduleInterviewWeb2() {
        // Arrange
        when(scheduleInterviewWebService.createScheduleInterviewWeb(Mockito.<DateInterviewWebDTO>any())).thenReturn(false);

        // Act
        Boolean actualScheduleInterviewWebResult = affiliationEmployerActivitiesMercantileServiceImpl
                .scheduleInterviewWeb(new DateInterviewWebDTO());

        // Assert
        verify(scheduleInterviewWebService).createScheduleInterviewWeb(isA(DateInterviewWebDTO.class));
        assertFalse(actualScheduleInterviewWebResult);
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#scheduleInterviewWeb(DateInterviewWebDTO)}
     */
    @Test
    void testScheduleInterviewWeb3() {
        // Arrange
        when(scheduleInterviewWebService.createScheduleInterviewWeb(Mockito.<DateInterviewWebDTO>any()))
                .thenThrow(new AffiliationError("Not all who wander are lost"));

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.scheduleInterviewWeb(new DateInterviewWebDTO()));
        verify(scheduleInterviewWebService).createScheduleInterviewWeb(isA(DateInterviewWebDTO.class));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#interviewWeb(StateAffiliation)}
     */
    @Test
    void testInterviewWeb() {
        // Arrange
        AffiliateMercantile affiliateMercantile = new AffiliateMercantile();
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findOne(Mockito.<Specification<AffiliateMercantile>>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.interviewWeb(new StateAffiliation()));
        verify(affiliateMercantileRepository).findOne(isA(Specification.class));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#interviewWeb(StateAffiliation)}
     */
    @Test
    void testInterviewWeb2() {
        // Arrange
        AffiliateMercantile affiliateMercantile = mock(AffiliateMercantile.class);
        when(affiliateMercantile.getAffiliationCancelled()).thenReturn(true);
        doNothing().when(affiliateMercantile).setActivityEconomicPrimary(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryFour(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryOne(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryThree(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryTwo(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setAddress(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAddressContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAffiliationCancelled(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setAffiliationStatus(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAfp(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setBusinessName(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipality(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipalityContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDateRequest(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartment(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartmentContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDigitVerificationDV(Mockito.<Integer>any());
        doNothing().when(affiliateMercantile).setEmail(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEmailContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEps(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setFiledNumber(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setId(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCity(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCityContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartment(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartmentContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdFolderAlfresco(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdUserPreRegister(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIsBis(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setIsBisContactCompany(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setNumberDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberWorkers(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setPhoneOne(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneOneContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwo(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwoContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStageManagement(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStatusDocument(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setTypeDocumentIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypeDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypePerson(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setZoneLocationEmployer(Mockito.<String>any());
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findOne(Mockito.<Specification<AffiliateMercantile>>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.interviewWeb(new StateAffiliation()));
        verify(affiliateMercantile).getAffiliationCancelled();
        verify(affiliateMercantile).setActivityEconomicPrimary(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryFour(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryOne(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryThree(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryTwo(eq(1L));
        verify(affiliateMercantile).setAddress(eq("42 Main St"));
        verify(affiliateMercantile).setAddressContactCompany(eq("42 Main St"));
        verify(affiliateMercantile).setAffiliationCancelled(eq(true));
        verify(affiliateMercantile).setAffiliationStatus(eq("Affiliation Status"));
        verify(affiliateMercantile).setAfp(eq("Afp"));
        verify(affiliateMercantile).setBusinessName(eq("Business Name"));
        verify(affiliateMercantile).setCityMunicipality(eq("Oxford"));
        verify(affiliateMercantile).setCityMunicipalityContactCompany(eq("Oxford"));
        verify(affiliateMercantile).setDateRequest(eq("2020-03-01"));
        verify(affiliateMercantile).setDepartment(eq("Department"));
        verify(affiliateMercantile).setDepartmentContactCompany(eq("Department Contact Company"));
        verify(affiliateMercantile).setDigitVerificationDV(eq(1));
        verify(affiliateMercantile).setEmail(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEmailContactCompany(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEps(eq("Eps"));
        verify(affiliateMercantile).setFiledNumber(eq("42"));
        verify(affiliateMercantile).setId(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreet(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCity(eq(1L));
        verify(affiliateMercantile).setIdCityContactCompany(eq(1L));
        verify(affiliateMercantile).setIdDepartment(eq(1L));
        verify(affiliateMercantile).setIdDepartmentContactCompany(eq(1L));
        verify(affiliateMercantile).setIdFolderAlfresco(eq("Id Folder Alfresco"));
        verify(affiliateMercantile).setIdHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreet(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdMainStreet(eq(1L));
        verify(affiliateMercantile).setIdMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreet(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdUserPreRegister(eq(1L));
        verify(affiliateMercantile).setIsBis(eq(true));
        verify(affiliateMercantile).setIsBisContactCompany(eq(true));
        verify(affiliateMercantile).setNumberDocumentPersonResponsible(eq("42"));
        verify(affiliateMercantile).setNumberIdentification(eq("42"));
        verify(affiliateMercantile).setNumberWorkers(eq(1L));
        verify(affiliateMercantile).setPhoneOne(eq("6625550144"));
        verify(affiliateMercantile).setPhoneOneContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwo(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwoContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setStageManagement(eq("Stage Management"));
        verify(affiliateMercantile).setStatusDocument(eq(true));
        verify(affiliateMercantile).setTypeDocumentIdentification(eq("Type Document Identification"));
        verify(affiliateMercantile).setTypeDocumentPersonResponsible(eq("Type Document Person Responsible"));
        verify(affiliateMercantile).setTypePerson(eq("Type Person"));
        verify(affiliateMercantile).setZoneLocationEmployer(eq("Zone Location Employer"));
        verify(affiliateMercantileRepository).findOne(isA(Specification.class));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#interviewWeb(StateAffiliation)}
     */
    @Test
    void testInterviewWeb3() {
        // Arrange
        AffiliateMercantile affiliateMercantile = mock(AffiliateMercantile.class);
        when(affiliateMercantile.getAffiliationCancelled()).thenReturn(false);
        when(affiliateMercantile.getStatusDocument()).thenReturn(true);
        doNothing().when(affiliateMercantile).setActivityEconomicPrimary(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryFour(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryOne(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryThree(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryTwo(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setAddress(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAddressContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAffiliationCancelled(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setAffiliationStatus(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAfp(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setBusinessName(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipality(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipalityContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDateRequest(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartment(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartmentContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDigitVerificationDV(Mockito.<Integer>any());
        doNothing().when(affiliateMercantile).setEmail(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEmailContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEps(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setFiledNumber(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setId(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCity(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCityContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartment(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartmentContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdFolderAlfresco(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdUserPreRegister(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIsBis(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setIsBisContactCompany(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setNumberDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberWorkers(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setPhoneOne(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneOneContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwo(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwoContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStageManagement(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStatusDocument(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setTypeDocumentIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypeDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypePerson(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setZoneLocationEmployer(Mockito.<String>any());
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findOne(Mockito.<Specification<AffiliateMercantile>>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.interviewWeb(new StateAffiliation()));
        verify(affiliateMercantile).getAffiliationCancelled();
        verify(affiliateMercantile).getStatusDocument();
        verify(affiliateMercantile).setActivityEconomicPrimary(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryFour(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryOne(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryThree(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryTwo(eq(1L));
        verify(affiliateMercantile).setAddress(eq("42 Main St"));
        verify(affiliateMercantile).setAddressContactCompany(eq("42 Main St"));
        verify(affiliateMercantile).setAffiliationCancelled(eq(true));
        verify(affiliateMercantile).setAffiliationStatus(eq("Affiliation Status"));
        verify(affiliateMercantile).setAfp(eq("Afp"));
        verify(affiliateMercantile).setBusinessName(eq("Business Name"));
        verify(affiliateMercantile).setCityMunicipality(eq("Oxford"));
        verify(affiliateMercantile).setCityMunicipalityContactCompany(eq("Oxford"));
        verify(affiliateMercantile).setDateRequest(eq("2020-03-01"));
        verify(affiliateMercantile).setDepartment(eq("Department"));
        verify(affiliateMercantile).setDepartmentContactCompany(eq("Department Contact Company"));
        verify(affiliateMercantile).setDigitVerificationDV(eq(1));
        verify(affiliateMercantile).setEmail(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEmailContactCompany(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEps(eq("Eps"));
        verify(affiliateMercantile).setFiledNumber(eq("42"));
        verify(affiliateMercantile).setId(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreet(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCity(eq(1L));
        verify(affiliateMercantile).setIdCityContactCompany(eq(1L));
        verify(affiliateMercantile).setIdDepartment(eq(1L));
        verify(affiliateMercantile).setIdDepartmentContactCompany(eq(1L));
        verify(affiliateMercantile).setIdFolderAlfresco(eq("Id Folder Alfresco"));
        verify(affiliateMercantile).setIdHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreet(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdMainStreet(eq(1L));
        verify(affiliateMercantile).setIdMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreet(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdUserPreRegister(eq(1L));
        verify(affiliateMercantile).setIsBis(eq(true));
        verify(affiliateMercantile).setIsBisContactCompany(eq(true));
        verify(affiliateMercantile).setNumberDocumentPersonResponsible(eq("42"));
        verify(affiliateMercantile).setNumberIdentification(eq("42"));
        verify(affiliateMercantile).setNumberWorkers(eq(1L));
        verify(affiliateMercantile).setPhoneOne(eq("6625550144"));
        verify(affiliateMercantile).setPhoneOneContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwo(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwoContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setStageManagement(eq("Stage Management"));
        verify(affiliateMercantile).setStatusDocument(eq(true));
        verify(affiliateMercantile).setTypeDocumentIdentification(eq("Type Document Identification"));
        verify(affiliateMercantile).setTypeDocumentPersonResponsible(eq("Type Document Person Responsible"));
        verify(affiliateMercantile).setTypePerson(eq("Type Person"));
        verify(affiliateMercantile).setZoneLocationEmployer(eq("Zone Location Employer"));
        verify(affiliateMercantileRepository).findOne(isA(Specification.class));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#singnature(Long)}
     */
    @Test
    void testSingnature() {
        // Arrange
        AffiliateMercantile affiliateMercantile = new AffiliateMercantile();
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(AffiliationError.class, () -> affiliationEmployerActivitiesMercantileServiceImpl.singnature(1L));
        verify(affiliateMercantileRepository).findById(eq(1L));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#singnature(Long)}
     */
    @Test
    void testSingnature2() {
        // Arrange
        AffiliateMercantile affiliateMercantile = mock(AffiliateMercantile.class);
        when(affiliateMercantile.getAffiliationCancelled()).thenReturn(true);
        doNothing().when(affiliateMercantile).setActivityEconomicPrimary(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryFour(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryOne(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryThree(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryTwo(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setAddress(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAddressContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAffiliationCancelled(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setAffiliationStatus(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAfp(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setBusinessName(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipality(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipalityContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDateRequest(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartment(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartmentContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDigitVerificationDV(Mockito.<Integer>any());
        doNothing().when(affiliateMercantile).setEmail(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEmailContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEps(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setFiledNumber(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setId(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCity(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCityContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartment(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartmentContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdFolderAlfresco(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdUserPreRegister(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIsBis(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setIsBisContactCompany(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setNumberDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberWorkers(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setPhoneOne(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneOneContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwo(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwoContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStageManagement(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStatusDocument(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setTypeDocumentIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypeDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypePerson(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setZoneLocationEmployer(Mockito.<String>any());
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(AffiliationError.class, () -> affiliationEmployerActivitiesMercantileServiceImpl.singnature(1L));
        verify(affiliateMercantile).getAffiliationCancelled();
        verify(affiliateMercantile).setActivityEconomicPrimary(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryFour(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryOne(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryThree(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryTwo(eq(1L));
        verify(affiliateMercantile).setAddress(eq("42 Main St"));
        verify(affiliateMercantile).setAddressContactCompany(eq("42 Main St"));
        verify(affiliateMercantile).setAffiliationCancelled(eq(true));
        verify(affiliateMercantile).setAffiliationStatus(eq("Affiliation Status"));
        verify(affiliateMercantile).setAfp(eq("Afp"));
        verify(affiliateMercantile).setBusinessName(eq("Business Name"));
        verify(affiliateMercantile).setCityMunicipality(eq("Oxford"));
        verify(affiliateMercantile).setCityMunicipalityContactCompany(eq("Oxford"));
        verify(affiliateMercantile).setDateRequest(eq("2020-03-01"));
        verify(affiliateMercantile).setDepartment(eq("Department"));
        verify(affiliateMercantile).setDepartmentContactCompany(eq("Department Contact Company"));
        verify(affiliateMercantile).setDigitVerificationDV(eq(1));
        verify(affiliateMercantile).setEmail(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEmailContactCompany(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEps(eq("Eps"));
        verify(affiliateMercantile).setFiledNumber(eq("42"));
        verify(affiliateMercantile).setId(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreet(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCity(eq(1L));
        verify(affiliateMercantile).setIdCityContactCompany(eq(1L));
        verify(affiliateMercantile).setIdDepartment(eq(1L));
        verify(affiliateMercantile).setIdDepartmentContactCompany(eq(1L));
        verify(affiliateMercantile).setIdFolderAlfresco(eq("Id Folder Alfresco"));
        verify(affiliateMercantile).setIdHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreet(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdMainStreet(eq(1L));
        verify(affiliateMercantile).setIdMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreet(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdUserPreRegister(eq(1L));
        verify(affiliateMercantile).setIsBis(eq(true));
        verify(affiliateMercantile).setIsBisContactCompany(eq(true));
        verify(affiliateMercantile).setNumberDocumentPersonResponsible(eq("42"));
        verify(affiliateMercantile).setNumberIdentification(eq("42"));
        verify(affiliateMercantile).setNumberWorkers(eq(1L));
        verify(affiliateMercantile).setPhoneOne(eq("6625550144"));
        verify(affiliateMercantile).setPhoneOneContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwo(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwoContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setStageManagement(eq("Stage Management"));
        verify(affiliateMercantile).setStatusDocument(eq(true));
        verify(affiliateMercantile).setTypeDocumentIdentification(eq("Type Document Identification"));
        verify(affiliateMercantile).setTypeDocumentPersonResponsible(eq("Type Document Person Responsible"));
        verify(affiliateMercantile).setTypePerson(eq("Type Person"));
        verify(affiliateMercantile).setZoneLocationEmployer(eq("Zone Location Employer"));
        verify(affiliateMercantileRepository).findById(eq(1L));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#singnature(Long)}
     */
    @Test
    void testSingnature3() {
        // Arrange
        AffiliateMercantile affiliateMercantile = mock(AffiliateMercantile.class);
        when(affiliateMercantile.getAffiliationCancelled()).thenReturn(false);
        when(affiliateMercantile.getStatusDocument()).thenReturn(true);
        doNothing().when(affiliateMercantile).setActivityEconomicPrimary(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryFour(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryOne(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryThree(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryTwo(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setAddress(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAddressContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAffiliationCancelled(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setAffiliationStatus(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAfp(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setBusinessName(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipality(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipalityContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDateRequest(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartment(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartmentContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDigitVerificationDV(Mockito.<Integer>any());
        doNothing().when(affiliateMercantile).setEmail(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEmailContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEps(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setFiledNumber(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setId(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPoint2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCity(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdCityContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartment(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdDepartmentContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdFolderAlfresco(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter1MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetter2MainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdLetterSecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum1SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNum2SecondStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreet(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdNumberMainStreetContactCompany(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdUserPreRegister(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIsBis(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setIsBisContactCompany(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setNumberDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberWorkers(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setPhoneOne(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneOneContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwo(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwoContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStageManagement(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStatusDocument(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setTypeDocumentIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypeDocumentPersonResponsible(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypePerson(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setZoneLocationEmployer(Mockito.<String>any());
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(AffiliationError.class, () -> affiliationEmployerActivitiesMercantileServiceImpl.singnature(1L));
        verify(affiliateMercantile).getAffiliationCancelled();
        verify(affiliateMercantile).getStatusDocument();
        verify(affiliateMercantile).setActivityEconomicPrimary(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryFour(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryOne(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryThree(eq(1L));
        verify(affiliateMercantile).setActivityEconomicSecondaryTwo(eq(1L));
        verify(affiliateMercantile).setAddress(eq("42 Main St"));
        verify(affiliateMercantile).setAddressContactCompany(eq("42 Main St"));
        verify(affiliateMercantile).setAffiliationCancelled(eq(true));
        verify(affiliateMercantile).setAffiliationStatus(eq("Affiliation Status"));
        verify(affiliateMercantile).setAfp(eq("Afp"));
        verify(affiliateMercantile).setBusinessName(eq("Business Name"));
        verify(affiliateMercantile).setCityMunicipality(eq("Oxford"));
        verify(affiliateMercantile).setCityMunicipalityContactCompany(eq("Oxford"));
        verify(affiliateMercantile).setDateRequest(eq("2020-03-01"));
        verify(affiliateMercantile).setDepartment(eq("Department"));
        verify(affiliateMercantile).setDepartmentContactCompany(eq("Department Contact Company"));
        verify(affiliateMercantile).setDigitVerificationDV(eq(1));
        verify(affiliateMercantile).setEmail(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEmailContactCompany(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEps(eq("Eps"));
        verify(affiliateMercantile).setFiledNumber(eq("42"));
        verify(affiliateMercantile).setId(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2(eq(1L));
        verify(affiliateMercantile).setIdCardinalPoint2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreet(eq(1L));
        verify(affiliateMercantile).setIdCardinalPointMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdCity(eq(1L));
        verify(affiliateMercantile).setIdCityContactCompany(eq(1L));
        verify(affiliateMercantile).setIdDepartment(eq(1L));
        verify(affiliateMercantile).setIdDepartmentContactCompany(eq(1L));
        verify(affiliateMercantile).setIdFolderAlfresco(eq("Id Folder Alfresco"));
        verify(affiliateMercantile).setIdHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter1MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreet(eq(1L));
        verify(affiliateMercantile).setIdLetter2MainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreet(eq(1L));
        verify(affiliateMercantile).setIdLetterSecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdMainStreet(eq(1L));
        verify(affiliateMercantile).setIdMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum1SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreet(eq(1L));
        verify(affiliateMercantile).setIdNum2SecondStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty1ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty2ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty3ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4(eq(1L));
        verify(affiliateMercantile).setIdNumHorizontalProperty4ContactCompany(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreet(eq(1L));
        verify(affiliateMercantile).setIdNumberMainStreetContactCompany(eq(1L));
        verify(affiliateMercantile).setIdUserPreRegister(eq(1L));
        verify(affiliateMercantile).setIsBis(eq(true));
        verify(affiliateMercantile).setIsBisContactCompany(eq(true));
        verify(affiliateMercantile).setNumberDocumentPersonResponsible(eq("42"));
        verify(affiliateMercantile).setNumberIdentification(eq("42"));
        verify(affiliateMercantile).setNumberWorkers(eq(1L));
        verify(affiliateMercantile).setPhoneOne(eq("6625550144"));
        verify(affiliateMercantile).setPhoneOneContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwo(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwoContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setStageManagement(eq("Stage Management"));
        verify(affiliateMercantile).setStatusDocument(eq(true));
        verify(affiliateMercantile).setTypeDocumentIdentification(eq("Type Document Identification"));
        verify(affiliateMercantile).setTypeDocumentPersonResponsible(eq("Type Document Person Responsible"));
        verify(affiliateMercantile).setTypePerson(eq("Type Person"));
        verify(affiliateMercantile).setZoneLocationEmployer(eq("Zone Location Employer"));
        verify(affiliateMercantileRepository).findById(eq(1L));
    }

}
