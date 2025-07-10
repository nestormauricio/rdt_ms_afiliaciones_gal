package com.gal.afiliaciones.infrastructure.dao.repository.ruaf;

import com.gal.afiliaciones.domain.model.noveltyruaf.RuafFiles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface RuafFilesRepository extends JpaRepository<RuafFiles, Long> {
    @Query(value = """
            select * from ruaf_files r where r.file_name = :fileName and r.is_successful;
            """, nativeQuery = true)
    Optional<RuafFiles> existFileSuccess(String fileName);
}
