package com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent;

import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface AffiliationDependentRepository extends JpaRepository<AffiliationDependent, Long>,
        JpaSpecificationExecutor<AffiliationDependent> {
    @Query("""
            select a from AffiliationDependent a
            where a.identificationDocumentType = ?1 and a.identificationDocumentNumber = ?2""")
    List<AffiliationDependent> findByIdentificationDocumentTypeAndIdentificationDocumentNumber(String identificationDocumentType, String identificationDocumentNumber);

    @Query("select a from AffiliationDependent a where a.filedNumber = ?1")
    List<AffiliationDependent> findAllByFiledNumber(String filedNumber);

    @Query("select \n" +
            "ad.identificationDocumentType as identification_type, \n" +
            "ad.identificationDocumentNumber as identification_number, \n" +
            "ad.firstName || ' ' || ad.secondName || ' ' || ad.surname || ' ' || ad.secondSurname as complete_name,\n" +
            "initcap(oc.nameOccupation) as occupation, \n" +
            "to_char(ad.coverageDate, 'yyyy-mm-dd') as coverage_date, \n" +
            "case when ad.endDate is null then 'No registra' else to_char(ad.endDate, 'yyyy-mm-dd') end as end_date, \n" +
            "a.affiliationStatus as affiliation_status, \n" +
            "a.filedNumber as filed_number, \n" +
            "a.affiliationType as affiliation_type, \n" +
            "a.affiliationSubType as affiliation_subtype, \n" +
            "'' || a.idAffiliate as idAffiliate \n" +
            "from AffiliationDependent ad \n" +
            "join Affiliate a on ad.filedNumber = a.filedNumber \n" +
            "join Occupation oc on ad.idOccupation = oc.idOccupation \n" +
            "join BondingTypeDependent tvd on ad.idBondingType = tvd.id \n" +
            "where a.nitCompany = :nitCompany \n" +
            "and ((:startCoverageDate is null or (ad.coverageDate >= to_date(:startCoverageDate, 'YYYY-MM-DD'))) " +
            "and (:endCoverageDate is null or (ad.coverageDate <= to_date(:endCoverageDate, 'YYYY-MM-DD')))) \n" +
            "and (:affiliationStatus is null or a.affiliationStatus = :affiliationStatus) \n" +
            "and (:identificationDocumentType is null or ad.identificationDocumentType = :identificationDocumentType) \n" +
            "and (:identificationDocumentNumber is null or ad.identificationDocumentNumber  = :identificationDocumentNumber) \n" +
            "and (:idBondingType is null or tvd.id = :idBondingType)")
    List<Map<String, String>> findWorkersByAllFilters(String nitCompany, String startCoverageDate, String endCoverageDate,
                                                   String affiliationStatus, String identificationDocumentType,
                                                   String identificationDocumentNumber, Long idBondingType);

    @Query("SELECT a.identificationDocumentNumber FROM AffiliationDependent a WHERE a.identificationDocumentNumber IN :ids")
    List<String> findByIdentificationDocumentNumberIn(@Param("ids") List<String> ids);

    @Query("select \n" +
            "ad.identificationDocumentType as identification_type, \n" +
            "ad.identificationDocumentNumber as identification_number, \n" +
            "ad.firstName || ' ' || ad.secondName || ' ' || ad.surname || ' ' || ad.secondSurname as complete_name,\n" +
            "initcap(oc.nameOccupation) as occupation, \n" +
            "to_char(ad.coverageDate, 'yyyy-mm-dd') as coverage_date, \n" +
            "case when ad.endDate is null then 'No registra' else to_char(ad.endDate, 'yyyy-mm-dd') end as end_date, \n" +
            "a.affiliationStatus as affiliation_status, \n" +
            "a.filedNumber as filed_number, \n" +
            "a.affiliationType as affiliation_type, \n" +
            "a.affiliationSubType as affiliation_subtype, \n" +
            "'' || a.idAffiliate as idAffiliate \n" +
            "from AffiliationDependent ad \n" +
            "join Affiliate a on ad.filedNumber = a.filedNumber \n" +
            "join Occupation oc on ad.idOccupation = oc.idOccupation \n" +
            "join BondingTypeDependent tvd on ad.idBondingType = tvd.id \n" +
            "where a.nitCompany = :nitCompany \n" +
            "and (:affiliationStatus is null or a.affiliationStatus = :affiliationStatus) \n" +
            "and (:identificationDocumentType is null or ad.identificationDocumentType = :identificationDocumentType) \n" +
            "and (:identificationDocumentNumber is null or ad.identificationDocumentNumber  = :identificationDocumentNumber) \n" +
            "and (:idBondingType is null or tvd.id = :idBondingType)")
    List<Map<String, String>> findWorkersWithoutDate(String nitCompany, String affiliationStatus,
                                                   String identificationDocumentType, String identificationDocumentNumber,
                                                   Long idBondingType);

    @Query("select a from AffiliationDependent a where a.filedNumber = ?1")
    Optional<AffiliationDependent> findByFiledNumber(String filedNumber);

    @Query("select \n" +
            "ad.identificationDocumentType as identification_type, \n" +
            "ad.identificationDocumentNumber as identification_number, \n" +
            "ad.firstName || ' ' || ad.secondName || ' ' || ad.surname || ' ' || ad.secondSurname as complete_name,\n" +
            "initcap(oc.nameOccupation) as occupation, \n" +
            "to_char(ad.coverageDate, 'yyyy-mm-dd') as coverage_date, \n" +
            "case when ad.endDate is null then 'No registra' else to_char(ad.endDate, 'yyyy-mm-dd') end as end_date, \n" +
            "a.affiliationStatus as affiliation_status, \n" +
            "a.filedNumber as filed_number, \n" +
            "a.affiliationType as affiliation_type, \n" +
            "a.affiliationSubType as affiliation_subtype, \n" +
            "'' || a.idAffiliate as idAffiliate \n" +
            "from AffiliationDependent ad \n" +
            "join Affiliate a on ad.filedNumber = a.filedNumber \n" +
            "join Occupation oc on ad.idOccupation = oc.idOccupation \n" +
            "join BondingTypeDependent tvd on ad.idBondingType = tvd.id \n" +
            "where a.nitCompany = :nitCompany \n" +
            "and (:startCoverageDate is null or (ad.coverageDate >= to_date(:startCoverageDate, 'YYYY-MM-DD'))) \n" +
            "and (:affiliationStatus is null or a.affiliationStatus = :affiliationStatus) \n" +
            "and (:identificationDocumentType is null or ad.identificationDocumentType = :identificationDocumentType) \n" +
            "and (:identificationDocumentNumber is null or ad.identificationDocumentNumber  = :identificationDocumentNumber) \n" +
            "and (:idBondingType is null or tvd.id = :idBondingType)")
    List<Map<String, String>> findWorkersWithStartDate(String nitCompany, String startCoverageDate,
                                                       String affiliationStatus, String identificationDocumentType,
                                                       String identificationDocumentNumber, Long idBondingType);

}
