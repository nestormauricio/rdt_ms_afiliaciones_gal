package com.gal.afiliaciones.infrastructure.dao.repository.economicactivity;

import com.gal.afiliaciones.domain.model.EconomicActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IEconomicActivityRepository extends JpaRepository<EconomicActivity, Long>, JpaSpecificationExecutor<EconomicActivity> {

    @Query("SELECT ea FROM EconomicActivity ea WHERE ea.id IN :ids")
    List<EconomicActivity> findEconomicActivities(@Param("ids") List<Long> ids);

}
