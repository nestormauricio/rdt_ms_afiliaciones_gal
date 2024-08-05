package com.gal.afiliaciones.infrastructure.dao.repository;

import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface IAffiliationEmployerDomesticServiceIndependentRepository extends JpaRepository<Affiliation,Long>, JpaSpecificationExecutor<Affiliation> {
}
