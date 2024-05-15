package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.domain.model.Usuario;
import com.gal.afiliaciones.infrastructure.dto.RegistrarUsuarioDTO;
import com.gal.afiliaciones.infrastructure.enums.TipoDocumentoEnumExclNI;

public interface IRegistrarUsuarioService {
    Usuario registrarUsuario(RegistrarUsuarioDTO usuarioDTO);
    RegistrarUsuarioDTO consultarUsuario(TipoDocumentoEnumExclNI tipoDocumento, String numeroDocumento);
}

