package com.gal.afiliaciones.infrastructure.dao.repository.mayoraltydependence;

import com.gal.afiliaciones.domain.model.mayoraltydependence.MayoraltyDependenceBogota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


public interface MayoraltyDependenceBogotaRepository extends JpaRepository<MayoraltyDependenceBogota, Long>,
        JpaSpecificationExecutor<MayoraltyDependenceBogota> {
}
