package com.gal.afiliaciones.application.service.generalnovelty.impl;

import com.gal.afiliaciones.application.service.generalnovelty.GeneralNoveltyService;
import com.gal.afiliaciones.config.ex.generalnovelty.GeneralNoveltyException;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.generalnovelty.GeneralNovelty;
import com.gal.afiliaciones.domain.model.novelty.PermanentNovelty;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.generalNovelty.GeneralNoveltyRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.PermanentNoveltyDao;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.PermanentNoveltyRepository;
import com.gal.afiliaciones.infrastructure.dto.generalNovelty.GeneralNoveltyDTO;
import com.gal.afiliaciones.infrastructure.dto.generalNovelty.SaveGeneralNoveltyRequest;

import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GeneralNoveltyServiceImpl implements GeneralNoveltyService {

    private final GeneralNoveltyRepository generalNoveltyRepository;
    private final AffiliateRepository affiliateRepository;
    private final PermanentNoveltyRepository permanentNoveltyRepository;

    @Override
    public void saveGeneralNovelty(SaveGeneralNoveltyRequest request) {
        Affiliate affiliate = affiliateRepository.findByIdAffiliate(request.getIdAffiliation())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el afiliado con id: " + request.getIdAffiliation()));

        String filedNumber = request.getFiledNumber();
        Long requestChannelId = affiliate.getRequestChannel();

        if (filedNumber != null && generalNoveltyRepository.findByFiledNumber(filedNumber).isPresent()) {
            throw new IllegalArgumentException("Ya existe una novedad con el número de trámite: " + filedNumber);
        }

        GeneralNovelty generalNovelty = GeneralNovelty.builder()
                .requestChannelId(requestChannelId)
                .filedNumber(filedNumber)
                .affiliationDate(LocalDate.now())
                .noveltyType(request.getNoveltyType())
                .status(request.getStatus())
                .observation(request.getObservation())
                .idAffiliate(request.getIdAffiliation())
                .build();

        generalNoveltyRepository.save(generalNovelty);
    }

    @Override
    public List<GeneralNoveltyDTO> getGeneralNoveltiesByAffiliate(Long idAffiliate) {
            if (idAffiliate == null || idAffiliate <= 0) {
                    throw GeneralNoveltyException.emptyInput(idAffiliate);
            }

            List<GeneralNoveltyDTO> result = new ArrayList<>();

            List<GeneralNovelty> generalNovelties = generalNoveltyRepository.findAllByIdAffiliate(idAffiliate);

            result.addAll(generalNovelties.stream()
                            .map(novelty -> GeneralNoveltyDTO.builder()
                                            .id(novelty.getId())
                                            .requestChannelId(novelty.getRequestChannelId())
                                            .requestChannelName(
                                                            novelty.getRequestChannel() != null
                                                                            ? novelty.getRequestChannel().getName()
                                                                            : null)
                                            .filedNumber(novelty.getFiledNumber())
                                            .affiliationDate(novelty.getAffiliationDate())
                                            .noveltyType(novelty.getNoveltyType())
                                            .status(novelty.getStatus())
                                            .observation(novelty.getObservation())
                                            .idAffiliate(novelty.getIdAffiliate())
                                            .build())
                            .toList());

            List<PermanentNovelty> permanentNovelties = permanentNoveltyRepository.findAllByIdAffiliate(idAffiliate);

            result.addAll(permanentNovelties.stream()
                            .map(pn -> GeneralNoveltyDTO.builder()
                                            .id(pn.getId())
                                            .requestChannelId(pn.getChannel() != null ? pn.getChannel().getId() : null)
                                            .requestChannelName(
                                                            pn.getChannel() != null ? pn.getChannel().getName() : null)
                                            .filedNumber(pn.getFiledNumber())
                                            .affiliationDate(pn.getRegistryDate() != null
                                                            ? pn.getRegistryDate().toLocalDate()
                                                            : null)
                                            .noveltyType(pn.getNoveltyType() != null
                                                            ? pn.getNoveltyType().getDescription()
                                                            : null)
                                            .status(pn.getStatus() != null ? pn.getStatus().getStatus() : null)
                                            .observation(pn.getCausal() != null ? pn.getCausal().getCausal() : null)
                                            .idAffiliate(pn.getIdAffiliate())
                                            .build())
                            .toList());

            if (result.isEmpty()) {
                    throw GeneralNoveltyException.notFoundByAffiliate(idAffiliate);
            }

            return result;
    }

}
