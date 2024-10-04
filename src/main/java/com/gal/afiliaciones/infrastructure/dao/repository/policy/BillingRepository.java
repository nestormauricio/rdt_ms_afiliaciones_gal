package com.gal.afiliaciones.infrastructure.dao.repository.policy;

import com.gal.afiliaciones.domain.model.Billing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BillingRepository extends JpaRepository<Billing, Long> {

    List<Billing> findByContributorIdNumber(String contributorIdNumber);
    List<Billing> findByPolicyEffectiveDateBetween(LocalDate fromDate, LocalDate toDate);
}
