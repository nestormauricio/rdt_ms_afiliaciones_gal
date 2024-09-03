package com.gal.afiliaciones.application.service.affiliate.affiliationemployeractivitiesmercantile.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gal.afiliaciones.application.service.IUserRegisterService;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.alfresco.ErrorFindDocumentsAlfresco;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IDataDocumentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.DataBasicCompanyDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.DataContactCompanyDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.DataLegalRepresentativeDTO;
import com.gal.afiliaciones.infrastructure.dto.wsconfecamaras.RecordResponseDTO;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
                () -> affiliationEmployerActivitiesMercantileServiceImpl.validationsStepOne("42", "NIT", "Dv"));
        verify(iUserRegisterService).calculateModulo11DV(eq("42"));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#validationsStepOne(String, String, String)}
     */
    @Test
    void testValidationsStepOne3() {
        // Arrange
        when(iUserRegisterService.isEmployerPersonJuridica(anyLong())).thenReturn(true);
        when(iUserRegisterService.calculateModulo11DV(Mockito.<String>any())).thenReturn(1);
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

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.validationsStepOne("42", "NIT", "1"));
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
        when(iUserRegisterService.isEmployerPersonJuridica(anyLong())).thenReturn(true);
        when(iUserRegisterService.calculateModulo11DV(Mockito.<String>any())).thenReturn(1);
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

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.validationsStepOne("42", "NIT", "1"));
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
        when(iUserRegisterService.isEmployerPersonJuridica(anyLong())).thenReturn(true);
        when(iUserRegisterService.calculateModulo11DV(Mockito.<String>any())).thenReturn(1);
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

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.validationsStepOne("42", "NIT", "1"));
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
        when(iUserRegisterService.isEmployerPersonJuridica(anyLong())).thenReturn(false);
        when(iUserRegisterService.isEmployerPersonNatural(anyLong())).thenReturn(true);
        when(iUserRegisterService.calculateModulo11DV(Mockito.<String>any())).thenReturn(1);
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

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.validationsStepOne("42", "NIT", "1"));
        verify(iUserRegisterService).calculateModulo11DV(eq("42"));
        verify(iUserRegisterService).isEmployerPersonJuridica(eq(42L));
        verify(iUserRegisterService).isEmployerPersonNatural(eq(42L));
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
    void testValidationsStepOne7() {
        // Arrange
        when(iUserRegisterService.isEmployerPersonJuridica(anyLong())).thenReturn(true);
        when(iUserRegisterService.calculateModulo11DV(Mockito.<String>any())).thenReturn(1);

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

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> affiliationEmployerActivitiesMercantileServiceImpl.validationsStepOne("42", "NIT", "1"));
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
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stepOne(DataBasicCompanyDTO)}
     */
    @Test
    void testStepOne2() {
        // Arrange
        AffiliateMercantile affiliateMercantile = new AffiliateMercantile();
        affiliateMercantile.setActivityEconomicPrimary("Activity Economic Primary");
        affiliateMercantile.setActivityEconomicSecondaryFour("Activity Economic Secondary Four");
        affiliateMercantile.setActivityEconomicSecondaryOne("Activity Economic Secondary One");
        affiliateMercantile.setActivityEconomicSecondaryThree("Activity Economic Secondary Three");
        affiliateMercantile.setActivityEconomicSecondaryTwo("Activity Economic Secondary Two");
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1L);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        when(affiliateMercantileRepository.save(Mockito.<AffiliateMercantile>any())).thenReturn(affiliateMercantile);

        // Act
        AffiliateMercantile actualStepOneResult = affiliationEmployerActivitiesMercantileServiceImpl
                .stepOne(new DataBasicCompanyDTO(
                        "Error, datos incompletos!!", "42", 1L, "Error, datos incompletos!!", "Error, datos incompletos!!", 1L,
                        "Error, datos incompletos!!", "Error, datos incompletos!!", "Oxford", "42 Main St", "6625550144",
                        "6625550144", "jane.doe@example.org", true, new DataContactCompanyDTO("Error, datos incompletos!!",
                        "Oxford", "42 Main St", "6625550144", "6625550144", "jane.doe@example.org"),
                        "Error, datos incompletos!!"));

        // Assert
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
        affiliateMercantile.setActivityEconomicPrimary("Activity Economic Primary");
        affiliateMercantile.setActivityEconomicSecondaryFour("Activity Economic Secondary Four");
        affiliateMercantile.setActivityEconomicSecondaryOne("Activity Economic Secondary One");
        affiliateMercantile.setActivityEconomicSecondaryThree("Activity Economic Secondary Three");
        affiliateMercantile.setActivityEconomicSecondaryTwo("Activity Economic Secondary Two");
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1L);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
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
        affiliateMercantile.setActivityEconomicPrimary("Activity Economic Primary");
        affiliateMercantile.setActivityEconomicSecondaryFour("Activity Economic Secondary Four");
        affiliateMercantile.setActivityEconomicSecondaryOne("Activity Economic Secondary One");
        affiliateMercantile.setActivityEconomicSecondaryThree("Activity Economic Secondary Three");
        affiliateMercantile.setActivityEconomicSecondaryTwo("Activity Economic Secondary Two");
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1L);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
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
        affiliateMercantile.setActivityEconomicPrimary("Activity Economic Primary");
        affiliateMercantile.setActivityEconomicSecondaryFour("Activity Economic Secondary Four");
        affiliateMercantile.setActivityEconomicSecondaryOne("Activity Economic Secondary One");
        affiliateMercantile.setActivityEconomicSecondaryThree("Activity Economic Secondary Three");
        affiliateMercantile.setActivityEconomicSecondaryTwo("Activity Economic Secondary Two");
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1L);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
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
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stepThree(Long, List)}
     */
    @Test
    void testStepThree() {
        // Arrange
        AffiliateMercantile affiliateMercantile = new AffiliateMercantile();
        affiliateMercantile.setActivityEconomicPrimary("Activity Economic Primary");
        affiliateMercantile.setActivityEconomicSecondaryFour("Activity Economic Secondary Four");
        affiliateMercantile.setActivityEconomicSecondaryOne("Activity Economic Secondary One");
        affiliateMercantile.setActivityEconomicSecondaryThree("Activity Economic Secondary Three");
        affiliateMercantile.setActivityEconomicSecondaryTwo("Activity Economic Secondary Two");
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1L);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act
        Map<String, Object> actualStepThreeResult = affiliationEmployerActivitiesMercantileServiceImpl.stepThree(1L,
                new ArrayList<>());

        // Assert
        verify(affiliateMercantileRepository).findById(eq(1L));
        assertEquals(2, actualStepThreeResult.size());
        Object getResult = actualStepThreeResult.get("listDataDocumentAffiliate");
        assertTrue(getResult instanceof List);
        assertTrue(((List<Object>) getResult).isEmpty());
        assertSame(affiliateMercantile, actualStepThreeResult.get("affiliateMercantile"));
    }

    /**
     * Method under test:
     * {@link AffiliationEmployerActivitiesMercantileServiceImpl#stepThree(Long, List)}
     */
    @Test
    void testStepThree2() {
        // Arrange
        AffiliateMercantile affiliateMercantile = mock(AffiliateMercantile.class);
        when(affiliateMercantile.getNumberIdentification()).thenReturn("42");
        doNothing().when(affiliateMercantile).setActivityEconomicPrimary(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryFour(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryOne(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryThree(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setActivityEconomicSecondaryTwo(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAddress(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAddressContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setAffiliationCancelled(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setAfp(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setBusinessName(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipality(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setCityMunicipalityContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDateRequest(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartment(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDepartmentContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setDigitVerificationDV(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setEmail(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEmailContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setEps(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setFiledNumber(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setId(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setIdFolderAlfresco(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setIdUserPreRegister(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setNumberIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setNumberWorkers(Mockito.<Long>any());
        doNothing().when(affiliateMercantile).setPhoneOne(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneOneContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwo(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setPhoneTwoContactCompany(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStageManagement(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setStatusDocument(Mockito.<Boolean>any());
        doNothing().when(affiliateMercantile).setTypeDocumentIdentification(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setTypePerson(Mockito.<String>any());
        doNothing().when(affiliateMercantile).setZoneLocationEmployer(Mockito.<String>any());
        affiliateMercantile.setActivityEconomicPrimary("Activity Economic Primary");
        affiliateMercantile.setActivityEconomicSecondaryFour("Activity Economic Secondary Four");
        affiliateMercantile.setActivityEconomicSecondaryOne("Activity Economic Secondary One");
        affiliateMercantile.setActivityEconomicSecondaryThree("Activity Economic Secondary Three");
        affiliateMercantile.setActivityEconomicSecondaryTwo("Activity Economic Secondary Two");
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAfp("Afp");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality("Oxford");
        affiliateMercantile.setCityMunicipalityContactCompany("Oxford");
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment("Department");
        affiliateMercantile.setDepartmentContactCompany("Department Contact Company");
        affiliateMercantile.setDigitVerificationDV(1L);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps("Eps");
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act
        Map<String, Object> actualStepThreeResult = affiliationEmployerActivitiesMercantileServiceImpl.stepThree(1L,
                new ArrayList<>());

        // Assert
        verify(affiliateMercantile).getNumberIdentification();
        verify(affiliateMercantile).setActivityEconomicPrimary(eq("Activity Economic Primary"));
        verify(affiliateMercantile).setActivityEconomicSecondaryFour(eq("Activity Economic Secondary Four"));
        verify(affiliateMercantile).setActivityEconomicSecondaryOne(eq("Activity Economic Secondary One"));
        verify(affiliateMercantile).setActivityEconomicSecondaryThree(eq("Activity Economic Secondary Three"));
        verify(affiliateMercantile).setActivityEconomicSecondaryTwo(eq("Activity Economic Secondary Two"));
        verify(affiliateMercantile).setAddress(eq("42 Main St"));
        verify(affiliateMercantile).setAddressContactCompany(eq("42 Main St"));
        verify(affiliateMercantile).setAffiliationCancelled(eq(true));
        verify(affiliateMercantile).setAfp(eq("Afp"));
        verify(affiliateMercantile).setBusinessName(eq("Business Name"));
        verify(affiliateMercantile).setCityMunicipality(eq("Oxford"));
        verify(affiliateMercantile).setCityMunicipalityContactCompany(eq("Oxford"));
        verify(affiliateMercantile).setDateRequest(eq("2020-03-01"));
        verify(affiliateMercantile).setDepartment(eq("Department"));
        verify(affiliateMercantile).setDepartmentContactCompany(eq("Department Contact Company"));
        verify(affiliateMercantile).setDigitVerificationDV(eq(1L));
        verify(affiliateMercantile).setEmail(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEmailContactCompany(eq("jane.doe@example.org"));
        verify(affiliateMercantile).setEps(eq("Eps"));
        verify(affiliateMercantile).setFiledNumber(eq("42"));
        verify(affiliateMercantile).setId(eq(1L));
        verify(affiliateMercantile).setIdFolderAlfresco(eq("Id Folder Alfresco"));
        verify(affiliateMercantile).setIdUserPreRegister(eq(1L));
        verify(affiliateMercantile).setNumberIdentification(eq("42"));
        verify(affiliateMercantile).setNumberWorkers(eq(1L));
        verify(affiliateMercantile).setPhoneOne(eq("6625550144"));
        verify(affiliateMercantile).setPhoneOneContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwo(eq("6625550144"));
        verify(affiliateMercantile).setPhoneTwoContactCompany(eq("6625550144"));
        verify(affiliateMercantile).setStageManagement(eq("Stage Management"));
        verify(affiliateMercantile).setStatusDocument(eq(true));
        verify(affiliateMercantile).setTypeDocumentIdentification(eq("Type Document Identification"));
        verify(affiliateMercantile).setTypePerson(eq("Type Person"));
        verify(affiliateMercantile).setZoneLocationEmployer(eq("Zone Location Employer"));
        verify(affiliateMercantileRepository).findById(eq(1L));
        assertEquals(2, actualStepThreeResult.size());
        Object getResult = actualStepThreeResult.get("listDataDocumentAffiliate");
        assertTrue(getResult instanceof List);
        assertTrue(((List<Object>) getResult).isEmpty());
        assertTrue(actualStepThreeResult.containsKey("affiliateMercantile"));
    }
}
