package com.gal.afiliaciones.infrastructure.dto.certificate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Set;

@Data
@NoArgsConstructor
public class CertificateAfiliationDTO {

    private Set<Certificado> certificated;

    @Data
    @AllArgsConstructor
    public static class Certificado{

        private String empleador;
        private Date fechaVinculacion;
        private Date fechaDevinculacion;
        private String stateAfiliation;


        public static Certificado object(String empleador, Date fechaVinculacion, Date fechaDevinculacion, String stateAffiliated){
            return new Certificado(empleador, fechaVinculacion, fechaDevinculacion, stateAffiliated);
        }
    }

}
