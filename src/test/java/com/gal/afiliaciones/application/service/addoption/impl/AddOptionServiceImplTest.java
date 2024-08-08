package com.gal.afiliaciones.application.service.addoption.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gal.afiliaciones.config.ex.Error;
import com.gal.afiliaciones.config.ex.addoption.ActivityMaxSizeException;
import com.gal.afiliaciones.domain.model.AddOption;
import com.gal.afiliaciones.domain.model.IconList;
import com.gal.afiliaciones.domain.model.Module;
import com.gal.afiliaciones.domain.model.OptionNews;
import com.gal.afiliaciones.domain.model.OptionReports;
import com.gal.afiliaciones.infrastructure.dao.repository.addoption.AddOptionRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.addoption.IconListRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.addoption.ModuleRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.addoption.OptionNewsRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.addoption.OptionReportsRepository;
import com.gal.afiliaciones.infrastructure.dto.addoption.AddOptionDTO;
import com.gal.afiliaciones.infrastructure.dto.addoption.IconListDTO;
import com.gal.afiliaciones.infrastructure.dto.addoption.ModuleDTO;
import com.gal.afiliaciones.infrastructure.dto.addoption.OptionNewsDTO;
import com.gal.afiliaciones.infrastructure.dto.addoption.OptionReportsDTO;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.gal.afiliaciones.infrastructure.utils.Constant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ContextConfiguration(classes = {AddOptionServiceImpl.class})
@ExtendWith(SpringExtension.class)
@DisabledInAotMode
class AddOptionServiceImplTest {
    @MockBean
    private AddOptionRepository addOptionRepository;

    @Autowired
    private AddOptionServiceImpl addOptionServiceImpl;

    @MockBean
    private IconListRepository iconListRepository;

    @MockBean
    private ModuleRepository moduleRepository;

    @MockBean
    private OptionNewsRepository optionNewsRepository;

    @MockBean
    private OptionReportsRepository optionReportsRepository;

