package com.gal.afiliaciones.domain.model;

import com.gal.afiliaciones.infrastructure.enums.NationalityEnum;
import com.gal.afiliaciones.infrastructure.enums.SexEnum;
import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@NoArgsConstructor
@Data
@Table(name = "tmp_user_register")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private DocumentTypeEnumExclNI documentType;
    private String documentNumber;
    private String fistName;
    private String secondName;
    private String fistLastName;
    private String secondLastName;
    private LocalDate dateBirth;
    private int age;
    @Enumerated(EnumType.STRING)
    private SexEnum sex;
    private String otherSex;
    @Enumerated(EnumType.STRING)
    private NationalityEnum nationality;
    private String address;
    private Long phone1;
    private Long phone2;
    private String email;
    private String password;
}
