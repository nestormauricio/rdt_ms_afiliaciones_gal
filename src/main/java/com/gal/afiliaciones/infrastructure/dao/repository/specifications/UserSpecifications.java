package com.gal.afiliaciones.infrastructure.dao.repository.specifications;

import com.gal.afiliaciones.domain.model.User;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecifications {
    private UserSpecifications() {
        throw new IllegalStateException("Utility class");
    }

    public static Specification<User> hasDocumentTypeAndNumber(String identificationType, String identification) {
        return (root, query, criteriaBuilder) -> {
            Predicate documentTypePredicate = criteriaBuilder.equal(root.get("identificationType"), identificationType);
            Predicate documentNumberPredicate = criteriaBuilder.equal(root.get("identification"), identification);
            return criteriaBuilder.and(documentTypePredicate, documentNumberPredicate);
        };
    }

    public static Specification<User> byEmail(String email) {
        return (root, query, cb) -> cb.equal(root.get("email"), email);
    }

    public static Specification<User> byPhone1(String phoneNumber) {
        return (root, query, cb) -> cb.equal(root.get("phoneNumber"), phoneNumber);
    }
}
