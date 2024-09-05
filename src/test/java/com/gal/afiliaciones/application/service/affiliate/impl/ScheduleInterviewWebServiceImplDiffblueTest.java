package com.gal.afiliaciones.application.service.affiliate.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.infrastructure.dto.affiliate.DateInterviewWebDTO;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ContextConfiguration(classes = {ScheduleInterviewWebServiceImpl.class})
@ExtendWith(SpringExtension.class)
@DisabledInAotMode
class ScheduleInterviewWebServiceImplDiffblueTest {
    @MockBean
    private DateInterviewWebDTO dateInterviewWebDTO;

    @Autowired
    private Map<String, DateInterviewWebDTO> map;

    @Autowired
    private ScheduleInterviewWebServiceImpl scheduleInterviewWebServiceImpl;

    /**
     * Method under test:
     * {@link ScheduleInterviewWebServiceImpl#createScheduleInterviewWeb(DateInterviewWebDTO)}
     */
    @Test
    void testCreateScheduleInterviewWeb() {
        // Arrange
        when(dateInterviewWebDTO.getHourStart()).thenReturn(LocalTime.MIDNIGHT);
        when(dateInterviewWebDTO.getHourEnd()).thenReturn(LocalTime.MIDNIGHT);
        when(dateInterviewWebDTO.getDay()).thenReturn(LocalDate.of(1970, 1, 1));
        when(dateInterviewWebDTO.getIdAffiliate()).thenReturn("Id Affiliate");

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> scheduleInterviewWebServiceImpl.createScheduleInterviewWeb(dateInterviewWebDTO));
        verify(dateInterviewWebDTO).getDay();
        verify(dateInterviewWebDTO).getHourEnd();
        verify(dateInterviewWebDTO).getHourStart();
        verify(dateInterviewWebDTO).getIdAffiliate();
    }

    /**
     * Method under test:
     * {@link ScheduleInterviewWebServiceImpl#createScheduleInterviewWeb(DateInterviewWebDTO)}
     */
    @Test
    void testCreateScheduleInterviewWeb2() {
        // Arrange
        when(dateInterviewWebDTO.getHourStart()).thenThrow(new AffiliationError("Not all who wander are lost"));
        when(dateInterviewWebDTO.getHourEnd()).thenReturn(LocalTime.MIDNIGHT);
        when(dateInterviewWebDTO.getDay()).thenReturn(LocalDate.of(1970, 1, 1));
        when(dateInterviewWebDTO.getIdAffiliate()).thenReturn("Id Affiliate");

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> scheduleInterviewWebServiceImpl.createScheduleInterviewWeb(dateInterviewWebDTO));
        verify(dateInterviewWebDTO).getDay();
        verify(dateInterviewWebDTO).getHourEnd();
        verify(dateInterviewWebDTO).getHourStart();
        verify(dateInterviewWebDTO).getIdAffiliate();
    }

    /**
     * Method under test:
     * {@link ScheduleInterviewWebServiceImpl#createScheduleInterviewWeb(DateInterviewWebDTO)}
     */
    @Test
    void testCreateScheduleInterviewWeb3() {
        // Arrange
        when(dateInterviewWebDTO.getHourStart()).thenReturn(LocalTime.MIDNIGHT);
        when(dateInterviewWebDTO.getHourEnd()).thenReturn(null);
        when(dateInterviewWebDTO.getDay()).thenReturn(null);
        when(dateInterviewWebDTO.getIdAffiliate()).thenReturn(null);
        when(dateInterviewWebDTO.getDay()).thenReturn(LocalDate.of(1970, 1, 1));
        when(dateInterviewWebDTO.getHourEnd()).thenReturn(LocalTime.MIDNIGHT);
        when(dateInterviewWebDTO.getHourStart()).thenReturn(LocalTime.MIDNIGHT);

        // Act and Assert
        assertThrows(IllegalArgumentException.class,
                () -> scheduleInterviewWebServiceImpl.createScheduleInterviewWeb(dateInterviewWebDTO));
        verify(dateInterviewWebDTO).getDay();
        verify(dateInterviewWebDTO).getHourEnd();
        verify(dateInterviewWebDTO).getHourStart();
        verify(dateInterviewWebDTO).getIdAffiliate();
    }

    /**
     * Method under test:
     * {@link ScheduleInterviewWebServiceImpl#createScheduleInterviewWeb(DateInterviewWebDTO)}
     */
    @Test
    void testCreateScheduleInterviewWeb4() {
        // Arrange
        when(dateInterviewWebDTO.getHourStart()).thenReturn(LocalTime.MIDNIGHT);
        when(dateInterviewWebDTO.getHourEnd()).thenReturn(null);
        when(dateInterviewWebDTO.getDay()).thenReturn(null);
        when(dateInterviewWebDTO.getIdAffiliate()).thenReturn("foo");
        when(dateInterviewWebDTO.getDay()).thenThrow(new AffiliationError("Not all who wander are lost"));
        when(dateInterviewWebDTO.getHourEnd()).thenReturn(LocalTime.MIDNIGHT);
        when(dateInterviewWebDTO.getHourStart()).thenReturn(LocalTime.MIDNIGHT);

        // Act and Assert
        assertThrows(AffiliationError.class,
                () -> scheduleInterviewWebServiceImpl.createScheduleInterviewWeb(dateInterviewWebDTO));
        verify(dateInterviewWebDTO, atLeast(1)).getDay();
        verify(dateInterviewWebDTO).getHourEnd();
        verify(dateInterviewWebDTO).getHourStart();
        verify(dateInterviewWebDTO).getIdAffiliate();
    }

    /**
     * Method under test:
     * {@link ScheduleInterviewWebServiceImpl#listScheduleInterviewWeb()}
     */
    @Test
    void testListScheduleInterviewWeb() {
        // Arrange and Act
        Map<String, DateInterviewWebDTO> actualListScheduleInterviewWebResult = scheduleInterviewWebServiceImpl
                .listScheduleInterviewWeb();

        // Assert
        assertEquals(1, actualListScheduleInterviewWebResult.size());
        assertTrue(actualListScheduleInterviewWebResult
                .containsKey("com.gal.afiliaciones.infrastructure.dto.affiliate.DateInterviewWebDTO#0"));
    }

    /**
     * Method under test:
     * {@link ScheduleInterviewWebServiceImpl#deleteInterviewWeb(DateInterviewWebDTO)}
     */
    @Test
    void testDeleteInterviewWeb() {
        // Arrange
        when(dateInterviewWebDTO.getIdAffiliate()).thenThrow(new AffiliationError("Not all who wander are lost"));

        // Act and Assert
        assertThrows(AffiliationError.class, () -> scheduleInterviewWebServiceImpl.deleteInterviewWeb(dateInterviewWebDTO));
        verify(dateInterviewWebDTO).getIdAffiliate();
    }
}
