package com.gal.afiliaciones.application.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.infrastructure.dao.repository.IEconomicActivityRepository;
import com.gal.afiliaciones.infrastructure.dto.EconomicActivityDTO;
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

  /**
   * Method under test:
   * {@link EconomicActivityServiceImpl#getEconomicActivityByCodeCIIU(String)}
   */
  @Test
  void testGetEconomicActivityByCodeCIIU() {
    // Arrange
    when(iEconomicActivityRepository.findAll(Mockito.<Specification<EconomicActivity>>any()))
        .thenReturn(new ArrayList<>());

    // Act
    List<EconomicActivityDTO> actualEconomicActivityByCodeCIIU = economicActivityServiceImpl
        .getEconomicActivityByCodeCIIU("Code CIIUDecree");

    // Assert
    verify(iEconomicActivityRepository).findAll(isA(Specification.class));
    assertTrue(actualEconomicActivityByCodeCIIU.isEmpty());
  }

  /**
   * Method under test:
   * {@link EconomicActivityServiceImpl#getEconomicActivityByCodeCIIU(String)}
   */
  @Test
  void testGetEconomicActivityByCodeCIIU2() {
    // Arrange
    EconomicActivity economicActivity = new EconomicActivity();
    economicActivity.setAdditionalCode("Additional Code");
    economicActivity.setClassRisk("Class Risk");
    economicActivity.setCodeCIIU("Code CIIU");
    economicActivity.setCodeCIIUDecree("Code CIIUDecree");
    economicActivity.setDescription("The characteristics of someone or something");
    economicActivity.setEconomicActivityCode("Economic Activity Code");
    economicActivity.setId(1L);

    ArrayList<EconomicActivity> economicActivityList = new ArrayList<>();
    economicActivityList.add(economicActivity);
    when(iEconomicActivityRepository.findAll(Mockito.<Specification<EconomicActivity>>any()))
        .thenReturn(economicActivityList);

    // Act
    List<EconomicActivityDTO> actualEconomicActivityByCodeCIIU = economicActivityServiceImpl
        .getEconomicActivityByCodeCIIU("Code CIIUDecree");

    // Assert
    verify(iEconomicActivityRepository).findAll(isA(Specification.class));
    assertEquals(1, actualEconomicActivityByCodeCIIU.size());
    EconomicActivityDTO getResult = actualEconomicActivityByCodeCIIU.get(0);
    assertEquals("Additional Code", getResult.getAdditionalCode());
    assertEquals("Class Risk", getResult.getClassRisk());
    assertEquals("Class RiskCode CIIUAdditional Code", getResult.getEconomicActivityCode());
    assertEquals("Code CIIU", getResult.getCodeCIIU());
    assertEquals("The characteristics of someone or something", getResult.getDescription());
  }
}
