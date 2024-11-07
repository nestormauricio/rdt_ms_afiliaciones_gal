package com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent;

import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AffiliationDependentRepository extends JpaRepository<AffiliationDependent, Long> {
}
