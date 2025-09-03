package com.gal.afiliaciones.infrastructure.dao.repository.workerdisplacementnotification;

import com.gal.afiliaciones.domain.model.workerdisplacementnotification.WorkerDisplacementNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface WorkerDisplacementNotificationRepository extends 
        JpaRepository<WorkerDisplacementNotification, Long>, 
        JpaSpecificationExecutor<WorkerDisplacementNotification> {

    /**
     * Find all displacements for a specific worker and employer combination
     * Used for the displacement grid display
     */
    @Query("""
            SELECT wdn FROM WorkerDisplacementNotification wdn
            JOIN FETCH wdn.workerAffiliate wa
            JOIN FETCH wdn.employerAffiliate ea
            LEFT JOIN FETCH wdn.displacementDepartment dd
            LEFT JOIN FETCH wdn.displacementMunicipality dm
            WHERE wa.documentType = :workerDocType 
            AND wa.documentNumber = :workerDocNumber
            AND ea.nitCompany = :employerNit
            ORDER BY wdn.displacementStartDate DESC
            """)
    List<WorkerDisplacementNotification> findByWorkerAndEmployer(
            @Param("workerDocType") String workerDocType,
            @Param("workerDocNumber") String workerDocNumber,
            @Param("employerNit") String employerNit);

    /**
     * Find active displacements for a specific worker and employer
     * Used for validation to prevent overlapping dates
     */
    @Query("""
            SELECT wdn FROM WorkerDisplacementNotification wdn
            JOIN wdn.workerAffiliate wa
            JOIN wdn.employerAffiliate ea
            WHERE wa.documentType = :workerDocType 
            AND wa.documentNumber = :workerDocNumber
            AND ea.nitCompany = :employerNit
            AND wdn.status = 'ACTIVO'
            ORDER BY wdn.displacementStartDate DESC
            """)
    List<WorkerDisplacementNotification> findActiveByWorkerAndEmployer(
            @Param("workerDocType") String workerDocType,
            @Param("workerDocNumber") String workerDocNumber,
            @Param("employerNit") String employerNit);

    /**
     * Check for overlapping displacements
     * Used for validation when creating/updating displacements
     */
    @Query("""
            SELECT wdn FROM WorkerDisplacementNotification wdn
            JOIN wdn.workerAffiliate wa
            JOIN wdn.employerAffiliate ea
            WHERE wa.documentType = :workerDocType 
            AND wa.documentNumber = :workerDocNumber
            AND ea.nitCompany = :employerNit
            AND wdn.status = 'ACTIVO'
            AND (:id IS NULL OR wdn.id != :id)
            AND (
                (wdn.displacementStartDate <= :endDate AND wdn.displacementEndDate >= :startDate)
            )
            """)
    List<WorkerDisplacementNotification> findOverlappingDisplacements(
            @Param("workerDocType") String workerDocType,
            @Param("workerDocNumber") String workerDocNumber,
            @Param("employerNit") String employerNit,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("id") Long excludeId);

    @Query("""
            SELECT CASE WHEN COUNT(wdn) > 0 THEN true ELSE false END
            FROM WorkerDisplacementNotification wdn
            JOIN wdn.workerAffiliate wa
            JOIN wdn.employerAffiliate ea
            WHERE wa.documentType = :workerDocType
              AND wa.documentNumber = :workerDocNumber
              AND ea.nitCompany = :employerNit
              AND wdn.status = 'ACTIVO'
              AND (:id IS NULL OR wdn.id != :id)
              AND (
                   wdn.displacementStartDate <= :endDate AND
                   (wdn.displacementEndDate IS NULL OR wdn.displacementEndDate >= :startDate)
              )
            """)
    boolean existsOverlapping(
            @Param("workerDocType") String workerDocType,
            @Param("workerDocNumber") String workerDocNumber,
            @Param("employerNit") String employerNit,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("id") Long excludeId);

    /**
     * Find displacement by filed number (radicado)
     */
    Optional<WorkerDisplacementNotification> findByFiledNumber(String filedNumber);

    /**
     * Find displacements that should be auto-inactivated
     * Used for scheduled job to auto-inactivate expired displacements
     */
    @Query("""
            SELECT wdn FROM WorkerDisplacementNotification wdn
            WHERE wdn.status = 'ACTIVO'
            AND wdn.displacementEndDate < :currentDate
            """)
    List<WorkerDisplacementNotification> findDisplacementsToAutoInactivate(
            @Param("currentDate") LocalDate currentDate);

    /**
     * Count active displacements for a worker-employer combination
     * Used for validation
     */
    @Query("""
            SELECT COUNT(wdn) FROM WorkerDisplacementNotification wdn
            JOIN wdn.workerAffiliate wa
            JOIN wdn.employerAffiliate ea
            WHERE wa.documentType = :workerDocType 
            AND wa.documentNumber = :workerDocNumber
            AND ea.nitCompany = :employerNit
            AND wdn.status = 'ACTIVO'
            """)
    long countActiveByWorkerAndEmployer(
            @Param("workerDocType") String workerDocType,
            @Param("workerDocNumber") String workerDocNumber,
            @Param("employerNit") String employerNit);

    /**
     * Find displacements by worker affiliate ID
     * Used for internal queries
     */
    List<WorkerDisplacementNotification> findByWorkerAffiliateIdAffiliate(Long workerAffiliateId);

    /**
     * Find displacements by employer affiliate ID
     * Used for internal queries
     */
    List<WorkerDisplacementNotification> findByEmployerAffiliateIdAffiliate(Long employerAffiliateId);

    /**
     * Find all displacements for a specific employer by NIT
     * Used for getting all displacements for an employer
     */
    @Query("""
            SELECT wdn FROM WorkerDisplacementNotification wdn
            JOIN FETCH wdn.workerAffiliate wa
            JOIN FETCH wdn.employerAffiliate ea
            LEFT JOIN FETCH wdn.displacementDepartment dd
            LEFT JOIN FETCH wdn.displacementMunicipality dm
            WHERE ea.nitCompany = :employerNit
            ORDER BY wdn.displacementStartDate DESC
            """)
    List<WorkerDisplacementNotification> findByEmployerNit(@Param("employerNit") String employerNit);

    /**
     * Find displacements within date range
     * Used for reporting
     */
    @Query("""
            SELECT wdn FROM WorkerDisplacementNotification wdn
            WHERE wdn.displacementStartDate >= :startDate
            AND wdn.displacementEndDate <= :endDate
            ORDER BY wdn.displacementStartDate DESC
            """)
    List<WorkerDisplacementNotification> findByDateRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
