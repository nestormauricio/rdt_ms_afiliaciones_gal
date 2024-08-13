package com.gal.afiliaciones.infrastructure.dao.repository.specifications;

import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public class AffiliationEmployerDomesticServiceIndependentSpecifications {

    private static final String STAGE_MANAGEMENT = "stageManagement";
    private static final String AFFILIATION_CANCELLED = "affiliationCancelled";
    private static final String AFFILIATION_ACTIVE = "state";

    private AffiliationEmployerDomesticServiceIndependentSpecifications() {
        throw new IllegalStateException("Utility class");
    }

    public static Specification<Affiliation> hasFindStageManagement(String stageManagement) {
        return (root, query, criteriaBuilder) -> {
            Predicate documentTypePredicate = criteriaBuilder.equal(root.get(STAGE_MANAGEMENT), stageManagement);
            return criteriaBuilder.and(documentTypePredicate);
        };
    }

    public static Specification<Affiliation> hasDocumentTypeNumber(String number, String type){

        return (root, query, criteriaBuilder) -> {
            Predicate documentNumberPredicate = criteriaBuilder.equal(root.get("identificationDocumentNumber"), number);
            Predicate documentTypePredicate = criteriaBuilder.equal(root.get("identificationDocumentType"), type);
            Predicate affiliationCancelledPredicate = criteriaBuilder.equal(root.get(AFFILIATION_CANCELLED), false);
            Predicate affiliationAccept = criteriaBuilder.notEqual(root.get(STAGE_MANAGEMENT), "acceptAffiliation");
            return criteriaBuilder.and(documentNumberPredicate, documentTypePredicate, affiliationCancelledPredicate, affiliationAccept);
        };
    }

    public static Specification<Affiliation> hasFindById(Long id){

        return (root, query, criteriaBuilder) -> {
            Predicate findByIdPredicate = criteriaBuilder.equal(root.get("id"), id);
            Predicate statePredicate = criteriaBuilder.equal(root.get("state"), true);
            Predicate affiliationCancelledPredicate = criteriaBuilder.equal(root.get(AFFILIATION_CANCELLED), false);
            return criteriaBuilder.and(findByIdPredicate, statePredicate, affiliationCancelledPredicate);
        };
    }

    public static Specification<Affiliation> hasFilter(String search){

        return (root, query, criteriaBuilder) -> {
            Predicate fieldPredicate = criteriaBuilder.like(root.get("filedNumber"), "%" + search + "%");
            Predicate dateRequestPredicate = criteriaBuilder.like(root.get("dateRequest"), "%" + search + "%");
            Predicate numberDocumentPredicate = criteriaBuilder.like(root.get("identificationDocumentNumber"), "%" + search + "%");
            Predicate nameOrSocialReasonPredicate = criteriaBuilder.like(root.get("firstName"), "%" + search + "%");
            Predicate typeAffiliationPredicate = criteriaBuilder.like(root.get("typeAffiliation"), "%" + search + "%");
            Predicate stageManagementPredicate = criteriaBuilder.like(root.get(STAGE_MANAGEMENT), "%" + search + "%");
            Predicate searchPredicate = criteriaBuilder
                    .or(fieldPredicate, dateRequestPredicate, numberDocumentPredicate, nameOrSocialReasonPredicate, typeAffiliationPredicate, stageManagementPredicate);

            Predicate statePredicate = criteriaBuilder.equal(root.get("state"), true);
            Predicate affiliationCancelledPredicate = criteriaBuilder.equal(root.get(AFFILIATION_CANCELLED), false);
            Predicate affiliationAccept = criteriaBuilder.notEqual(root.get(STAGE_MANAGEMENT), "acceptAffiliation");


            return criteriaBuilder.and(searchPredicate, statePredicate, affiliationCancelledPredicate, affiliationAccept);
        };
    }



    public static Specification<Affiliation> hasEmployer(String number, String type){

        return (root, query, criteriaBuilder) -> {
            Predicate documentNumberPredicate = criteriaBuilder.equal(root.get("identificationDocumentNumber"), number);
            Predicate documentTypePredicate = criteriaBuilder.equal(root.get("identificationDocumentType"), type);
            Predicate statePredicate = criteriaBuilder.equal(root.get(AFFILIATION_ACTIVE), true);
            return criteriaBuilder.and(documentNumberPredicate, documentTypePredicate);
        };
    }

}
