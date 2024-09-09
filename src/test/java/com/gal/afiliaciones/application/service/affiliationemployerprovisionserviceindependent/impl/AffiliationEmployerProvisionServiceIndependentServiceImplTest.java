package com.gal.afiliaciones.application.service.affiliationemployerprovisionserviceindependent.impl;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.affiliation.ErrorAffiliationProvisionService;
import com.gal.afiliaciones.config.ex.affiliation.ResponseMessageAffiliation;
import com.gal.afiliaciones.config.ex.affiliation.WSConsultIndependentWorkerFound;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.AddressContractDataStep2DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.AddressIndependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.AddressWorkDataCenterDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ConsultIndependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ContractorDataStep1DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ContractorDataStep2DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.EconomicActivityStep2;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.InformationIndependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ProvisionServiceAffiliationStep1DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ProvisionServiceAffiliationStep2DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ResponseConsultWorkerDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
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

@ContextConfiguration(classes = {AffiliationEmployerProvisionServiceIndependentServiceImpl.class})
@ExtendWith(SpringExtension.class)
@DisabledInAotMode
class AffiliationEmployerProvisionServiceIndependentServiceImplTest {
  @MockBean
  private AffiliateRepository affiliateRepository;

  @Autowired
  private AffiliationEmployerProvisionServiceIndependentServiceImpl affiliationEmployerProvisionServiceIndependentServiceImpl;

  @MockBean
  private GenericWebClient genericWebClient;

