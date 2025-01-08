package com.gal.afiliaciones.infrastructure.dao.repository.workspaceofficial;

import com.gal.afiliaciones.domain.model.workspaceofficial.OfficialOptionModule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OfficialOptionModuleRepository extends JpaRepository<OfficialOptionModule, Long> {
}
