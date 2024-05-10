package com.gal.afiliaciones.infrastructure.dao.repository;

import com.gal.afiliaciones.domain.model.UserConsultRegistry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IUserConsultRegistryRepository extends JpaRepository<UserConsultRegistry, Long> {
    Optional<UserConsultRegistry> findByDocumentNumber(String documentNumber);
}
