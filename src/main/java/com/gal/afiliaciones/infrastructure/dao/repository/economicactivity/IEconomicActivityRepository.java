package com.gal.afiliaciones.infrastructure.dao.repository.economicactivity;

import com.gal.afiliaciones.domain.model.EconomicActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface IEconomicActivityRepository extends JpaRepository<EconomicActivity, Long>, JpaSpecificationExecutor<EconomicActivity> {
}
