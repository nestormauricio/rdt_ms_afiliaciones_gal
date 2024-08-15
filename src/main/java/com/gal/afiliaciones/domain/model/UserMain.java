package com.gal.afiliaciones.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "usuario")
public class UserMain {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "primer_nombre")
    private String firstName;

    @Column(name = "segundo_nombre")
    private String secondName;

    @Column(name = "primer_apellido")
    private String surname;

    @Column(name = "segundo_apellido")
    private String secondSurname;

    @Column(name = "razon_social")
    private String companyName;

    @Column(name = "tipo")
    private Long userType;

    @Column(name = "estado")
    private Long status;

    @Column(name = "email")
    private String email;

    @Column(name = "telefono")
    private String phoneNumber;

    @Column(name = "telefono_2")
    private String phoneNumber2;

    @Column(name = "contrasena")
    private String password;

    @Column(name = "pin")
    private String pin;

    @Column(name = "fecha_registro")
    private Timestamp createDate;

    @Column(name = "tipo_documento")
    private String identificationType;

    @Column(name = "numero_identificacion")
    private String identification;

    @Column(name = "dv")
    private Integer verificationDigit;

    @Column(name ="accept_notification")
    private Boolean acceptNotification;

    @Column(name = "imagen_perfil")
    private String profileImage;

    @Column(name = "perfil")
    private String profile;
}
