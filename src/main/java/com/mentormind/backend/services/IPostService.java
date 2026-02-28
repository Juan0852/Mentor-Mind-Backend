package com.mentormind.backend.services;

import com.mentormind.backend.dtos.PostDTO;
import com.mentormind.backend.dtos.postDto.PostResponseDTO;

import java.util.List;

public interface IPostService {

    /**
     * Devuelve todos los posts activos del sistema.
     */
    List<PostResponseDTO> mostrarPostsActivos();

    /**
     * Devuelve un post activo por su ID.
     * Si el post no existe o está desactivado, lanza NotFoundException.
     */
    PostDTO obtenerPostPorId(Long id);

    /**
     * Devuelve todos los posts activos de un usuario concreto.
     */
    List<PostDTO> obtenerPostsPorUsuario(Long userId);

    /**
     * Crea un nuevo post.
     */
    PostDTO crearPost(PostDTO postDTO);

    /**
     * Actualiza título y contenido de un post existente.
     * No debe cambiar el autor.
     */
    PostDTO actualizarPost(Long id, PostDTO postDTO);

    /**
     * Soft delete de un post (cambia el estado, no borra de la BD).
     */
    void eliminarPost(Long id);

    /**
     * Reactiva un post previamente desactivado.
     */
    void activarPost(Long id);

    /**
     * Desactiva (soft delete) TODOS los posts de un usuario.
     * Pensado para llamarse desde softDeleteUser en UserService.
     */
    void desactivarPostsDeUsuario(Long userId);
}