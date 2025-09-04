package com.gal.afiliaciones.domain.model.workerdisplacementnotification;

import com.gal.afiliaciones.domain.model.Department;
import com.gal.afiliaciones.domain.model.Municipality;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "worker_displacement_notification")
public class WorkerDisplacementNotification {

    private static final String STATUS_ACTIVE = "ACTIVO";
    private static final String STATUS_INACTIVE = "INACTIVO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "filed_number")
    private String filedNumber;

    // ===== RELATIONSHIPS (No Data Duplication) =====
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "worker_affiliate_id", nullable = false)
    private Affiliate workerAffiliate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employer_affiliate_id", nullable = false)
    private Affiliate employerAffiliate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "displacement_department_id")
    private Department displacementDepartment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "displacement_municipality_id")
    private Municipality displacementMunicipality;

    // ===== DISPLACEMENT-SPECIFIC DATA =====
    
    @Column(name = "displacement_start_date", nullable = false)
    private LocalDate displacementStartDate;

    @Column(name = "displacement_end_date", nullable = false)
    private LocalDate displacementEndDate;

    @Column(name = "displacement_reason", nullable = false, columnDefinition = "TEXT")
    private String displacementReason;

    @Column(name = "status")
    @Builder.Default
    private String status = STATUS_ACTIVE;

    // ===== AUDIT FIELDS =====
    
    @Column(name = "created_date")
    private LocalDateTime createdDate;

    @Column(name = "created_by_user_id")
    private Long createdByUserId;

    @Column(name = "updated_date")
    private LocalDateTime updatedDate;

    @Column(name = "updated_by_user_id")
    private Long updatedByUserId;

    @PrePersist
    protected void onCreate() {
        this.createdDate = LocalDateTime.now();
        if (this.status == null) {
            this.status = STATUS_ACTIVE;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedDate = LocalDateTime.now();
    }

    // ===== BUSINESS METHODS =====

    /**
     * Check if displacement can be edited based on business rules
     * Requirements: Can only edit if end date > current date and status is ACTIVO
     */
    public boolean canBeEdited() {
        return STATUS_ACTIVE.equals(this.status) && 
               this.displacementEndDate != null && 
               this.displacementEndDate.isAfter(LocalDate.now());
    }

    /**
     * Check if displacement can be inactivated
     * Requirements: Can only inactivate if status is ACTIVO
     */
    public boolean canBeInactivated() {
        return STATUS_ACTIVE.equals(this.status);
    }

    /**
     * Inactivate the displacement
     */
    public void inactivate() {
        this.status = STATUS_INACTIVE;
        this.updatedDate = LocalDateTime.now();
    }

    /**
     * Check if displacement should be automatically inactivated
     * Requirements: Auto-inactivate when end date is reached
     */
    public boolean shouldBeAutoInactivated() {
        return STATUS_ACTIVE.equals(this.status) && 
               this.displacementEndDate != null && 
               !this.displacementEndDate.isAfter(LocalDate.now());
    }
}
