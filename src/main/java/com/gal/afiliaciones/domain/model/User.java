package com.gal.afiliaciones.domain.model;

import com.gal.afiliaciones.infrastructure.enums.NationalityEnum;
import com.gal.afiliaciones.infrastructure.enums.SexEnum;
import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;

@Entity
@NoArgsConstructor
@Data
@Table(name = "tmp_user_register")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "identification_type")
    private String identificationType;
    @Column(name = "identification")
    private String identification;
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
    private int age;
    @Enumerated(EnumType.STRING)
    @Column(name = "sex")
    private SexEnum sex;
    @Column(name = "other_sex")
    private String otherSex;
    @Enumerated(EnumType.STRING)
    @Column(name = "nationality")
    private NationalityEnum nationality;
    @Column(name = "address")
    private String address;
    @Column(name = "phoneNumber")
    private String phoneNumber;
    @Column(name = "phone2")
    private Long phone2;
    @Column(name = "email")
    private String email;

}
