package com.gal.afiliaciones.domain.model.Affiliate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;


import java.time.LocalDate;
@Data
@Entity
public class Affiliate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private String id;

    private String documentType;
    private String documentNumber;
    private String affiliationType;
    private LocalDate affiliationDate;
    private LocalDate coverageStartDate;
    private String affiliationStatus;
    private String risk;
    private LocalDate retirementDate;

    // Getters and setters
}
