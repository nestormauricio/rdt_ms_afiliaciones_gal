package com.gal.afiliaciones.application.service.affiliate.recordloadbulk;

import com.gal.afiliaciones.domain.model.affiliate.RecordLoadBulk;

import java.util.List;
import java.util.Optional;

public interface RecordLoadBulkService {

    RecordLoadBulk save (RecordLoadBulk recordLoadBulk);
    List<RecordLoadBulk> findAll();
    Optional<RecordLoadBulk> findById(Long id);

}
