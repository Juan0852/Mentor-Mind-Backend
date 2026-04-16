package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.postDto.CreatePostRequestDTO;
import com.mentormind.backend.dtos.postDto.PostResponseDTO;
import com.mentormind.backend.dtos.postDto.PostSummaryResponseDTO;
import com.mentormind.backend.dtos.postDto.UpdatePostRequestDTO;
import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;
import com.mentormind.backend.entities.PostEntity;
import com.mentormind.backend.entities.UserEntity;

public final class PostMapper {

    /**
     * Constructor privado para evitar instanciación.
     * Esta clase solo contiene métodos utilitarios estáticos.
     */
    private PostMapper() {
    }

    /**
     * Convierte un CreatePostRequestDTO en una entidad PostEntity.
     *
     * Uso:
     * - Se utiliza durante la creación de un nuevo post.
     *
     * IMPORTANTE:
     * - No asigna el autor.
     * - No define el estado del post.
     * - No aplica lógica de negocio.
     *
     * Estas responsabilidades pertenecen al Service.
     *
     * @param dto datos enviados por el cliente para crear el post
     * @return entidad PostEntity con los datos básicos del post
     */
    public static PostEntity toEntity(CreatePostRequestDTO dto) {

        PostEntity post = new PostEntity();

        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());

        return post;
    }

    /**
     * Actualiza una entidad PostEntity existente a partir de un UpdatePostRequestDTO.
     *
     * Uso:
     * - Se utiliza cuando se edita un post existente.
     *
     * IMPORTANTE:
     * - No crea una nueva entidad.
     * - Modifica la entidad existente.
     * - Solo actualiza los campos permitidos.
     *
     * Campos actualizados:
     * - title
     * - content
     *
     * No modifica:
     * - id
     * - author
     * - state
     * - createdAt
     *
     * Estas decisiones pertenecen a la lógica del Service.
     *
     * @param dto datos enviados por el cliente para actualizar el post
     * @param post entidad existente obtenida desde la base de datos
     */
    public static void updateEntityFromDTO(UpdatePostRequestDTO dto, PostEntity post) {

        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
    }

    /**
     * Convierte una entidad PostEntity en un PostResponseDTO.
     *
     * Uso:
     * - Respuestas detalladas de la API.
     *
     * Ejemplos:
     * - GET /posts/{id}
     * - respuesta después de crear un post
     * - respuesta después de actualizar un post
     *
     * @param post entidad obtenida desde la base de datos
     * @return DTO con información completa del post
     */
    public static PostResponseDTO toPostResponseDTO(PostEntity post) {

        UserSummaryResponseDTO authorDTO = UserMapper.toUserSummaryResponseDto(post.getAuthor());

        return new PostResponseDTO(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getCreatedAt(),
                post.getUpdatedAt(),
                authorDTO
        );
    }

    /**
     * Convierte una entidad PostEntity en un PostSummaryResponseDTO.
     *
     * Uso:
     * - Listados de posts.
     *
     * Ejemplos:
     * - GET /posts
     * - GET /posts/author/{id}
     *
     * Este DTO contiene una versión resumida del post para
     * mejorar el rendimiento en respuestas grandes.
     *
     * @param post entidad obtenida desde la base de datos
     * @return DTO resumido para visualización en listas
     */
    public static PostSummaryResponseDTO toPostSummaryResponseDTO(PostEntity post) {

        return new PostSummaryResponseDTO(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getCreatedAt(),
                UserMapper.toUserSummaryResponseDto(post.getAuthor())
        );
    }
}