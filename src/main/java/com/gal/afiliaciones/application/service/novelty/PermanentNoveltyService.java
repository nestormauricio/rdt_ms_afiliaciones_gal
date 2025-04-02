package com.gal.afiliaciones.application.service.novelty;

import com.gal.afiliaciones.domain.model.novelty.PermanentNovelty;
import com.gal.afiliaciones.infrastructure.dto.novelty.CreatePermanentNoveltyDTO;

public interface PermanentNoveltyService {

    PermanentNovelty createPermanentNovelty(CreatePermanentNoveltyDTO dto);

}
