package com.gal.afiliaciones.application.service.billing.impl;
import com.gal.afiliaciones.application.service.billing.BillingService;
import com.gal.afiliaciones.domain.model.Billing;
import com.gal.afiliaciones.domain.model.BillingHistory;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.billing.BillingHistoryRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.policy.BillingRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.policy.PolicyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class BillingServiceImpl implements BillingService {

    @Autowired
    private BillingRepository billingRepository;

    @Autowired
    private BillingHistoryRepository billingHistoryRepository;

    @Autowired
    private AffiliateRepository affiliationRepository;
    @Autowired
    PolicyRepository policyRepository;
    /**
     * Generar la facturación mensual moviendo las facturas actuales al historial
     * y generando nuevas facturas basadas en las afiliaciones activas.
     */
    @Override
    @Transactional
    public void generateBilling() {
        // Obtener el último día del mes anterior
        LocalDate lastDayOfPreviousMonth = LocalDate.now().minusMonths(1).withDayOfMonth(LocalDate.now().minusMonths(1).lengthOfMonth());

        // Mover facturas actuales al historial antes de reemplazarlas
        moveCurrentBillsToHistory();

        // Consultar las afiliaciones activas hasta el último día del mes anterior
        List<Affiliate> activeAffiliations = affiliationRepository.findActiveAffiliations(lastDayOfPreviousMonth);

        // Generar nueva facturación para cada afiliación activa
        for (Affiliate affiliation : activeAffiliations) {
            Billing billing = generateBill(affiliation);
            billingRepository.save(billing);
        }
    }

    /**
     * Mover las facturas actuales a la tabla de historial de facturación
     * antes de eliminarlas de la tabla actual.
     */
    private void moveCurrentBillsToHistory() {
        List<Billing> currentBills = billingRepository.findAll();

        for (Billing currentBill : currentBills) {
            BillingHistory billingHistory = BillingHistory.builder()
                    .policy(currentBill.getPolicy().getId())
                    .branch(currentBill.getBranch())
                    .insuranceBranch(currentBill.getInsuranceBranch())
                    .billingEffectiveDateFrom(currentBill.getBillingEffectiveDateFrom())
                    .billingEffectiveDateTo(currentBill.getBillingEffectiveDateTo())
                    .contributorType(currentBill.getContributorType())
                    .contributorId(currentBill.getContributorId())
                    .salary(currentBill.getSalary())
                    .riskRate(currentBill.getRiskRate())
                    .billingDays(currentBill.getBillingDays())
                    .billingAmount(currentBill.getBillingAmount())
                    .movedToHistoryDate(LocalDate.now()) // Registrar la fecha de movimiento al historial
                    .build();

            // Guardar en el historial de facturación
            billingHistoryRepository.save(billingHistory);
        }

        // Después de moverlas al historial, eliminar las facturas actuales
        billingRepository.deleteAll();
    }

    /**
     * Generar una nueva factura a partir de una afiliación activa.
     *
     * @param affiliation La afiliación activa para generar la factura.
     * @return La nueva factura generada.
     */
    private Billing generateBill(Affiliate affiliation) {
        // Lógica de negocio para generar la factura basada en la afiliación activa
        return Billing.builder()
                .policy(policyRepository.findById(affiliation.getIdPolicy()).get())
                .branch("90")
                .insuranceBranch("ARP")
                .billingEffectiveDateFrom(affiliation.getCoverageStartDate())
                .billingEffectiveDateTo(affiliation.getRetirementDate())
                .contributorType(affiliation.ge)
                .contributorId(affiliation.getEmployer().getContributorId())
                .salary(affiliation.getSalary())
                .riskRate(affiliation.getRiskRate())
                .billingDays(30) // Facturación por 30 días
                .billingAmount(calculateBillingAmount(affiliation.getSalary(), affiliation.getRiskRate()))
                .build();
    }

    /**
     * Calcular el valor de la facturación basado en el salario y la tarifa de riesgo.
     *
     * @param salary  El salario del afiliado.
     * @param riskRate La tarifa de riesgo aplicada.
     * @return El valor final de la facturación calculada.
     */
    private BigDecimal calculateBillingAmount(BigDecimal salary, BigDecimal riskRate) {
        // Multiplicar el salario por la tarifa de riesgo y dividir por 100
        return salary.multiply(riskRate).divide(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP);
    }

    // Método privado para ajustar el salario
    private BigDecimal ajustarSalario(BigDecimal salary) {
        BigDecimal salarioMinimo = obtenerSalarioMinimoVigente();
        BigDecimal salarioMaximo = salarioMinimo.multiply(new BigDecimal(25));

        if (salary.compareTo(salarioMinimo) < 0) {
            return salarioMinimo;
        } else if (salary.compareTo(salarioMaximo) > 0) {
            return salarioMaximo;
        } else {
            return salary;
        }
    }

    // Método privado para limpiar los ceros a la izquierda en el número de identificación
    private String limpiarNumeroIdentificacion(String numero) {
        return numero.replaceFirst("^0+(?!$)", "");
    }

    // Método privado para obtener el salario mínimo vigente
    private BigDecimal obtenerSalarioMinimoVigente() {
        return new BigDecimal("1000000"); // Ejemplo de salario mínimo
    }

    // Implementación del método para obtener todas las facturas
    @Override
    public List<Billing> getAllBills() {
        return billingRepository.findAll();
    }

    // Implementación del método para obtener facturas por identificación del aportante
    @Override
    public List<Billing> getBillsByContributor(String contributorIdNumber) {
        return billingRepository.findByContributorIdNumber(contributorIdNumber);
    }

    // Implementación del método para obtener facturas por rango de fechas
    @Override
    public List<Billing> getBillsByDates(LocalDate fromDate, LocalDate toDate) {
        return billingRepository.findByPolicyEffectiveDateBetween(fromDate, toDate);
    }

    // Implementación del método para obtener una factura por su ID
    @Override
    public Billing getBillById(Long id) {
        Optional<Billing> bill = billingRepository.findById(id);
        return bill.orElse(null);
    }
}