package com.gal.afiliaciones.infrastructure.dao.repository.economicactivity;

import com.gal.afiliaciones.domain.model.EconomicActivity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EconomicActivityRepository extends JpaRepository<EconomicActivity, Long> {
}
