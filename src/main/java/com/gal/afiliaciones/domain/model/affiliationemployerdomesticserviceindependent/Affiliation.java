package com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent;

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
@Table(name = "affiliation_employer_domestic_service_independent")
public class Affiliation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "affiliation_type")
    private String affiliationType;

    @Column(name = "is_hiring_domestic_service")
    private Boolean isHiringDomesticService;

    @Column(name = "num_domestic_service")
    private int numDomesticService;

    @Column(name = "is_hiring_nurse")
    private Boolean isHiringNurse;

    @Column(name = "num_nurse")
    private int numNurse;

    @Column(name = "is_hiring_butler")
    private Boolean isHiringButler;

    @Column(name = "num_butler")
    private int numButler;

    @Column(name = "is_hiring_driver")
    private Boolean isHiringDriver;

    @Column(name = "num_driver")
    private int numDriver;

    @Column(name = "is_rural_zone_employer")
    private Boolean isRuralZoneEmployer;

    @Column(name = "department_employer")
    private String departmentEmployer;

    @Column(name = "municipality_employer")
    private String municipalityEmployer;

    @Column(name = "address_employer")
    private String addressEmployer;

    @Column(name = "phone_1")
    private String phone1;

    @Column(name = "phone_2")
    private String phone2;

    @Column(name = "email")
    private String email;

    @Column(name = "identification_document_type")
    private String identificationDocumentType;

    @Column(name = "identification_document_number")
    private String identificationDocumentNumber;

    @Column(name = "person_type")
    private String personType;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "middle_name")
    private String middleName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "second_last_name")
    private String secondLastName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "age")
    private String age;

    @Column(name = "gender")
    private String gender;

    @Column(name = "nationality")
    private String nationality;

    @Column(name = "health_promoting_entity")
    private String healthPromotingEntity;

    @Column(name = "pension_fund_administrator")
    private String pensionFundAdministrator;

    @Column(name = "department")
    private String department;

    @Column(name = "city_municipality")
    private String cityMunicipality;

    @Column(name = "address")
    private String address;

    @Column(name = "secondary_phone_1")
    private String secondaryPhone1;

    @Column(name = "secondary_phone_2")
    private String secondaryPhone2;

    @Column(name = "secondary_email")
    private String secondaryEmail;

    @Column(name = "filed_number")
    private String filedNumber;

    @Column(name = "date_request")
    private String dateRequest;

    @Column(name = "type_affiliation")
    private String typeAffiliation;

    @Column(name = "stage_management")
    private String stageManagement;

    @Column(name = "state")
    private Boolean state;

    @Column(name = "affiliation_cancelled")
    private Boolean affiliationCancelled;

    @Column(name = "id_folder_alfresco")
    private String idFolderAlfresco;


}
