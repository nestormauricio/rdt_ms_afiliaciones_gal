package com.gal.afiliaciones.application.service.generalnovelty.impl;

import com.gal.afiliaciones.application.service.generalnovelty.GeneralNoveltyService;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.generalnovelty.GeneralNovelty;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.generalNovelty.GeneralNoveltyRepository;
import com.gal.afiliaciones.infrastructure.dto.generalNovelty.GeneralNoveltyDTO;
import com.gal.afiliaciones.infrastructure.dto.generalNovelty.SaveGeneralNoveltyRequest;

import lombok.RequiredArgsConstructor;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GeneralNoveltyServiceImpl implements GeneralNoveltyService {

    private final GeneralNoveltyRepository generalNoveltyRepository;
    private final AffiliateRepository affiliateRepository;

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

}
