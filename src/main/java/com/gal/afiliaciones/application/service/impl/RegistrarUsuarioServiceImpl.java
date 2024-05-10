package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.IRegistrarUsuarioService;
import com.gal.afiliaciones.domain.model.Usuario;
import com.gal.afiliaciones.infrastructure.dao.repository.IRegistrarUsuarioRepository;
import com.gal.afiliaciones.infrastructure.dto.RegistrarContraseniaDTO;
import com.gal.afiliaciones.infrastructure.dto.RegistrarUsuarioDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RegistrarUsuarioServiceImpl implements IRegistrarUsuarioService {
    private final IRegistrarUsuarioRepository iRegistrarUsuarioJpaSpring;

    @Override
    public Usuario registrarUsuario(RegistrarUsuarioDTO usuarioDTO) {
        if (iRegistrarUsuarioJpaSpring.existsByTipoDocumentoAndNumeroDocumento(usuarioDTO.getTipoDocumento(), usuarioDTO.getNumeroDocumento())) {
            throw new IllegalStateException("Un usuario con este tipo y número de documento ya existe.");
        }

        Usuario registrarUsuario = new Usuario();
        BeanUtils.copyProperties(usuarioDTO, registrarUsuario);

        if(ValidarContrasenia(registrarUsuario)){
            throw new IllegalStateException("La contraseña no debe tener el nombre, apellido o numero de documento");
        }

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
    public void registrarContrasenia(RegistrarContraseniaDTO registrarContrasenia) {

        Optional<Usuario> usuarioOptional = iRegistrarUsuarioJpaSpring.findByTipoDocumentoAndNumeroDocumento(registrarContrasenia.getTipoDocumento(), registrarContrasenia.getNumeroDocumento());
        if(usuarioOptional.isEmpty()){
            throw new IllegalStateException("Usuario no existente. Lo sentimos no estás dentro del sistema te invitamos a que te registres");
        }

        Usuario usuario = usuarioOptional.orElseThrow();
        usuario.setContrasenia(registrarContrasenia.getContrasenia());

        if(ValidarContrasenia(usuario)){
            throw new IllegalStateException("La contraseña no debe tener el nombre, apellido o numero de documento");
        }

        iRegistrarUsuarioJpaSpring.save(usuario);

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

    private boolean ValidarContrasenia(Usuario usuario) {

           return  usuario.getContrasenia().contains(usuario.getPrimerNombre())
                || usuario.getContrasenia().contains(usuario.getPrimerApellido())
                || usuario.getContrasenia().contains(usuario.getNumeroDocumento());

    }

}
