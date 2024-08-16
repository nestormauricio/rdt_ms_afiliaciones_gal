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
@Table(name = "data_legal_representative")
public class DataLegalRepresentative {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "type_document_identification")
    private String typeDocumentIdentification;
    @Column(name = "number_document_identification")
    private String numberDocumentIdentification;
    @Column(name = "type_person")
    private char typePerson;
    @Column(name = "first_name")
    private String firstName;
    @Column(name = "second_name")
    private String secondName;
    @Column(name = "surname")
    private String surname;
    @Column(name = "second_surname")
    private String secondSurname;
    @Column(name = "date_birth")
    private LocalDate dateBirth;
    @Column(name = "age")
    private Long age;
    @Column(name = "sex")
    private String sex;
    @Column(name = "nacionality")
    private String nacionality;
    @Column(name = "eps")
    private String eps;
    @Column(name = "afp")
    private String afp;
    @Column(name = "phone_one")
    private String phoneOne;
    @Column(name = "phone_two")
    private String phoneTwo;
    @Column(name = "email")
    private String email;
}
