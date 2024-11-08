package com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent;

import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AffiliationDependentRepository extends JpaRepository<AffiliationDependent, Long>,
        JpaSpecificationExecutor<AffiliationDependent> {
}
