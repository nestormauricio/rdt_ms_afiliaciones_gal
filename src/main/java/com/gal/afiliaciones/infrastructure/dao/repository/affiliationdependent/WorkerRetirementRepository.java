package com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent;

import com.gal.afiliaciones.domain.model.affiliationdependent.WorkerRetirement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WorkerRetirementRepository extends JpaRepository<WorkerRetirement, Long> {

    @Query("SELECT a.filedNumber FROM WorkerRetirement a WHERE SUBSTRING(a.filedNumber,0,13) = :prefix " +
            "ORDER BY a.filedNumber DESC LIMIT 1")
    String findLastConsecutiveWorkerRetirement(String prefix);

    Optional<WorkerRetirement> findByIdAffiliate(Long idAffiliate);

    Optional<WorkerRetirement> findByFiledNumber(String filedNumber);

}
