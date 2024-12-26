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
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN o.nombre_ocupacion
                    ELSE ind.occupation
                END AS occupation,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN '' || dep.age
                    ELSE ind.age
                END AS age,
                a.affiliation_type AS affiliationType,
                a.affiliation_status AS affiliationStatus,
                a.affiliation_date AS affiliationDate,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN d.nombre_departamento
                    ELSE ind.department
                END AS department,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN m.nombre_municipio
                    ELSE ind.municipality_employer
                END AS city	
            FROM affiliate a
            LEFT JOIN affiliation_detail ind
            ON ind.filed_number = a.filed_number
            LEFT JOIN affiliation_dependent dep
            ON dep.filed_number = a.filed_number
            JOIN tmp_ocupaciones o
            ON o.id_ocupacion = dep.id_occupation
            JOIN tmp_departamentos d
            ON d.id_departamento = dep.id_department
            JOIN tmp_municipality m
            ON m.id_municipio = dep.id_city_municipality
            WHERE a.nit_company = :nitCompany
            AND a.affiliation_date BETWEEN CAST(:startDate AS timestamp) AND CAST(:endDate AS timestamp)
            AND a.affiliation_type IN :affiliationTypes
            AND
                (CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN ''||dep.id_department
                    ELSE ind.department
                END) LIKE %:department%
            AND
                (CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN ''||dep.id_city_municipality
                    ELSE ind.municipality_employer
                END) LIKE %:city%
            AND
                (CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN o.nombre_ocupacion
                    ELSE ind.occupation
                END) LIKE %:occupation%
            """, nativeQuery = true)
    Page<OfficialReportDTO> findOfficialReportByWorkers(
            @Param("nitCompany") String nitCompany,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("affiliationTypes") List<String> affiliationTypes,
            @Param("department") String department,
            @Param("city") String city,
            @Param("occupation") String occupation,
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
                    THEN COALESCE(dep.economic_activity_code, '')
                    ELSE COALESCE(ind.code_main_economic_activity, '')
                END AS economicActivityCode,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN COALESCE((SELECT description FROM public.economic_activity where class_risk||code_ciiu||additional_code = dep.economic_activity_code), '')
                    ELSE COALESCE((SELECT description FROM public.economic_activity where class_risk||code_ciiu||additional_code = ind.code_main_economic_activity), '')
                END AS descriptionEconomicActivity,
                a.coverage_start_date AS coverageStartDate,
                CASE
                    WHEN a.novelty_type = 'Afiliación'
                    THEN a.affiliation_date
                    ELSE a.retirement_date
                END AS noveltyDate,
                a.novelty_type AS noveltyType,
                a.affiliation_status AS affiliationStatus,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN d.nombre_departamento
                    ELSE ind.department
                END AS department,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN m.nombre_municipio
                    ELSE ind.municipality_employer
                END AS city
            FROM affiliate a
            LEFT JOIN affiliation_detail ind
            ON ind.filed_number = a.filed_number
            LEFT JOIN affiliation_dependent dep
            ON dep.filed_number = a.filed_number
            JOIN tmp_departamentos d
            ON d.id_departamento = dep.id_department
            JOIN tmp_municipality m
            ON m.id_municipio = dep.id_city_municipality
            WHERE a.nit_company = :nitCompany
            AND a.affiliation_date BETWEEN CAST(:startDate AS timestamp) AND CAST(:endDate AS timestamp)
            AND a.novelty_type IN :noveltyTypes
            AND
                (CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN ''||dep.id_department
                    ELSE ind.department
                END) LIKE %:department%
            AND
                (CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN ''||dep.id_city_municipality
                    ELSE ind.municipality_employer
                END) LIKE %:city%
            AND
                (CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN COALESCE(dep.economic_activity_code, '')
                    ELSE COALESCE(ind.code_main_economic_activity, '')
                END) LIKE %:economicActivity%
            AND a.affiliation_type IN ('Trabajador Dependiente', 'Trabajador Independiente');
            """, nativeQuery = true)
    Page<OfficialReportDTO> findOfficialReportByNovelty(
            @Param("nitCompany") String nitCompany,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("noveltyTypes") List<String> noveltyTypes,
            @Param("department") String department,
            @Param("city") String city,
            @Param("economicActivity") String economicActivity,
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
                    THEN COALESCE(dep.economic_activity_code, '')
                    ELSE COALESCE(ind.code_main_economic_activity, '')
                END AS economicActivityCode,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN COALESCE((SELECT description FROM public.economic_activity where class_risk||code_ciiu||additional_code = dep.economic_activity_code), '')
                    ELSE COALESCE((SELECT description FROM public.economic_activity where class_risk||code_ciiu||additional_code = ind.code_main_economic_activity), '')
                END AS descriptionEconomicActivity,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN 'Persona Natural'
                    ELSE COALESCE(ind.person_type, '')
                END AS personType,
                a.coverage_start_date AS coverageStartDate,
                a.affiliation_date AS affiliationDate,
                a.affiliation_status AS affiliationStatus,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN d.nombre_departamento
                    ELSE ind.department
                END AS department,
                CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN m.nombre_municipio
                    ELSE ind.municipality_employer
                END AS city
            FROM affiliate a
            LEFT JOIN affiliation_detail ind
            ON ind.filed_number = a.filed_number
            LEFT JOIN affiliation_dependent dep
            ON dep.filed_number = a.filed_number
            JOIN tmp_departamentos d
            ON d.id_departamento = dep.id_department
            JOIN tmp_municipality m
            ON m.id_municipio = dep.id_city_municipality
            WHERE a.nit_company = :nitCompany
            AND a.affiliation_date BETWEEN CAST(:startDate AS timestamp) AND CAST(:endDate AS timestamp)
            AND a.novelty_type IN ('Afiliación', 'Retiro')
            AND
                (CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN ''||dep.id_department
                    ELSE ind.department
                END) LIKE %:department%
            AND
                (CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN ''||dep.id_city_municipality
                    ELSE ind.municipality_employer
                END) LIKE %:city%
            AND
                (CASE
                    WHEN a.affiliation_type = 'Trabajador Dependiente'
                    THEN COALESCE(dep.economic_activity_code, '')
                    ELSE COALESCE(ind.code_main_economic_activity, '')
                END) LIKE %:economicActivity%
            AND a.affiliation_type IN ('Trabajador Dependiente', 'Trabajador Independiente');
            """, nativeQuery = true)
    Page<OfficialReportDTO> findOfficialReportByEmployer(
            @Param("nitCompany") String nitCompany,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("department") String department,
            @Param("city") String city,
            @Param("economicActivity") String economicActivity,
            Pageable pageable);
}