package com.gal.afiliaciones.application.service.economicactivity.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gal.afiliaciones.config.ex.economicactivity.CodeAndDescriptionException;
import com.gal.afiliaciones.config.ex.economicactivity.CodeCIIUNotFound;
import com.gal.afiliaciones.config.ex.economicactivity.CodeCIIUShorterLength;
import com.gal.afiliaciones.config.ex.economicactivity.DescriptionNotFound;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdetail.AffiliationDetailRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.economicactivity.IEconomicActivityRepository;
import com.gal.afiliaciones.infrastructure.dto.economicactivity.EconomicActivityDTO;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ContextConfiguration(classes = {EconomicActivityServiceImpl.class})
@ExtendWith(SpringExtension.class)
@DisabledInAotMode
class EconomicActivityServiceImplTest {
    @Autowired
    private EconomicActivityServiceImpl economicActivityServiceImpl;

    @MockBean
    private IEconomicActivityRepository iEconomicActivityRepository;

    @MockBean
    private AffiliateRepository affiliateRepository;

    @MockBean
    private AffiliateMercantileRepository affiliateMercantileRepository;

    @MockBean
    private AffiliationDetailRepository affiliationDetailRepository;

    /**
     * Method under test:
     * {@link EconomicActivityServiceImpl#getEconomicActivityByCodeCIIU(String, String)}
     */
    @Test
    void testGetEconomicActivityByCodeCIIU() {
        // Arrange
        when(iEconomicActivityRepository.findAll(Mockito.<Specification<EconomicActivity>>any()))
                .thenReturn(new ArrayList<>());

        // Act and Assert
        assertThrows(CodeCIIUShorterLength.class, () -> economicActivityServiceImpl
                .getEconomicActivityByCodeCIIU("Code CIIUDecree", "The characteristics of someone or something"));
        verify(iEconomicActivityRepository).findAll(isA(Specification.class));
    }

    /**
     * Method under test:
     * {@link EconomicActivityServiceImpl#getEconomicActivityByCodeCIIU(String, String)}
     */
    @Test
    void testGetEconomicActivityByCodeCIIU2() {
        // Arrange
        when(iEconomicActivityRepository.findAll(Mockito.<Specification<EconomicActivity>>any()))
                .thenReturn(new ArrayList<>());

        // Act and Assert
        assertThrows(CodeCIIUNotFound.class, () -> economicActivityServiceImpl.getEconomicActivityByCodeCIIU(null,
                "The characteristics of someone or something"));
        verify(iEconomicActivityRepository).findAll(isA(Specification.class));
    }

    /**
     * Method under test:
     * {@link EconomicActivityServiceImpl#getEconomicActivityByCodeCIIU(String, String)}
     */
    @Test
    void testGetEconomicActivityByCodeCIIU3() {
        // Arrange
        when(iEconomicActivityRepository.findAll(Mockito.<Specification<EconomicActivity>>any()))
                .thenThrow(new CodeAndDescriptionException("An error occurred"));

        // Act and Assert
        assertThrows(CodeAndDescriptionException.class, () -> economicActivityServiceImpl
                .getEconomicActivityByCodeCIIU("Code CIIUDecree", "The characteristics of someone or something"));
        verify(iEconomicActivityRepository).findAll(isA(Specification.class));
    }

    /**
     * Method under test:
     * {@link EconomicActivityServiceImpl#getEconomicActivityByCodeCIIU(String, String)}
     */
    @Test
    void testGetEconomicActivityByCodeCIIU4() {
        // Arrange
        when(iEconomicActivityRepository.findAll(Mockito.<Specification<EconomicActivity>>any()))
                .thenThrow(new CodeAndDescriptionException("An error occurred"));

        // Act and Assert
        assertThrows(CodeAndDescriptionException.class, () -> economicActivityServiceImpl
                .getEconomicActivityByCodeCIIU(null, "The characteristics of someone or something"));
        verify(iEconomicActivityRepository).findAll(isA(Specification.class));
    }

    /**
     * Method under test:
     * {@link EconomicActivityServiceImpl#getEconomicActivityByCodeCIIU(String, String)}
     */
    @Test
    void testGetEconomicActivityByCodeCIIU5() {
        // Arrange
        EconomicActivity economicActivity = new EconomicActivity();
        economicActivity.setAdditionalCode("Additional Code");
        economicActivity.setClassRisk("Class Risk");
        economicActivity.setCodeCIIU("Code CIIU");
        economicActivity.setCodeCIIUDecree("Code CIIUDecree");
        economicActivity.setDescription("Description Not Found");
        economicActivity.setEconomicActivityCode("Economic Activity Code");
        economicActivity.setId(2L);

        ArrayList<EconomicActivity> economicActivityList = new ArrayList<>();
        economicActivityList.add(economicActivity);
        when(iEconomicActivityRepository.findAll(Mockito.<Specification<EconomicActivity>>any()))
                .thenReturn(economicActivityList);

        // Act
        List<EconomicActivityDTO> actualEconomicActivityByCodeCIIU = economicActivityServiceImpl
                .getEconomicActivityByCodeCIIU(null, "The characteristics of someone or something");

        // Assert
        verify(iEconomicActivityRepository).findAll(isA(Specification.class));
        assertEquals(1, actualEconomicActivityByCodeCIIU.size());
        EconomicActivityDTO getResult = actualEconomicActivityByCodeCIIU.get(0);
        assertEquals("Additional Code", getResult.getAdditionalCode());
        assertEquals("Class Risk", getResult.getClassRisk());
        assertEquals("Class RiskCode CIIUAdditional Code", getResult.getEconomicActivityCode());
        assertEquals("Code CIIU", getResult.getCodeCIIU());
        assertEquals("Description Not Found", getResult.getDescription());
    }

    /**
     * Method under test:
     * {@link EconomicActivityServiceImpl#getEconomicActivityByCodeCIIU(String, String)}
     */
    @Test
    void testGetEconomicActivityByCodeCIIU7() {
        // Arrange, Act and Assert
        assertThrows(DescriptionNotFound.class,
                () -> economicActivityServiceImpl.getEconomicActivityByCodeCIIU(null, "42"));
    }
}
