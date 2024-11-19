package com.gal.afiliaciones.application.service.affiliate.recordloadbulk.impl;

import com.gal.afiliaciones.application.service.affiliate.recordloadbulk.RecordLoadBulkService;
import com.gal.afiliaciones.domain.model.affiliate.RecordLoadBulk;
import com.gal.afiliaciones.infrastructure.dao.repository.recordloadbulk.RecordLoadBulkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RecordLoadBulkServiceImpl implements RecordLoadBulkService {

    private final RecordLoadBulkRepository recordLoadBulkRepository;

    @Override
    public RecordLoadBulk save(RecordLoadBulk recordLoadBulk) {
        return recordLoadBulkRepository.save(recordLoadBulk);
    }

    @Override
    public List<RecordLoadBulk> findAll() {
        return recordLoadBulkRepository.findAll();
    }

    @Override
    public Optional<RecordLoadBulk> findById(Long id) {
        return recordLoadBulkRepository.findById(id);
    }
}
