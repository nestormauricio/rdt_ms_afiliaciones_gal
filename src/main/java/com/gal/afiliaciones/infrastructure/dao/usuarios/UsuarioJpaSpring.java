package com.gal.afiliaciones.infrastructure.dao.usuarios;

import com.gal.afiliaciones.domain.model.Usuario;
import org.springframework.data.repository.CrudRepository;

public interface UsuarioJpaSpring extends CrudRepository<Usuario, Long> {

}
