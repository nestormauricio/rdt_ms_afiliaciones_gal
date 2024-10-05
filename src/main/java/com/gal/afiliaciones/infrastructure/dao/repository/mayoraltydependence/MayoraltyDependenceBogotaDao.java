package com.gal.afiliaciones.infrastructure.dao.repository.mayoraltydependence;

import com.gal.afiliaciones.domain.model.mayoraltydependence.MayoraltyDependenceBogota;

import java.util.List;

public interface MayoraltyDependenceBogotaDao {

    List<MayoraltyDependenceBogota> findDependenciesByNit(String nit, int dv);
    List<MayoraltyDependenceBogota> findAll();

}
