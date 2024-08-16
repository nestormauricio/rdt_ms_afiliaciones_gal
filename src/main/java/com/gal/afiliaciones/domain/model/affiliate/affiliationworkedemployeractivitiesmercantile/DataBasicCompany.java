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

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "data_basic_factory_company")
public class DataBasicCompany {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "type_document_identification")
    private String typeDocumentIdentification;
    @Column(name = "number_identification")
    private String numberIdentification;
    @Column(name = "digit_verification_dv")
    private Long digitVerificationDV;
    @Column(name = "business_name")
    private String businessName;
    @Column(name = "type_person")
    private char typePerson;
    @Column(name = "number_workers")
    private Long numberWorkers;
    @Column(name = "zone_location_employer")
    private char zoneLocationEmployer;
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
    // verifica si la informacion de la direccion de contacto es la misma informacion de la empresa, con el fin de no duplicar la
    @Column(name = "address_contact_same_company")
    private Boolean addressContactSameCompany;


}
