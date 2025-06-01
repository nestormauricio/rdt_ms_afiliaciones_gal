package com.gal.afiliaciones.infrastructure.dao.repository.affiliationsview;

import com.gal.afiliaciones.domain.model.AffiliationsView;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.AffiliationsFilterDTO;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public class AffiliationsViewSpecification {

    private static final String STAGE_MANAGEMENT_COMPLETE = "Afiliación completa";
    private static final String STAGE_MANAGEMENT_SUSPEND = "Suspendida";
    private static final String STAGE_MANAGEMENT_LABEL = "stageManagement";

    public static Specification<AffiliationsView> filter(AffiliationsFilterDTO filter) {
        return (root, query, criteriaBuilder) -> {
            Predicate predicate = criteriaBuilder.notEqual(root.get(STAGE_MANAGEMENT_LABEL), STAGE_MANAGEMENT_COMPLETE);
            predicate = criteriaBuilder.and(predicate, criteriaBuilder.notEqual(root.get(STAGE_MANAGEMENT_LABEL), STAGE_MANAGEMENT_SUSPEND));

            if (filter != null && filter.fieldValue() != null && filter.criteria() != null) {
                String value = "%" + filter.fieldValue().toLowerCase() + "%";

                switch (filter.criteria()) {
                    case 1 -> predicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("filedNumber")), value);
                    case 2 -> predicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("numberDocument")), value);
                    case 3 -> predicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("nameOrSocialReason")), value);
                    case 4 -> predicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("affiliationType")), value);
                    case 5 -> predicate = !filter.fieldValue().equals(STAGE_MANAGEMENT_COMPLETE) &&
                            !filter.fieldValue().equals(STAGE_MANAGEMENT_SUSPEND) ? criteriaBuilder.like(criteriaBuilder.lower(root.get(STAGE_MANAGEMENT_LABEL)), value) : predicate;
                    default -> throw new IllegalStateException("Unexpected value: " + filter.criteria());
                }
            }

            return predicate;
        };
    }

}
