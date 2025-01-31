package com.gal.afiliaciones.infrastructure.dao.repository.Certificate;

import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AffiliateRepository extends JpaRepository<Affiliate, String> , JpaSpecificationExecutor<Affiliate> {

    List<Affiliate> findAllByDocumentTypeAndDocumentNumber(String documentType, String documentNumber);

    List<Affiliate> findAllByDocumentTypeAndDocumentNumberAndAffiliationStatusAndAffiliationType(
            String documentType,
            String documentNumber,
            String affiliationStatus,
            String affiliationType
    );

    Optional<Affiliate> findByDocumentNumber(String documentNumber);

    Optional<Affiliate> findByIdAffiliateAndDocumentTypeAndDocumentNumberAndAffiliationType(
            Integer idAffiliate, String documentType, String documentNumber, String affiliationType);

    @Query("SELECT a.filedNumber FROM Affiliate a WHERE SUBSTRING(a.filedNumber,0,13) = :prefix " +
            "ORDER BY a.filedNumber DESC LIMIT 1")
    String findLastConsecutive(String prefix);

    List<Affiliate> findAllByAffiliationStatus(String status);

    List<Affiliate> findByUserId(Long idUser);

    Optional<Affiliate> findByIdAffiliate(Long idAffiliate);

    Optional<Affiliate> findByFiledNumber(String filedNumber);

    @Query("select count(a) from Affiliate a where a.nitCompany = ?1")
    long countByNitCompany(String nitCompany);

    @Query("""
            select count(a) from Affiliate a
            where a.nitCompany = ?1 and a.affiliationStatus = ?2 and a.affiliationType = ?3""")
    long countAffiliationEmployees(String nitCompany, String affiliationStatus, String affiliationType);

    @Query("select a from Affiliate a where a.nitCompany = ?1 and a.noveltyType = ?2")
    List<Affiliate> findByNitCompanyAndNoveltyType(String nitCompany, String noveltyType);


}