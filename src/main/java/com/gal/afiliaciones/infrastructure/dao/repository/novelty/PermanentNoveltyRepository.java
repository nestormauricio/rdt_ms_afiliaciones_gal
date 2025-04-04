package com.gal.afiliaciones.infrastructure.dao.repository.novelty;

import com.gal.afiliaciones.domain.model.affiliate.RequestChannel;
import com.gal.afiliaciones.domain.model.novelty.NoveltyStatus;
import com.gal.afiliaciones.domain.model.novelty.PermanentNovelty;
import com.gal.afiliaciones.domain.model.novelty.TypeOfUpdate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;

public interface PermanentNoveltyRepository extends JpaRepository<PermanentNovelty, Long>,
        JpaSpecificationExecutor<PermanentNovelty> {

    @Query(value = "SELECT n.* FROM PermanentNovelty n", nativeQuery = true)
    Page<PermanentNovelty> findByFilter(String documentType, String documentNumber, TypeOfUpdate noveltyType,
                                        NoveltyStatus noveltyStatus, LocalDateTime startDate, LocalDateTime endDate,
                                        RequestChannel channel, Pageable pageable);

}
