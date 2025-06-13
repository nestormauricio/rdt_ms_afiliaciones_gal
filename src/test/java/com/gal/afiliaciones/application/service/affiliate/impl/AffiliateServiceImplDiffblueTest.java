package com.gal.afiliaciones.application.service.affiliate.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gal.afiliaciones.application.service.GenerateCardAffiliatedService;
import com.gal.afiliaciones.application.service.KeycloakService;
import com.gal.afiliaciones.application.service.RolesUserService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.daily.DailyService;
import com.gal.afiliaciones.application.service.documentnamestandardization.DocumentNameStandardizationService;
import com.gal.afiliaciones.application.service.policy.PolicyService;
import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.affiliate.EmployerSize;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.DateInterviewWebRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationCancellationTimerRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IDataDocumentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.EmployerSizeRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.RequestChannelRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdetail.AffiliationDetailRepository;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import com.gal.afiliaciones.infrastructure.utils.KeyCloakProvider;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ContextConfiguration(classes = {AffiliateServiceImpl.class})
@ExtendWith(SpringExtension.class)
@DisabledInAotMode
class AffiliateServiceImplDiffblueTest {
    @MockBean
    private AffiliateMercantileRepository affiliateMercantileRepository;

    @MockBean
    private AffiliateRepository affiliateRepository;

    @Autowired
    private AffiliateServiceImpl affiliateServiceImpl;

    @MockBean
    private AffiliationDependentRepository affiliationDependentRepository;

    @MockBean
    private AffiliationDetailRepository affiliationDetailRepository;

    @MockBean
    private AlfrescoService alfrescoService;

    @MockBean
    private CollectProperties collectProperties;

    @MockBean
    private DailyService dailyService;

    @MockBean
    private DateInterviewWebRepository dateInterviewWebRepository;

    @MockBean
    private GenerateCardAffiliatedService generateCardAffiliatedService;

    @MockBean
    private GenericWebClient genericWebClient;

    @MockBean
    private IAffiliationCancellationTimerRepository iAffiliationCancellationTimerRepository;

    @MockBean
    private IAffiliationEmployerDomesticServiceIndependentRepository iAffiliationEmployerDomesticServiceIndependentRepository;

    @MockBean
    private IDataDocumentRepository iDataDocumentRepository;

    @MockBean
    private IUserPreRegisterRepository iUserPreRegisterRepository;

    @MockBean
    private KeyCloakProvider keyCloakProvider;

    @MockBean
    private KeycloakService keycloakService;

    @MockBean
    private PolicyService policyService;

    @MockBean
    private RequestChannelRepository requestChannelRepository;

    @MockBean
    private RolesUserService rolesUserService;

    @MockBean
    private SendEmails sendEmails;

    @MockBean
    private DocumentNameStandardizationService documentNameStandardizationService;

    @MockBean
    private EmployerSizeRepository employerSizeRepository;

