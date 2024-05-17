package com.gal.afiliaciones.domain.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@NoArgsConstructor
@Data
@Table(name = "registrar_usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tipoDocumento;
    private String numeroDocumento;
    private String primerNombre;
    private String segundoNombre;
    private String primerApellido;
    private String segundoApellido;
    private LocalDateTime fechaNacimiento;
    private Long edad;
    private String sexo;
    private String otroSexo;
    private String nacionalidad;
    private String direccion;
    private Long telefono1;
    private Long telefono2;
    private String correoElectronico;
    private String idKeycloak;
}
