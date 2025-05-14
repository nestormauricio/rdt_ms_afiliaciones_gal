package com.gal.afiliaciones.infrastructure.dao.repository.specifications;

import com.gal.afiliaciones.domain.model.affiliate.RequestChannel;
import com.gal.afiliaciones.domain.model.novelty.NoveltyStatus;
import com.gal.afiliaciones.domain.model.novelty.PermanentNovelty;
import com.gal.afiliaciones.domain.model.novelty.TypeOfUpdate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class NoveltySpecification {

    private NoveltySpecification() {
        throw new IllegalStateException("Utility class");
    }

    public static Specification<PermanentNovelty> findByIdentificationDocumentType(String identificationDocumentType){
        return (root, query, criteriaBuilder) ->
            identificationDocumentType == null ? null :
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("contributorIdentificationType")),
                            "%" + identificationDocumentType.toLowerCase() + "%");
    }

    public static Specification<PermanentNovelty> findByIdentificationDocumentNumber(String identificationDocumentNumber){
        return (root, query, criteriaBuilder) ->
                identificationDocumentNumber == null ? null :
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("contributorIdentification")),
                                "%" + identificationDocumentNumber.toLowerCase() + "%");
    }

    public static Specification<PermanentNovelty> findByNoveltyType(TypeOfUpdate noveltyType){
        return (root, query, criteriaBuilder) ->
                noveltyType == null ? null : criteriaBuilder.equal(root.get("noveltyType"), noveltyType);
    }

    public static Specification<PermanentNovelty> findByNoveltyStatus(NoveltyStatus noveltyStatus){
        return (root, query, criteriaBuilder) ->
                noveltyStatus == null ? null : criteriaBuilder.equal(root.get("status"), noveltyStatus);
    }

    public static Specification<PermanentNovelty> findByStartDate(LocalDate startDate){
        return (root, query, criteriaBuilder) ->
                startDate == null ? null : criteriaBuilder.greaterThanOrEqualTo(root.get("registryDate"), startDate);
    }

    public static Specification<PermanentNovelty> findByEndDate(LocalDate endDate){
        return (root, query, criteriaBuilder) ->
                endDate == null ? null : criteriaBuilder.lessThanOrEqualTo(root.get("registryDate"), endDate);
    }

    public static Specification<PermanentNovelty> findByRequestChannel(RequestChannel channel){
        return (root, query, criteriaBuilder) ->
                channel == null ? null : criteriaBuilder.equal(root.get("channel"), channel);
    }

}
