package com.gal.afiliaciones.infrastructure.controller.usuarios;

import com.gal.afiliaciones.application.service.usuarios.UsuarioService;
import com.gal.afiliaciones.domain.model.Usuario;
import com.gal.afiliaciones.infrastructure.dto.MessageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
@CrossOrigin(origins = "*")
@Tag(name = "Usuarios", description = "Operaciones GET de usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Operation(description = "Obtener todos los usuarios registrados")
    @GetMapping("/all")
    public List<Usuario> obtenerUsuarios() {
        return usuarioService.obtenerUsuarios();
    }

    @Operation(description = "Obtener usuario por número de identificación")
    @GetMapping("/get/{id}")
    public Usuario obtenerUsuario(Long id) {
        return usuarioService.obtenerUsuario(id);
    }

    @Operation(description = "Crear usuario")
    @PostMapping(value="/create",consumes= MediaType.APPLICATION_JSON_VALUE,produces=MediaType.APPLICATION_JSON_VALUE)
    public Usuario crearUsuario(@RequestBody Usuario usuario) throws Exception {
        return usuarioService.registrarUsuario(usuario);
    }

    @Operation(description = "Eliminar usuario por número de identificación")
    @GetMapping(value = "/delete/{id}")
    public MessageResponse eliminarUsuario(@PathVariable Long id) throws Exception {
        try {
            return usuarioService.eliminarUsuario(id);
        } catch (Exception ex) {
            throw new Exception("Error General", ex);
        }
    }

    @Operation(description = "Actualizar información usuario")
    @PutMapping(value="/update",consumes= MediaType.APPLICATION_JSON_VALUE,produces=MediaType.APPLICATION_JSON_VALUE)
    public MessageResponse actualizarUsuario(@RequestBody Usuario usuario) throws Exception {
        try {
            return usuarioService.actualizarUsuario(usuario);
        } catch (Exception ex) {
            throw new Exception("Error General", ex);
        }
    }

}
