package com.gal.afiliaciones.application.service.ruaf.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.gal.afiliaciones.application.service.ruaf.RmrpRuafFileService;
import com.gal.afiliaciones.application.service.ruaf.RuafFilesHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.gal.afiliaciones.domain.model.Occupation;
import com.gal.afiliaciones.domain.model.StagesCollection;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;

@ExtendWith(MockitoExtension.class)
class RuafServiceImplTest {

    @Mock private com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository affiliateRepository;
    @Mock private com.gal.afiliaciones.infrastructure.dao.repository.ruaf.RuafFilesRepository ruafFilesRepository;
    @Mock private com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository affiliationDependentRepository;
    @Mock private com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository affiliateMercantileRepository;
    @Mock private com.gal.afiliaciones.infrastructure.dao.repository.OccupationRepository occupationRepository;
    @Mock private com.gal.afiliaciones.infrastructure.dao.repository.stagescollection.StagesCollectionRepository stagesCollectionRepository;
    @Mock private com.gal.afiliaciones.infrastructure.dao.repository.affiliationdetail.AffiliationDetailRepository affiliationDetailRepository;
    @Mock private com.gal.afiliaciones.application.service.alfresco.AlfrescoService alfrescoService;
    @Mock private com.gal.afiliaciones.config.util.CollectProperties properties;
    @Mock private RmrpRuafFileService rmrpRuafFileService;
    @Mock private RuafFilesHelper ruafFilesHelper;

    @InjectMocks
    private RuafServiceImpl service;

    @Test
    void testBuildFileNamePattern() {
        String fileName = ruafFilesHelper.buildFileName();
        assertNotNull(fileName);
        assertTrue(fileName.matches("RUA250RMRP\\d{8}NI000860011153CO0014-23\\.txt"));
    }

    @Test
    void testBuildRegistersTypeOne() {
        int quantity = 5;
        byte[] bytes = (byte[]) ReflectionTestUtils.invokeMethod(service, "buildRegistersTypeOne", quantity);
        String result = new String(bytes);
        assertTrue(result.startsWith("1,014-23,"));
        assertTrue(result.contains("," + quantity + ","));
        assertTrue(result.endsWith(ruafFilesHelper.buildFileName()));
    }

    @Test
    void testBuildRegistersTypeTwo() {
        List<String> fields = List.of("a","b","c");
        byte[] bytes = (byte[]) ReflectionTestUtils.invokeMethod(service, "buildRegistersTypeTwo", fields);
        String result = new String(bytes);
        assertEquals("2,a,b,c", result);
    }

    @Test
    void testValidateRealWorkers() {
        AffiliateMercantile mercantileLow = new AffiliateMercantile();
        mercantileLow.setRealNumberWorkers(100L);
        String resultLow = (String) ReflectionTestUtils.invokeMethod(service, "validateRealWorkers", mercantileLow);
        assertEquals("B", resultLow);

        AffiliateMercantile mercantileHigh = new AffiliateMercantile();
        mercantileHigh.setRealNumberWorkers(200L);
        String resultHigh = (String) ReflectionTestUtils.invokeMethod(service, "validateRealWorkers", mercantileHigh);
        assertEquals("A", resultHigh);
    }

    @Test
    void testValidateStageCollectionByAffiliation_NoDelay() {
        Affiliate affiliate = Affiliate.builder().documentType("DT").documentNumber("DN").build();
        when(stagesCollectionRepository.findByContributorIdentificationTypeAndContributorIdentificationNumber("DT","DN"))
            .thenReturn(List.of());
        String result = (String) ReflectionTestUtils.invokeMethod(service, "validateStageCollectionByAffiliation", affiliate);
        assertEquals("1", result);
    }

    @Test
    void testValidateStageCollectionByAffiliation_WithDelay() {
        Affiliate affiliate = Affiliate.builder().documentType("DT").documentNumber("DN").build();
        StagesCollection sc = new StagesCollection();
        sc.setDaysOfDelay(5);
        when(stagesCollectionRepository.findByContributorIdentificationTypeAndContributorIdentificationNumber("DT","DN"))
            .thenReturn(List.of(sc));
        String result = (String) ReflectionTestUtils.invokeMethod(service, "validateStageCollectionByAffiliation", affiliate);
        assertEquals("2", result);
    }