    /**
     * Method under test: {@link AddOptionServiceImpl#getAllModules()}
     */
    @Test
    void testGetAllModules() {
        // Arrange
        when(moduleRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        List<ModuleDTO> actualAllModules = addOptionServiceImpl.getAllModules();

        // Assert
        verify(moduleRepository).findAll();
        assertTrue(actualAllModules.isEmpty());
    }

    /**
     * Method under test: {@link AddOptionServiceImpl#getAllModules()}
     */
    @Test
    void testGetAllModules2() {
        // Arrange
        Module resultModule = new Module();
        resultModule.setId(1L);
        resultModule.setTypeModule("Type Module");

        ArrayList<Module> resultModuleList = new ArrayList<>();
        resultModuleList.add(resultModule);
        when(moduleRepository.findAll()).thenReturn(resultModuleList);

        // Act
        List<ModuleDTO> actualAllModules = addOptionServiceImpl.getAllModules();

        // Assert
        verify(moduleRepository).findAll();
        assertEquals(1, actualAllModules.size());
        assertEquals("Type Module", actualAllModules.get(0).getTypeModule());
    }

    /**
     * Method under test: {@link AddOptionServiceImpl#getAllModules()}
     */
    @Test
    void testGetAllModules3() {
        // Arrange
        when(moduleRepository.findAll()).thenThrow(new ActivityMaxSizeException("An error occurred"));

        // Act and Assert
        assertThrows(ActivityMaxSizeException.class, () -> addOptionServiceImpl.getAllModules());
        verify(moduleRepository).findAll();
    }

    /**
     * Method under test: {@link AddOptionServiceImpl#getAllOptionNews()}
     */
    @Test
    void testGetAllOptionNews() {
        // Arrange
        when(optionNewsRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        List<OptionNewsDTO> actualAllOptionNews = addOptionServiceImpl.getAllOptionNews();

        // Assert
        verify(optionNewsRepository).findAll();
        assertTrue(actualAllOptionNews.isEmpty());
    }

    /**
     * Method under test: {@link AddOptionServiceImpl#getAllOptionNews()}
     */
    @Test
    void testGetAllOptionNews2() {
        // Arrange
        OptionNews optionNews = new OptionNews();
        optionNews.setId(1L);
        optionNews.setTypeOptionNews("Type Option News");

        ArrayList<OptionNews> optionNewsList = new ArrayList<>();
        optionNewsList.add(optionNews);
        when(optionNewsRepository.findAll()).thenReturn(optionNewsList);

        // Act
        List<OptionNewsDTO> actualAllOptionNews = addOptionServiceImpl.getAllOptionNews();

        // Assert
        verify(optionNewsRepository).findAll();
        assertEquals(1, actualAllOptionNews.size());
        assertEquals("Type Option News", actualAllOptionNews.get(0).getTypeOptionNews());
    }

    /**
     * Method under test: {@link AddOptionServiceImpl#getAllOptionNews()}
     */
    @Test
    void testGetAllOptionNews3() {
        // Arrange
        when(optionNewsRepository.findAll()).thenThrow(new ActivityMaxSizeException("An error occurred"));

        // Act and Assert
        assertThrows(ActivityMaxSizeException.class, () -> addOptionServiceImpl.getAllOptionNews());
        verify(optionNewsRepository).findAll();
    }

    /**
     * Method under test: {@link AddOptionServiceImpl#getAllOptionReports()}
     */
    @Test
    void testGetAllOptionReports() {
        // Arrange
        when(optionReportsRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        List<OptionReportsDTO> actualAllOptionReports = addOptionServiceImpl.getAllOptionReports();

        // Assert
        verify(optionReportsRepository).findAll();
        assertTrue(actualAllOptionReports.isEmpty());
    }

    /**
     * Method under test: {@link AddOptionServiceImpl#getAllOptionReports()}
     */
    @Test
    void testGetAllOptionReports2() {
        // Arrange
        OptionReports optionReports = new OptionReports();
        optionReports.setId(1L);
        optionReports.setTypeOptionReports("Type Option Reports");

        ArrayList<OptionReports> optionReportsList = new ArrayList<>();
        optionReportsList.add(optionReports);
        when(optionReportsRepository.findAll()).thenReturn(optionReportsList);

        // Act
        List<OptionReportsDTO> actualAllOptionReports = addOptionServiceImpl.getAllOptionReports();

        // Assert
        verify(optionReportsRepository).findAll();
        assertEquals(1, actualAllOptionReports.size());
        assertEquals("Type Option Reports", actualAllOptionReports.get(0).getTypeOptionReports());
    }

    /**
     * Method under test: {@link AddOptionServiceImpl#getAllOptionReports()}
     */
    @Test
    void testGetAllOptionReports3() {
        // Arrange
        when(optionReportsRepository.findAll()).thenThrow(new ActivityMaxSizeException("An error occurred"));

        // Act and Assert
        assertThrows(ActivityMaxSizeException.class, () -> addOptionServiceImpl.getAllOptionReports());
        verify(optionReportsRepository).findAll();
    }

    /**
     * Method under test: {@link AddOptionServiceImpl#getAllIconList()}
     */
    @Test
    void testGetAllIconList() {
        // Arrange
        when(iconListRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        List<IconListDTO> actualAllIconList = addOptionServiceImpl.getAllIconList();

        // Assert
        verify(iconListRepository).findAll();
        assertTrue(actualAllIconList.isEmpty());
    }

    /**
     * Method under test: {@link AddOptionServiceImpl#getAllIconList()}
     */
    @Test
    void testGetAllIconList2() {
        // Arrange
        IconList iconList = new IconList();
        iconList.setId(1L);
        iconList.setTypeIcon("Type Icon");

        ArrayList<IconList> iconListList = new ArrayList<>();
        iconListList.add(iconList);
        when(iconListRepository.findAll()).thenReturn(iconListList);

        // Act
        List<IconListDTO> actualAllIconList = addOptionServiceImpl.getAllIconList();

        // Assert
        verify(iconListRepository).findAll();
        assertEquals(1, actualAllIconList.size());
        assertEquals("Type Icon", actualAllIconList.get(0).getTypeIcon());
    }

    /**
     * Method under test: {@link AddOptionServiceImpl#getAllIconList()}
     */
    @Test
    void testGetAllIconList3() {
        // Arrange
        when(iconListRepository.findAll()).thenThrow(new ActivityMaxSizeException("An error occurred"));

        // Act and Assert
        assertThrows(ActivityMaxSizeException.class, () -> addOptionServiceImpl.getAllIconList());
        verify(iconListRepository).findAll();
    }

    /**
     * Method under test: {@link AddOptionServiceImpl#getAllAddOption()}
     */
    @Test
    void testGetAllAddOption() {
        // Arrange
        ArrayList<AddOption> addOptionList = new ArrayList<>();
        when(addOptionRepository.findAll()).thenReturn(addOptionList);

        // Act
        List<AddOption> actualAllAddOption = addOptionServiceImpl.getAllAddOption();

        // Assert
        verify(addOptionRepository).findAll();
        assertTrue(actualAllAddOption.isEmpty());
        assertSame(addOptionList, actualAllAddOption);
    }

    /**
     * Method under test: {@link AddOptionServiceImpl#getAllAddOption()}
     */
    @Test
    void testGetAllAddOption2() {
        // Arrange
        when(addOptionRepository.findAll()).thenThrow(new ActivityMaxSizeException("An error occurred"));

        // Act and Assert
        assertThrows(ActivityMaxSizeException.class, () -> addOptionServiceImpl.getAllAddOption());
        verify(addOptionRepository).findAll();
    }

    /**
     * Method under test: {@link AddOptionServiceImpl#addOption(AddOptionDTO)}
     */
    @Test
    void testAddOption() {
        // Arrange
        AddOption addOption = new AddOption();
        addOption.setIcon("Icon");
        addOption.setId(1L);
        addOption.setModule("Module");
        addOption.setOption("Option");
        when(addOptionRepository.save(Mockito.<AddOption>any())).thenReturn(addOption);
        when(addOptionRepository.findAll()).thenReturn(new ArrayList<>());
        AddOptionDTO addOptionDTO = new AddOptionDTO("Icon", "Module", "Option");

        // Act
        AddOptionDTO actualAddOptionResult = addOptionServiceImpl.addOption(addOptionDTO);

        // Assert
        verify(addOptionRepository).save(isA(AddOption.class));
        verify(addOptionRepository).findAll();
        assertTrue(addOptionServiceImpl.getAllAddOption().isEmpty());
        assertEquals(addOptionDTO, actualAddOptionResult);
    }

    /**
     * Method under test: {@link AddOptionServiceImpl#addOption(AddOptionDTO)}
     */
    @Test
    void testAddOptionMaxActivities() {
        AddOptionDTO addOptionDTO = new AddOptionDTO();
        List<AddOption> mockAddOptions = Arrays.asList(
                new AddOption(), new AddOption(), new AddOption(), new AddOption()
        );
        when(addOptionRepository.findAll()).thenReturn(mockAddOptions);

        ActivityMaxSizeException exception = assertThrows(ActivityMaxSizeException.class, () -> {
            addOptionServiceImpl.addOption(addOptionDTO);
        });


        assertEquals(Constant.MAXIMUM_ACTIVITIES_ALLOWED, exception.getError().getMessage());
        assertEquals(Error.Type.MAXIMUM_ACTIVITIES_ALLOWED, exception.getError().getType());
        assertEquals(HttpStatus.BAD_REQUEST, exception.getHttpStatus());    }

    /**
     * Method under test: {@link AddOptionServiceImpl#addOption(AddOptionDTO)}
     */
    @Test
    void testAddOption2() {
        // Arrange
        when(addOptionRepository.findAll()).thenThrow(new ActivityMaxSizeException("An error occurred"));

        // Act and Assert
        assertThrows(ActivityMaxSizeException.class,
                () -> addOptionServiceImpl.addOption(new AddOptionDTO("Icon", "Module", "Option")));
        verify(addOptionRepository).findAll();
    }

    /**
     * Method under test: {@link AddOptionServiceImpl#deleteOption(Long)}
     */
    @Test
    void testDeleteOption() {
        // Arrange
        doNothing().when(addOptionRepository).deleteById(Mockito.<Long>any());

        // Act
        addOptionServiceImpl.deleteOption(1L);

        // Assert that nothing has changed
        verify(addOptionRepository).deleteById(eq(1L));
    }

    /**
     * Method under test: {@link AddOptionServiceImpl#deleteOption(Long)}
     */
    @Test
    void testDeleteOption2() {
        // Arrange
        doThrow(new ActivityMaxSizeException("An error occurred")).when(addOptionRepository)
                .deleteById(Mockito.<Long>any());

        // Act and Assert
        assertThrows(ActivityMaxSizeException.class, () -> addOptionServiceImpl.deleteOption(1L));
        verify(addOptionRepository).deleteById(eq(1L));
    }
}
