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

    @Query(value = "select * from (" +
            "(" +
            "select am.id as id, am.sub_type_affiliation as typeAffiliation, am.filed_number as field, am.stage_management as stageManagement, am.date_request as dateRequest, am.business_name as nameOrSocialReason, am.number_identification as numberDocument, am.affiliation_cancelled as cancelled, am.date_interview as  dateInterview " +
            "from affiliate_mercantile as am inner join affiliate as a on a.filed_number = am.filed_number " +
            "where(:search is null or am.sub_type_affiliation like %:search% or am.filed_number like %:search% or am.stage_management like %:search% or am.date_request like %:search% or am.business_name like %:search% or am.number_identification like %:search% or to_char(am.date_interview, 'YYYY-MM-DD HH24:MI:SS') like %:search% )" +
            ") UNION (" +
            "select ad.id as id, a.affiliation_subtype as typeAffiliation, ad.filed_number as field, ad.stage_management as stageManagement, ad.date_request as dateRequest, ad.first_name ||' '|| ad.second_name ||' '|| ad.surname ||' '|| ad.second_surname as nameOrSocialReason, ad.identification_document_number as numberDocument, a.affiliation_cancelled as cancelled, null as dateInterview " +
            "from affiliation_detail AS ad inner join affiliate as a on a.filed_number = ad.filed_number " +
            "where(:search is null or  a.affiliation_subtype like %:search% or ad.filed_number like %:search% or ad.stage_management like %:search% or ad.date_request like %:search% or ad.first_name  like %:search% or ad.second_name  like %:search% or ad.surname  like %:search% or ad.second_surname  like %:search% or ad.identification_document_number  like %:search% )" +
            ")) as result order by id;", nativeQuery = true)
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
