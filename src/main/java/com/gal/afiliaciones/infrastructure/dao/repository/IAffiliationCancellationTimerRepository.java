package com.gal.afiliaciones.infrastructure.dao.repository;

import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.AffiliationCancellationTimer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IAffiliationCancellationTimerRepository extends JpaRepository<AffiliationCancellationTimer, Long> {
}
