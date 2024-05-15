package com.gal.afiliaciones.service.impl;

import com.gal.afiliaciones.application.service.impl.RegistrarUsuarioServiceImpl;
import com.gal.afiliaciones.domain.model.Usuario;
import com.gal.afiliaciones.infrastructure.dao.repository.IRegistrarUsuarioRepository;
import com.gal.afiliaciones.infrastructure.dto.RegistrarUsuarioDTO;
import com.gal.afiliaciones.infrastructure.enums.NacionalidadEnum;
import com.gal.afiliaciones.infrastructure.enums.SexoEnum;
import com.gal.afiliaciones.infrastructure.enums.TipoDocumentoEnumExclNI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.BeanUtils;

import java.time.LocalDate;
import java.util.Optional;

import static com.gal.afiliaciones.application.service.impl.RegistrarUsuarioServiceImpl.calculateAge;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarUsuarioServiceImplTest {

    @Mock
    private IRegistrarUsuarioRepository iRegistrarUsuarioRepository;

    @InjectMocks
    private RegistrarUsuarioServiceImpl service;

    private RegistrarUsuarioDTO dto;

    @BeforeEach
    void setUp() {
        dto = new RegistrarUsuarioDTO();
        dto.setTipoDocumento(TipoDocumentoEnumExclNI.CC);
        dto.setNumeroDocumento("10001");
        dto.setFechaNacimiento(LocalDate.of(2000, 1, 1));

        Usuario usuario = new Usuario();
        usuario.setTipoDocumento(TipoDocumentoEnumExclNI.CC);
        usuario.setNumeroDocumento("10001");
        usuario.setFechaNacimiento(LocalDate.of(2000, 1, 1));
    }

    @Test
    void registrarUsuario_ExisteUsuario_ThrowsException() {
        when(iRegistrarUsuarioRepository.existsByTipoDocumentoAndNumeroDocumento(dto.getTipoDocumento(), dto.getNumeroDocumento()))
                .thenReturn(true);

        assertThrows(IllegalStateException.class, () -> service.registrarUsuario(dto));
    }
    @Test
    void registrarUsuario() {
        RegistrarUsuarioDTO registrarUsuarioDTO = new RegistrarUsuarioDTO();
        Usuario registrarUsuario = new Usuario();
        registrarUsuarioDTO.setNumeroDocumento("1000381834");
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
        BeanUtils.copyProperties(registrarUsuarioDTO, registrarUsuario);
        Mockito.when(iRegistrarUsuarioRepository.save(registrarUsuario)).thenReturn(registrarUsuario);
        service.registrarUsuario(registrarUsuarioDTO);
    }
    @Test
    void ConsultarUsuario() {
        RegistrarUsuarioDTO registrarUsuarioDTO = new RegistrarUsuarioDTO();
        Usuario registrarUsuario = new Usuario();
        registrarUsuarioDTO.setNumeroDocumento("1000381834");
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
        BeanUtils.copyProperties(registrarUsuarioDTO, registrarUsuario);
        Mockito.when(iRegistrarUsuarioRepository.findByTipoDocumentoAndNumeroDocumento(registrarUsuarioDTO.getTipoDocumento(),registrarUsuarioDTO.getNumeroDocumento())).thenReturn(Optional.of(registrarUsuario));
        service.consultarUsuario(TipoDocumentoEnumExclNI.CC,"1000381834");
    }
    @Test
    void ConsultarUsuarioRegistraduria() {
        RegistrarUsuarioDTO registrarUsuarioDTO = new RegistrarUsuarioDTO();
        Usuario registrarUsuario = new Usuario();
        registrarUsuarioDTO.setNumeroDocumento("1000381834");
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
        BeanUtils.copyProperties(registrarUsuarioDTO, registrarUsuario);
        service.consultarUsuario(TipoDocumentoEnumExclNI.CC,"1000381834");
    }
    @Test
    void ConsultarUsuarioNoEncontrada() {
        RegistrarUsuarioDTO registrarUsuarioDTO = new RegistrarUsuarioDTO();
        Usuario registrarUsuario = new Usuario();
        registrarUsuarioDTO.setNumeroDocumento("1000381834");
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
        BeanUtils.copyProperties(registrarUsuarioDTO, registrarUsuario);
        assertThrows(IllegalStateException.class, () -> service.consultarUsuario(TipoDocumentoEnumExclNI.CE,"1000381834"));
    }

}
