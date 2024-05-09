package com.gal.afiliaciones.infrastructure.dto;

import com.gal.afiliaciones.infrastructure.utils.Constantes;
import com.gal.afiliaciones.infrastructure.validation.ValidacionesContrasenia;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class RegistrarUsuarioDTO {

    @NotBlank(message = Constantes.CAMPO_NULO)
    private String tipoDocumento;
    @NotBlank(message = Constantes.CAMPO_NULO)
    private String numeroDocumento;
    @NotBlank(message = Constantes.CAMPO_NULO)
    private String primerNombre;
    private String segundoNombre;
    @NotBlank(message = Constantes.CAMPO_NULO)
    private String primerApellido;
    private String segundoApellido;
    private LocalDateTime fechaNacimiento;
    @NotBlank(message = Constantes.CAMPO_NULO)
    @Size(max = 2)
    private String sexo;
    private String otroSexo;
    private String nacionalidad;
    private String direccion;
    private Long telefono1;
    private Long telefono2;
    private String correoElectronico;
    @ValidacionesContrasenia
    private String contrasenia;
}
