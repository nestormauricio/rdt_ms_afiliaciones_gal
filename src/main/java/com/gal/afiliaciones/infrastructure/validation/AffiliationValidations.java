package com.gal.afiliaciones.infrastructure.validation;

import com.gal.afiliaciones.config.ex.affiliation.ErrorAffiliationProvisionService;

public class AffiliationValidations {

    private static final String INCORRECT_ARL = "La ARL envíada es incorrecta";
    private static final String ARL_CODE = "14-40";

    public static void validateArl(String arl, boolean is723) {
        if (is723) {
            if (arl != null && arl.equals(ARL_CODE)) {
                throw new ErrorAffiliationProvisionService(INCORRECT_ARL);
            }
        } else {
            if (!arl.equals(ARL_CODE)) {
                throw new ErrorAffiliationProvisionService(INCORRECT_ARL);
            }
        }
    }

}
