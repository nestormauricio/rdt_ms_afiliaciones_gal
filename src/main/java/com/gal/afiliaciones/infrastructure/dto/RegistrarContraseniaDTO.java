package com.gal.afiliaciones.infrastructure.dto;

import com.gal.afiliaciones.infrastructure.utils.Constantes;
import com.gal.afiliaciones.infrastructure.validation.ValidacionesContrasenia;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RegistrarContraseniaDTO {

    @NotBlank(message = Constantes.CAMPO_NULO)
    private String tipoDocumento;
    @NotBlank(message = Constantes.CAMPO_NULO)
    private String numeroDocumento;
    @ValidacionesContrasenia
    private String contrasenia;
}
