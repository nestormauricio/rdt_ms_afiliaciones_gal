package com.gal.afiliaciones.infrastructure.dao.repository.novelty;

import com.gal.afiliaciones.domain.model.novelty.PermanentNovelty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PermanentNoveltyRepository extends JpaRepository<PermanentNovelty, Long>,
        JpaSpecificationExecutor<PermanentNovelty> {

    Page<PermanentNovelty> findAll(Pageable pageable);

}
