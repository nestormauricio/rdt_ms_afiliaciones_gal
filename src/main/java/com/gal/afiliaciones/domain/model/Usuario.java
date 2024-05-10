package com.gal.afiliaciones.domain.model;

import com.gal.afiliaciones.infrastructure.enums.NacionalidadEnum;
import com.gal.afiliaciones.infrastructure.enums.SexoEnum;
import com.gal.afiliaciones.infrastructure.enums.TipoDocumentoEnumExclNI;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@NoArgsConstructor
@Data
@Table(name = "registrar_usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private TipoDocumentoEnumExclNI tipoDocumento;
    private String numeroDocumento;
    private String primerNombre;
    private String segundoNombre;
    private String primerApellido;
    private String segundoApellido;
    private LocalDate fechaNacimiento;
    private int edad;
    @Enumerated(EnumType.STRING)
    private SexoEnum sexo;
    private String otroSexo;
    @Enumerated(EnumType.STRING)
    private NacionalidadEnum nacionalidad;
    private String direccion;
    private Long telefono1;
    private Long telefono2;
    private String correoElectronico;
    private String contrasenia;


}
