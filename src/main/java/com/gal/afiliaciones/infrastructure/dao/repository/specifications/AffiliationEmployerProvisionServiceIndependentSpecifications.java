package com.gal.afiliaciones.infrastructure.dao.repository.specifications;

import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import org.springframework.data.jpa.domain.Specification;

public class AffiliationEmployerProvisionServiceIndependentSpecifications {

    private AffiliationEmployerProvisionServiceIndependentSpecifications() {
        throw new IllegalStateException("Utility class");
    }

    public static Specification<Affiliate> byIdentification(String documentNumber) {
        return (root, query, cb) -> cb.equal(root.get("documentNumber"), documentNumber);
    }

    public static Specification<Affiliate> byIdentificationAndType(String documentNumber, String documentType) {
        return (root, query, cb) -> cb.and(
                cb.equal(root.get("documentNumber"), documentNumber),
                cb.equal(root.get("documentType"), documentType)
        );
    }

}
