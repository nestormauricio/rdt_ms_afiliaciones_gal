package com.gal.afiliaciones.infrastructure.controller.usuarios;

import com.gal.afiliaciones.application.service.IRegistrarUsuarioService;
import com.gal.afiliaciones.domain.model.Usuario;
import com.gal.afiliaciones.infrastructure.dto.UpdatePasswordDTO;
import com.gal.afiliaciones.infrastructure.dto.RegistrarUsuarioDTO;
import com.gal.afiliaciones.infrastructure.dto.UserKeycloakDTO;
import com.gal.afiliaciones.application.service.impl.KeycloakServiceImpl;
import com.gal.afiliaciones.infrastructure.utils.Constantes;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserRegisterController {

    private final IRegistrarUsuarioService iRegistrarUsuario;

    @Autowired
    private KeycloakServiceImpl keycloakService;

    /**
     * Consulta los datos de un usuario por tipo y número de documento.
     * Si no se encuentra en la base de datos local, intenta consultar en la Registraduría Nacional si aplica.
     * @param tipoDocumento Tipo de documento del usuario.
     * @param numDocumento Número de documento del usuario.
     * @return Datos del usuario o mensaje de no encontrado.
     */
    @GetMapping("/consultar/{tipoDocumento}/{numDocumento}")
    public ResponseEntity<?> consultarUsuario(@PathVariable String tipoDocumento,@PathVariable String numDocumento) {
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
    public ResponseEntity<?> registrarUsuario(@Valid @RequestBody RegistrarUsuarioDTO registrarUsuarioDTO) {
        try {
            Usuario usuario = iRegistrarUsuario.registrarUsuario(registrarUsuarioDTO);
            return ResponseEntity.ok(usuario);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body("Error al registrar el usuario: " + e.getMessage());
        }
    }

    @PutMapping("/registerpassword")
    public ResponseEntity<?> registerPassword(@Valid @RequestBody UpdatePasswordDTO registrarContrasenia) {
        try {
            iRegistrarUsuario.registerPassword(registrarContrasenia);
            return ResponseEntity.ok().body(Constantes.PASSWORD_CHANGE_SUCCESSFUL);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al registrar la contraseña: " + e.getMessage());
        }
    }


    @PostMapping("/register")
    public ResponseEntity<?> updatePassword(@Valid @RequestBody UserKeycloakDTO userKeycloakDTO){

        Map<String, Object> response = keycloakService.createrUser(userKeycloakDTO);
        return  ResponseEntity.badRequest().body(response);
    }
}
