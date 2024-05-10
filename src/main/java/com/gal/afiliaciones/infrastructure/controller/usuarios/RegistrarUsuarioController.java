package com.gal.afiliaciones.infrastructure.controller.usuarios;

import com.gal.afiliaciones.application.service.IRegistrarUsuarioService;
import com.gal.afiliaciones.application.service.impl.SoapClient;
import com.gal.afiliaciones.domain.model.Usuario;
import com.gal.afiliaciones.infrastructure.dto.RegistrarUsuarioDTO;
import com.gal.afiliaciones.infrastructure.enums.TipoDocumentoEnumExclNI;
import com.gal.afiliaciones.wsdl.ConsultarCedulasResponse;
import com.gal.afiliaciones.wsdl.DatosType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class RegistrarUsuarioController {

    private final IRegistrarUsuarioService iRegistrarUsuario;
    private final SoapClient soapClient;

    /**
     * Consulta los datos de un usuario por tipo y número de documento.
     * Si no se encuentra en la base de datos local, intenta consultar en la Registraduría Nacional si aplica.
     * @param tipoDocumento Tipo de documento del usuario.
     * @param numDocumento Número de documento del usuario.
     * @return Datos del usuario o mensaje de no encontrado.
     */
    @GetMapping("/consultar/{tipoDocumento}/{numDocumento}")
    public ResponseEntity<?> consultarUsuario(@PathVariable TipoDocumentoEnumExclNI tipoDocumento, @PathVariable String numDocumento) {
        try {
            RegistrarUsuarioDTO registrarUsuarioDTO = iRegistrarUsuario.consultarUsuario(tipoDocumento, numDocumento);
            return ResponseEntity.ok(registrarUsuarioDTO);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al consultar el usuario: " + e.getMessage());
        }
    }

    /**
     * Registra un nuevo usuario en el sistema. Si los datos vienen de la Registraduría, verifica primero y luego guarda.
     * @param registrarUsuarioDTO Datos del usuario para registrar.
     * @return Usuario registrado o mensaje de error si algo falla.
     */
    @PostMapping("/registrar")
    public ResponseEntity<?> registrarUsuario(@Validated @RequestBody RegistrarUsuarioDTO registrarUsuarioDTO) {
        try {
            Usuario usuario = iRegistrarUsuario.registrarUsuario(registrarUsuarioDTO);
            return ResponseEntity.ok(usuario);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body("Error al registrar el usuario: " + e.getMessage());
        }
    }
    @GetMapping("/consultar/{nuip}")
    public ResponseEntity<?> consultarUsuarioRegistraduria(@PathVariable String nuip) {
        try {

            ConsultarCedulasResponse datosType = soapClient.consultarCedulasResponse(nuip);
            return ResponseEntity.ok(datosType.getReturn());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al consultar el usuario: " + e.getMessage());
        }
    }
}
