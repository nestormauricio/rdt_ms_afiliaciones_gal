package com.gal.afiliaciones.infrastructure.client.generic.policy;

import lombok.Data;

@Data
public class InsertPolicyRequest {
    private String nDocEmp;
    private int codiSuc;
    private long nroPoliza;
    private String vigDesde;
    private String vigHasta;
    private int codiEst;
    private String tipoVin;
    private String tdocEmp;
    private int estaSiarp;
    private String cicloDesde;
    private String cicloHasta;
    private long rowid;
}
