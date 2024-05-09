package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.domain.model.Usuario;
import com.gal.afiliaciones.infrastructure.dto.RegistrarContrasenia;
import com.gal.afiliaciones.infrastructure.dto.RegistrarUsuarioDTO;

public interface IRegistrarUsuarioService {
    Usuario registrarUsuario(RegistrarUsuarioDTO usuarioDTO);
    RegistrarUsuarioDTO consultarUsuario(String tipoDocumento, String numeroDocumento);
    void registrarContrasenia(RegistrarContrasenia registrarContrasenia);
}

