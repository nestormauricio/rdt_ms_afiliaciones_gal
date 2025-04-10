package com.gal.afiliaciones.infrastructure.dao.repository.novelty;

import com.gal.afiliaciones.domain.model.novelty.PermanentNovelty;
import com.gal.afiliaciones.infrastructure.dto.novelty.FilterConsultNoveltyDTO;
import com.gal.afiliaciones.infrastructure.dto.novelty.ResponseConsultNoveltyDTO;
import org.springframework.data.domain.Page;

public interface PermanentNoveltyDao {

    PermanentNovelty createNovelty(PermanentNovelty novelty);
    Page<ResponseConsultNoveltyDTO> findByFilters(FilterConsultNoveltyDTO filter);

}
