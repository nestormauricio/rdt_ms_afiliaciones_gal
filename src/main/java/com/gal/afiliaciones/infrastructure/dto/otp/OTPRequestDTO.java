package com.gal.afiliaciones.infrastructure.dto.otp;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OTPRequestDTO {

    private String cedula;
    private String otp;
    private String destinatario;
    private String nombre;

}