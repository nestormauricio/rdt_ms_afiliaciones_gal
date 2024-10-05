package com.gal.afiliaciones.infrastructure.dao.repository.specifications;

import com.gal.afiliaciones.domain.model.mayoraltydependence.MayoraltyDependenceBogota;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public class MayoraltyDependenceBogotaSpecification {

    private MayoraltyDependenceBogotaSpecification() {
        throw new IllegalStateException("Utility class");
    }

    public static Specification<MayoraltyDependenceBogota> hasNitAndDv(String nit, int dv) {
        return (root, query, criteriaBuilder) -> {
            Predicate nitPredicate = criteriaBuilder.equal(root.get("nit"), nit);
            Predicate dvPredicate = criteriaBuilder.equal(root.get("dv"), dv);
            return criteriaBuilder.and(nitPredicate, dvPredicate);
        };
    }

}
