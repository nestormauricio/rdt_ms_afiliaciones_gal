package com.gal.afiliaciones.infrastructure.dao.repository.ruaf;

import com.gal.afiliaciones.domain.model.noveltyruaf.RuafFiles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface RuafFilesRepository extends JpaRepository<RuafFiles, Long>, JpaSpecificationExecutor<RuafFiles> {

    Optional<RuafFiles> findByFileNameAndIsSuccessful(String fileName, Boolean isSuccessful);

}
