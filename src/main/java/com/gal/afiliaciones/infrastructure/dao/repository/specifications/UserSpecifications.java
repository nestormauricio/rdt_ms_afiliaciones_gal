package com.gal.afiliaciones.infrastructure.dao.repository.specifications;

import com.gal.afiliaciones.domain.model.CodeValidCertificate;
import com.gal.afiliaciones.domain.model.User;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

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

    public static Specification<User> byIdentification(String identification) {
        return (root, query, cb) -> cb.equal(root.get("identification"), identification);
    }

    public static Specification<User> byPhone1(String phoneNumber) {
        return (root, query, cb) -> cb.equal(root.get("phoneNumber"), phoneNumber);
    }

    public static Specification<User> usersNotCompletedAffiliation(LocalDateTime timeThreshold) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.and(
                criteriaBuilder.lessThan(root.get("lastAffiliationAttempt"), timeThreshold),
                criteriaBuilder.isFalse(root.get("statusRegister")),
                criteriaBuilder.isFalse(root.get("statusInactive"))
        );
    }

    public static Specification<User> usersInactiveSince(LocalDateTime timeThreshold) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.and(
                criteriaBuilder.lessThan(root.get("statusInactiveSince"), timeThreshold),
                criteriaBuilder.isTrue(root.get("statusInactive"))
        );
    }

    public static Specification<CodeValidCertificate> codeCertificated(String year) {
        return (root, query, criteriaBuilder) -> {
            Predicate yearPredicate = criteriaBuilder.equal(root.get("startSequence"), year);
            return criteriaBuilder.and(yearPredicate);
        };
    }


}
