package com.gal.afiliaciones.application.service.employer;

import com.gal.afiliaciones.infrastructure.dto.affiliate.UpdateEmployerDataBasicDTO;

public interface UpdateEmployerService {

    UpdateEmployerDataBasicDTO updateEmployerDataBasic(UpdateEmployerDataBasicDTO dto);
    UpdateEmployerDataBasicDTO searchEmployerDataBasic(String documentType, String documentNumber,
                                                       String affiliationSubType);

}
