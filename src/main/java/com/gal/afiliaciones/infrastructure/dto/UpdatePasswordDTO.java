package com.gal.afiliaciones.infrastructure.dto;

import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import com.gal.afiliaciones.validate.ValidationPassword;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class UpdatePasswordDTO {

    @NotNull(message = "This field cannot be null")
    private DocumentTypeEnumExclNI documentType;
    @NotBlank(message = Constant.NULL_FIELD)
    private String documentNumber;
    @ValidationPassword
    @NotBlank(message = Constant.NULL_FIELD)
    private String password;
}