    /**
     * Test {@link AffiliateServiceImpl#findAffiliate(String, String)}.
     * <ul>
     *   <li>Then return longValue is one.</li>
     * </ul>
     * <p>
     * Method under test: {@link AffiliateServiceImpl#findAffiliate(String, String)}
     */
    @Test
    @DisplayName("Test findAffiliate(String, String); then return longValue is one")
    void testFindAffiliate_thenReturnLongValueIsOne() {
        // Arrange
        AffiliateMercantile affiliateMercantile = new AffiliateMercantile();
        affiliateMercantile.setActivityEconomicPrimary(1L);
        affiliateMercantile.setActivityEconomicSecondaryFour(1L);
        affiliateMercantile.setActivityEconomicSecondaryOne(1L);
        affiliateMercantile.setActivityEconomicSecondaryThree(1L);
        affiliateMercantile.setActivityEconomicSecondaryTwo(1L);
        affiliateMercantile.setAddress("42 Main St");
        affiliateMercantile.setAddressContactCompany("42 Main St");
        affiliateMercantile.setAddressIsEqualsContactCompany(true);
        affiliateMercantile.setAddressLegalRepresentative("42 Main St");
        affiliateMercantile.setAffiliationCancelled(true);
        affiliateMercantile.setAffiliationStatus("Affiliation Status");
        affiliateMercantile.setAfp(1L);
        affiliateMercantile.setArl("Arl");
        affiliateMercantile.setBusinessName("Business Name");
        affiliateMercantile.setCityMunicipality(1L);
        affiliateMercantile.setCityMunicipalityContactCompany(1L);
        affiliateMercantile.setCodeContributorType("Code Contributor Type");
        affiliateMercantile.setDateCreateAffiliate(LocalDate.of(1970, 1, 1));
        affiliateMercantile.setDateInterview(LocalDate.of(1970, 1, 1).atStartOfDay());
        affiliateMercantile.setDateRegularization(LocalDate.of(1970, 1, 1).atStartOfDay());
        affiliateMercantile.setDateRequest("2020-03-01");
        affiliateMercantile.setDepartment(1L);
        affiliateMercantile.setDepartmentContactCompany(1L);
        affiliateMercantile.setDigitVerificationDV(1);
        affiliateMercantile.setEmail("jane.doe@example.org");
        affiliateMercantile.setEmailContactCompany("jane.doe@example.org");
        affiliateMercantile.setEps(1L);
        affiliateMercantile.setFiledNumber("42");
        affiliateMercantile.setId(1L);
        affiliateMercantile.setIdCardinalPoint2(1L);
        affiliateMercantile.setIdCardinalPoint2ContactCompany(1L);
        affiliateMercantile.setIdCardinalPoint2LegalRepresentative(1L);
        affiliateMercantile.setIdCardinalPointMainStreet(1L);
        affiliateMercantile.setIdCardinalPointMainStreetContactCompany(1L);
        affiliateMercantile.setIdCardinalPointMainStreetLegalRepresentative(1L);
        affiliateMercantile.setIdCity(1L);
        affiliateMercantile.setIdCityContactCompany(1L);
        affiliateMercantile.setIdCityLegalRepresentative(1L);
        affiliateMercantile.setIdDepartment(1L);
        affiliateMercantile.setIdDepartmentContactCompany(1L);
        affiliateMercantile.setIdDepartmentLegalRepresentative(1L);
        affiliateMercantile.setIdFolderAlfresco("Id Folder Alfresco");
        affiliateMercantile.setIdHorizontalProperty1(1L);
        affiliateMercantile.setIdHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty1LegalRepresentative(1L);
        affiliateMercantile.setIdHorizontalProperty2(1L);
        affiliateMercantile.setIdHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty2LegalRepresentative(1L);
        affiliateMercantile.setIdHorizontalProperty3(1L);
        affiliateMercantile.setIdHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty3LegalRepresentative(1L);
        affiliateMercantile.setIdHorizontalProperty4(1L);
        affiliateMercantile.setIdHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdHorizontalProperty4LegalRepresentative(1L);
        affiliateMercantile.setIdLetter1MainStreet(1L);
        affiliateMercantile.setIdLetter1MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter1MainStreetLegalRepresentative(1L);
        affiliateMercantile.setIdLetter2MainStreet(1L);
        affiliateMercantile.setIdLetter2MainStreetContactCompany(1L);
        affiliateMercantile.setIdLetter2MainStreetLegalRepresentative(1L);
        affiliateMercantile.setIdLetterSecondStreet(1L);
        affiliateMercantile.setIdLetterSecondStreetContactCompany(1L);
        affiliateMercantile.setIdLetterSecondStreetLegalRepresentative(1L);
        affiliateMercantile.setIdMainHeadquarter(1L);
        affiliateMercantile.setIdMainStreet(1L);
        affiliateMercantile.setIdMainStreetContactCompany(1L);
        affiliateMercantile.setIdMainStreetLegalRepresentative(1L);
        affiliateMercantile.setIdNum1SecondStreet(1L);
        affiliateMercantile.setIdNum1SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum1SecondStreetLegalRepresentative(1L);
        affiliateMercantile.setIdNum2SecondStreet(1L);
        affiliateMercantile.setIdNum2SecondStreetContactCompany(1L);
        affiliateMercantile.setIdNum2SecondStreetLegalRepresentative(1L);
        affiliateMercantile.setIdNumHorizontalProperty1(1L);
        affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty1LegalRepresentative(1L);
        affiliateMercantile.setIdNumHorizontalProperty2(1L);
        affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty2LegalRepresentative(1L);
        affiliateMercantile.setIdNumHorizontalProperty3(1L);
        affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty3LegalRepresentative(1L);
        affiliateMercantile.setIdNumHorizontalProperty4(1L);
        affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(1L);
        affiliateMercantile.setIdNumHorizontalProperty4LegalRepresentative(1L);
        affiliateMercantile.setIdNumberMainStreet(1L);
        affiliateMercantile.setIdNumberMainStreetContactCompany(1L);
        affiliateMercantile.setIdNumberMainStreetLegalRepresentative(1L);
        affiliateMercantile.setIdProcedureType(1L);
        affiliateMercantile.setIdSubTypeEmployer(1L);
        affiliateMercantile.setIdTypeEmployer(1L);
        affiliateMercantile.setIdUserPreRegister(1L);
        affiliateMercantile.setIdWorkCenter1(1L);
        affiliateMercantile.setIdWorkCenter2(1L);
        affiliateMercantile.setIdWorkCenter3(1L);
        affiliateMercantile.setIdWorkCenter4(1L);
        affiliateMercantile.setIdWorkCenter5(1L);
        affiliateMercantile.setIsBis(true);
        affiliateMercantile.setIsBisContactCompany(true);
        affiliateMercantile.setIsBisLegalRepresentative(true);
        affiliateMercantile.setIsVip(true);
        affiliateMercantile.setLegalStatus("Legal Status");
        affiliateMercantile.setNumberDocumentPersonResponsible("42");
        affiliateMercantile.setNumberIdentification("42");
        affiliateMercantile.setNumberWorkers(1L);
        affiliateMercantile.setPhoneOne("6625550144");
        affiliateMercantile.setPhoneOneContactCompany("6625550144");
        affiliateMercantile.setPhoneOneLegalRepresentative("6625550144");
        affiliateMercantile.setPhoneTwo("6625550144");
        affiliateMercantile.setPhoneTwoContactCompany("6625550144");
        affiliateMercantile.setPhoneTwoLegalRepresentative("6625550144");
        affiliateMercantile.setStageManagement("Stage Management");
        affiliateMercantile.setStatusDocument(true);
        affiliateMercantile.setSubTypeAffiliation("Sub Type Affiliation");
        affiliateMercantile.setTypeAffiliation("Type Affiliation");
        affiliateMercantile.setTypeDocumentIdentification("Type Document Identification");
        affiliateMercantile.setTypeDocumentPersonResponsible("Type Document Person Responsible");
        affiliateMercantile.setTypePerson("Type Person");
        affiliateMercantile.setZoneLocationEmployer("Zone Location Employer");
        Optional<AffiliateMercantile> ofResult = Optional.of(affiliateMercantile);
        when(affiliateMercantileRepository
                .findFirstByTypeDocumentIdentificationAndNumberIdentificationOrderByFiledNumberDesc(Mockito.<String>any(),
                        Mockito.<String>any())).thenReturn(ofResult);

        Affiliation affiliation = new Affiliation();
        affiliation.setActivityEconomicSecondaryFour(1L);
        affiliation.setActivityEconomicSecondaryOne(1L);
        affiliation.setActivityEconomicSecondaryThree(1L);
        affiliation.setActivityEconomicSecondaryTwo(1L);
        affiliation.setAddress("42 Main St");
        affiliation.setAddressContractDataStep2("42 Main St");
        affiliation.setAddressEmployer("42 Main St");
        affiliation.setAddressIndependentWorker("42 Main St");
        affiliation.setAddressWorkDataCenter("42 Main St");
        affiliation.setAge("Age");
        affiliation.setCityMunicipality(1L);
        affiliation.setCodeContributantSubtype("Code Contributant Subtype");
        affiliation.setCodeContributantType(1L);
        affiliation.setCodeContributorType("Code Contributor Type");
        affiliation.setCodeLegalNatureEmployer(1L);
        affiliation.setCodeMainEconomicActivity("Code Main Economic Activity");
        affiliation.setCompanyName("Company Name");
        affiliation.setContractDuration("Contract Duration");
        affiliation.setContractEndDate(LocalDate.of(1970, 1, 1));
        affiliation.setContractIbcValue(Constant.PERCENTAGE_40);
        affiliation.setContractMonthlyValue(Constant.PERCENTAGE_40);
        affiliation.setContractQuality("Contract Quality");
        affiliation.setContractStartDate(LocalDate.of(1970, 1, 1));
        affiliation.setContractTotalValue(Constant.PERCENTAGE_40);
        affiliation.setContractType("Contract Type");
        affiliation.setCurrentARL("Current ARL");
        affiliation.setDateOfBirth(LocalDate.of(1970, 1, 1));
        affiliation.setDateOfBirthIndependentWorker(LocalDate.of(1970, 1, 1));
        affiliation.setDateRegularization(LocalDate.of(1970, 1, 1).atStartOfDay());
        affiliation.setDateRequest("2020-03-01");
        affiliation.setDepartment(1L);
        affiliation.setDepartmentEmployer(1L);
        affiliation.setDuration("Duration");
        affiliation.setDv(1);
        affiliation.setEmail("jane.doe@example.org");
        affiliation.setEmailContractor("jane.doe@example.org");
        affiliation.setEndDate(LocalDate.of(1970, 1, 1));
        affiliation.setFiledNumber("42");
        affiliation.setFirstName("Jane");
        affiliation.setFirstNameContractor("Jane");
        affiliation.setFirstNameIndependentWorker("Jane");
        affiliation.setFirstNameSignatory("Jane");
        affiliation.setGender("Gender");
        affiliation.setHealthPromotingEntity(1L);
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
        affiliation.setIdentificationDocumentNumberSignatory("42");
        affiliation.setIdentificationDocumentType("Identification Document Type");
        affiliation.setIdentificationDocumentTypeContractor("Identification Document Type Contractor");
        affiliation.setIdentificationDocumentTypeLegalRepresentative("Identification Document Type Legal Representative");
        affiliation.setIdentificationDocumentTypeSignatory("Identification Document Type Signatory");
        affiliation.setInitialNumberWorkers(10);
        affiliation.setIs723(true);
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
        affiliation.setIsSameEmployerAddress(true);
        affiliation.setIsVip(true);
        affiliation.setJourneyEstablished("Journey Established");
        affiliation.setLegalRepFirstName("Jane");
        affiliation.setLegalRepSecondName("Legal Rep Second Name");
        affiliation.setLegalRepSecondSurname("Doe");
        affiliation.setLegalRepSurname("Doe");
        affiliation.setMunicipalityEmployer(1L);
        affiliation.setNameLegalNatureEmployer("Name Legal Nature Employer");
        affiliation.setNationality(1L);
        affiliation.setNationalityIndependentWorker(1L);
        affiliation.setNumButler(10);
        affiliation.setNumDomesticService(10);
        affiliation.setNumDriver(10);
        affiliation.setNumHeadquarters(10);
        affiliation.setNumNurse(10);
        affiliation.setNumWorkCenters(10);
        affiliation.setOccupation("Occupation");
        affiliation.setOccupationSignatory("Occupation Signatory");
        affiliation.setOtherGender("Other Gender");
        affiliation.setPensionFundAdministrator(1L);
        affiliation.setPersonType("Person Type");
        affiliation.setPhone1("6625550144");
        affiliation.setPhone1WorkDataCenter("6625550144");
        affiliation.setPhone2("6625550144");
        affiliation.setPhone2WorkDataCenter("6625550144");
        affiliation.setPrice(Constant.PERCENTAGE_40);
        affiliation.setRisk("Risk");
        affiliation.setSecondName("Second Name");
        affiliation.setSecondNameContractor("Second Name Contractor");
        affiliation.setSecondNameIndependentWorker("Second Name Independent Worker");
        affiliation.setSecondNameSignatory("Second Name Signatory");
        affiliation.setSecondSurname("Doe");
        affiliation.setSecondSurnameContractor("Doe");
        affiliation.setSecondSurnameIndependentWorker("Doe");
        affiliation.setSecondSurnameSignatory("Doe");
        affiliation.setSecondaryEmail("jane.doe@example.org");
        affiliation.setSecondaryPhone1("6625550144");
        affiliation.setSecondaryPhone2("6625550144");
        affiliation.setSpecialTaxIdentificationNumber("42");
        affiliation.setStageManagement("Stage Management");
        affiliation.setStartDate(LocalDate.of(1970, 1, 1));
        affiliation.setSurname("Doe");
        affiliation.setSurnameContractor("Doe");
        affiliation.setSurnameIndependentWorker("Doe");
        affiliation.setSurnameSignatory("Doe");
        affiliation.setTotalPayrollValue(Constant.PERCENTAGE_40);
        affiliation.setTransportSupply(true);
        affiliation.setTypeAffiliation("Type Affiliation");
        Optional<Affiliation> ofResult2 = Optional.of(affiliation);
        when(affiliationDetailRepository
                .findFirstByIdentificationDocumentTypeAndIdentificationDocumentNumberOrderByFiledNumberDesc(
                        Mockito.<String>any(), Mockito.<String>any())).thenReturn(ofResult2);

        // Act
        Long actualFindAffiliateResult = affiliateServiceImpl.findAffiliate("Document Type", "42");

        // Assert
        verify(affiliateMercantileRepository)
                .findFirstByTypeDocumentIdentificationAndNumberIdentificationOrderByFiledNumberDesc(eq("Document Type"),
                        eq("42"));
        verify(affiliationDetailRepository)
                .findFirstByIdentificationDocumentTypeAndIdentificationDocumentNumberOrderByFiledNumberDesc(eq("Document Type"),
                        eq("42"));
        assertEquals(1L, actualFindAffiliateResult.longValue());
    }

