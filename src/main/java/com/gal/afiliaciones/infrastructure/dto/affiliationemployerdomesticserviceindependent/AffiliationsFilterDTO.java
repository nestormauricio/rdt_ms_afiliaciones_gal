package com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record AffiliationsFilterDTO(@NotNull(message = "El campo criteria no puede ser null") Integer criteria, @NotNull(message = "El campo fieldValue no puede ser null") String fieldValue) {
}
