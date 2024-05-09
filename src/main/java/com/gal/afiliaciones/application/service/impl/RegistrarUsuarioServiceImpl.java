package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.IRegistrarUsuarioService;
import com.gal.afiliaciones.domain.model.Usuario;
import com.gal.afiliaciones.infrastructure.dao.repository.IRegistrarUsuarioRepository;
import com.gal.afiliaciones.infrastructure.dto.RegistrarUsuarioDTO;
import com.gal.afiliaciones.infrastructure.enums.NacionalidadEnum;
import com.gal.afiliaciones.infrastructure.enums.SexoEnum;
import com.gal.afiliaciones.infrastructure.enums.TipoDocumentoEnumExclNI;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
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
        int age = calculateAge(usuarioDTO.getFechaNacimiento());
        BeanUtils.copyProperties(usuarioDTO, registrarUsuario);
        registrarUsuario.setEdad(age);
        registrarUsuario = iRegistrarUsuarioJpaSpring.save(registrarUsuario);

        return registrarUsuario;
    }

    @Override
    public RegistrarUsuarioDTO consultarUsuario(TipoDocumentoEnumExclNI tipoDocumento, String numeroDocumento) {
        Optional<Usuario> usuarioOptional = iRegistrarUsuarioJpaSpring.findByTipoDocumentoAndNumeroDocumento(tipoDocumento, numeroDocumento);

        /*
         * Se consulta a la base de datos de ARL
         */
            if (usuarioOptional.isPresent()) {
            RegistrarUsuarioDTO registrarUsuarioDTO = new RegistrarUsuarioDTO();
            BeanUtils.copyProperties(usuarioOptional.get(), registrarUsuarioDTO);
            return registrarUsuarioDTO;
        }

        /*
         * Si no se encuentra y el documento es CC, consultar la Registraduría Nacional
         */
        if (TipoDocumentoEnumExclNI.CC.equals(tipoDocumento)) {
            return consultarEnRegistraduria(numeroDocumento);
        }

        throw new IllegalStateException("No se encontró el usuario y no es aplicable la consulta a la Registraduría Nacional.");
    }


    private RegistrarUsuarioDTO consultarEnRegistraduria(String numeroDocumento) {

        /*
         *Aqui en esta parte debe de ir la logica para el consumo al servicio de la registraduria
         */

        /*
         * Se simula data que trae al encontrar que el tipo de cedula sea CC
         */
        RegistrarUsuarioDTO registrarUsuarioDTO = new RegistrarUsuarioDTO();
        registrarUsuarioDTO.setNumeroDocumento(numeroDocumento);

        registrarUsuarioDTO.setTipoDocumento(TipoDocumentoEnumExclNI.CC);
        registrarUsuarioDTO.setPrimerNombre("Nombre simulado");
        registrarUsuarioDTO.setSegundoNombre("Nombre simulado");
        registrarUsuarioDTO.setPrimerApellido("Apellido simulado");
        registrarUsuarioDTO.setSegundoApellido("Apellido simulado");
        registrarUsuarioDTO.setSexo(SexoEnum.M);
        registrarUsuarioDTO.setFechaNacimiento(LocalDate.of(2003, 3, 9));
        int age = calculateAge(registrarUsuarioDTO.getFechaNacimiento());
        registrarUsuarioDTO.setEdad(age);
        registrarUsuarioDTO.setNacionalidad(NacionalidadEnum.COLOMBIANO);
        registrarUsuarioDTO.setDireccion("aaaa");
        registrarUsuarioDTO.setTelefono1(3229098867L);
        registrarUsuarioDTO.setCorreoElectronico("cccc");

        return registrarUsuarioDTO;
    }

    /*
     * Metodo para calcular la edad
     * @param localDate
     * @return
     */
    public static int calculateAge(LocalDate localDate) {
        LocalDate currentDate = LocalDate.now();
        Period age = Period.between(localDate, currentDate);
        return age.getYears();
    }
}