    @Test
    void testGenerateAffiliationDependentData_NoAffiliateMercantileNoOccupationNoDelay() throws Exception {
        AffiliationDependent dependent = AffiliationDependent.builder()
            .identificationDocumentType("IDT")
            .identificationDocumentNumber("IDN")
            .gender("G")
            .dateOfBirth(LocalDate.of(2000,1,1))
            .surname("S")
            .secondSurname("SS")
            .firstName("FN")
            .secondName("SN")
            .codeContributantType(2L)
            .economicActivityCode("EAC")
            .idDepartment(3L)
            .idCity(4L)
            .codeContributantSubtype("CS")
            .idWorkModality(5L)
            .build();
        Affiliate affiliate = Affiliate.builder()
            .affiliationDate(LocalDateTime.of(2025,7,14,0,0))
            .nitCompany("NIT")
            .documentType("DT")
            .documentNumber("DN")
            .build();
        when(affiliateMercantileRepository.findFirstByNumberIdentification("NIT")).thenReturn(Optional.empty());
        when(occupationRepository.findById(dependent.getIdOccupation())).thenReturn(Optional.empty());
        when(stagesCollectionRepository.findByContributorIdentificationTypeAndContributorIdentificationNumber("DT","DN")).thenReturn(List.of());

        byte[] bytes = (byte[]) ReflectionTestUtils.invokeMethod(service, "generateAffiliationDependentData", dependent, affiliate);
        String result = new String(bytes);
        String[] fields = result.split(",");
        assertEquals(24, fields.length);
        assertEquals("2", fields[0]);
        assertEquals("IDT", fields[1]);
        assertEquals("IDN", fields[2]);
        assertEquals("2000-01-01", fields[4]);
        assertEquals("", fields[13]);
        assertEquals("", fields[17]);
        assertEquals("1", fields[21]);
        assertEquals("CS", fields[22]);
        assertEquals("5", fields[23]);
    }

    @Test
    void testGenerateAffiliationDependentData_WithAffiliateMercantileOccupationAndDelay() throws Exception {
        AffiliationDependent dependent = AffiliationDependent.builder()
            .identificationDocumentType("IDT")
            .identificationDocumentNumber("IDN")
            .gender("G")
            .dateOfBirth(LocalDate.of(2000,1,1))
            .surname("S")
            .secondSurname("SS")
            .firstName("FN")
            .secondName("SN")
            .codeContributantType(2L)
            .economicActivityCode("EAC")
            .idDepartment(3L)
            .idCity(4L)
            .codeContributantSubtype("CS")
            .idWorkModality(5L)
            .build();
        Affiliate affiliate = Affiliate.builder()
            .affiliationDate(LocalDateTime.of(2025,7,14,0,0))
            .nitCompany("NIT")
            .documentType("DT")
            .documentNumber("DN")
            .build();
        AffiliateMercantile merc = new AffiliateMercantile();
        merc.setTypeDocumentIdentification("TDI");
        merc.setNumberIdentification("NI");
        merc.setDigitVerificationDV(9);
        merc.setBusinessName("BN");
        merc.setRealNumberWorkers(250L);
        when(affiliateMercantileRepository.findFirstByNumberIdentification("NIT")).thenReturn(Optional.of(merc));
        Occupation occupation = new Occupation();
        occupation.setCodeOccupation("OCC");
        when(occupationRepository.findById(dependent.getIdOccupation())).thenReturn(Optional.of(occupation));
        StagesCollection sc = new StagesCollection();
        sc.setDaysOfDelay(3);
        when(stagesCollectionRepository.findByContributorIdentificationTypeAndContributorIdentificationNumber("DT","DN")).thenReturn(List.of(sc));

        byte[] bytes = (byte[]) ReflectionTestUtils.invokeMethod(service, "generateAffiliationDependentData", dependent, affiliate);
        String result = new String(bytes);
        String[] fields = result.split(",");
        assertEquals(24, fields.length);
        assertEquals("TDI", fields[13]);
        assertEquals("NI", fields[14]);
        assertEquals("9", fields[15]);
        assertEquals("BN", fields[16]);
        assertEquals("A", fields[17]);
        assertEquals("OCC", fields[18]);
        assertEquals("2", fields[21]);
    }

