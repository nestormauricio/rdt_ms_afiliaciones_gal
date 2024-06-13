package com.gal.afiliaciones.domain.model.Affiliate;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

import java.time.LocalDate;
@Data
@Entity
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;
    private String affiliateId;
    private String documentType;
    private String documentNumber;
    private String city;
    private LocalDate issueDate;
    private String validationCode;
    private String registrationNumber;

}
