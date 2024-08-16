package com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "workplace")
public class Workplace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_workplace")
    private String codeWorkplace;
    @Column(name = "code_activity_economic")
    private String codeActivityEconomic;
    @Column(name = "name_activity_economic")
    private String nameActivityEconomic;
    @Column(name = "number_workers")
    private String numberWorkers;
    @Column(name = "class_risk")
    private String classRisk;
    @Column(name = "department")
    private String department;
    @Column(name = "municipality")
    private String municipality;
    @Column(name = "zone_location_workplace")
    private String zoneLocationWorkplace;
    @Column(name = "responsible_workplace")
    private String responsibleWorkplace;
    @Column(name = "type_document_identification")
    private String typeDocumentIdentification;
    @Column(name = "number_document")
    private String numberDocument;
    @Column(name = "email_responsible_workplace")
    private String emailResponsibleWorkplace;
    @Column(name = "nature_employer")
    private Long natureEmployer;
    @Column(name = "type_contributor")
    private Long typeContributor;
    @Column(name = "date_request_affiliation")
    private LocalDate dateRequestAffiliation;
    @Column(name = "date_sffiliated")
    private LocalDate dateAffiliated;
    @Column(name = "date_start_coverage")
    private LocalDate dateStartCoverage;
    @Column(name = "state_affiliation")
    private String stateAffiliation;
    @Column(name = "policy")
    private String policy;
}
