package com.gal.afiliaciones.infrastructure.dto;

import com.gal.afiliaciones.infrastructure.enums.NacionalidadEnum;
import com.gal.afiliaciones.infrastructure.enums.SexoEnum;
import com.gal.afiliaciones.infrastructure.enums.TipoDocumentoEnumExclNI;
import com.gal.afiliaciones.infrastructure.utils.Constantes;
import com.gal.afiliaciones.validate.NumberLength;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;

@Data
@NoArgsConstructor
public class RegistrarUsuarioDTO {

    @NotNull(value = Constantes.CAMPO_NULO)
    private TipoDocumentoEnumExclNI tipoDocumento;
    @NotBlank(message = Constantes.CAMPO_NULO)
    private String numeroDocumento;
    @NotBlank(message = Constantes.CAMPO_NULO)
    private String primerNombre;
    private String segundoNombre;
    @NotBlank(message = Constantes.CAMPO_NULO)
    private String primerApellido;
    private String segundoApellido;
    @NotNull(value = Constantes.CAMPO_NULO)
    private LocalDate fechaNacimiento;
    private int edad;
    @NotNull(value = Constantes.CAMPO_NULO)
    private SexoEnum sexo;
    @Size(max = 50, message = "El campo otro sexo no puede tener más de 50 caracteres.")
    private String otroSexo;
    @NotNull(value = Constantes.CAMPO_NULO)
    private NacionalidadEnum nacionalidad;
    @NotBlank(message = Constantes.CAMPO_NULO)
    @Size(max = 200, message = "La direccion no puede tener más de 200 caracteres.")
    private String direccion;
    @NotNull(value = Constantes.CAMPO_NULO)
    @NumberLength(max = 15, message = "El número de teléfono debe tener un máximo de 15 dígitos.")
    private Long telefono1;
    @NumberLength(max = 15, message = "El número de teléfono debe tener un máximo de 15 dígitos.")
    private Long telefono2;
    @NotBlank(message = Constantes.CAMPO_NULO)
    @Size(max = 100, message = "El correo electronico no puede tener más de 100 caracteres.")
    private String correoElectronico;
}
