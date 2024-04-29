package com.gal.afiliaciones.application.service.usuarios;

import com.gal.afiliaciones.domain.model.Usuario;
import com.gal.afiliaciones.infrastructure.dto.MessageResponse;
import java.util.List;

public interface UsuarioService {

    public List<Usuario> obtenerUsuarios();

    public Usuario obtenerUsuario(Long id);

    public Usuario registrarUsuario(Usuario usuarioNuevo);

    MessageResponse eliminarUsuario(Long id);

    MessageResponse actualizarUsuario(Usuario usuario);

}
