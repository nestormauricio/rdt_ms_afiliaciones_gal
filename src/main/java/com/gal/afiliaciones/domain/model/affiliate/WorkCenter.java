package com.gal.afiliaciones.domain.model.affiliate;

import com.gal.afiliaciones.domain.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor

@Table(name = "work_center")
public class WorkCenter {

    @Id
    private String workCenterCode;

    @Column(nullable = false)
    private String economicActivityCode;

    @Column(nullable = false)
    private String economicActivityName;

    @Column(nullable = false)
    private int totalWorkers;

    @Column(nullable = false)
    private String riskClass;

    @Column(nullable = false)
    private String department;

    @Column(nullable = false)
    private String municipality;

    @Column(nullable = false)
    private String locationZone;

    @ManyToOne
    @JoinColumn(name = "work_center_manager", referencedColumnName = "id")
    private User workCenterManager;

    @Column(nullable = false)
    private String idDocumentType;

    @Column(nullable = false)
    private String idDocumentNumber;

    private String managerEmail;

    private String employerNature;

    private String contributorType;

    private Date affiliationRequestDate;

    private Date affiliationDate;

    private Date coverageStartDate;

    private String affiliationStatus;

    // Getters and setters, equals and hashCode
}