package com.gal.afiliaciones.infrastructure.dto;

import com.gal.afiliaciones.infrastructure.utils.Constantes;
import com.gal.afiliaciones.infrastructure.validation.ValidationPassword;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Data
@NoArgsConstructor
public class UpdatePasswordDTO {

    @NotBlank(message = Constantes.CAMPO_NULO)
    private String typeDocument;
    @NotBlank(message = Constantes.CAMPO_NULO)
    private String numberDocument;
    @ValidationPassword
    @NotBlank
    private String password;
    private Date dateUpdatePassword;
}
