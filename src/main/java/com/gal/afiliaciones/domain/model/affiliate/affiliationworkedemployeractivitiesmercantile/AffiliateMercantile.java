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
@Table(name = "affiliate_mercantile")
public class AffiliateMercantile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "type_document_identification")
    private String typeDocumentIdentification;
    @Column(name = "number_identification")
    private String numberIdentification;
    @Column(name = "digit_verification_dv")
    private Integer digitVerificationDV;
    @Column(name = "business_name")
    private String businessName;
    @Column(name = "type_person")
    private String typePerson;
    @Column(name = "number_workers")
    private Long numberWorkers;
    @Column(name = "zone_location_employer")
    private String zoneLocationEmployer;
    @Column(name = "department")
    private String department;
    @Column(name = "city_municipality")
    private String cityMunicipality;
    @Column(name = "address")
    private String address;
    @Column(name = "phone_one")
    private String phoneOne;
    @Column(name = "phone_two")
    private String phoneTwo;
    @Column(name = "email")
    private String email;
    @Column(name = "affiliation_status")
    private String affiliationStatus;

    @Column(name = "department_contact_company")
    private String departmentContactCompany;
    @Column(name = "city_municipality_contact_company")
    private String cityMunicipalityContactCompany;
    @Column(name = "address_contact_company")
    private String addressContactCompany;
    @Column(name = "phone_one_contact_company")
    private String phoneOneContactCompany;
    @Column(name = "phone_two_contact_company")
    private String phoneTwoContactCompany;
    @Column(name = "email_contact_company")
    private String emailContactCompany;

    @Column(name = "id_user_pre_register")
    private Long idUserPreRegister;
    @Column(name = "afp")
    private String afp;
    @Column(name = "eps")
    private String eps;

    @Column(name = "filed_number")
    private String filedNumber;
    @Column(name = "date_request")
    private String dateRequest = String.valueOf(LocalDate.now());
    @Column(name = "stage_management")
    private String stageManagement;
    @Column(name = "id_folder_alfresco")
    private String idFolderAlfresco;

    @Column(name = "affiliation_cancelled")
    private Boolean affiliationCancelled =  false;
    @Column(name = "status_document")
    private Boolean statusDocument =  false;

    @Column(name = "activity_economic_primary")
    private String activityEconomicPrimary;
    @Column(name = "activity_economic_secondary_One")
    private String activityEconomicSecondaryOne;
    @Column(name = "activity_economic_secondary_two")
    private String activityEconomicSecondaryTwo;
    @Column(name = "activity_economic_secondary_three")
    private String activityEconomicSecondaryThree;
    @Column(name = "activity_economic_secondary_four")
    private String activityEconomicSecondaryFour;


}
