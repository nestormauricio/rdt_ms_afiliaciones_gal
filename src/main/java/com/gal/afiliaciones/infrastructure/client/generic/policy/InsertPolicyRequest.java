package com.gal.afiliaciones.infrastructure.client.generic.policy;

import lombok.Data;

@Data
public class InsertPolicyRequest {
    private String nDocEmp;
    private Integer codiSuc;
    private Long nroPoliza;
    private String vigDesde;
    private String vigHasta;
    private Integer codiEst;
    private String tipoVin;
    private String tdocEmp;
    private Integer estaSiarp;
    private String cicloDesde;
    private String cicloHasta;
    private Long rowid;
}
