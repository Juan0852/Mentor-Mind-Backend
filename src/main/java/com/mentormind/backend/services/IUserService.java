package com.mentormind.backend.services;

import java.util.List;

public interface IUserService {

    List<UserDTO> mostrarUsuariosActivos();

    UserDTO crearUsuario(UserDTO userDTO);

    UserDTO actualizarUsuario(Long id, UserDTO userDTO);

    void eliminarUsuario(Long id);

    void activarUsuario(Long id);
}
