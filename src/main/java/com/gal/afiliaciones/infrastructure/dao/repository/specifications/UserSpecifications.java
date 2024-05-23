package com.gal.afiliaciones.infrastructure.dao.repository.specifications;

import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.domain.model.UserConsultRegistry;
import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecifications {
    public static Specification<User> hasDocumentTypeAndNumber(DocumentTypeEnumExclNI documentType, String documentNumber) {
        return (root, query, criteriaBuilder) -> {
            Predicate documentTypePredicate = criteriaBuilder.equal(root.get("documentType"), documentType);
            Predicate documentNumberPredicate = criteriaBuilder.equal(root.get("documentNumber"), documentNumber);
            return criteriaBuilder.and(documentTypePredicate, documentNumberPredicate);
        };
    }

    public static Specification<User> byEmail(String email) {
        return (root, query, cb) -> cb.equal(root.get("email"), email);
    }

    public static Specification<User> byPhone1(Long phone1) {
        return (root, query, cb) -> cb.equal(root.get("phone1"), phone1);
    }
    public static Specification<UserConsultRegistry> byDocumentNumber(String documentNumber) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("documentNumber"), documentNumber);
    }
    public static Specification<User> byDocumentYpeAndDocumentNumber(String documentType, String documentNumber) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("documenType"), documentType);
    }
}
