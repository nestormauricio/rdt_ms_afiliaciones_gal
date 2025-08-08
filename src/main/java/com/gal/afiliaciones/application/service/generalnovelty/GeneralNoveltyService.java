package com.gal.afiliaciones.application.service.generalnovelty;

import java.util.List;

import com.gal.afiliaciones.infrastructure.dto.generalNovelty.GeneralNoveltyDTO;
import com.gal.afiliaciones.infrastructure.dto.generalNovelty.PaymentsContributorsRequestDTO;
import com.gal.afiliaciones.infrastructure.dto.generalNovelty.PaymentsContributorsResponseDTO;
import com.gal.afiliaciones.infrastructure.dto.generalNovelty.SaveGeneralNoveltyRequest;

public interface GeneralNoveltyService {
    void saveGeneralNovelty(SaveGeneralNoveltyRequest request);

    List<GeneralNoveltyDTO> getGeneralNoveltiesByAffiliate(Long idAffiliate);

    PaymentsContributorsResponseDTO getPaymentsContributorsByFilter(PaymentsContributorsRequestDTO request);
}
