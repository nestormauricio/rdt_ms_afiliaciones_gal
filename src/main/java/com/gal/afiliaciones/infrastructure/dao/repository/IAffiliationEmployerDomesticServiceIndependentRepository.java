package com.gal.afiliaciones.infrastructure.dao.repository;

import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.FindAllAffiliationAndMercantileView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

public interface IAffiliationEmployerDomesticServiceIndependentRepository extends JpaRepository<Affiliation,Long>, JpaSpecificationExecutor<Affiliation> {

    @Query("SELECT a FROM Affiliation a WHERE a.contractType = :contractType " +
            "AND a.contractStartDate = :contractStartDate " +
            "AND a.contractEndDate = :contractEndDate " +
            "AND a.contractDuration = :contractDuration " +
            "AND a.contractTotalValue = :contractTotalValue " +
            "AND a.contractMonthlyValue = :contractMonthlyValue " +
            "AND a.contractIbcValue = :contractIbcValue")
    Optional<Affiliation> findForIbcCalculation(String contractType,
                                                LocalDate contractStartDate,
                                                LocalDate contractEndDate,
                                                String contractDuration,
                                                BigDecimal contractTotalValue,
                                                BigDecimal contractMonthlyValue,
                                                BigDecimal contractIbcValue);

    Optional<Affiliation> findByFiledNumber(String filedNumber);

    @Query(value = """
            SELECT * FROM (
                SELECT
                    am.id AS id,
                    am.sub_type_affiliation AS typeAffiliation,
                    am.filed_number AS field,
                    am.stage_management AS stageManagement,
                    am.date_request AS dateRequest,
                    am.business_name AS nameOrSocialReason,
                    am.number_identification AS numberDocument,
                    am.affiliation_cancelled AS cancelled,
                    am.date_interview AS dateInterview
                FROM affiliate_mercantile AS am
                INNER JOIN affiliate AS a ON a.filed_number = am.filed_number
                WHERE (:search IS NULL
                        OR LOWER(am.sub_type_affiliation) LIKE LOWER(CONCAT('%', :search, '%'))
                        OR LOWER(am.filed_number) LIKE LOWER(CONCAT('%', :search, '%'))
                        OR LOWER(am.stage_management) LIKE LOWER(CONCAT('%', :search, '%'))
                        OR LOWER(am.business_name) LIKE LOWER(CONCAT('%', :search, '%'))
                        OR LOWER(am.number_identification) LIKE LOWER(CONCAT('%', :search, '%'))
                )
                UNION
                SELECT
                    ad.id AS id,
                    a.affiliation_subtype AS typeAffiliation,
                    ad.filed_number AS field,
                    ad.stage_management AS stageManagement,
                    ad.date_request AS dateRequest,
                    ad.first_name || ' ' || ad.second_name || ' ' || ad.surname || ' ' || ad.second_surname AS nameOrSocialReason,
                    ad.identification_document_number AS numberDocument,
                    a.affiliation_cancelled AS cancelled,
                    NULL AS dateInterview
                FROM affiliation_detail AS ad
                INNER JOIN affiliate AS a ON a.filed_number = ad.filed_number
                WHERE (:search IS NULL
                    OR LOWER(a.affiliation_subtype) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(ad.filed_number) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(ad.stage_management) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(ad.first_name) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(ad.second_name) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(ad.surname) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(ad.second_surname) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(ad.identification_document_number) LIKE LOWER(CONCAT('%', :search, '%'))
                )
            ) AS result
            ORDER BY id
    """, countQuery = """
    SELECT COUNT(*) FROM (
        (
            SELECT am.id
            FROM affiliate_mercantile AS am
            INNER JOIN affiliate AS a ON a.filed_number = am.filed_number
        )
        UNION
        (
            SELECT ad.id
            FROM affiliation_detail AS ad
            INNER JOIN affiliate AS a ON a.filed_number = ad.filed_number
        )
    ) AS count_result
    """, nativeQuery = true)
    Page<FindAllAffiliationAndMercantileView> findAllAffiliationAndMercantile(Pageable pageable, @Param("search") String search);


    @Query("select a from Affiliation a where a.identificationDocumentType = ?1 and a.identificationDocumentNumber = ?2")
    Optional<Affiliation> findByIdentificationDocumentTypeAndIdentificationDocumentNumber(String identificationDocumentType, String identificationDocumentNumber);

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE affiliation_detail as ad
            SET ad.stage_management = :stageManagement
            WHERE ad.identification_document_number  IN(:identificationDocumentNumber)
            """, nativeQuery = true)
    int deactivateExpiredAffiliateDomestic(@Param("identificationDocumentNumber") Set<String> filedNumberMercantile, @Param("stageManagement") String stageManagement);


}
