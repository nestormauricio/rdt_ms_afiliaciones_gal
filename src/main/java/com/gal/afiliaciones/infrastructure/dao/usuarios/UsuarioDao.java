package com.gal.afiliaciones.infrastructure.dao.usuarios;

import com.gal.afiliaciones.domain.model.Usuario;
import com.gal.afiliaciones.infrastructure.dto.MessageResponse;

import java.util.List;

public interface UsuarioDao {

    List<Usuario> obtenerUsuarios();

    Usuario findById(Long numIdentidad);

    Usuario registrarUsuario(Usuario usuario);

    void eliminarUsuario(Usuario numIdentidad);

    MessageResponse actualizarUsuario(Usuario usuario);

}
