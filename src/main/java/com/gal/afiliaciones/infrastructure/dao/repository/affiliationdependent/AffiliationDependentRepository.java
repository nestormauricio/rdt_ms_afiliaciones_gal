package com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent;

import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface AffiliationDependentRepository extends JpaRepository<AffiliationDependent, Long>,
        JpaSpecificationExecutor<AffiliationDependent> {

    @Query(value = "select \n" +
            "ad.identification_type, \n" +
            "ad.identification_number, \n" +
            "ad.first_name || ' ' || ad.second_name || ' ' || ad.surname || ' ' || ad.second_surname as complete_name,\n" +
            "initcap(oc.nombre_ocupacion) as occupation, \n" +
            "to_char(ad.coverage_date, 'yyyy-mm-dd') as coverage_date, \n" +
            "case \n" +
            "\twhen ad.end_date is null then 'No registra' \n" +
            "\telse to_char(ad.end_date, 'yyyy-mm-dd')\n" +
            "end as end_date, \n" +
            "a.affiliation_status, \n" +
            "a.filed_number, \n" +
            "a.affiliation_subtype \n" +
            "from affiliation_dependent ad \n" +
            "join affiliate a on ad.filed_number = a.filed_number \n" +
            "join tmp_ocupaciones oc on ad.id_occupation = oc.id_ocupacion \n" +
            "join tipo_vinculacion_dependiente tvd on ad.id_bonding_type = tvd.id \n" +
            "where a.nit_company = :identificationNumberEmployer and a.affiliation_type = 'Trabajador Dependiente' \n" +
            "and (ad.coverage_date is null or ad.coverage_date = :startDate) \n" +
            "and (ad.end_date is null or ad.end_date = :endDate) \n" +
            "and (a.affiliation_status is null or a.affiliation_status = :status) \n" +
            "and (ad.identification_type is null or ad.identification_type = :identificationType) \n" +
            "and (ad.identification_number is null or ad.identification_number  = :identificationNumber) \n" +
            "and (tvd.id is null or tvd.id = :idBondingType)", nativeQuery = true)
    List<Map<String, String>> findWorkersByFilters(String identificationNumberEmployer, LocalDate startDate,
                                                   LocalDate endDate, String status, String identificationType,
                                                   String identificationNumber, Long idBondingType);

}
