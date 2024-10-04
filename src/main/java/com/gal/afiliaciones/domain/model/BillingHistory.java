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
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "historial_facturacion")
public class BillingHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relación con la entidad Policy (Póliza)
    @Column(name = "poliza_id")
    private Long policy;

    // Sucursal relacionada
    @Column(name = "sucursal")
    private String branch;

    // Ramo de seguros
    @Column(name = "ramo")
    private String insuranceBranch;

    // Fecha de vigencia desde la facturación
    @Column(name = "vigencia_desde_facturacion")
    private LocalDate billingEffectiveDateFrom;

    // Fecha de vigencia hasta la facturación
    @Column(name = "vigencia_hasta_facturacion")
    private LocalDate billingEffectiveDateTo;

    // Tipo de identificación del aportante
    @Column(name = "tipo_identificacion_aportante")
    private String contributorType;

    // Número de identificación del aportante
    @Column(name = "numero_identificacion_aportante")
    private String contributorId;

    // Salario del cotizante
    @Column(name = "salario")
    private BigDecimal salary;

    // Tarifa de riesgo para la facturación
    @Column(name = "tarifa_riesgo")
    private BigDecimal riskRate;

    // Número de días de facturación
    @Column(name = "dias_facturacion")
    private Integer billingDays;

    // Valor de la facturación calculada
    @Column(name = "valor_facturacion")
    private BigDecimal billingAmount;

    // Fecha en la que se movió esta factura al historial
    @Column(name = "fecha_movido_historial")
    private LocalDate movedToHistoryDate;
}