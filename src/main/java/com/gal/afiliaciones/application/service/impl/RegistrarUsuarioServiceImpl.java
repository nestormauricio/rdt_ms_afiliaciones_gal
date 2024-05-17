package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.IRegistrarUsuarioService;
import com.gal.afiliaciones.domain.model.Usuario;
import com.gal.afiliaciones.infrastructure.dao.repository.IRegistrarUsuarioRepository;
import com.gal.afiliaciones.infrastructure.dto.UpdatePasswordDTO;
import com.gal.afiliaciones.infrastructure.dto.RegistrarUsuarioDTO;
import com.gal.afiliaciones.infrastructure.dto.UserKeycloakDTO;
import com.gal.afiliaciones.infrastructure.utils.Constantes;
import lombok.RequiredArgsConstructor;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RegistrarUsuarioServiceImpl implements IRegistrarUsuarioService {

    private final IRegistrarUsuarioRepository iRegistrarUsuarioJpaSpring;

    private final KeycloakServiceImpl KeycloakServiceImpl;

    @Override
    public Usuario registrarUsuario(RegistrarUsuarioDTO usuarioDTO) {
        if (iRegistrarUsuarioJpaSpring.existsByTipoDocumentoAndNumeroDocumento(usuarioDTO.getTipoDocumento(), usuarioDTO.getNumeroDocumento())) {
            throw new IllegalStateException("Un usuario con este tipo y número de documento ya existe.");
        }

        Usuario registrarUsuario = new Usuario();
        BeanUtils.copyProperties(usuarioDTO, registrarUsuario);

        UserKeycloakDTO userKeycloakDTO = new UserKeycloakDTO();
        userKeycloakDTO.setPassword(usuarioDTO.getContrasenia());
        userKeycloakDTO.setEmail(usuarioDTO.getCorreoElectronico());
        userKeycloakDTO.setUsername(usuarioDTO.getNumeroDocumento());
        userKeycloakDTO.setLastName(usuarioDTO.getPrimerApellido() + " " + usuarioDTO.getSegundoApellido());
        userKeycloakDTO.setFirsName(usuarioDTO.getPrimerNombre() + " " + usuarioDTO.getSegundoNombre());

        Map<String, Object> responseKeycloak = KeycloakServiceImpl.createrUser(userKeycloakDTO);

        if(responseKeycloak.get("error") != null){
            throw new IllegalStateException(Constantes.ERROR_REGISTER_USER_KEYCLOAK + " status: " + responseKeycloak.get("error"));
        }

        registrarUsuario.setIdKeycloak(responseKeycloak.get("userId").toString());
        registrarUsuario = iRegistrarUsuarioJpaSpring.save(registrarUsuario);
        return registrarUsuario;
    }

    @Override
    public RegistrarUsuarioDTO consultarUsuario(String tipoDocumento, String numeroDocumento) {
        Optional<Usuario> usuarioOptional = iRegistrarUsuarioJpaSpring.findByTipoDocumentoAndNumeroDocumento(tipoDocumento, numeroDocumento);

        /**
         * Se consulta a la base de datos de ARL
         */
            if (usuarioOptional.isPresent()) {
            RegistrarUsuarioDTO registrarUsuarioDTO = new RegistrarUsuarioDTO();
            BeanUtils.copyProperties(usuarioOptional.get(), registrarUsuarioDTO);
            return registrarUsuarioDTO;
        }

        /**
         * Si no se encuentra y el documento es CC, consultar la Registraduría Nacional
         */
        if ("CC".equals(tipoDocumento)) {
            return consultarEnRegistraduria(tipoDocumento,numeroDocumento);
        }

        throw new IllegalStateException("No se encontró el usuario y no es aplicable la consulta a la Registraduría Nacional.");
    }

    @Override
    public void registerPassword(UpdatePasswordDTO registerPassword) {

        Optional<Usuario> usuarioOptional = iRegistrarUsuarioJpaSpring.findByTipoDocumentoAndNumeroDocumento(registerPassword.getTypeDocument(), registerPassword.getNumberDocument());
        Usuario usuario = usuarioOptional.orElseThrow(() ->  new IllegalStateException(Constantes.USER_NOT_FOUND));

        if(validatePassword(usuario, registerPassword.getPassword())){
            throw new IllegalStateException(Constantes.NOT_CONTAIN_DATA_PERSONAL);
        }

        KeycloakServiceImpl.updateUser(usuario.getIdKeycloak(), registerPassword.getPassword());

    }


    private RegistrarUsuarioDTO consultarEnRegistraduria(String tipoDocumento, String numeroDocumento) {

        /**
         *Aqui en esta parte debe de ir la logica para el consumo al servicio de la registraduria
         */

        /**
         * Se simula data que trae al encontrar que el tipo de cedula sea CC
         */
        RegistrarUsuarioDTO registrarUsuarioDTO = new RegistrarUsuarioDTO();
        registrarUsuarioDTO.setTipoDocumento(tipoDocumento);
        registrarUsuarioDTO.setNumeroDocumento(numeroDocumento);

        registrarUsuarioDTO.setPrimerNombre("Nombre simulado");
        registrarUsuarioDTO.setSegundoNombre("Nombre simulado");
        registrarUsuarioDTO.setPrimerApellido("Apellido simulado");
        registrarUsuarioDTO.setSegundoApellido("Apellido simulado");

        return registrarUsuarioDTO;
    }

    private boolean validatePassword(Usuario usuario, String password) {

           return  password.contains(usuario.getPrimerNombre())
                || password.contains(usuario.getPrimerApellido())
                || password.contains(usuario.getNumeroDocumento());

    }

}
