package com.mentormind.backend.services;

import com.mentormind.backend.dtos.postDto.CreatePostRequestDto;
import com.mentormind.backend.dtos.postDto.PostResponseDto;
import com.mentormind.backend.dtos.postDto.PostSummaryResponseDto;
import com.mentormind.backend.dtos.postDto.UpdatePostRequestDto;

import java.util.List;

public interface IPostService {

    // Listado de posts activos (para el feed, por ejemplo)
    List<PostSummaryResponseDto> mostrarPostsActivos();

    // Detalle completo de un post
    PostResponseDto obtenerPostPorId(Long id);

    // Posts de un usuario concreto (puede ser summary o full, tú decides; aquí uso summary)
    List<PostSummaryResponseDto> obtenerPostsPorUsuario(Long userId);

    // Crear post: entra Request, sale Response
    PostResponseDto crearPost(CreatePostRequestDto request);

    // Actualizar post: entra Request, sale Response
    PostResponseDto actualizarPost(Long id, UpdatePostRequestDto request);

    // Soft delete de post
    void eliminarPost(Long id);

    // Activar post (revertir soft delete o cambio de estado)
    void activarPost(Long id);
}
