package com.gal.afiliaciones.infrastructure.dao.repository.specifications;

import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public class AffiliateMercantileSpecification {

    private AffiliateMercantileSpecification() {
        throw new IllegalStateException("Utility class");
    }

    public static Specification<AffiliateMercantile> findByNumberAndTypeDocument(String numberDocument, String typeDocument){
        return (root, query, criteriaBuilder) ->{

            Predicate numberDocumentPredicate = criteriaBuilder.equal(root.get("typeDocumentIdentification"), numberDocument);
            Predicate typeDocumentPredicate = criteriaBuilder.equal(root.get("numberIdentification"), typeDocument);

            return criteriaBuilder.and(numberDocumentPredicate, typeDocumentPredicate);
        };
    }

    public static Specification<AffiliateMercantile> findByFieldNumber(String fieldNumber){
        return (root, query, criteriaBuilder) ->{

            Predicate numberDocumentPredicate = criteriaBuilder.equal(root.get("filedNumber"), fieldNumber);
            return criteriaBuilder.and(numberDocumentPredicate);
        };
    }

}
