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
@Table(name = "main_headquarters")
public class MainHeadquarters {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_headquarters")
    private String codeHeadquarters;
    @Column(name = "name_mainHeadquarters")
    private String nameMainHeadquarters;
    @Column(name = "department")
    private String department;
    @Column(name = "municipality")
    private String municipality;
    @Column(name = "zone_location_headquarters")
    private String zoneLocationHeadquarters;
    @Column(name = "address_mainHeadquarters")
    private String addressMainHeadquarters;
    @Column(name = "phone")
    private String phone;
    @Column(name = "email_headquarters")
    private String emailHeadquarters;
    @Column(name = "responsible_mainHeadquarters")
    private String responsibleMainHeadquarters;
    @Column(name = "type_document_identification")
    private String typeDocumentIdentification;
    @Column(name = "number_document")
    private String numberDocument;
    @Column(name = "email_responsible_headquarters")
    private String emailResponsibleHeadquarters;
}
