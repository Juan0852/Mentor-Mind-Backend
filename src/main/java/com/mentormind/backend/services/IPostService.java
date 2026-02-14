package com.mentormind.backend.services;

import com.mentormind.backend.dtos.postDto.CreatePostRequestDTO;
import com.mentormind.backend.dtos.postDto.PostResponseDTO;
import com.mentormind.backend.dtos.postDto.PostSummaryResponseDTO;
import com.mentormind.backend.dtos.postDto.UpdatePostRequestDTO;

import java.util.List;

public interface IPostService {

    // Listado de posts activos (para el feed, por ejemplo)
    List<PostSummaryResponseDTO> mostrarPostsActivos();

    // Detalle completo de un post
    PostResponseDTO obtenerPostPorId(Long id);

    // Posts de un usuario concreto (puede ser summary o full, tú decides; aquí uso summary)
    List<PostSummaryResponseDTO> obtenerPostsPorUsuario(Long userId);

    // Crear post: entra Request, sale Response
    PostResponseDTO crearPost(CreatePostRequestDTO request);

    // Actualizar post: entra Request, sale Response
    PostResponseDTO actualizarPost(Long id, UpdatePostRequestDTO request);

    // Soft delete de post
    void eliminarPost(Long id);

    // Activar post (revertir soft delete o cambio de estado)
    void activarPost(Long id);
}
