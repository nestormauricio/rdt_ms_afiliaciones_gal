package com.gal.afiliaciones.domain.model.Affiliate;

import jakarta.persistence.*;
import lombok.Data;


import java.time.LocalDate;

@Data
@Entity
public class Affiliate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "document_type")
    private String documentType;

    @Column(name = "company")
    private String company;

    @Column(name = "nit_company")
    private String nitCompany;

    @Column(name = "document_number")
    private String documentNumber;

    @Column(name = "affiliation_type")
    private String affiliationType;

    @Column(name = "affiliation_date")
    private LocalDate affiliationDate;

    @Column(name = "coverage_start_date")
    private LocalDate coverageStartDate;

    @Column(name = "affiliation_status")
    private String affiliationStatus;

    private String risk;

    @Column(name = "retirement_date")
    private LocalDate retirementDate;


    // Getters and setters
}
