package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.domain.model.Usuario;
import com.gal.afiliaciones.infrastructure.dto.UpdatePasswordDTO;
import com.gal.afiliaciones.infrastructure.dto.RegistrarUsuarioDTO;

public interface IRegistrarUsuarioService {
    Usuario registrarUsuario(RegistrarUsuarioDTO usuarioDTO);
    RegistrarUsuarioDTO consultarUsuario(String tipoDocumento, String numeroDocumento);
    void registrarContrasenia(UpdatePasswordDTO registrarContrasenia);
}

