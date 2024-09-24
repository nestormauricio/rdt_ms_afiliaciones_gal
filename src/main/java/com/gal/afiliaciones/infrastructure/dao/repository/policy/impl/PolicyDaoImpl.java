package com.gal.afiliaciones.infrastructure.dao.repository.policy.impl;

import com.gal.afiliaciones.domain.model.Billing;
import com.gal.afiliaciones.domain.model.Policy;
import com.gal.afiliaciones.infrastructure.dao.repository.policy.BillingRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.policy.PolicyDao;
import com.gal.afiliaciones.infrastructure.dao.repository.policy.PolicyRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class PolicyDaoImpl implements PolicyDao {

    private final PolicyRepository policyRepository;
    private final BillingRepository billingRepository;

    private static final String STATUS_ACTIVE = "ACTIVA";

    public boolean validateExistingPolicy(String idType, String idNumber) {
        return policyRepository.existsByIdTypeAndIdNumberAndStatus(idType, idNumber, STATUS_ACTIVE);
    }

    @Override
    @Transactional
    public Policy createPolicy(String idType, String idNumber, LocalDate effectiveDateFrom) {
        if (validateExistingPolicy(idType, idNumber)) {
            deactivateExistingPolicy(idType, idNumber);
        }

        String currentYear = getCurrentYear();

        //Genera el numero de la poliza
        String policyCode = generatePolicyCode("24", "90", currentYear, getNextConsecutive(currentYear));

        Policy policy = new Policy();
        policy.setCode(policyCode);
        policy.setIdType(idType);
        policy.setIdNumber(idNumber);
        policy.setEffectiveDateFrom(effectiveDateFrom);
        policy.setEffectiveDateTo(effectiveDateFrom.plusYears(2));
        policy.setIssueDate(LocalDate.now());
        policy.setStatus(STATUS_ACTIVE);

        policyRepository.save(policy);

        createBillingRecord(policy);

        return policy;
    }

    public String generatePolicyCode(String ramo, String sucursal, String ano, String consecutivo) {
        int remainingLength = 20 - (ramo.length() + sucursal.length() + ano.length());

        String formattedConsecutive = String.format("%0" + remainingLength + "d", Integer.parseInt(consecutivo));

        return ramo + sucursal + ano + formattedConsecutive;
    }

    @Transactional
    public void deactivateExistingPolicy(String idType, String idNumber) {
        List<Policy> activePolicies = policyRepository.findByIdTypeAndIdNumberAndStatus(idType, idNumber, STATUS_ACTIVE);
        for (Policy policy : activePolicies) {
            policy.setStatus("INACTIVA");
            policyRepository.save(policy);
        }
    }

    public String getCurrentYear() {
        // Retornar solo los dos últimos dígitos del año
        return String.valueOf(LocalDate.now().getYear()).substring(2);
    }

    public LocalDate getLastDayOfMonth(LocalDate date) {
        return date.withDayOfMonth(date.lengthOfMonth());
    }

    public String getNextConsecutive(String currentYear) {
        List<Policy> policies = policyRepository.findAll();
        int nextNumber = 1;

        if (policies != null && !policies.isEmpty()) {
            // Filtra las pólizas por el año actual
            policies.removeIf(policy -> !policy.getCode().substring(4, 6).equals(currentYear));

            if (!policies.isEmpty()) {
                // Ordenar las pólizas por código en orden descendente
                policies.sort(Comparator.comparing(Policy::getCode).reversed());

                // Obtener el código de la última póliza del año actual
                String lastCode = policies.get(0).getCode();

                // Extraer el número consecutivo del código (los últimos dígitos)
                String numberStr = lastCode.substring(lastCode.length() - 5);
                int lastNumber = Integer.parseInt(numberStr);

                // Incrementar el número para el próximo consecutivo
                nextNumber = lastNumber + 1;
            }
        }

        return String.valueOf(nextNumber);
    }

    private void createBillingRecord(Policy policy) {
        Billing billing = new Billing();
        billing.setPolicy(policy);
        billing.setBranch("90");
        billing.setInsuranceBranch("ARP");
        billing.setBillingEffectiveDateFrom(policy.getEffectiveDateFrom());
        billing.setBillingEffectiveDateTo(getLastDayOfMonth(policy.getEffectiveDateFrom()));
        billingRepository.save(billing);
    }
}
