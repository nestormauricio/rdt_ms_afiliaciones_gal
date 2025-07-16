package com.gal.afiliaciones.application.service.generalnovelty;

import com.gal.afiliaciones.infrastructure.dto.generalNovelty.GeneralNoveltyDTO;
import com.gal.afiliaciones.infrastructure.dto.generalNovelty.SaveGeneralNoveltyRequest;

public interface GeneralNoveltyService {
    void saveGeneralNovelty(SaveGeneralNoveltyRequest request);

}
