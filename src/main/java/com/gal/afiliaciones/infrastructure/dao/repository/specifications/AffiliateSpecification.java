package com.gal.afiliaciones.infrastructure.dao.repository.specifications;

import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;


public class AffiliateSpecification {

    private AffiliateSpecification() {
        throw new IllegalStateException("Utility class");
    }

    public static Specification<Affiliate> hasIdTypeAffiliate(Long idTypeAffiliate){

        return (root, query, criteriaBuilder) -> {

            Predicate idTypeAffiliatePredicate = criteriaBuilder.equal(root.get("idTypeAffiliate"), idTypeAffiliate);
            return criteriaBuilder.and(idTypeAffiliatePredicate);

        };
    }
}
