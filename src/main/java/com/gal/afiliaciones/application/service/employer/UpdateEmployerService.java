package com.gal.afiliaciones.application.service.employer;

import com.gal.afiliaciones.infrastructure.dto.employer.RequestUpdateDataBasicDTO;
import com.gal.afiliaciones.infrastructure.dto.employer.UpdateEmployerDataBasicDTO;

public interface UpdateEmployerService {

    Boolean updateEmployerDataBasic(RequestUpdateDataBasicDTO dto);
    UpdateEmployerDataBasicDTO searchEmployerDataBasic(String documentType, String documentNumber,
                                                       String affiliationSubType);

}
