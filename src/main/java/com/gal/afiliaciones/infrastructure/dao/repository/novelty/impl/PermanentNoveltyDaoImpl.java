package com.gal.afiliaciones.infrastructure.dao.repository.novelty.impl;

import com.gal.afiliaciones.domain.model.novelty.PermanentNovelty;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.PermanentNoveltyDao;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.PermanentNoveltyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class PermanentNoveltyDaoImpl implements PermanentNoveltyDao {

    private final PermanentNoveltyRepository repository;

    @Override
    public PermanentNovelty createNovelty(PermanentNovelty novelty){
        return repository.save(novelty);
    }

}