  @MockBean
  private IAffiliationEmployerDomesticServiceIndependentRepository iAffiliationEmployerDomesticServiceIndependentRepository;

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#createAffiliationProvisionServiceStep1(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testCreateAffiliationProvisionServiceStep1() {
    // Arrange
    ProvisionServiceAffiliationStep1DTO dto = new ProvisionServiceAffiliationStep1DTO();
    dto.setContractorDataDTO(new ContractorDataStep1DTO());

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.createAffiliationProvisionServiceStep1(dto));
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#createAffiliationProvisionServiceStep2(ProvisionServiceAffiliationStep2DTO)}
   */
  @Test
  void testCreateAffiliationProvisionServiceStep2() {
    // Arrange
    ProvisionServiceAffiliationStep2DTO dto = mock(ProvisionServiceAffiliationStep2DTO.class);
    when(dto.getEconomicActivityStep2()).thenThrow(new AffiliationError("Not all who wander are lost"));
    when(dto.getContractorDataStep2DTO()).thenReturn(new ContractorDataStep2DTO());
    when(dto.getAddressWorkDataCenterDTO()).thenReturn(new AddressWorkDataCenterDTO());

    // Act and Assert
    assertThrows(AffiliationError.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.createAffiliationProvisionServiceStep2(dto));
    verify(dto).getAddressWorkDataCenterDTO();
    verify(dto).getContractorDataStep2DTO();
    verify(dto).getEconomicActivityStep2();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#createAffiliationProvisionServiceStep1(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testCreateAffiliationProvisionServiceStep12() {
    // Arrange, Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.createAffiliationProvisionServiceStep1(null));
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#createAffiliationProvisionServiceStep1(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testCreateAffiliationProvisionServiceStep13() {
    // Arrange
    ProvisionServiceAffiliationStep1DTO dto = mock(ProvisionServiceAffiliationStep1DTO.class);
    when(dto.getInformationIndependentWorkerDTO()).thenReturn(null);
    when(dto.getContractorDataDTO()).thenReturn(
        new ContractorDataStep1DTO("Atención. Para continuar, asegúrate de completar todos los campos obligatorios.",
            "42", 1, "Atención. Para continuar, asegúrate de completar todos los campos obligatorios.",
            "Atención. Para continuar, asegúrate de completar todos los campos obligatorios.", "42", "Jane",
            "Atención. Para continuar, asegúrate de completar todos los campos obligatorios.", "Doe", "Doe",
            "jane.doe@example.org", "Atención. Para continuar, asegúrate de completar todos los campos obligatorios."));

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.createAffiliationProvisionServiceStep1(dto));
    verify(dto, atLeast(1)).getContractorDataDTO();
    verify(dto).getInformationIndependentWorkerDTO();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#createAffiliationProvisionServiceStep1(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testCreateAffiliationProvisionServiceStep14() {
    // Arrange
    Affiliation affiliation = new Affiliation();
    affiliation.setAdditionalCode("Additional Code");
    affiliation.setAddress("42 Main St");
    affiliation.setAddressContractDataStep2("42 Main St");
    affiliation.setAddressEmployer("42 Main St");
    affiliation.setAddressIndependentWorker("42 Main St");
    affiliation.setAddressWorkDataCenter("42 Main St");
    affiliation.setAge("Age");
    affiliation.setCityMunicipality("Oxford");
    affiliation.setClassRisk("Class Risk");
    affiliation.setCodeCIIU("Code CIIU");
    affiliation.setCodeContributorType(1L);
    affiliation.setCodeLegalNatureEmployer(1L);
    affiliation.setCodeMainEconomicActivity("Code Main Economic Activity");
    affiliation.setCompanyName("Company Name");
    affiliation.setContractMonthlyValue(new BigDecimal("2.3"));
    affiliation.setContractQuality("Contract Quality");
    affiliation.setContractTotalValue(new BigDecimal("2.3"));
    affiliation.setContractType("Contract Type");
    affiliation.setCurrentARL("Current ARL");
    affiliation.setDateOfBirth(LocalDate.of(1970, 1, 1));
    affiliation.setDateOfBirthIndependentWorker(LocalDate.of(1970, 1, 1));
    affiliation.setDateRequest("2020-03-01");
    affiliation.setDepartment("Department");
    affiliation.setDepartmentEmployer("Department Employer");
    affiliation.setDescription("The characteristics of someone or something");
    affiliation.setDuration("Duration");
    affiliation.setDv(1);
    affiliation.setEconomicActivityCode("Economic Activity Code");
    affiliation.setEmail("jane.doe@example.org");
    affiliation.setEmailContractor("jane.doe@example.org");
    affiliation.setEndDate(LocalDate.of(1970, 1, 1));
    affiliation.setFiledNumber("42");
    affiliation.setFirstName("Jane");
    affiliation.setFirstNameContractor("Jane");
    affiliation.setFirstNameIndependentWorker("Jane");
    affiliation.setGender("Gender");
    affiliation.setHealthPromotingEntity("Health Promoting Entity");
    affiliation.setContractIbcValue(new BigDecimal("2.3"));
    affiliation.setId(1L);
    affiliation.setIdCardinalPoint2(1L);
    affiliation.setIdCardinalPoint2ContractDataStep2(1L);
    affiliation.setIdCardinalPoint2Employer(1L);
    affiliation.setIdCardinalPoint2IndependentWorker(1L);
    affiliation.setIdCardinalPoint2WorkDataCenter(1L);
    affiliation.setIdCardinalPointMainStreet(1L);
    affiliation.setIdCardinalPointMainStreetContractDataStep2(1L);
    affiliation.setIdCardinalPointMainStreetEmployer(1L);
    affiliation.setIdCardinalPointMainStreetIndependentWorker(1L);
    affiliation.setIdCardinalPointMainStreetWorkDataCenter(1L);
    affiliation.setIdCityContractDataStep2(1L);
    affiliation.setIdCityIndependentWorker(1L);
    affiliation.setIdCityWorkDataCenter(1L);
    affiliation.setIdDepartmentContractDataStep2(1L);
    affiliation.setIdDepartmentIndependentWorker(1L);
    affiliation.setIdDepartmentWorkDataCenter(1L);
    affiliation.setIdFamilyMember(1L);
    affiliation.setIdFolderAlfresco("Id Folder Alfresco");
    affiliation.setIdHorizontalProperty1(1L);
    affiliation.setIdHorizontalProperty1ContractDataStep2(1L);
    affiliation.setIdHorizontalProperty1Employer(1L);
    affiliation.setIdHorizontalProperty1IndependentWorker(1L);
    affiliation.setIdHorizontalProperty1WorkDataCenter(1L);
    affiliation.setIdHorizontalProperty2(1L);
    affiliation.setIdHorizontalProperty2ContractDataStep2(1L);
    affiliation.setIdHorizontalProperty2Employer(1L);
    affiliation.setIdHorizontalProperty2IndependentWorker(1L);
    affiliation.setIdHorizontalProperty2WorkDataCenter(1L);
    affiliation.setIdHorizontalProperty3(1L);
    affiliation.setIdHorizontalProperty3ContractDataStep2(1L);
    affiliation.setIdHorizontalProperty3Employer(1L);
    affiliation.setIdHorizontalProperty3IndependentWorker(1L);
    affiliation.setIdHorizontalProperty3WorkDataCenter(1L);
    affiliation.setIdHorizontalProperty4(1L);
    affiliation.setIdHorizontalProperty4ContractDataStep2(1L);
    affiliation.setIdHorizontalProperty4Employer(1L);
    affiliation.setIdHorizontalProperty4IndependentWorker(1L);
    affiliation.setIdHorizontalProperty4WorkDataCenter(1L);
    affiliation.setIdLetter1MainStreet(1L);
    affiliation.setIdLetter1MainStreetContractDataStep2(1L);
    affiliation.setIdLetter1MainStreetEmployer(1L);
    affiliation.setIdLetter1MainStreetIndependentWorker(1L);
    affiliation.setIdLetter1MainStreetWorkDataCenter(1L);
    affiliation.setIdLetter2MainStreet(1L);
    affiliation.setIdLetter2MainStreetContractDataStep2(1L);
    affiliation.setIdLetter2MainStreetEmployer(1L);
    affiliation.setIdLetter2MainStreetIndependentWorker(1L);
    affiliation.setIdLetter2MainStreetWorkDataCenter(1L);
    affiliation.setIdLetterSecondStreet(1L);
    affiliation.setIdLetterSecondStreetContractDataStep2(1L);
    affiliation.setIdLetterSecondStreetEmployer(1L);
    affiliation.setIdLetterSecondStreetIndependentWorker(1L);
    affiliation.setIdLetterSecondStreetWorkDataCenter(1L);
    affiliation.setIdMainHeadquarter(1L);
    affiliation.setIdMainStreet(1L);
    affiliation.setIdMainStreetContractDataStep2(1L);
    affiliation.setIdMainStreetEmployer(1L);
    affiliation.setIdMainStreetIndependentWorker(1L);
    affiliation.setIdMainStreetWorkDataCenter(1L);
    affiliation.setIdNum1SecondStreet(1L);
    affiliation.setIdNum1SecondStreetContractDataStep2(1L);
    affiliation.setIdNum1SecondStreetEmployer(1L);
    affiliation.setIdNum1SecondStreetIndependentWorker(1L);
    affiliation.setIdNum1SecondStreetWorkDataCenter(1L);
    affiliation.setIdNum2SecondStreet(1L);
    affiliation.setIdNum2SecondStreetContractDataStep2(1L);
    affiliation.setIdNum2SecondStreetEmployer(1L);
    affiliation.setIdNum2SecondStreetIndependentWorker(1L);
    affiliation.setIdNum2SecondStreetWorkDataCenter(1L);
    affiliation.setIdNumHorizontalProperty1(1L);
    affiliation.setIdNumHorizontalProperty1ContractDataStep2(1L);
    affiliation.setIdNumHorizontalProperty1Employer(1L);
    affiliation.setIdNumHorizontalProperty1IndependentWorker(1L);
    affiliation.setIdNumHorizontalProperty1WorkDataCenter(1L);
    affiliation.setIdNumHorizontalProperty2(1L);
    affiliation.setIdNumHorizontalProperty2ContractDataStep2(1L);
    affiliation.setIdNumHorizontalProperty2Employer(1L);
    affiliation.setIdNumHorizontalProperty2IndependentWorker(1L);
    affiliation.setIdNumHorizontalProperty2WorkDataCenter(1L);
    affiliation.setIdNumHorizontalProperty3(1L);
    affiliation.setIdNumHorizontalProperty3ContractDataStep2(1L);
    affiliation.setIdNumHorizontalProperty3Employer(1L);
    affiliation.setIdNumHorizontalProperty3IndependentWorker(1L);
    affiliation.setIdNumHorizontalProperty3WorkDataCenter(1L);
    affiliation.setIdNumHorizontalProperty4(1L);
    affiliation.setIdNumHorizontalProperty4ContractDataStep2(1L);
    affiliation.setIdNumHorizontalProperty4Employer(1L);
    affiliation.setIdNumHorizontalProperty4IndependentWorker(1L);
    affiliation.setIdNumHorizontalProperty4WorkDataCenter(1L);
    affiliation.setIdNumberMainStreet(1L);
    affiliation.setIdNumberMainStreetContractDataStep2(1L);
    affiliation.setIdNumberMainStreetEmployer(1L);
    affiliation.setIdNumberMainStreetIndependentWorker(1L);
    affiliation.setIdNumberMainStreetWorkDataCenter(1L);
    affiliation.setIdProcedureType(1L);
    affiliation.setIdWorkCenter1(1L);
    affiliation.setIdWorkCenter2(1L);
    affiliation.setIdWorkCenter3(1L);
    affiliation.setIdWorkCenter4(1L);
    affiliation.setIdentificationDocumentNumber("42");
    affiliation.setIdentificationDocumentNumberContractor("42");
    affiliation.setIdentificationDocumentNumberContractorLegalRepresentative("42");
    affiliation.setIdentificationDocumentType("Identification Document Type");
    affiliation.setIdentificationDocumentTypeContractor("Identification Document Type Contractor");
    affiliation.setIdentificationDocumentTypeLegalRepresentative("Identification Document Type Legal Representative");
    affiliation.setInitialNumberWorkers(10);
    affiliation.setIsBis(true);
    affiliation.setIsBisContractDataStep2(true);
    affiliation.setIsBisEmployer(true);
    affiliation.setIsBisIndependentWorker(true);
    affiliation.setIsBisWorkDataCenter(true);
    affiliation.setIsForeignPension(true);
    affiliation.setIsHiringButler(true);
    affiliation.setIsHiringDomesticService(true);
    affiliation.setIsHiringDriver(true);
    affiliation.setIsHiringNurse(true);
    affiliation.setIsRuralZone(true);
    affiliation.setIsRuralZoneEmployer(true);
    affiliation.setJourneyEstablished("Journey Established");
    affiliation.setMunicipalityEmployer("Municipality Employer");
    affiliation.setNameContributorType("Name Contributor Type");
    affiliation.setNameLegalNatureEmployer("Name Legal Nature Employer");
    affiliation.setNationality("Nationality");
    affiliation.setNationalityIndependentWorker("Nationality Independent Worker");
    affiliation.setNumButler(10);
    affiliation.setNumDomesticService(10);
    affiliation.setNumDriver(10);
    affiliation.setNumHeadquarters(10);
    affiliation.setNumNurse(10);
    affiliation.setNumWorkCenters(10);
    affiliation.setOccupation("Occupation");
    affiliation.setOtherGender("Other Gender");
    affiliation.setPensionFundAdministrator("Pension Fund");
    affiliation.setPensionFundAdministrator("Pension Fund Administrator");
    affiliation.setPersonType("Person Type");
    affiliation.setPhone1("6625550144");
    affiliation.setPhone1WorkDataCenter("6625550144");
    affiliation.setPhone2("6625550144");
    affiliation.setPhone2WorkDataCenter("6625550144");
    affiliation.setSecondName("Second Name");
    affiliation.setSecondNameContractor("Second Name Contractor");
    affiliation.setSecondNameIndependentWorker("Second Name Independent Worker");
    affiliation.setSecondSurname("Doe");
    affiliation.setSecondSurnameContractor("Doe");
    affiliation.setSecondSurnameIndependentWorker("Doe");
    affiliation.setSecondaryEmail("jane.doe@example.org");
    affiliation.setSecondaryPhone1("6625550144");
    affiliation.setSecondaryPhone2("6625550144");
    affiliation.setStageManagement("Stage Management");
    affiliation.setStartDate(LocalDate.of(1970, 1, 1));
    affiliation.setSurname("Doe");
    affiliation.setSurnameContractor("Doe");
    affiliation.setSurnameIndependentWorker("Doe");
    affiliation.setTotalPayrollValue(new BigDecimal("2.3"));
    affiliation.setTypeAffiliation("Type Affiliation");
    when(iAffiliationEmployerDomesticServiceIndependentRepository.save(Mockito.<Affiliation>any()))
        .thenReturn(affiliation);
    ProvisionServiceAffiliationStep1DTO dto = mock(ProvisionServiceAffiliationStep1DTO.class);
    LocalDate dateOfBirthIndependentWorker = LocalDate.of(1970, 1, 1);
    when(dto.getInformationIndependentWorkerDTO()).thenReturn(
        new InformationIndependentWorkerDTO("Jane", "9", "Doe", "Doe", dateOfBirthIndependentWorker, "9", "9", "9", "9",
            "9", new AddressIndependentWorkerDTO(), "6625550144", "6625550144", "jane.doe@example.org", "9"));
    when(dto.getContractorDataDTO()).thenReturn(
        new ContractorDataStep1DTO("Atención. Para continuar, asegúrate de completar todos los campos obligatorios.",
            "42", 1, "Atención. Para continuar, asegúrate de completar todos los campos obligatorios.",
            "Atención. Para continuar, asegúrate de completar todos los campos obligatorios.", "42", "Jane",
            "Atención. Para continuar, asegúrate de completar todos los campos obligatorios.", "Doe", "Doe",
            "jane.doe@example.org", "Atención. Para continuar, asegúrate de completar todos los campos obligatorios."));

    // Act
    ProvisionServiceAffiliationStep1DTO actualCreateAffiliationProvisionServiceStep1Result = affiliationEmployerProvisionServiceIndependentServiceImpl
        .createAffiliationProvisionServiceStep1(dto);

    // Assert
    verify(dto, atLeast(1)).getContractorDataDTO();
    verify(dto, atLeast(1)).getInformationIndependentWorkerDTO();
    verify(iAffiliationEmployerDomesticServiceIndependentRepository).save(isA(Affiliation.class));
    assertSame(dto, actualCreateAffiliationProvisionServiceStep1Result);
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#createAffiliationProvisionServiceStep2(ProvisionServiceAffiliationStep2DTO)}
   */
  @Test
  void testCreateAffiliationProvisionServiceStep22() {
    // Arrange
    ProvisionServiceAffiliationStep2DTO dto = mock(ProvisionServiceAffiliationStep2DTO.class);
    when(dto.getEconomicActivityStep2()).thenThrow(new WSConsultIndependentWorkerFound("Not all who wander are lost"));
    when(dto.getContractorDataStep2DTO()).thenReturn(new ContractorDataStep2DTO());
    when(dto.getAddressWorkDataCenterDTO()).thenReturn(new AddressWorkDataCenterDTO());

    // Act and Assert
    assertThrows(WSConsultIndependentWorkerFound.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.createAffiliationProvisionServiceStep2(dto));
    verify(dto).getAddressWorkDataCenterDTO();
    verify(dto).getContractorDataStep2DTO();
    verify(dto).getEconomicActivityStep2();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#createAffiliationProvisionServiceStep2(ProvisionServiceAffiliationStep2DTO)}
   */
  @Test
  void testCreateAffiliationProvisionServiceStep23() {
    // Arrange
    Affiliation affiliation = new Affiliation();
    affiliation.setAdditionalCode("Additional Code");
    affiliation.setAddress("42 Main St");
    affiliation.setAddressContractDataStep2("42 Main St");
    affiliation.setAddressEmployer("42 Main St");
    affiliation.setAddressIndependentWorker("42 Main St");
    affiliation.setAddressWorkDataCenter("42 Main St");
    affiliation.setAge("Age");
    affiliation.setCityMunicipality("Oxford");
    affiliation.setClassRisk("Class Risk");
    affiliation.setCodeCIIU("Code CIIU");
    affiliation.setCodeContributorType(1L);
    affiliation.setCodeLegalNatureEmployer(1L);
    affiliation.setCodeMainEconomicActivity("Code Main Economic Activity");
    affiliation.setCompanyName("Company Name");
    affiliation.setContractMonthlyValue(new BigDecimal("2.3"));
    affiliation.setContractQuality("Contract Quality");
    affiliation.setContractTotalValue(new BigDecimal("2.3"));
    affiliation.setContractType("Contract Type");
    affiliation.setCurrentARL("Current ARL");
    affiliation.setDateOfBirth(LocalDate.of(1970, 1, 1));
    affiliation.setDateOfBirthIndependentWorker(LocalDate.of(1970, 1, 1));
    affiliation.setDateRequest("2020-03-01");
    affiliation.setDepartment("Department");
    affiliation.setDepartmentEmployer("Department Employer");
    affiliation.setDescription("The characteristics of someone or something");
    affiliation.setDuration("Duration");
    affiliation.setDv(1);
    affiliation.setEconomicActivityCode("Economic Activity Code");
    affiliation.setEmail("jane.doe@example.org");
    affiliation.setEmailContractor("jane.doe@example.org");
    affiliation.setEndDate(LocalDate.of(1970, 1, 1));
    affiliation.setFiledNumber("42");
    affiliation.setFirstName("Jane");
    affiliation.setFirstNameContractor("Jane");
    affiliation.setFirstNameIndependentWorker("Jane");
    affiliation.setGender("Gender");
    affiliation.setHealthPromotingEntity("Health Promoting Entity");
    affiliation.setContractIbcValue(new BigDecimal("2.3"));
    affiliation.setId(1L);
    affiliation.setIdCardinalPoint2(1L);
    affiliation.setIdCardinalPoint2ContractDataStep2(1L);
    affiliation.setIdCardinalPoint2Employer(1L);
    affiliation.setIdCardinalPoint2IndependentWorker(1L);
    affiliation.setIdCardinalPoint2WorkDataCenter(1L);
    affiliation.setIdCardinalPointMainStreet(1L);
    affiliation.setIdCardinalPointMainStreetContractDataStep2(1L);
    affiliation.setIdCardinalPointMainStreetEmployer(1L);
    affiliation.setIdCardinalPointMainStreetIndependentWorker(1L);
    affiliation.setIdCardinalPointMainStreetWorkDataCenter(1L);
    affiliation.setIdCityContractDataStep2(1L);
    affiliation.setIdCityIndependentWorker(1L);
    affiliation.setIdCityWorkDataCenter(1L);
    affiliation.setIdDepartmentContractDataStep2(1L);
    affiliation.setIdDepartmentIndependentWorker(1L);
    affiliation.setIdDepartmentWorkDataCenter(1L);
    affiliation.setIdFamilyMember(1L);
    affiliation.setIdFolderAlfresco("Id Folder Alfresco");
    affiliation.setIdHorizontalProperty1(1L);
    affiliation.setIdHorizontalProperty1ContractDataStep2(1L);
    affiliation.setIdHorizontalProperty1Employer(1L);
    affiliation.setIdHorizontalProperty1IndependentWorker(1L);
    affiliation.setIdHorizontalProperty1WorkDataCenter(1L);
    affiliation.setIdHorizontalProperty2(1L);
    affiliation.setIdHorizontalProperty2ContractDataStep2(1L);
    affiliation.setIdHorizontalProperty2Employer(1L);
    affiliation.setIdHorizontalProperty2IndependentWorker(1L);
    affiliation.setIdHorizontalProperty2WorkDataCenter(1L);
    affiliation.setIdHorizontalProperty3(1L);
    affiliation.setIdHorizontalProperty3ContractDataStep2(1L);
    affiliation.setIdHorizontalProperty3Employer(1L);
    affiliation.setIdHorizontalProperty3IndependentWorker(1L);
    affiliation.setIdHorizontalProperty3WorkDataCenter(1L);
    affiliation.setIdHorizontalProperty4(1L);
    affiliation.setIdHorizontalProperty4ContractDataStep2(1L);
    affiliation.setIdHorizontalProperty4Employer(1L);
    affiliation.setIdHorizontalProperty4IndependentWorker(1L);
    affiliation.setIdHorizontalProperty4WorkDataCenter(1L);
    affiliation.setIdLetter1MainStreet(1L);
    affiliation.setIdLetter1MainStreetContractDataStep2(1L);
    affiliation.setIdLetter1MainStreetEmployer(1L);
    affiliation.setIdLetter1MainStreetIndependentWorker(1L);
    affiliation.setIdLetter1MainStreetWorkDataCenter(1L);
    affiliation.setIdLetter2MainStreet(1L);
    affiliation.setIdLetter2MainStreetContractDataStep2(1L);
    affiliation.setIdLetter2MainStreetEmployer(1L);
    affiliation.setIdLetter2MainStreetIndependentWorker(1L);
    affiliation.setIdLetter2MainStreetWorkDataCenter(1L);
    affiliation.setIdLetterSecondStreet(1L);
    affiliation.setIdLetterSecondStreetContractDataStep2(1L);
    affiliation.setIdLetterSecondStreetEmployer(1L);
    affiliation.setIdLetterSecondStreetIndependentWorker(1L);
    affiliation.setIdLetterSecondStreetWorkDataCenter(1L);
    affiliation.setIdMainHeadquarter(1L);
    affiliation.setIdMainStreet(1L);
    affiliation.setIdMainStreetContractDataStep2(1L);
    affiliation.setIdMainStreetEmployer(1L);
    affiliation.setIdMainStreetIndependentWorker(1L);
    affiliation.setIdMainStreetWorkDataCenter(1L);
    affiliation.setIdNum1SecondStreet(1L);
    affiliation.setIdNum1SecondStreetContractDataStep2(1L);
    affiliation.setIdNum1SecondStreetEmployer(1L);
    affiliation.setIdNum1SecondStreetIndependentWorker(1L);
    affiliation.setIdNum1SecondStreetWorkDataCenter(1L);
    affiliation.setIdNum2SecondStreet(1L);
    affiliation.setIdNum2SecondStreetContractDataStep2(1L);
    affiliation.setIdNum2SecondStreetEmployer(1L);
    affiliation.setIdNum2SecondStreetIndependentWorker(1L);
    affiliation.setIdNum2SecondStreetWorkDataCenter(1L);
    affiliation.setIdNumHorizontalProperty1(1L);
    affiliation.setIdNumHorizontalProperty1ContractDataStep2(1L);
    affiliation.setIdNumHorizontalProperty1Employer(1L);
    affiliation.setIdNumHorizontalProperty1IndependentWorker(1L);
    affiliation.setIdNumHorizontalProperty1WorkDataCenter(1L);
    affiliation.setIdNumHorizontalProperty2(1L);
    affiliation.setIdNumHorizontalProperty2ContractDataStep2(1L);
    affiliation.setIdNumHorizontalProperty2Employer(1L);
    affiliation.setIdNumHorizontalProperty2IndependentWorker(1L);
    affiliation.setIdNumHorizontalProperty2WorkDataCenter(1L);
    affiliation.setIdNumHorizontalProperty3(1L);
    affiliation.setIdNumHorizontalProperty3ContractDataStep2(1L);
    affiliation.setIdNumHorizontalProperty3Employer(1L);
    affiliation.setIdNumHorizontalProperty3IndependentWorker(1L);
    affiliation.setIdNumHorizontalProperty3WorkDataCenter(1L);
    affiliation.setIdNumHorizontalProperty4(1L);
    affiliation.setIdNumHorizontalProperty4ContractDataStep2(1L);
    affiliation.setIdNumHorizontalProperty4Employer(1L);
    affiliation.setIdNumHorizontalProperty4IndependentWorker(1L);
    affiliation.setIdNumHorizontalProperty4WorkDataCenter(1L);
    affiliation.setIdNumberMainStreet(1L);
    affiliation.setIdNumberMainStreetContractDataStep2(1L);
    affiliation.setIdNumberMainStreetEmployer(1L);
    affiliation.setIdNumberMainStreetIndependentWorker(1L);
    affiliation.setIdNumberMainStreetWorkDataCenter(1L);
    affiliation.setIdProcedureType(1L);
    affiliation.setIdWorkCenter1(1L);
    affiliation.setIdWorkCenter2(1L);
    affiliation.setIdWorkCenter3(1L);
    affiliation.setIdWorkCenter4(1L);
    affiliation.setIdentificationDocumentNumber("42");
    affiliation.setIdentificationDocumentNumberContractor("42");
    affiliation.setIdentificationDocumentNumberContractorLegalRepresentative("42");
    affiliation.setIdentificationDocumentType("Identification Document Type");
    affiliation.setIdentificationDocumentTypeContractor("Identification Document Type Contractor");
    affiliation.setIdentificationDocumentTypeLegalRepresentative("Identification Document Type Legal Representative");
    affiliation.setInitialNumberWorkers(10);
    affiliation.setIsBis(true);
    affiliation.setIsBisContractDataStep2(true);
    affiliation.setIsBisEmployer(true);
    affiliation.setIsBisIndependentWorker(true);
    affiliation.setIsBisWorkDataCenter(true);
    affiliation.setIsForeignPension(true);
    affiliation.setIsHiringButler(true);
    affiliation.setIsHiringDomesticService(true);
    affiliation.setIsHiringDriver(true);
    affiliation.setIsHiringNurse(true);
    affiliation.setIsRuralZone(true);
    affiliation.setIsRuralZoneEmployer(true);
    affiliation.setJourneyEstablished("Journey Established");
    affiliation.setMunicipalityEmployer("Municipality Employer");
    affiliation.setNameContributorType("Name Contributor Type");
    affiliation.setNameLegalNatureEmployer("Name Legal Nature Employer");
    affiliation.setNationality("Nationality");
    affiliation.setNationalityIndependentWorker("Nationality Independent Worker");
    affiliation.setNumButler(10);
    affiliation.setNumDomesticService(10);
    affiliation.setNumDriver(10);
    affiliation.setNumHeadquarters(10);
    affiliation.setNumNurse(10);
    affiliation.setNumWorkCenters(10);
    affiliation.setOccupation("Occupation");
    affiliation.setOtherGender("Other Gender");
    affiliation.setPensionFundAdministrator("Pension Fund");
    affiliation.setPensionFundAdministrator("Pension Fund Administrator");
    affiliation.setPersonType("Person Type");
    affiliation.setPhone1("6625550144");
    affiliation.setPhone1WorkDataCenter("6625550144");
    affiliation.setPhone2("6625550144");
    affiliation.setPhone2WorkDataCenter("6625550144");
    affiliation.setSecondName("Second Name");
    affiliation.setSecondNameContractor("Second Name Contractor");
    affiliation.setSecondNameIndependentWorker("Second Name Independent Worker");
    affiliation.setSecondSurname("Doe");
    affiliation.setSecondSurnameContractor("Doe");
    affiliation.setSecondSurnameIndependentWorker("Doe");
    affiliation.setSecondaryEmail("jane.doe@example.org");
    affiliation.setSecondaryPhone1("6625550144");
    affiliation.setSecondaryPhone2("6625550144");
    affiliation.setStageManagement("Stage Management");
    affiliation.setStartDate(LocalDate.of(1970, 1, 1));
    affiliation.setSurname("Doe");
    affiliation.setSurnameContractor("Doe");
    affiliation.setSurnameIndependentWorker("Doe");
    affiliation.setTotalPayrollValue(new BigDecimal("2.3"));
    affiliation.setTypeAffiliation("Type Affiliation");
    when(iAffiliationEmployerDomesticServiceIndependentRepository.save(Mockito.<Affiliation>any()))
        .thenReturn(affiliation);
    ProvisionServiceAffiliationStep2DTO dto = mock(ProvisionServiceAffiliationStep2DTO.class);
    when(dto.getEconomicActivityStep2()).thenReturn(new EconomicActivityStep2("Class Risk", "Code CIIU",
        "Additional Code", "The characteristics of someone or something", "Economic Activity Code"));
    LocalDate startDate = LocalDate.of(1970, 1, 1);
    LocalDate endDate = LocalDate.of(1970, 1, 1);
    BigDecimal contractTotalValue = new BigDecimal("2.3");
    BigDecimal contractMonthlyValue = new BigDecimal("2.3");
    /*when(dto.getContractorDataStep2DTO())
        .thenReturn(new ContractorDataStep2DTO("Contract Quality", "Contract Type", startDate, endDate, "Duration",
            "Journey Established", contractTotalValue, contractMonthlyValue, contractIbcValue, new AddressContractDataStep2DTO()));*/
    when(dto.getAddressWorkDataCenterDTO()).thenReturn(new AddressWorkDataCenterDTO());

    // Act
    ProvisionServiceAffiliationStep2DTO actualCreateAffiliationProvisionServiceStep2Result = affiliationEmployerProvisionServiceIndependentServiceImpl
        .createAffiliationProvisionServiceStep2(dto);

    // Assert
    verify(dto).getAddressWorkDataCenterDTO();
    verify(dto, atLeast(1)).getContractorDataStep2DTO();
    verify(dto).getEconomicActivityStep2();
    verify(iAffiliationEmployerDomesticServiceIndependentRepository).save(isA(Affiliation.class));
    assertSame(dto, actualCreateAffiliationProvisionServiceStep2Result);
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#isValidEmail(String)}
   */
  @Test
  void testIsValidEmail() {
    // Arrange, Act and Assert
    assertTrue(affiliationEmployerProvisionServiceIndependentServiceImpl.isValidEmail("jane.doe@example.org"));
    assertFalse(affiliationEmployerProvisionServiceIndependentServiceImpl.isValidEmail("^[A-Za-z0-9+_.-]+@(.+)$"));
    assertFalse(affiliationEmployerProvisionServiceIndependentServiceImpl.isValidEmail(null));
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#responseFoundAffiliate(String, String)}
   */
  @Test
  void testResponseFoundAffiliate() {
    // Arrange
    when(affiliateRepository.findOne(Mockito.<Specification<Affiliate>>any()))
        .thenThrow(new ErrorAffiliationProvisionService("Not all who wander are lost"));

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class, () -> affiliationEmployerProvisionServiceIndependentServiceImpl
        .responseFoundAffiliate("Identification Type", "42"));
    verify(affiliateRepository).findOne(isA(Specification.class));
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#responseFoundAffiliate(String, String)}
   */
  @Test
  void testResponseFoundAffiliate2() {
    // Arrange
    when(genericWebClient.consultWorkerDTO(Mockito.<ConsultIndependentWorkerDTO>any()))
        .thenReturn(new ResponseConsultWorkerDTO());

    Affiliate affiliate = new Affiliate();
    affiliate.setAffiliationCancelled(true);
    affiliate.setAffiliationDate(LocalDate.of(1970, 1, 1).atStartOfDay());
    affiliate.setAffiliationStatus("Affiliation Status");
    affiliate.setAffiliationSubType("Affiliation Sub Type");
    affiliate.setAffiliationType("Affiliation Type");
    affiliate.setCompany("Company");
    affiliate.setCoverageStartDate(LocalDate.of(1970, 1, 1));
    affiliate.setDocumentNumber("42");
    affiliate.setDocumentType("Document Type");
    affiliate.setFiledNumber("42");
    affiliate.setIdAffiliate(1L);
    affiliate.setIdPolicy(1L);
    affiliate.setIdTypeAffiliate(1L);
    affiliate.setNitCompany("Nit Company");
    affiliate.setObservation("Observation");
    affiliate.setPosition("Position");
    affiliate.setRetirementDate(LocalDate.of(1970, 1, 1));
    affiliate.setRisk("Risk");
    affiliate.setStatusDocument(true);
    affiliate.setUserId(1L);
    Optional<Affiliate> ofResult = Optional.of(affiliate);
    when(affiliateRepository.findOne(Mockito.<Specification<Affiliate>>any())).thenReturn(ofResult);
    when(affiliateRepository.count(Mockito.<Specification<Affiliate>>any())).thenReturn(0L);

    // Act and Assert
    assertThrows(ResponseMessageAffiliation.class, () -> affiliationEmployerProvisionServiceIndependentServiceImpl
        .responseFoundAffiliate("Identification Type", "42"));
    verify(genericWebClient).consultWorkerDTO(isA(ConsultIndependentWorkerDTO.class));
    verify(affiliateRepository).count(isA(Specification.class));
    verify(affiliateRepository).findOne(isA(Specification.class));
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#responseFoundAffiliate(String, String)}
   */
  @Test
  void testResponseFoundAffiliate3() {
    // Arrange
    ResponseConsultWorkerDTO responseConsultWorkerDTO = new ResponseConsultWorkerDTO();
    responseConsultWorkerDTO.setCausal(1L);
    when(genericWebClient.consultWorkerDTO(Mockito.<ConsultIndependentWorkerDTO>any()))
        .thenReturn(responseConsultWorkerDTO);

    Affiliate affiliate = new Affiliate();
    affiliate.setAffiliationCancelled(true);
    affiliate.setAffiliationDate(LocalDate.of(1970, 1, 1).atStartOfDay());
    affiliate.setAffiliationStatus("Affiliation Status");
    affiliate.setAffiliationSubType("Affiliation Sub Type");
    affiliate.setAffiliationType("Affiliation Type");
    affiliate.setCompany("Company");
    affiliate.setCoverageStartDate(LocalDate.of(1970, 1, 1));
    affiliate.setDocumentNumber("42");
    affiliate.setDocumentType("Document Type");
    affiliate.setFiledNumber("42");
    affiliate.setIdAffiliate(1L);
    affiliate.setIdPolicy(1L);
    affiliate.setIdTypeAffiliate(1L);
    affiliate.setNitCompany("Nit Company");
    affiliate.setObservation("Observation");
    affiliate.setPosition("Position");
    affiliate.setRetirementDate(LocalDate.of(1970, 1, 1));
    affiliate.setRisk("Risk");
    affiliate.setStatusDocument(true);
    affiliate.setUserId(1L);
    Optional<Affiliate> ofResult = Optional.of(affiliate);
    when(affiliateRepository.findOne(Mockito.<Specification<Affiliate>>any())).thenReturn(ofResult);
    when(affiliateRepository.count(Mockito.<Specification<Affiliate>>any())).thenReturn(0L);

    // Act and Assert
    assertThrows(WSConsultIndependentWorkerFound.class, () -> affiliationEmployerProvisionServiceIndependentServiceImpl
        .responseFoundAffiliate("Identification Type", "42"));
    verify(genericWebClient).consultWorkerDTO(isA(ConsultIndependentWorkerDTO.class));
    verify(affiliateRepository).count(isA(Specification.class));
    verify(affiliateRepository).findOne(isA(Specification.class));
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#responseFoundAffiliate(String, String)}
   */
  @Test
  void testResponseFoundAffiliate4() {
    // Arrange
    when(genericWebClient.consultWorkerDTO(Mockito.<ConsultIndependentWorkerDTO>any())).thenReturn(null);

    Affiliate affiliate = new Affiliate();
    affiliate.setAffiliationCancelled(true);
    affiliate.setAffiliationDate(LocalDate.of(1970, 1, 1).atStartOfDay());
    affiliate.setAffiliationStatus("Affiliation Status");
    affiliate.setAffiliationSubType("Affiliation Sub Type");
    affiliate.setAffiliationType("Affiliation Type");
    affiliate.setCompany("Company");
    affiliate.setCoverageStartDate(LocalDate.of(1970, 1, 1));
    affiliate.setDocumentNumber("42");
    affiliate.setDocumentType("Document Type");
    affiliate.setFiledNumber("42");
    affiliate.setIdAffiliate(1L);
    affiliate.setIdPolicy(1L);
    affiliate.setIdTypeAffiliate(1L);
    affiliate.setNitCompany("Nit Company");
    affiliate.setObservation("Observation");
    affiliate.setPosition("Position");
    affiliate.setRetirementDate(LocalDate.of(1970, 1, 1));
    affiliate.setRisk("Risk");
    affiliate.setStatusDocument(true);
    affiliate.setUserId(1L);
    Optional<Affiliate> ofResult = Optional.of(affiliate);
    when(affiliateRepository.findOne(Mockito.<Specification<Affiliate>>any())).thenReturn(ofResult);
    when(affiliateRepository.count(Mockito.<Specification<Affiliate>>any())).thenReturn(0L);

    // Act and Assert
    assertThrows(ResponseMessageAffiliation.class, () -> affiliationEmployerProvisionServiceIndependentServiceImpl
        .responseFoundAffiliate("Identification Type", "42"));
    verify(genericWebClient).consultWorkerDTO(isA(ConsultIndependentWorkerDTO.class));
    verify(affiliateRepository).count(isA(Specification.class));
    verify(affiliateRepository).findOne(isA(Specification.class));
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#responseFoundAffiliate(String, String)}
   */
  @Test
  void testResponseFoundAffiliate5() {
    // Arrange
    ResponseConsultWorkerDTO responseConsultWorkerDTO = mock(ResponseConsultWorkerDTO.class);
    when(responseConsultWorkerDTO.getCausal()).thenThrow(new AffiliationError("Not all who wander are lost"));
    when(genericWebClient.consultWorkerDTO(Mockito.<ConsultIndependentWorkerDTO>any()))
        .thenReturn(responseConsultWorkerDTO);

    Affiliate affiliate = new Affiliate();
    affiliate.setAffiliationCancelled(true);
    affiliate.setAffiliationDate(LocalDate.of(1970, 1, 1).atStartOfDay());
    affiliate.setAffiliationStatus("Affiliation Status");
    affiliate.setAffiliationSubType("Affiliation Sub Type");
    affiliate.setAffiliationType("Affiliation Type");
    affiliate.setCompany("Company");
    affiliate.setCoverageStartDate(LocalDate.of(1970, 1, 1));
    affiliate.setDocumentNumber("42");
    affiliate.setDocumentType("Document Type");
    affiliate.setFiledNumber("42");
    affiliate.setIdAffiliate(1L);
    affiliate.setIdPolicy(1L);
    affiliate.setIdTypeAffiliate(1L);
    affiliate.setNitCompany("Nit Company");
    affiliate.setObservation("Observation");
    affiliate.setPosition("Position");
    affiliate.setRetirementDate(LocalDate.of(1970, 1, 1));
    affiliate.setRisk("Risk");
    affiliate.setStatusDocument(true);
    affiliate.setUserId(1L);
    Optional<Affiliate> ofResult = Optional.of(affiliate);
    when(affiliateRepository.findOne(Mockito.<Specification<Affiliate>>any())).thenReturn(ofResult);
    when(affiliateRepository.count(Mockito.<Specification<Affiliate>>any())).thenReturn(0L);

    // Act and Assert
    assertThrows(AffiliationError.class, () -> affiliationEmployerProvisionServiceIndependentServiceImpl
        .responseFoundAffiliate("Identification Type", "42"));
    verify(genericWebClient).consultWorkerDTO(isA(ConsultIndependentWorkerDTO.class));
    verify(responseConsultWorkerDTO).getCausal();
    verify(affiliateRepository).count(isA(Specification.class));
    verify(affiliateRepository).findOne(isA(Specification.class));
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData() {
    // Arrange
    ProvisionServiceAffiliationStep1DTO contractorDataDTO = new ProvisionServiceAffiliationStep1DTO();
    contractorDataDTO.setContractorDataDTO(new ContractorDataStep1DTO());

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(contractorDataDTO));
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData2() {
    // Arrange, Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(null));
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData3() {
    // Arrange
    ProvisionServiceAffiliationStep1DTO contractorDataDTO = mock(ProvisionServiceAffiliationStep1DTO.class);
    when(contractorDataDTO.getContractorDataDTO()).thenReturn(
        new ContractorDataStep1DTO("Atención. Para continuar, asegúrate de completar todos los campos obligatorios.",
            "42", 1, "Atención. Para continuar, asegúrate de completar todos los campos obligatorios.",
            "Atención. Para continuar, asegúrate de completar todos los campos obligatorios.", "42", "Jane",
            "Atención. Para continuar, asegúrate de completar todos los campos obligatorios.", "Doe", "Doe",
            "jane.doe@example.org", "Atención. Para continuar, asegúrate de completar todos los campos obligatorios."));

    // Act
    affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(contractorDataDTO);

    // Assert that nothing has changed
    verify(contractorDataDTO, atLeast(1)).getContractorDataDTO();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData4() {
    // Arrange
    ContractorDataStep1DTO contractorDataStep1DTO = mock(ContractorDataStep1DTO.class);
    when(contractorDataStep1DTO.getEmailContractor()).thenThrow(new AffiliationError("Not all who wander are lost"));
    when(contractorDataStep1DTO.getFirstNameContractor()).thenReturn("Jane");
    when(contractorDataStep1DTO.getSurnameContractor()).thenReturn("Doe");
    when(contractorDataStep1DTO.getIdentificationDocumentNumberContractorLegalRepresentative()).thenReturn("42");
    when(contractorDataStep1DTO.getIdentificationDocumentTypeLegalRepresentative())
        .thenReturn("Identification Document Type Legal Representative");
    when(contractorDataStep1DTO.getCompanyName()).thenReturn("Company Name");
    ProvisionServiceAffiliationStep1DTO contractorDataDTO = mock(ProvisionServiceAffiliationStep1DTO.class);
    when(contractorDataDTO.getContractorDataDTO()).thenReturn(contractorDataStep1DTO);

    // Act and Assert
    assertThrows(AffiliationError.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(contractorDataDTO));
    verify(contractorDataStep1DTO).getCompanyName();
    verify(contractorDataStep1DTO).getEmailContractor();
    verify(contractorDataStep1DTO).getFirstNameContractor();
    verify(contractorDataStep1DTO).getIdentificationDocumentNumberContractorLegalRepresentative();
    verify(contractorDataStep1DTO).getIdentificationDocumentTypeLegalRepresentative();
    verify(contractorDataStep1DTO).getSurnameContractor();
    verify(contractorDataDTO, atLeast(1)).getContractorDataDTO();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData5() {
    // Arrange
    ContractorDataStep1DTO contractorDataStep1DTO = mock(ContractorDataStep1DTO.class);
    when(contractorDataStep1DTO.getEmailContractor()).thenReturn("foo");
    when(contractorDataStep1DTO.getFirstNameContractor()).thenReturn("Jane");
    when(contractorDataStep1DTO.getSurnameContractor()).thenReturn("Doe");
    when(contractorDataStep1DTO.getIdentificationDocumentNumberContractorLegalRepresentative()).thenReturn("42");
    when(contractorDataStep1DTO.getIdentificationDocumentTypeLegalRepresentative())
        .thenReturn("Identification Document Type Legal Representative");
    when(contractorDataStep1DTO.getCompanyName()).thenReturn("Company Name");
    ProvisionServiceAffiliationStep1DTO contractorDataDTO = mock(ProvisionServiceAffiliationStep1DTO.class);
    when(contractorDataDTO.getContractorDataDTO()).thenReturn(contractorDataStep1DTO);

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(contractorDataDTO));
    verify(contractorDataStep1DTO).getCompanyName();
    verify(contractorDataStep1DTO).getEmailContractor();
    verify(contractorDataStep1DTO).getFirstNameContractor();
    verify(contractorDataStep1DTO).getIdentificationDocumentNumberContractorLegalRepresentative();
    verify(contractorDataStep1DTO).getIdentificationDocumentTypeLegalRepresentative();
    verify(contractorDataStep1DTO).getSurnameContractor();
    verify(contractorDataDTO, atLeast(1)).getContractorDataDTO();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData6() {
    // Arrange
    ContractorDataStep1DTO contractorDataStep1DTO = mock(ContractorDataStep1DTO.class);
    when(contractorDataStep1DTO.getEmailContractor()).thenReturn("");
    when(contractorDataStep1DTO.getFirstNameContractor()).thenReturn("Jane");
    when(contractorDataStep1DTO.getSurnameContractor()).thenReturn("Doe");
    when(contractorDataStep1DTO.getIdentificationDocumentNumberContractorLegalRepresentative()).thenReturn("42");
    when(contractorDataStep1DTO.getIdentificationDocumentTypeLegalRepresentative())
        .thenReturn("Identification Document Type Legal Representative");
    when(contractorDataStep1DTO.getCompanyName()).thenReturn("Company Name");
    ProvisionServiceAffiliationStep1DTO contractorDataDTO = mock(ProvisionServiceAffiliationStep1DTO.class);
    when(contractorDataDTO.getContractorDataDTO()).thenReturn(contractorDataStep1DTO);

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(contractorDataDTO));
    verify(contractorDataStep1DTO).getCompanyName();
    verify(contractorDataStep1DTO).getEmailContractor();
    verify(contractorDataStep1DTO).getFirstNameContractor();
    verify(contractorDataStep1DTO).getIdentificationDocumentNumberContractorLegalRepresentative();
    verify(contractorDataStep1DTO).getIdentificationDocumentTypeLegalRepresentative();
    verify(contractorDataStep1DTO).getSurnameContractor();
    verify(contractorDataDTO, atLeast(1)).getContractorDataDTO();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData7() {
    // Arrange
    ContractorDataStep1DTO contractorDataStep1DTO = mock(ContractorDataStep1DTO.class);
    when(contractorDataStep1DTO.getFirstNameContractor()).thenReturn("");
    when(contractorDataStep1DTO.getSurnameContractor()).thenReturn("Doe");
    when(contractorDataStep1DTO.getIdentificationDocumentNumberContractorLegalRepresentative()).thenReturn("42");
    when(contractorDataStep1DTO.getIdentificationDocumentTypeLegalRepresentative())
        .thenReturn("Identification Document Type Legal Representative");
    when(contractorDataStep1DTO.getCompanyName()).thenReturn("Company Name");
    ProvisionServiceAffiliationStep1DTO contractorDataDTO = mock(ProvisionServiceAffiliationStep1DTO.class);
    when(contractorDataDTO.getContractorDataDTO()).thenReturn(contractorDataStep1DTO);

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(contractorDataDTO));
    verify(contractorDataStep1DTO).getCompanyName();
    verify(contractorDataStep1DTO).getFirstNameContractor();
    verify(contractorDataStep1DTO).getIdentificationDocumentNumberContractorLegalRepresentative();
    verify(contractorDataStep1DTO).getIdentificationDocumentTypeLegalRepresentative();
    verify(contractorDataStep1DTO).getSurnameContractor();
    verify(contractorDataDTO, atLeast(1)).getContractorDataDTO();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData8() {
    // Arrange
    ContractorDataStep1DTO contractorDataStep1DTO = mock(ContractorDataStep1DTO.class);
    when(contractorDataStep1DTO.getFirstNameContractor()).thenReturn("Jane");
    when(contractorDataStep1DTO.getSurnameContractor()).thenReturn("");
    when(contractorDataStep1DTO.getIdentificationDocumentNumberContractorLegalRepresentative()).thenReturn("42");
    when(contractorDataStep1DTO.getIdentificationDocumentTypeLegalRepresentative())
        .thenReturn("Identification Document Type Legal Representative");
    when(contractorDataStep1DTO.getCompanyName()).thenReturn("Company Name");
    ProvisionServiceAffiliationStep1DTO contractorDataDTO = mock(ProvisionServiceAffiliationStep1DTO.class);
    when(contractorDataDTO.getContractorDataDTO()).thenReturn(contractorDataStep1DTO);

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(contractorDataDTO));
    verify(contractorDataStep1DTO).getCompanyName();
    verify(contractorDataStep1DTO).getFirstNameContractor();
    verify(contractorDataStep1DTO).getIdentificationDocumentNumberContractorLegalRepresentative();
    verify(contractorDataStep1DTO).getIdentificationDocumentTypeLegalRepresentative();
    verify(contractorDataStep1DTO).getSurnameContractor();
    verify(contractorDataDTO, atLeast(1)).getContractorDataDTO();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData9() {
    // Arrange
    ContractorDataStep1DTO contractorDataStep1DTO = mock(ContractorDataStep1DTO.class);
    when(contractorDataStep1DTO.getIdentificationDocumentNumberContractorLegalRepresentative()).thenReturn("42");
    when(contractorDataStep1DTO.getIdentificationDocumentTypeLegalRepresentative()).thenReturn("");
    when(contractorDataStep1DTO.getCompanyName()).thenReturn("Company Name");
    ProvisionServiceAffiliationStep1DTO contractorDataDTO = mock(ProvisionServiceAffiliationStep1DTO.class);
    when(contractorDataDTO.getContractorDataDTO()).thenReturn(contractorDataStep1DTO);

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(contractorDataDTO));
    verify(contractorDataStep1DTO).getCompanyName();
    verify(contractorDataStep1DTO).getIdentificationDocumentNumberContractorLegalRepresentative();
    verify(contractorDataStep1DTO).getIdentificationDocumentTypeLegalRepresentative();
    verify(contractorDataDTO, atLeast(1)).getContractorDataDTO();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData10() {
    // Arrange
    ContractorDataStep1DTO contractorDataStep1DTO = mock(ContractorDataStep1DTO.class);
    when(contractorDataStep1DTO.getCompanyName()).thenReturn("");
    ProvisionServiceAffiliationStep1DTO contractorDataDTO = mock(ProvisionServiceAffiliationStep1DTO.class);
    when(contractorDataDTO.getContractorDataDTO()).thenReturn(contractorDataStep1DTO);

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(contractorDataDTO));
    verify(contractorDataStep1DTO).getCompanyName();
    verify(contractorDataDTO).getContractorDataDTO();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData11() {
    // Arrange
    ContractorDataStep1DTO contractorDataStep1DTO = mock(ContractorDataStep1DTO.class);
    when(contractorDataStep1DTO.getFirstNameContractor()).thenReturn("SIN REPRESENTANTE LEGAL");
    when(contractorDataStep1DTO.getSurnameContractor()).thenReturn("Doe");
    when(contractorDataStep1DTO.getIdentificationDocumentNumberContractorLegalRepresentative()).thenReturn("42");
    when(contractorDataStep1DTO.getIdentificationDocumentTypeLegalRepresentative())
        .thenReturn("Identification Document Type Legal Representative");
    when(contractorDataStep1DTO.getCompanyName()).thenReturn("Company Name");
    ProvisionServiceAffiliationStep1DTO contractorDataDTO = mock(ProvisionServiceAffiliationStep1DTO.class);
    when(contractorDataDTO.getContractorDataDTO()).thenReturn(contractorDataStep1DTO);

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(contractorDataDTO));
    verify(contractorDataStep1DTO).getCompanyName();
    verify(contractorDataStep1DTO).getFirstNameContractor();
    verify(contractorDataStep1DTO).getIdentificationDocumentNumberContractorLegalRepresentative();
    verify(contractorDataStep1DTO).getIdentificationDocumentTypeLegalRepresentative();
    verify(contractorDataStep1DTO).getSurnameContractor();
    verify(contractorDataDTO, atLeast(1)).getContractorDataDTO();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData12() {
    // Arrange
    ContractorDataStep1DTO contractorDataStep1DTO = mock(ContractorDataStep1DTO.class);
    when(contractorDataStep1DTO.getFirstNameContractor()).thenReturn("SIN REPRESENTANTE");
    when(contractorDataStep1DTO.getSurnameContractor()).thenReturn("Doe");
    when(contractorDataStep1DTO.getIdentificationDocumentNumberContractorLegalRepresentative()).thenReturn("42");
    when(contractorDataStep1DTO.getIdentificationDocumentTypeLegalRepresentative())
        .thenReturn("Identification Document Type Legal Representative");
    when(contractorDataStep1DTO.getCompanyName()).thenReturn("Company Name");
    ProvisionServiceAffiliationStep1DTO contractorDataDTO = mock(ProvisionServiceAffiliationStep1DTO.class);
    when(contractorDataDTO.getContractorDataDTO()).thenReturn(contractorDataStep1DTO);

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(contractorDataDTO));
    verify(contractorDataStep1DTO).getCompanyName();
    verify(contractorDataStep1DTO).getFirstNameContractor();
    verify(contractorDataStep1DTO).getIdentificationDocumentNumberContractorLegalRepresentative();
    verify(contractorDataStep1DTO).getIdentificationDocumentTypeLegalRepresentative();
    verify(contractorDataStep1DTO).getSurnameContractor();
    verify(contractorDataDTO, atLeast(1)).getContractorDataDTO();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData13() {
    // Arrange
    ContractorDataStep1DTO contractorDataStep1DTO = mock(ContractorDataStep1DTO.class);
    when(contractorDataStep1DTO.getFirstNameContractor()).thenReturn(null);
    when(contractorDataStep1DTO.getSurnameContractor()).thenReturn("Doe");
    when(contractorDataStep1DTO.getIdentificationDocumentNumberContractorLegalRepresentative()).thenReturn("42");
    when(contractorDataStep1DTO.getIdentificationDocumentTypeLegalRepresentative())
        .thenReturn("Identification Document Type Legal Representative");
    when(contractorDataStep1DTO.getCompanyName()).thenReturn("Company Name");
    ProvisionServiceAffiliationStep1DTO contractorDataDTO = mock(ProvisionServiceAffiliationStep1DTO.class);
    when(contractorDataDTO.getContractorDataDTO()).thenReturn(contractorDataStep1DTO);

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(contractorDataDTO));
    verify(contractorDataStep1DTO).getCompanyName();
    verify(contractorDataStep1DTO).getFirstNameContractor();
    verify(contractorDataStep1DTO).getIdentificationDocumentNumberContractorLegalRepresentative();
    verify(contractorDataStep1DTO).getIdentificationDocumentTypeLegalRepresentative();
    verify(contractorDataStep1DTO).getSurnameContractor();
    verify(contractorDataDTO, atLeast(1)).getContractorDataDTO();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData14() {
    // Arrange
    ContractorDataStep1DTO contractorDataStep1DTO = mock(ContractorDataStep1DTO.class);
    when(contractorDataStep1DTO.getFirstNameContractor()).thenReturn("Jane");
    when(contractorDataStep1DTO.getSurnameContractor()).thenReturn("SIN REPRESENTANTE LEGAL");
    when(contractorDataStep1DTO.getIdentificationDocumentNumberContractorLegalRepresentative()).thenReturn("42");
    when(contractorDataStep1DTO.getIdentificationDocumentTypeLegalRepresentative())
        .thenReturn("Identification Document Type Legal Representative");
    when(contractorDataStep1DTO.getCompanyName()).thenReturn("Company Name");
    ProvisionServiceAffiliationStep1DTO contractorDataDTO = mock(ProvisionServiceAffiliationStep1DTO.class);
    when(contractorDataDTO.getContractorDataDTO()).thenReturn(contractorDataStep1DTO);

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(contractorDataDTO));
    verify(contractorDataStep1DTO).getCompanyName();
    verify(contractorDataStep1DTO).getFirstNameContractor();
    verify(contractorDataStep1DTO).getIdentificationDocumentNumberContractorLegalRepresentative();
    verify(contractorDataStep1DTO).getIdentificationDocumentTypeLegalRepresentative();
    verify(contractorDataStep1DTO).getSurnameContractor();
    verify(contractorDataDTO, atLeast(1)).getContractorDataDTO();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData15() {
    // Arrange
    ContractorDataStep1DTO contractorDataStep1DTO = mock(ContractorDataStep1DTO.class);
    when(contractorDataStep1DTO.getFirstNameContractor()).thenReturn("Jane");
    when(contractorDataStep1DTO.getSurnameContractor()).thenReturn("SIN REPRESENTANTE");
    when(contractorDataStep1DTO.getIdentificationDocumentNumberContractorLegalRepresentative()).thenReturn("42");
    when(contractorDataStep1DTO.getIdentificationDocumentTypeLegalRepresentative())
        .thenReturn("Identification Document Type Legal Representative");
    when(contractorDataStep1DTO.getCompanyName()).thenReturn("Company Name");
    ProvisionServiceAffiliationStep1DTO contractorDataDTO = mock(ProvisionServiceAffiliationStep1DTO.class);
    when(contractorDataDTO.getContractorDataDTO()).thenReturn(contractorDataStep1DTO);

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(contractorDataDTO));
    verify(contractorDataStep1DTO).getCompanyName();
    verify(contractorDataStep1DTO).getFirstNameContractor();
    verify(contractorDataStep1DTO).getIdentificationDocumentNumberContractorLegalRepresentative();
    verify(contractorDataStep1DTO).getIdentificationDocumentTypeLegalRepresentative();
    verify(contractorDataStep1DTO).getSurnameContractor();
    verify(contractorDataDTO, atLeast(1)).getContractorDataDTO();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData16() {
    // Arrange
    ContractorDataStep1DTO contractorDataStep1DTO = mock(ContractorDataStep1DTO.class);
    when(contractorDataStep1DTO.getFirstNameContractor()).thenReturn("Jane");
    when(contractorDataStep1DTO.getSurnameContractor()).thenReturn(null);
    when(contractorDataStep1DTO.getIdentificationDocumentNumberContractorLegalRepresentative()).thenReturn("42");
    when(contractorDataStep1DTO.getIdentificationDocumentTypeLegalRepresentative())
        .thenReturn("Identification Document Type Legal Representative");
    when(contractorDataStep1DTO.getCompanyName()).thenReturn("Company Name");
    ProvisionServiceAffiliationStep1DTO contractorDataDTO = mock(ProvisionServiceAffiliationStep1DTO.class);
    when(contractorDataDTO.getContractorDataDTO()).thenReturn(contractorDataStep1DTO);

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(contractorDataDTO));
    verify(contractorDataStep1DTO).getCompanyName();
    verify(contractorDataStep1DTO).getFirstNameContractor();
    verify(contractorDataStep1DTO).getIdentificationDocumentNumberContractorLegalRepresentative();
    verify(contractorDataStep1DTO).getIdentificationDocumentTypeLegalRepresentative();
    verify(contractorDataStep1DTO).getSurnameContractor();
    verify(contractorDataDTO, atLeast(1)).getContractorDataDTO();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData17() {
    // Arrange
    ContractorDataStep1DTO contractorDataStep1DTO = mock(ContractorDataStep1DTO.class);
    when(contractorDataStep1DTO.getIdentificationDocumentNumberContractorLegalRepresentative()).thenReturn(null);
    when(contractorDataStep1DTO.getIdentificationDocumentTypeLegalRepresentative())
        .thenReturn("Identification Document Type Legal Representative");
    when(contractorDataStep1DTO.getCompanyName()).thenReturn("Company Name");
    ProvisionServiceAffiliationStep1DTO contractorDataDTO = mock(ProvisionServiceAffiliationStep1DTO.class);
    when(contractorDataDTO.getContractorDataDTO()).thenReturn(contractorDataStep1DTO);

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(contractorDataDTO));
    verify(contractorDataStep1DTO).getCompanyName();
    verify(contractorDataStep1DTO).getIdentificationDocumentNumberContractorLegalRepresentative();
    verify(contractorDataStep1DTO).getIdentificationDocumentTypeLegalRepresentative();
    verify(contractorDataDTO, atLeast(1)).getContractorDataDTO();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData18() {
    // Arrange
    ContractorDataStep1DTO contractorDataStep1DTO = mock(ContractorDataStep1DTO.class);
    when(contractorDataStep1DTO.getIdentificationDocumentNumberContractorLegalRepresentative()).thenReturn("42");
    when(contractorDataStep1DTO.getIdentificationDocumentTypeLegalRepresentative()).thenReturn(null);
    when(contractorDataStep1DTO.getCompanyName()).thenReturn("Company Name");
    ProvisionServiceAffiliationStep1DTO contractorDataDTO = mock(ProvisionServiceAffiliationStep1DTO.class);
    when(contractorDataDTO.getContractorDataDTO()).thenReturn(contractorDataStep1DTO);

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(contractorDataDTO));
    verify(contractorDataStep1DTO).getCompanyName();
    verify(contractorDataStep1DTO).getIdentificationDocumentNumberContractorLegalRepresentative();
    verify(contractorDataStep1DTO).getIdentificationDocumentTypeLegalRepresentative();
    verify(contractorDataDTO, atLeast(1)).getContractorDataDTO();
  }

  /**
   * Method under test:
   * {@link AffiliationEmployerProvisionServiceIndependentServiceImpl#validateContractorData(ProvisionServiceAffiliationStep1DTO)}
   */
  @Test
  void testValidateContractorData19() {
    // Arrange
    ContractorDataStep1DTO contractorDataStep1DTO = mock(ContractorDataStep1DTO.class);
    when(contractorDataStep1DTO.getCompanyName()).thenReturn("SIN RAZON SOCIAL");
    ProvisionServiceAffiliationStep1DTO contractorDataDTO = mock(ProvisionServiceAffiliationStep1DTO.class);
    when(contractorDataDTO.getContractorDataDTO()).thenReturn(contractorDataStep1DTO);

    // Act and Assert
    assertThrows(ErrorAffiliationProvisionService.class,
        () -> affiliationEmployerProvisionServiceIndependentServiceImpl.validateContractorData(contractorDataDTO));
    verify(contractorDataStep1DTO).getCompanyName();
    verify(contractorDataDTO).getContractorDataDTO();
  }

}
