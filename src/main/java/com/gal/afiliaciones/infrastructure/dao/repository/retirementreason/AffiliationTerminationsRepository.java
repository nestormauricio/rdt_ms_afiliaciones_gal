package com.gal.afiliaciones.infrastructure.dao.repository.retirementreason;

import com.gal.afiliaciones.domain.model.AffiliationTerminations;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface AffiliationTerminationsRepository extends JpaRepository<AffiliationTerminations, Long> {

    @Query("SELECT a.filedNumber FROM AffiliationTerminations a WHERE SUBSTRING(a.filedNumber,0,13) = :prefixFiled " +
            "ORDER BY a.filedNumber DESC LIMIT 1")
    String findLastConsecutiveRetirement(String prefixFiled);

    @Query("select (count(a) > 0) from AffiliationTerminations a where a.idAfiliationMercatil = ?1")
    boolean existsByIdAfiliationMercatil(Long idAfiliationMercatil);

    @Query("select (count(a) > 0) from AffiliationTerminations a where a.idAfiliationDetal = ?1")
    boolean existsByIdAfiliationDetal(Long idAfiliationDetal);


}
