package com.gal.afiliaciones.infrastructure.dao.repository.Certificate;

import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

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

    List<Affiliate> findAllByAffiliationStatus(String status);

    List<Affiliate> findAllByAffiliationStatusAndFiledNumberIsNotNull(String status);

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

    List<Affiliate> findByNitCompany(String nitCompany);

    @Query(value = "SELECT nextval('consecutive_affiliate_seq')", nativeQuery = true)
    long nextFiledNumberAffiliation();

    @Query(value = "SELECT nextval('consecutive_update_affiliate_seq')", nativeQuery = true)
    long nextFiledNumberUpdateAffiliation();

    @Query(value = "SELECT nextval('consecutive_worker_retirement_seq')", nativeQuery = true)
    long nextFiledNumberRetirement();

    @Query(value = "SELECT nextval('consecutive_form_seq')", nativeQuery = true)
    long nextFiledNumberForm();

    @Query(value = "SELECT nextval('consecutive_certificate_seq')", nativeQuery = true)
    long nextFiledNumberCertificate();

    @Query(value = "SELECT nextval('consecutive_retirement_reason_seq')", nativeQuery = true)
    long nextFiledNumberRetirementReason();

    @Query("""
            SELECT
            a.idAffiliate as idAffiliate ,
            a.affiliationDate as affiliationDate,
            a.documentNumber as documentNumber
            FROM Affiliate a
            WHERE a.filedNumber IS NULL
           """)
    List<AffiliationView> findAllAffiliates();

    @Modifying
    @Transactional
    @Query("""
            UPDATE Affiliate a
            SET a.affiliationCancelled = true
            WHERE a.idAffiliate = :idAffiliate
            """)
    void updateAffiliationCancelled(Long idAffiliate);

    @Query(value = "SELECT nextval('consecutive_novelty_seq')", nativeQuery = true)
    long nextFiledNumberNovelty();
    // Más reciente por fecha
    Optional<Affiliate> findFirstByDocumentTypeAndDocumentNumberOrderByAffiliationDateDesc(
            String documentType, String documentNumber);

    // Mayor filed_number (lexicográfico) ― mismo resultado que el “más nuevo”
    Optional<Affiliate> findFirstByDocumentTypeAndDocumentNumberOrderByFiledNumberDesc(
            String documentType, String documentNumber);
}