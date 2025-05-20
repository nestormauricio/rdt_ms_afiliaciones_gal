package com.gal.afiliaciones.infrastructure.dao.repository.affiliationsview;

import com.gal.afiliaciones.domain.model.AffiliationsView;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.AffiliationsFilterDTO;
import com.gal.afiliaciones.infrastructure.enums.SearchCriteriaAffiliations;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public class AffiliationsViewSpecification {

    public static Specification<AffiliationsView> filter(AffiliationsFilterDTO filter) {
        return (root, query, criteriaBuilder) -> {
            Predicate predicate = criteriaBuilder.conjunction();

            if (filter != null && filter.fieldValue() != null && filter.criteria() != null) {
                String value = "%" + filter.fieldValue() + "%";

                switch (filter.criteria()) {
                    case 1 -> predicate = criteriaBuilder.like(root.get("filedNumber"), value);
                    case 2 -> predicate = criteriaBuilder.like(root.get("numberDocument"), value);
                    case 3 -> predicate = criteriaBuilder.like(root.get("nameOrSocialReason"), value);
                    case 4 -> predicate = criteriaBuilder.like(root.get("affiliationType"), value);
                    case 5 -> predicate = criteriaBuilder.like(root.get("stageManagement"), value);
                    default -> throw new IllegalStateException("Unexpected value: " + filter.criteria());
                }
            }

            return predicate;
        };
    };

}
