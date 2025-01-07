package com.gal.afiliaciones.infrastructure.dao.repository.specifications;

import com.gal.afiliaciones.domain.model.affiliate.WorkCenter;
import org.springframework.data.jpa.domain.Specification;

public class WorkCenterSpecification {

    private WorkCenterSpecification() {
        throw new IllegalStateException("Utility class");
    }

    public static Specification<WorkCenter> findByUserMainAndCode(String code, Long idUser){
        return (root, query, criteriaBuilder) -> criteriaBuilder.and(criteriaBuilder.equal(root.get("code"), code), criteriaBuilder.equal(root.get("workCenterManager").get("id"), idUser));
    }

    public static Specification<WorkCenter> findByUserMain(Long idUser){
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("workCenterManager").get("id"), idUser);
    }
}
