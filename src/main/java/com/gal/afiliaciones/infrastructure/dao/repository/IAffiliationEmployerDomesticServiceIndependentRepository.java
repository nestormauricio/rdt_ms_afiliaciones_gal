package com.gal.afiliaciones.infrastructure.dao.repository;

import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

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
            "select am.id, am.sub_type_affiliation, am.filed_number, am.stage_management, am.date_request, am.business_name as name, am.number_identification as identification_number, am.affiliation_cancelled, date_interview " +
            "from affiliate_mercantile as am inner join affiliate as a on a.filed_number = am.filed_number " +
            ") UNION (" +
            "select ad.id, a.affiliation_subtype, ad.filed_number, ad.stage_management, ad.date_request, ad.first_name ||' '|| ad.second_name ||' '|| ad.surname ||' '|| ad.second_surname as name, ad.identification_document_number as identification_number, a.affiliation_cancelled, null " +
            "from affiliation_detail AS ad inner join affiliate as a on a.filed_number = ad.filed_number " +
            ")) as result order by id;", nativeQuery = true)
    Page<Object[]> findAllAffiliationAndMercantile(Pageable pageable, @Param("search") String search);

}
