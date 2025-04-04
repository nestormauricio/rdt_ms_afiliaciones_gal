package com.gal.afiliaciones.infrastructure.dao.repository.novelty.impl;

import com.gal.afiliaciones.config.ex.NoveltyException;
import com.gal.afiliaciones.domain.model.affiliate.RequestChannel;
import com.gal.afiliaciones.domain.model.novelty.NoveltyStatus;
import com.gal.afiliaciones.domain.model.novelty.PermanentNovelty;
import com.gal.afiliaciones.domain.model.novelty.TypeOfUpdate;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.RequestChannelRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.NoveltyStatusRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.PermanentNoveltyDao;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.PermanentNoveltyRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.TypeOfUpdateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.NoveltySpecification;
import com.gal.afiliaciones.infrastructure.dto.novelty.FilterConsultNoveltyDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.LocalTime;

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
    public Page<PermanentNovelty> findByFilters(FilterConsultNoveltyDTO filter){
        LocalDateTime startDateTime = LocalDateTime.now();
        LocalDateTime endDateTime = LocalDateTime.now();
        TypeOfUpdate noveltyType = null;
        NoveltyStatus noveltyStatus = null;
        RequestChannel channel = null;

        if(filter.getStartDate()!=null)
            startDateTime = filter.getStartDate().atStartOfDay();

        if(filter.getEndDate()!=null)
            endDateTime = filter.getEndDate().atTime(LocalTime.MAX);

        if(filter.getNoveltyTypeId()!=null) {
            noveltyType = noveltyTypeRepository.findById(filter.getNoveltyTypeId())
                    .orElseThrow(() -> new NoveltyException("Novelty type not found"));
        }

        if(filter.getNoveltyStatusId()!=null) {
            noveltyStatus = noveltyStatusRepository.findById(filter.getNoveltyStatusId())
                    .orElseThrow(() -> new NoveltyException("Novelty status not found"));
        }

        if(filter.getRequestChannelId()!=null) {
            channel = channelRepository.findById(filter.getRequestChannelId())
                    .orElseThrow(() -> new NoveltyException("Request channel not found"));
        }

        Specification<PermanentNovelty> spec = NoveltySpecification.findNoveltiesByFilter(
                filter.getIdentificationDocumentType(), filter.getIdentificationDocumentNumber(), noveltyType,
                noveltyStatus, startDateTime, endDateTime, channel);
        Pageable pageable = PageRequest.of(filter.getPage(), filter.getSize());
        return repository.findAll(pageable);
    }

}
