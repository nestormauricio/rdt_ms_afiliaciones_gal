package com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent;

import com.gal.afiliaciones.domain.model.affiliationdependent.WorkerRetirement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WorkerRetirementRepository extends JpaRepository<WorkerRetirement, Long> {

    Optional<WorkerRetirement> findByIdAffiliate(Long idAffiliate);

    Optional<WorkerRetirement> findByFiledNumber(String filedNumber);

}
