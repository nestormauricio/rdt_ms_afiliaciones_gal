package com.gal.afiliaciones.infrastructure.dao.repository.specifications;

import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public class AffiliationDependentSpecification {

    private AffiliationDependentSpecification() {
        throw new IllegalStateException("Utility class");
    }

    public static Specification<AffiliationDependent> findByFieldNumber(String fieldNumber){
        return (root, query, criteriaBuilder) ->{

            Predicate numberDocumentPredicate = criteriaBuilder.equal(root.get("filedNumber"), fieldNumber);
            return criteriaBuilder.and(numberDocumentPredicate);
        };
    }

}
