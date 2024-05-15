package com.gal.afiliaciones.infrastructure.dao.repository;

import com.gal.afiliaciones.domain.model.Usuario;
import com.gal.afiliaciones.infrastructure.enums.TipoDocumentoEnumExclNI;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IRegistrarUsuarioRepository extends JpaRepository<Usuario, Long> {
    boolean existsByTipoDocumentoAndNumeroDocumento(TipoDocumentoEnumExclNI tipoDocumento, String numeroDocumento);

    Optional<Usuario> findByTipoDocumentoAndNumeroDocumento(TipoDocumentoEnumExclNI tipoDocumento, String numeroDocumento);
}
