package com.gal.afiliaciones.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "facturacion")
public class Billing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "poliza_id")
    private Policy policy;

    @Column(name = "sucursal")
    private String branch;

    @Column(name = "ramo")
    private String insuranceBranch;

    @Column(name = "vigencia_desde_facturacion")
    private LocalDate billingEffectiveDateFrom;

    @Column(name = "vigencia_hasta_facturacion")
    private LocalDate billingEffectiveDateTo;

}
