package com.gal.afiliaciones.infrastructure.dao.repository.affiliationdetail;

import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dto.employerreport.EmployerReportDTO;
import com.gal.afiliaciones.infrastructure.dto.officialreport.OfficialReportDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AffiliationDetailRepository extends JpaRepository<Affiliation, String> , JpaSpecificationExecutor<Affiliation> {

    @Query(value =
            """
            SELECT
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN CONCAT_WS('-', dep.identification_type, dep.identification_number)
                    ELSE CONCAT_WS('-', ind.identification_document_type, ind.identification_document_number)
                END AS identification,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN CONCAT_WS(' ', dep.first_name, dep.second_name, dep.surname, dep.second_surname)
                    ELSE CONCAT_WS(' ', ind.first_name, ind.second_name, ind.surname, ind.second_surname)
                END AS fullName,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN o.nombre_ocupacion
                    ELSE ind.occupation
                END AS occupation,
                a.affiliation_type AS affiliationType,
                a.affiliation_date AS affiliationDate,
                a.affiliation_status AS affiliationStatus
            FROM affiliate a
            LEFT JOIN affiliation_detail ind
            ON ind.filed_number = a.filed_number
            LEFT JOIN affiliation_dependent dep
            ON dep.filed_number = a.filed_number
            JOIN tmp_ocupaciones o
            ON o.id_ocupacion = dep.id_occupation
            WHERE a.nit_company = :nitCompany
            AND a.affiliation_date BETWEEN CAST(:startDate AS timestamp) AND CAST(:endDate AS timestamp)
            AND a.affiliation_type IN :affiliationTypes
            """, nativeQuery = true)
    Page<EmployerReportDTO> findEmployerReportByWorkers(
            @Param("nitCompany") String nitCompany,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("affiliationTypes") List<String> affiliationTypes,
            Pageable pageable);

    @Query(value =
            """
            SELECT
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN CONCAT_WS('-', dep.identification_type, dep.identification_number)
                    ELSE CONCAT_WS('-', ind.identification_document_type, ind.identification_document_number)
                END AS identification,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN CONCAT_WS(' ', dep.first_name, dep.second_name, dep.surname, dep.second_surname)
                    ELSE CONCAT_WS(' ', ind.first_name, ind.second_name, ind.surname, ind.second_surname)
                END AS fullName,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN o.nombre_ocupacion
                    ELSE ind.occupation
                END AS occupation,
                a.affiliation_type AS affiliationType,
                a.novelty_type AS noveltyType,
                a.affiliation_date AS affiliationDate,
                a.affiliation_status AS affiliationStatus
            FROM affiliate a
            LEFT JOIN affiliation_detail ind
            ON ind.filed_number = a.filed_number
            LEFT JOIN affiliation_dependent dep
            ON dep.filed_number = a.filed_number
            JOIN tmp_ocupaciones o
            ON o.id_ocupacion = dep.id_occupation
            WHERE a.nit_company = :nitCompany
            AND a.affiliation_date BETWEEN CAST(:startDate AS timestamp) AND CAST(:endDate AS timestamp)
            AND a.novelty_type IN :noveltyTypes
            AND a.affiliation_type IN ('Trabajador Dependiente', 'Trabajador Independiente');
            """, nativeQuery = true)
    Page<EmployerReportDTO> findEmployerReportByNovelty(
            @Param("nitCompany") String nitCompany,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("noveltyTypes") List<String> noveltyTypes,
            Pageable pageable);

    @Query(value =
            """
            SELECT
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN CONCAT_WS('-', dep.identification_type, dep.identification_number)
                    ELSE CONCAT_WS('-', ind.identification_document_type, ind.identification_document_number)
                END AS identification,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN CONCAT_WS(' ', dep.first_name, dep.second_name, dep.surname, dep.second_surname)
                    ELSE CONCAT_WS(' ', ind.first_name, ind.second_name, ind.surname, ind.second_surname)
                END AS fullName,
                o.nombre_ocupacion AS occupation,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN '' || dep.age
                    ELSE ind.age
                END AS age,
                a.affiliation_type AS affiliationType,
                a.affiliation_status AS affiliationStatus,
                a.affiliation_date AS affiliationDate,
                d.nombre_departamento AS department,
                m.nombre_municipio AS city
            FROM affiliate a
            LEFT JOIN affiliation_detail ind
            ON ind.filed_number = a.filed_number
            LEFT JOIN affiliation_dependent dep
            ON dep.filed_number = a.filed_number
            JOIN tmp_departamentos d
            ON
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN d.id_departamento = dep.id_department
                    ELSE d.nombre_departamento = ind.department
                END
            JOIN tmp_municipality m
            ON
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN m.id_municipio = dep.id_city_municipality
                    ELSE m.nombre_municipio = ind.municipality_employer
                END
            JOIN tmp_ocupaciones o
            ON
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN o.id_ocupacion = dep.id_occupation
                    ELSE o.nombre_ocupacion = ind.occupation
                END
            WHERE a.nit_company = :nitCompany
            AND a.affiliation_date BETWEEN CAST(:startDate AS timestamp) AND CAST(:endDate AS timestamp)
            AND a.affiliation_type IN :affiliationTypes
            AND (:department IS NULL OR d.id_departamento = :department)
            AND (:city IS NULL OR m.id_municipio = :city)
            AND (:occupation IS NULL OR o.id_ocupacion = :occupation)
            """, nativeQuery = true)
    Page<OfficialReportDTO> findOfficialReportByWorkers(
            @Param("nitCompany") String nitCompany,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("affiliationTypes") List<String> affiliationTypes,
            @Param("department") Integer department,
            @Param("city") Integer city,
            @Param("occupation") Integer occupation,
            Pageable pageable);

    @Query(value =
            """
            SELECT
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN CONCAT_WS('-', dep.identification_type, dep.identification_number)
                    ELSE CONCAT_WS('-', ind.identification_document_type, ind.identification_document_number)
                END AS identification,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN CONCAT_WS(' ', dep.first_name, dep.second_name, dep.surname, dep.second_surname)
                    ELSE CONCAT_WS(' ', ind.first_name, ind.second_name, ind.surname, ind.second_surname)
                END AS fullName,
                COALESCE(ea.class_risk||ea.code_ciiu||ea.additional_code, '') AS economicActivityCode,
                COALESCE(ea.description, '') AS descriptionEconomicActivity,
                a.coverage_start_date AS coverageStartDate,
                CASE
                    WHEN a.novelty_type = 'Afiliación'
                    THEN a.affiliation_date
                    ELSE a.retirement_date
                END AS noveltyDate,
                a.novelty_type AS noveltyType,
                a.affiliation_status AS affiliationStatus,
                d.nombre_departamento AS department,
                m.nombre_municipio AS city
             FROM affiliate a
             LEFT JOIN affiliation_detail ind
             ON ind.filed_number = a.filed_number
             LEFT JOIN affiliation_dependent dep
             ON dep.filed_number = a.filed_number
             JOIN tmp_departamentos d
             ON
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN d.id_departamento = dep.id_department
                    ELSE d.nombre_departamento = ind.department
                END
             JOIN tmp_municipality m
             ON
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN m.id_municipio = dep.id_city_municipality
                    ELSE m.nombre_municipio = ind.municipality_employer
                END
             LEFT JOIN economic_activity ea
             ON
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN ea.class_risk||ea.code_ciiu||ea.additional_code = dep.economic_activity_code
                    ELSE ea.class_risk||ea.code_ciiu||ea.additional_code = ind.code_main_economic_activity
                END
             WHERE a.nit_company = :nitCompany
             AND a.affiliation_date BETWEEN CAST(:startDate AS timestamp) AND CAST(:endDate AS timestamp)
             AND a.novelty_type IN :noveltyTypes
             AND (:department IS NULL OR d.id_departamento = :department)
             AND (:city IS NULL OR m.id_municipio = :city)
             AND (:economicActivity IS NULL OR CAST(ea.class_risk||ea.code_ciiu||ea.additional_code AS INTEGER) = :economicActivity)
             AND a.affiliation_type IN ('Trabajador Dependiente', 'Trabajador Independiente')
            """, nativeQuery = true)
    Page<OfficialReportDTO> findOfficialReportByNovelty(
            @Param("nitCompany") String nitCompany,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("noveltyTypes") List<String> noveltyTypes,
            @Param("department") Integer department,
            @Param("city") Integer city,
            @Param("economicActivity") Integer economicActivity,
            Pageable pageable);

    @Query(value =
            """
            SELECT
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN CONCAT_WS('-', dep.identification_type, dep.identification_number)
                    ELSE CONCAT_WS('-', ind.identification_document_type, ind.identification_document_number)
                END AS identification,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN CONCAT_WS(' ', dep.first_name, dep.second_name, dep.surname, dep.second_surname)
                    ELSE CONCAT_WS(' ', ind.first_name, ind.second_name, ind.surname, ind.second_surname)
                END AS fullName,
                COALESCE(ea.class_risk||ea.code_ciiu||ea.additional_code, '') AS economicActivityCode,
                COALESCE(ea.description, '') AS descriptionEconomicActivity,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN 'Persona Natural'
                    ELSE COALESCE(ind.person_type, '')
                END AS personType,
                a.coverage_start_date AS coverageStartDate,
                a.affiliation_date AS affiliationDate,
                a.affiliation_status AS affiliationStatus,
                d.nombre_departamento AS department,
                m.nombre_municipio AS city
            FROM affiliate a
            LEFT JOIN affiliation_detail ind
            ON ind.filed_number = a.filed_number
            LEFT JOIN affiliation_dependent dep
            ON dep.filed_number = a.filed_number
            JOIN tmp_departamentos d
            ON
            CASE
                WHEN a.affiliation_type = 'Trabajador Dependiente'
                THEN d.id_departamento = dep.id_department
                ELSE d.nombre_departamento = ind.department
            END
            JOIN tmp_municipality m
            ON
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN m.id_municipio = dep.id_city_municipality
                    ELSE m.nombre_municipio = ind.municipality_employer
                END
            LEFT JOIN economic_activity ea
            ON
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN ea.class_risk||ea.code_ciiu||ea.additional_code = dep.economic_activity_code
                    ELSE ea.class_risk||ea.code_ciiu||ea.additional_code = ind.code_main_economic_activity
                END
            WHERE a.nit_company = :nitCompany
            AND a.affiliation_date BETWEEN CAST(:startDate AS timestamp) AND CAST(:endDate AS timestamp)
            AND a.novelty_type IN ('Afiliación', 'Retiro')
            AND (:department IS NULL OR d.id_departamento = :department)
            AND (:city IS NULL OR m.id_municipio = :city)
            AND (:economicActivity IS NULL OR CAST(ea.class_risk||ea.code_ciiu||ea.additional_code AS INTEGER) = :economicActivity)
            AND a.affiliation_type IN ('Trabajador Dependiente', 'Trabajador Independiente')
            """, nativeQuery = true)
    Page<OfficialReportDTO> findOfficialReportByEmployer(
            @Param("nitCompany") String nitCompany,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("department") Integer department,
            @Param("city") Integer city,
            @Param("economicActivity") Integer economicActivity,
            Pageable pageable);
}