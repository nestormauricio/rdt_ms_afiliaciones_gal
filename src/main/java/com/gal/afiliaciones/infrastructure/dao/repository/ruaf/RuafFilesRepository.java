package com.gal.afiliaciones.infrastructure.dao.repository.ruaf;

import com.gal.afiliaciones.domain.model.noveltyruaf.RuafFiles;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RuafFilesRepository extends JpaRepository<RuafFiles, Long> {

    Optional<RuafFiles> findByFileNameAndIsSuccessful(String fileName, Boolean isSuccessful);

}
