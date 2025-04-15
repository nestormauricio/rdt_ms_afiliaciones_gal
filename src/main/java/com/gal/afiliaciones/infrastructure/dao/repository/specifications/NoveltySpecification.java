package com.gal.afiliaciones.infrastructure.dao.repository.specifications;

import com.gal.afiliaciones.domain.model.affiliate.RequestChannel;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.novelty.NoveltyStatus;
import com.gal.afiliaciones.domain.model.novelty.PermanentNovelty;
import com.gal.afiliaciones.domain.model.novelty.TypeOfUpdate;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class NoveltySpecification {

    private NoveltySpecification() {
        throw new IllegalStateException("Utility class");
    }

    public static Specification<PermanentNovelty> findNoveltiesByFilter(String documentType, String documentNumber,
                                                                        TypeOfUpdate noveltyType,
                                                                        NoveltyStatus noveltyStatus,
                                                                        LocalDateTime startDate, LocalDateTime endDate,
                                                                        RequestChannel channel){
        return (root, query, criteriaBuilder) -> {

            Predicate documentTypePredicate = criteriaBuilder.equal(root.get("contributorIdentificationType"), documentType);
            Predicate documentNumberPredicate = criteriaBuilder.equal(root.get("contributorIdentification"), documentNumber);
            Predicate noveltyTypePredicate = criteriaBuilder.equal(root.get("noveltyType"), noveltyType);
            Predicate noveltyStatusPredicate = criteriaBuilder.equal(root.get("status"), noveltyStatus);
            Predicate startDatePredicate = criteriaBuilder.greaterThanOrEqualTo(root.get("registryDate"), startDate);
            Predicate endDatePredicate = criteriaBuilder.lessThanOrEqualTo(root.get("registryDate"), endDate);
            Predicate channelPredicate = criteriaBuilder.equal(root.get("channel"), channel);

            return criteriaBuilder.or(documentTypePredicate, documentNumberPredicate, noveltyTypePredicate,
                    noveltyStatusPredicate, startDatePredicate, endDatePredicate, channelPredicate);
        };
    }

}
