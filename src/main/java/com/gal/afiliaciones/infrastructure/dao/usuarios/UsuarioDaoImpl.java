package com.gal.afiliaciones.infrastructure.dao.usuarios;

import com.gal.afiliaciones.domain.model.Usuario;
import com.gal.afiliaciones.infrastructure.dto.MessageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class UsuarioDaoImpl implements UsuarioDao {

    @Autowired
    UsuarioJpaSpring jpaSpring;

    @Autowired
    public List<Usuario> obtenerUsuarios(){
        return new ArrayList<Usuario>();
    }

    @Override
    public Usuario findById(Long numIdentidad) {
        return jpaSpring.findById(numIdentidad).get();
    }

    @Override
    public Usuario registrarUsuario(Usuario usuario) {
        if(!jpaSpring.existsById(usuario.getId_usuario())){
            return jpaSpring.save(usuario);
        }
        return new Usuario();
    }

    @Override
    public void eliminarUsuario(Usuario usuario){
        jpaSpring.delete(usuario);
    }

    @Override
    public MessageResponse actualizarUsuario(Usuario usuario) {
        MessageResponse response = new MessageResponse();
        response.setMessage("Error al actualizar el usuario");
        response.setStatus(false);
        response.setObjeto(usuario);
        if(jpaSpring.existsById(usuario.getId_usuario())){
            Usuario usuarioActualizado = jpaSpring.save(usuario);
            response.setMessage("Usuario actualizado exitosamente");
            response.setStatus(true);
            response.setObjeto(usuarioActualizado);
        }
        return response;
    }

}
