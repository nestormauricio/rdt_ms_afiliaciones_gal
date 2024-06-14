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

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "entidad_examen_preocupacional")
public class PreEmploymentExamSite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "nombre")
    private String nameSite;
    @Column(name = "telefono")
    private Long phoneNumber;
    @Column(name = "sitio_web")
    private String webSite;
    @Column(name = "id_departamento")
    private Long idDepartment;
    @Column(name = "id_municipio")
    private Long idMunicipality;
    @Column(name = "latitud")
    private String latitude;
    @Column(name = "longitud")
    private String longitude;
    @Column(name = "direccion")
    private String address;

}
