package com.gal.afiliaciones.infrastructure.dao.repository.mayoraltydependence.impl;

import com.gal.afiliaciones.domain.model.mayoraltydependence.MayoraltyDependenceBogota;
import com.gal.afiliaciones.infrastructure.dao.repository.mayoraltydependence.MayoraltyDependenceBogotaDao;
import com.gal.afiliaciones.infrastructure.dao.repository.mayoraltydependence.MayoraltyDependenceBogotaRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.MayoraltyDependenceBogotaSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class MayoraltyDependenceBogotaDaoImpl implements MayoraltyDependenceBogotaDao {

    private final MayoraltyDependenceBogotaRepository repository;

    @Override
    public List<MayoraltyDependenceBogota> findDependenciesByNit(String nit, int dv){
        Specification<MayoraltyDependenceBogota> specification = MayoraltyDependenceBogotaSpecification
                .hasNitAndDv(nit, dv);
        return repository.findAll(specification);
    }

    @Override
    public List<MayoraltyDependenceBogota> findAll(){
        return repository.findAll();
    }

}
