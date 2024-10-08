package com.gal.afiliaciones.infrastructure.dao.repository;


import com.gal.afiliaciones.domain.model.ContributionCorrection;
import com.gal.afiliaciones.domain.model.RequestCollectionReturn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RequestCorrectionRepository extends JpaRepository<ContributionCorrection, Long> {

    Optional<ContributionCorrection> findByFiledNumber(String filedNumber);
}
