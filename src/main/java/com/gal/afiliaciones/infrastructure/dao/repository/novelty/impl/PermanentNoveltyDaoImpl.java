package com.gal.afiliaciones.infrastructure.dao.repository.novelty.impl;

import com.gal.afiliaciones.config.ex.NoveltyException;
import com.gal.afiliaciones.domain.model.novelty.PermanentNovelty;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.RequestChannelRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.NoveltyStatusRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.PermanentNoveltyDao;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.PermanentNoveltyRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.TypeOfUpdateRepository;
import com.gal.afiliaciones.infrastructure.dto.novelty.FilterConsultNoveltyDTO;
import com.gal.afiliaciones.infrastructure.dto.novelty.ResponseConsultNoveltyDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Repository
@RequiredArgsConstructor
public class PermanentNoveltyDaoImpl implements PermanentNoveltyDao {

    private final PermanentNoveltyRepository repository;
    private final TypeOfUpdateRepository noveltyTypeRepository;
    private final NoveltyStatusRepository noveltyStatusRepository;
    private final RequestChannelRepository channelRepository;

    @Override
    public PermanentNovelty createNovelty(PermanentNovelty novelty){
        return repository.save(novelty);
    }

    @Override
    public Page<ResponseConsultNoveltyDTO> findByFilters(FilterConsultNoveltyDTO filter){
        LocalDateTime startDateTime = null;
        LocalDateTime endDateTime = null;

        if(filter.getStartDate()!=null)
            startDateTime = filter.getStartDate().atStartOfDay();

        if(filter.getEndDate()!=null)
            endDateTime = filter.getEndDate().atTime(LocalTime.MAX);

        if(filter.getNoveltyTypeId()!=null) {
            noveltyTypeRepository.findById(filter.getNoveltyTypeId())
                    .orElseThrow(() -> new NoveltyException("Novelty type not found"));
        }

        if(filter.getNoveltyStatusId()!=null) {
            noveltyStatusRepository.findById(filter.getNoveltyStatusId())
                    .orElseThrow(() -> new NoveltyException("Novelty status not found"));
        }

        if(filter.getRequestChannelId()!=null) {
            channelRepository.findById(filter.getRequestChannelId())
                    .orElseThrow(() -> new NoveltyException("Request channel not found"));
        }

        Pageable pageable = PageRequest.of(filter.getPage(), filter.getSize());
        return repository.findNoveltiesByFilters(filter.getIdentificationDocumentType(), filter.getIdentificationDocumentNumber(),
                filter.getNoveltyTypeId(), filter.getNoveltyStatusId(), startDateTime != null ? formatDate(startDateTime) : null,
                endDateTime != null ? formatDate(endDateTime) : null, filter.getRequestChannelId(), pageable);
    }

    private String formatDate(LocalDateTime dateTime){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return dateTime.format(formatter);
    }

}
