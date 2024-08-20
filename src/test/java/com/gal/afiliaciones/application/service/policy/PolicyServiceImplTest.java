package com.gal.afiliaciones.application.service.policy;

import com.gal.afiliaciones.domain.model.Billing;
import com.gal.afiliaciones.domain.model.Policy;
import com.gal.afiliaciones.infrastructure.dao.repository.policy.BillingRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.policy.PolicyRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.policy.impl.PolicyDaoImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.any;

@ExtendWith(MockitoExtension.class)
class PolicyServiceImplTest {

    @Mock
    private PolicyRepository policyRepository;

    @Mock
    private BillingRepository billingRepository;

    @InjectMocks
    private PolicyDaoImpl policyDao;

    @Test
    void testCreatePolicy() {
        String idType = "NIT";
        String idNumber = "12345678";
        Policy policy = new Policy();
        policy.setIdType(idType);
        policy.setIdNumber(idNumber);

        when(policyRepository.existsByIdTypeAndIdNumberAndStatus(idType, idNumber, "ACTIVA")).thenReturn(false);
        when(policyRepository.save(any(Policy.class))).thenReturn(policy);

        Policy result = policyDao.createPolicy(idType, idNumber);

        assertNotNull(result);
        verify(policyRepository, times(1)).save(any(Policy.class));
        verify(billingRepository, times(1)).save(any(Billing.class));
    }

    @Test
    void testGeneratePolicyCode() {
        String ramo = "24";
        String identificacion = "12345678";
        String sucursal = "90";
        String ano = "24"; // Suponiendo que estamos en el año 2024
        int consecutivo = 18;

        String policyCode = policyDao.generatePolicyCode(ramo, identificacion, sucursal, ano, consecutivo);

        assertEquals("24123456789024000018", policyCode);
    }

    @Test
    void testDeactivateExistingPolicy() {
        String idType = "NIT";
        String idNumber = "12345678";

        Policy activePolicy = new Policy();
        activePolicy.setStatus("ACTIVA");

        List<Policy> activePolicies = new ArrayList<>();
        activePolicies.add(activePolicy);

        when(policyRepository.findByIdTypeAndIdNumberAndStatus(idType, idNumber, "ACTIVA")).thenReturn(activePolicies);

        policyDao.deactivateExistingPolicy(idType, idNumber);

        assertEquals("INACTIVA", activePolicy.getStatus());
        verify(policyRepository, times(1)).save(activePolicy);
    }

    @Test
    void testGetNextConsecutive() {
        Policy policy1 = new Policy();
        policy1.setCode("24123456789024000018");

        Policy policy2 = new Policy();
        policy2.setCode("24123456789024000019");

        List<Policy> policies = new ArrayList<>();
        policies.add(policy1);
        policies.add(policy2);

        when(policyRepository.findAll()).thenReturn(policies);

        int nextConsecutive = policyDao.getNextConsecutive();

        assertEquals(20, nextConsecutive);
    }

    @Test
    void testGetCurrentYear() {
        String currentYear = policyDao.getCurrentYear();
        assertEquals(String.valueOf(LocalDate.now().getYear()).substring(2, 4), currentYear);
    }
}
