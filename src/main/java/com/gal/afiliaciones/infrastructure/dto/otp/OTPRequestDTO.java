package com.gal.afiliaciones.infrastructure.dto.otp;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OTPRequestDTO {

    private String cedula;
    private String otp;
    private String destinatario;
    private String nombre;
    private String nameScreen;

}