    /**
     * Test {@link AffiliateServiceImpl#findAffiliate(String, String)}.
     * <ul>
     *   <li>Then throw {@link AffiliateNotFoundException}.</li>
     * </ul>
     * <p>
     * Method under test: {@link AffiliateServiceImpl#findAffiliate(String, String)}
     */
    @Test
    @DisplayName("Test findAffiliate(String, String); then throw AffiliateNotFoundException")
    void testFindAffiliate_thenThrowAffiliateNotFoundException() {
        // Arrange
        when(affiliationDetailRepository
                .findFirstByIdentificationDocumentTypeAndIdentificationDocumentNumberOrderByFiledNumberDesc(
                        Mockito.<String>any(), Mockito.<String>any()))
                .thenThrow(new AffiliateNotFoundException("An error occurred"));

        // Act and Assert
        assertThrows(AffiliateNotFoundException.class, () -> affiliateServiceImpl.findAffiliate("Document Type", "42"));
        verify(affiliationDetailRepository)
                .findFirstByIdentificationDocumentTypeAndIdentificationDocumentNumberOrderByFiledNumberDesc(eq("Document Type"),
                        eq("42"));
    }

    /**
     * Method under test:
     * {@link AffiliateServiceImpl#getEmployerSize(int)}
     */
    @Test
    public void testGetEmployerSize_MatchFound() {
        EmployerSize size1 = new EmployerSize(1L, 0, 1, "Unipersonal");
        EmployerSize size2 = new EmployerSize(2L, 2, 9, "Microempresa");
        EmployerSize size3 = new EmployerSize(3L, 10, 49, "Pequeña");
        EmployerSize size4 = new EmployerSize(4L, 50, 99, "Mediana");
        EmployerSize size5 = new EmployerSize(5L, 100, 999999999, "Grande");

        List<EmployerSize> sizes = Arrays.asList(size1, size2, size3, size4, size5);
        when(employerSizeRepository.findAll()).thenReturn(sizes);

        Long result = affiliateServiceImpl.getEmployerSize(12);
        assertEquals(3L, result);
    }

}
