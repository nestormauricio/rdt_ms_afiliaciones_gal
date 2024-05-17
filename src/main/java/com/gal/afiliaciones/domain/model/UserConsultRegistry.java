package com.gal.afiliaciones.domain.model;

import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;
import com.gal.afiliaciones.infrastructure.enums.SexEnum;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@NoArgsConstructor
@Data
@Table(name = "tmp_consult_user_registry")
public class UserConsultRegistry {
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
}
