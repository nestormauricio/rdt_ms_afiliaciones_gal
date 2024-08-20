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

    public boolean validateExistingPolicy(String idType, String idNumber) {
        return policyRepository.existsByIdTypeAndIdNumberAndStatus(idType, idNumber, "ACTIVA");
    }

    @Override
    @Transactional
    public Policy createPolicy(String idType, String idNumber) {
        if (validateExistingPolicy(idType, idNumber)) {
            deactivateExistingPolicy(idType, idNumber);
        }

        String policyCode = generatePolicyCode("24", idNumber, "90", getCurrentYear(), getNextConsecutive());
        Policy policy = new Policy();
        policy.setCode(policyCode);
        policy.setIdType(idType);
        policy.setIdNumber(idNumber);
        policy.setEffectiveDateFrom(getStartCoverageDate());
        policy.setEffectiveDateTo(getStartCoverageDate().plusYears(2));
        policy.setIssueDate(LocalDate.now());
        policy.setStatus("ACTIVA");
        policy.setBranch("90");
        policy.setInsuranceBranch("ARP");
        policyRepository.save(policy);

        createBillingRecord(policy);

        return policy;
    }

    public String generatePolicyCode(String ramo, String identificacion, String sucursal, String ano, int consecutivo) {
        int remainingLength = 20 - (ramo.length() + identificacion.length() + sucursal.length() + ano.length());

        String formattedConsecutive = String.format("%0" + remainingLength + "d", consecutivo);

        return ramo + identificacion + sucursal + ano + formattedConsecutive;
    }

    @Transactional
    public void deactivateExistingPolicy(String idType, String idNumber) {
        List<Policy> activePolicies = policyRepository.findByIdTypeAndIdNumberAndStatus(idType, idNumber, "ACTIVA");
        for (Policy policy : activePolicies) {
            policy.setStatus("INACTIVA");
            policyRepository.save(policy);
        }
    }

    public String getCurrentYear() {
        // Retornar solo los dos últimos dígitos del año
        return String.valueOf(LocalDate.now().getYear()).substring(2);
    }

    public LocalDate getStartCoverageDate() {
        return LocalDate.now().plusDays(1);
    }

    public LocalDate getLastDayOfMonth(LocalDate date) {
        return date.withDayOfMonth(date.lengthOfMonth());
    }

    public int getNextConsecutive() {
        List<Policy> policies = policyRepository.findAll();
        int nextNumber = 1;

        if (policies != null && !policies.isEmpty()) {
            // Ordenar las pólizas por código en orden descendente
            policies.sort(Comparator.comparing(Policy::getCode).reversed());

            // Obtener el código de la última póliza
            String lastCode = policies.get(0).getCode();

            // Extraer el número consecutivo del código (los últimos dígitos)
            String numberStr = lastCode.substring(lastCode.length() - 5);
            int lastNumber = Integer.parseInt(numberStr);

            // Incrementar el número para el próximo consecutivo
            nextNumber = lastNumber + 1;
        }

        return nextNumber;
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
