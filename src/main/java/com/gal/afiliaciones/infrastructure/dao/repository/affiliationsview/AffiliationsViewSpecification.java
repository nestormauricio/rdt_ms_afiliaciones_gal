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

            if (filter != null) {
                if (filter.criteria().equals(SearchCriteriaAffiliations.RADICADO.getId())) {
                    predicate = criteriaBuilder.and(criteriaBuilder.like(root.get("filedNumber"), "%" + filter.fieldValue() + "%"));
                }

                if (filter.criteria().equals(SearchCriteriaAffiliations.NUMERO_DOCUMENTO.getId())) {
                    predicate = criteriaBuilder.and(criteriaBuilder.like(root.get("numberDocument"), "%" + filter.fieldValue() + "%"));
                }

                if (filter.criteria().equals(SearchCriteriaAffiliations.RAZON_SOCIAL.getId())) {
                    predicate = criteriaBuilder.and(criteriaBuilder.like(root.get("nameOrSocialReason"), "%" + filter.fieldValue() + "%"));
                }

                if (filter.criteria().equals(SearchCriteriaAffiliations.TIPO_AFILIACION.getId())) {
                    predicate = criteriaBuilder.and(criteriaBuilder.like(root.get("affiliationType"), "%" + filter.fieldValue() + "%"));
                }

                if (filter.criteria().equals(SearchCriteriaAffiliations.ETAPA_GESTION.getId())) {
                    predicate = criteriaBuilder.and(criteriaBuilder.like(root.get("stageManagement"), "%" + filter.fieldValue() + "%"));
                }
            }

            return predicate;
        };
    };

}
