package com.gal.afiliaciones.application.service.policy;

import com.gal.afiliaciones.domain.model.Policy;
import com.gal.afiliaciones.infrastructure.dao.repository.policy.PolicyRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.policy.impl.PolicyDaoImpl;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.PolicySpecification;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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

    @InjectMocks
    private PolicyDaoImpl policyDao;

    @Test
    void testCreatePolicy() {
        String idType = "NIT";
        String idNumber = "12345678";
        Long idAffiliate = 1L;
        LocalDate effectiveDateFrom = LocalDate.of(2024, 8, 21);

        Policy policy = new Policy();
        policy.setIdType(idType);
        policy.setIdNumber(idNumber);
        policy.setEffectiveDateFrom(effectiveDateFrom);
        policy.setEffectiveDateTo(effectiveDateFrom.plusYears(2));
        policy.setIssueDate(LocalDate.now());
        policy.setStatus("ACTIVA");
        policy.setIdPolicyType(null);
        policy.setIdAffiliate(idAffiliate);

        Specification<Policy> spc = PolicySpecification.findPolicyByAffiliate(idType, idNumber, "ACTIVA",
                null, idAffiliate);
        Optional<Policy> policyOptional = policyRepository.findOne(spc);
        when(policyOptional.isEmpty()).thenReturn(false);
        when(policyRepository.save(any(Policy.class))).thenReturn(policy);

        Policy result = policyDao.createPolicy(idType, idNumber, effectiveDateFrom, null, idAffiliate);

        assertNotNull(result);
        assertEquals(effectiveDateFrom, result.getEffectiveDateFrom());
        assertEquals(effectiveDateFrom.plusYears(2), result.getEffectiveDateTo());
        verify(policyRepository, times(1)).save(any(Policy.class));
    }

    @Test
    void testGeneratePolicyCode() {
        String ramo = "24";
        String sucursal = "90";
        String ano = "24"; // Suponiendo que estamos en el año 2024
        String consecutivo = "18";

        String policyCode = policyDao.generatePolicyCode(ramo, sucursal, ano, consecutivo);

        assertEquals("24902400000000000018", policyCode);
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

        policyDao.deactivateExistingPolicy(activePolicy);

        assertEquals("INACTIVA", activePolicy.getStatus());
        verify(policyRepository, times(1)).save(activePolicy);
    }

    @Test
    void testGetNextConsecutive() {
        String currentYear = "24"; // Año 2024

        Policy policy1 = new Policy();
        policy1.setCode("24902400000000000018");

        Policy policy2 = new Policy();
        policy2.setCode("24902400000000000019");

        List<Policy> policies = new ArrayList<>();
        policies.add(policy1);
        policies.add(policy2);

        when(policyRepository.findAll()).thenReturn(policies);

        String nextConsecutive = policyDao.getNextConsecutive(currentYear);

        assertEquals("20", nextConsecutive);
    }

    @Test
    void testGetCurrentYear() {
        String currentYear = policyDao.getCurrentYear();
        assertEquals(String.valueOf(LocalDate.now().getYear()).substring(2), currentYear);
    }
}
