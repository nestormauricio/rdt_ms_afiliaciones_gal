package com.gal.afiliaciones.infrastructure.dao.repository.specifications;

import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.DataDocumentAffiliate;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public class DataDocumentSpecifications {

    private DataDocumentSpecifications() {
        throw new IllegalStateException("Utility class");
    }

    public static Specification<DataDocumentAffiliate> hasFindByIdAffiliation(Long idAffiliation) {
        return (root, query, criteriaBuilder) -> {
            Predicate idAffiliationPredicate = criteriaBuilder.equal(root.get("idAffiliate"), idAffiliation);
            Predicate stateDocumentPredicate = criteriaBuilder.equal(root.get("state"), true);
            return criteriaBuilder.and(idAffiliationPredicate, stateDocumentPredicate);
        };
    }

    public static Specification<DataDocumentAffiliate> hasFindDocumentReject(Long idAffiliation){
        return (root, query, criteriaBuilder) -> {
            Predicate idAffiliationPredicate = criteriaBuilder.equal(root.get("idAffiliate"), idAffiliation);
            Predicate stateDocumentPredicate = criteriaBuilder.equal(root.get("state"), false);
            return criteriaBuilder.and(idAffiliationPredicate, stateDocumentPredicate);
        };
    }
}
