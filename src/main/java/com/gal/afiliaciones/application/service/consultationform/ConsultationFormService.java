package com.gal.afiliaciones.application.service.consultationform;

import com.gal.afiliaciones.infrastructure.dto.consultationform.InfoConsultDTO;

public interface ConsultationFormService {

    InfoConsultDTO getInfo(String identification);
}
