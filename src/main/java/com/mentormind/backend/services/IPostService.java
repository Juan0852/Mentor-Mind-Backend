package com.mentormind.backend.services;

import java.util.List;

public interface IPostService {

    List<PostDTO> mostrarPostsActivos();

    PostDTO obtenerPostPorId(Long id);

    List<PostDTO> obtenerPostsPorUsuario(Long userId);

    PostDTO crearPost(PostDTO postDTO);

    PostDTO actualizarPost(Long id, PostDTO postDTO);

    void eliminarPost(Long id);

    void activarPost(Long id);
}
