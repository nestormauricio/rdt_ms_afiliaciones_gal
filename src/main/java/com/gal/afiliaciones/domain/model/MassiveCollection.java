package com.gal.afiliaciones.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "recaudo")
public class MassiveCollection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private UserMain user;

    @Column(name = "tipo_recaudo")
    private String collectionType;

    @Column(name = "numero_registro")
    private Long recordNumber;

    @Column(name = "tipo_registro")
    private String recordType;

    @Column(name = "numero_secuencial_planilla")
    private Long sequentialPayrollNumber;

    @Column(name = "codigo_operador")
    private String operatorCode;

    @Column(name = "nombre_razon_social_aportante")
    private String contributorNameOrCompany;

    @Column(name = "tipo_documento_aportante")
    private String contributorDocumentType;

    @Column(name = "numero_identificacion_aportante")
    private String contributorIdentificationNumber;

    @Column(name = "digito_verificacion_aportante")
    private Long contributorVerificationDigit;

    @Column(name = "tipo_persona")
    private String personType;

    @Column(name = "tipo_aportante")
    private String contributorType;

    @Column(name = "codigo_arl")
    private String arlCode;

    @Column(name = "tipo_planilla")
    private String payrollType;

    @Column(name = "numero_planilla_asociada")
    private Long associatedPayrollNumber;

    @Column(name = "numero_total_de_planillas_reportadas")
    private BigDecimal totalNumberPayrollsReported;

    @Column(name = "numero_de_planillas_pagadas")
    private BigDecimal numberPayrollsPaid;

    @Column(name = "total_cotizacion_obligatoria")
    private BigDecimal totalMandatoryContribution;

    @Column(name = "numero_identificacion_cotizante")
    private String numberIdentificationContributor;

    @Column(name = "primer_nombre_cotizante")
    private String firstNameContributor;

    @Column(name = "segundo_nombre_cotizante")
    private String lastNameContributor;

    @Column(name = "primer_apellido_cotizante")
    private String firsSurnameContributor;

    @Column(name = "segundo_apellido_cotizante")
    private String secondSurnameContributor;

    @OneToOne
    @JoinColumn(name = "id_carga_masiva_recaudo")
    private MassLoadCollection massLoadCollection;

    /************ Relación para la conciliación ************/
    @Column(name = "numero_planilla")
    private Long payrollNumber;

    @Column(name = "fecha_pago")
    private LocalDateTime paymentDate;

    @Column(name = "periodo_pago")
    private String paymentPeriod;

    @Column(name = "valor_cotizacion")
    private BigDecimal paymentValue;
}