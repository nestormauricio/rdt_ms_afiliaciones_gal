package com.gal.afiliaciones.infrastructure.dao.repository.specifications;

import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public class AffiliationEmployerProvisionServiceIndependentSpecifications {

    private static final String STAGE_MANAGEMENT = "stageManagement";

    private AffiliationEmployerProvisionServiceIndependentSpecifications() {
        throw new IllegalStateException("Utility class");
    }

    public static Specification<Affiliate> byIdentification(String documentNumber) {
        return (root, query, cb) -> cb.equal(root.get("documentNumber"), documentNumber);
    }


}
