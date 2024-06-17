package com.gal.afiliaciones.domain.model;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tmp_card")
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String fullNameWorked;
    private String typeDocumentWorker;
    private String numberDocumentWorker;
    private String nameFactory;
    private String nitCompany;
    private LocalDate dateAffiliation;
    private String typeAffiliation;
    private String affiliationStatus;
    private String end_contract_date;
    private String codeQR;
    private String nameARL;
    private String emailARL;
    private String addressARL;
    private String pageWebARL;

}