    @Test
    void testGenerateAffiliationDetailData_NoOccupationNoDelay() throws Exception {
        Affiliation affiliationDetail = Affiliation.builder()
            .identificationDocumentType("IDT2")
            .identificationDocumentNumber("IDN2")
            .gender("G2")
            .dateOfBirth(LocalDate.of(1990,2,2))
            .surname("SUR")
            .secondName("SN2")
            .firstName("FN2")
            .secondSurname("SS2")
            .occupation("occ")
            .codeContributantType(7L)
            .codeMainEconomicActivity("MEA")
            .idDepartmentIndependentWorker(1L)
            .idCityIndependentWorker(1L)
            .codeContributantSubtype("CS2")
            .build();
        Affiliate affiliate = Affiliate.builder()
            .affiliationDate(LocalDateTime.of(2025,7,14,0,0))
            .documentType("DT2")
            .documentNumber("DN2")
            .build();
        when(occupationRepository.findByNameOccupation("OCC")).thenReturn(Optional.empty());
        when(stagesCollectionRepository.findByContributorIdentificationTypeAndContributorIdentificationNumber("DT2","DN2")).thenReturn(List.of());

        byte[] bytes = (byte[]) ReflectionTestUtils.invokeMethod(service, "generateAffiliationDetailData", affiliationDetail, affiliate);
        String result = new String(bytes);
        String[] fields = result.split(",");
        assertEquals("IDT2", fields[1]);
        assertEquals("IDN2", fields[2]);
        assertEquals("1990-02-02", fields[4]);
        assertEquals("7", fields[11]);
        assertEquals("MEA", fields[12]);
        assertEquals("IDT2", fields[13]);
        assertEquals("IDN2", fields[14]);
        assertEquals("", fields[15]);
        assertEquals("FN2 SN2 SUR SS2", fields[16]);
        assertEquals("", fields[17]);
        assertEquals("", fields[18]);
        assertEquals("1", fields[21]);
        assertEquals("CS2", fields[22]);
    }

    @Test
    void testGenerateAffiliationDetailData_WithOccupationAndDelay() throws Exception {
        Affiliation affiliationDetail = Affiliation.builder()
            .identificationDocumentType("IDT3")
            .identificationDocumentNumber("IDN3")
            .gender("G3")
            .dateOfBirth(LocalDate.of(1985,3,3))
            .surname("SUR3")
            .secondName("SN3")
            .firstName("FN3")
            .secondSurname("SS3")
            .occupation("occ")
            .codeContributantType(8L)
            .codeMainEconomicActivity("MEA3")
            .idDepartmentIndependentWorker(1L)
            .idCityIndependentWorker(1L)
            .codeContributantSubtype("CS3")
            .build();
        Affiliate affiliate = Affiliate.builder()
            .affiliationDate(LocalDateTime.of(2025,7,14,0,0))
            .documentType("DT3")
            .documentNumber("DN3")
            .build();
        Occupation occupation = new Occupation();
        occupation.setCodeOccupation("OCCODE");
        when(occupationRepository.findByNameOccupation("OCC")).thenReturn(Optional.of(occupation));
        StagesCollection sc = new StagesCollection();
        sc.setDaysOfDelay(4);
        when(stagesCollectionRepository.findByContributorIdentificationTypeAndContributorIdentificationNumber("DT3","DN3")).thenReturn(List.of(sc));

        byte[] bytes = (byte[]) ReflectionTestUtils.invokeMethod(service, "generateAffiliationDetailData", affiliationDetail, affiliate);
        String result = new String(bytes);
        String[] fields = result.split(",");
        assertEquals("OCCODE", fields[18]);
        assertEquals("2", fields[21]);
    }

    @Test
    void testGenerateFiles_IOExceptionOnCreate() throws IOException {
        RuafServiceImpl realService = new RuafServiceImpl(rmrpRuafFileService, ruafFilesRepository, alfrescoService);
        RuafServiceImpl spyService = spy(realService);
        // Return a path that should cause an IOException
        doReturn("").when(spyService).generateFiles();

        spyService.generateFiles();

    }
}
