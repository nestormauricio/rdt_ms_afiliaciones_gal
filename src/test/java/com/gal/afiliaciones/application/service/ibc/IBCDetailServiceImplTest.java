package com.gal.afiliaciones.application.service.ibc;

import com.gal.afiliaciones.application.service.ibc.impl.IBCDetailServiceImpl;
import com.gal.afiliaciones.domain.model.ibc.IBCDetail;
import com.gal.afiliaciones.infrastructure.dao.repository.ibc.IBCDetailDAO;
import com.gal.afiliaciones.infrastructure.dto.ibc.IBCDetailDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class IBCDetailServiceImplTest {

    @Mock
    private IBCDetailDAO ibcDetailDAO;

    @InjectMocks
    private IBCDetailServiceImpl ibcDetailService;

    private static final BigDecimal MINIMUM_WAGE_2024 = new BigDecimal("1300000");
    private static final BigDecimal MAXIMUM_WAGE = MINIMUM_WAGE_2024.multiply(new BigDecimal("25"));

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCalculateAndSaveIBCTaxista() {
        IBCDetailDTO dto = createIBCDetailDTO("Taxista", new BigDecimal("5000000"));
        IBCDetail ibcDetail = createIBCDetailEntity(dto);

        when(ibcDetailDAO.createOrUpdateIBCDetail(any(IBCDetail.class))).thenReturn(ibcDetail);

        IBCDetailDTO result = ibcDetailService.calculateAndSaveIBC(dto);

        assertEquals(dto.getMonthlyContractValue().multiply(new BigDecimal("0.40")), result.getIbcValue());
        assertEquals(dto.getContractType(), result.getContractType());

        verify(ibcDetailDAO).createOrUpdateIBCDetail(any(IBCDetail.class));
    }

    @Test
    void testCalculateAndSaveIBCServiceContract() {
        IBCDetailDTO dto = createIBCDetailDTO("Contrato prestación de servicios", new BigDecimal("3000000"));
        IBCDetail ibcDetail = createIBCDetailEntity(dto);

        // Configura el mock del DAO para devolver la entidad simulada
        when(ibcDetailDAO.createOrUpdateIBCDetail(any(IBCDetail.class))).thenReturn(ibcDetail);

        IBCDetailDTO result = ibcDetailService.calculateAndSaveIBC(dto);

        // Calcula el valor esperado de IBC
        BigDecimal expectedIbcValue = dto.getMonthlyContractValue().multiply(new BigDecimal("0.40"));
        if (expectedIbcValue.compareTo(MINIMUM_WAGE_2024) < 0) {
            expectedIbcValue = MINIMUM_WAGE_2024;
        } else if (expectedIbcValue.compareTo(MAXIMUM_WAGE) > 0) {
            expectedIbcValue = MAXIMUM_WAGE;
        }

        // Asegúrate de que el resultado coincida con el valor esperado
        assertEquals(expectedIbcValue, result.getIbcValue());
        assertEquals(dto.getContractType(), result.getContractType());

        // Verifica que el DAO fue llamado correctamente
        verify(ibcDetailDAO).createOrUpdateIBCDetail(any(IBCDetail.class));
    }


    @Test
    void testCalculateAndSaveIBCVoluntario() {
        IBCDetailDTO dto = createIBCDetailDTO("Voluntario", new BigDecimal("3000000"));
        IBCDetail ibcDetail = createIBCDetailEntity(dto);
        ibcDetail.setIbcValue(null);

        when(ibcDetailDAO.createOrUpdateIBCDetail(any(IBCDetail.class))).thenReturn(ibcDetail);

        IBCDetailDTO result = ibcDetailService.calculateAndSaveIBC(dto);

        assertEquals(null, result.getIbcValue());
        assertEquals(dto.getContractType(), result.getContractType());

        verify(ibcDetailDAO).createOrUpdateIBCDetail(any(IBCDetail.class));
    }

    @Test
    void testCalculateAndSaveIBCConsejalEdil() {
        IBCDetailDTO dto = createIBCDetailDTO("Consejal/Edil", new BigDecimal("3000000"));
        IBCDetail ibcDetail = createIBCDetailEntity(dto);

        when(ibcDetailDAO.createOrUpdateIBCDetail(any(IBCDetail.class))).thenReturn(ibcDetail);

        IBCDetailDTO result = ibcDetailService.calculateAndSaveIBC(dto);

        BigDecimal expectedIbcValue = dto.getMonthlyContractValue().multiply(new BigDecimal("0.40"));
        if (expectedIbcValue.compareTo(MINIMUM_WAGE_2024) < 0) {
            expectedIbcValue = MINIMUM_WAGE_2024;
        } else if (expectedIbcValue.compareTo(MAXIMUM_WAGE) > 0) {
            expectedIbcValue = MAXIMUM_WAGE;
        }

        assertEquals(expectedIbcValue, result.getIbcValue());
        assertEquals(dto.getContractType(), result.getContractType());

        verify(ibcDetailDAO).createOrUpdateIBCDetail(any(IBCDetail.class));
    }

    private IBCDetailDTO createIBCDetailDTO(String contractType, BigDecimal monthlyContractValue) {
        return IBCDetailDTO.builder()
                .contractType(contractType)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusDays(30))
                .contractDuration("30 days")
                .totalContractValue(new BigDecimal("100000000"))
                .monthlyContractValue(monthlyContractValue)
                .ibcValue(BigDecimal.ZERO)
                .build();
    }

    private IBCDetail createIBCDetailEntity(IBCDetailDTO dto) {
        return IBCDetail.builder()
                .contractType(dto.getContractType())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .contractDuration(dto.getContractDuration())
                .totalContractValue(dto.getTotalContractValue())
                .monthlyContractValue(dto.getMonthlyContractValue())
                .ibcValue(dto.getIbcValue())
                .build();
    }

}
