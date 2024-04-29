package com.gal.afiliaciones.application.service.usuarios;

import com.gal.afiliaciones.domain.model.Usuario;
import com.gal.afiliaciones.infrastructure.dao.usuarios.UsuarioDao;
import com.gal.afiliaciones.infrastructure.dto.MessageResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    public final UsuarioDao usuarioDao;

    public UsuarioServiceImpl(UsuarioDao usuariosDao) {
        this.usuarioDao = usuariosDao;
    }

    @Override
    public List<Usuario> obtenerUsuarios() {
        return usuarioDao.obtenerUsuarios();
    }

    @Override
    public Usuario obtenerUsuario(Long id) {
        return usuarioDao.findById(id);
    }

    @Override
    public Usuario registrarUsuario(Usuario usuarioNuevo){
        return usuarioDao.registrarUsuario(usuarioNuevo);
    }

    @Override
    public MessageResponse eliminarUsuario(Long id){
        MessageResponse response = new MessageResponse();
        try{
            Usuario usuario = usuarioDao.findById(id);
            if (usuario != null) {
                usuarioDao.eliminarUsuario(usuario);
                response.setMessage("Usuario eliminado exitosamente");
                response.setStatus(true);
            }else{
                response.setMessage("Usuario no existe");
                response.setStatus(false);
            }
        }catch (Exception ex){
            response.setMessage("Error eliminando el usuario");
            response.setStatus(false);
        }
        return response;
    }

    @Override
    public MessageResponse actualizarUsuario(Usuario usuario){
        MessageResponse response = new MessageResponse();
        response.setMessage("Error al actualizar el usuario");
        response.setStatus(false);
        response.setObjeto(usuario);
        try{
            response = usuarioDao.actualizarUsuario(usuario);
        }catch (Exception ex){
            response.setMessage("Error al actualizar el usuario");
            response.setStatus(false);
        }
        return response;
    }

}
