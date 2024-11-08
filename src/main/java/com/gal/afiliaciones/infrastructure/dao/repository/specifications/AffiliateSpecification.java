package com.gal.afiliaciones.infrastructure.dao.repository.specifications;

import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.infrastructure.utils.Constant;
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

    public static Specification<Affiliate> hasAffiliateByUser(String number, String type){
        return (root, query, criteriaBuilder) -> {
            Predicate documentNumberPredicate = criteriaBuilder.equal(root.get("documentNumber"), number);
            Predicate documentTypePredicate = criteriaBuilder.equal(root.get("documentType"), type);
            return criteriaBuilder.and(documentNumberPredicate, documentTypePredicate);
        };
    }

    public static Specification<Affiliate> findByField(String field){
        return (root, query, criteriaBuilder) -> {
            Predicate fieldPredicate = criteriaBuilder.equal(root.get("filedNumber"), field);
            return criteriaBuilder.and(fieldPredicate);
        };
    }

    public static Specification<Affiliate> findByEmployer(String identificationNumber){
        return (root, query, criteriaBuilder) -> {
            Predicate identificationPredicate = criteriaBuilder.equal(root.get("documentNumber"), identificationNumber);
            return criteriaBuilder.and(identificationPredicate);
        };
    }

    public static Specification<Affiliate> findByDependent(String number, String type){
        return (root, query, criteriaBuilder) -> {
            Predicate documentNumberPredicate = criteriaBuilder.equal(root.get("documentNumber"), number);
            Predicate documentTypePredicate = criteriaBuilder.equal(root.get("documentType"), type);
            Predicate dependentPredicate = criteriaBuilder.equal(root.get("affiliationType"), Constant.TYPE_AFFILLATE_DEPENDENT);
            Predicate statusPredicate = criteriaBuilder.equal(root.get("affiliationStatus"), Constant.AFFILIATION_STATUS_ACTIVE);
            return criteriaBuilder.and(documentNumberPredicate, documentTypePredicate, dependentPredicate, statusPredicate);
        };
    }

}
