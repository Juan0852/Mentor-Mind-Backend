package com.mentormind.backend.services;

import com.mentormind.backend.dtos.postDto.CreatePostRequestDTO;
import com.mentormind.backend.dtos.postDto.PostResponseDTO;
import com.mentormind.backend.dtos.postDto.PostSummaryResponseDTO;
import com.mentormind.backend.dtos.postDto.UpdatePostRequestDTO;
import com.mentormind.backend.entities.PostEntity;
import com.mentormind.backend.entities.UserEntity;
import com.mentormind.backend.entities.enums.State;
import com.mentormind.backend.exceptions.NotFoundException;
import com.mentormind.backend.mappers.PostMapper;
import com.mentormind.backend.repositories.PostRepository;
import com.mentormind.backend.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * POST SERVICE
 * =============================================================================
 * Servicio encargado de gestionar toda la lógica de negocio relacionada
 * con los posts dentro de la aplicación.
 *
 * Se utiliza en:
 * - Controladores REST relacionados con la gestión de posts.
 * - Operaciones de creación, consulta, actualización y gestión de estado.
 *
 * RESPONSABILIDADES PRINCIPALES:
 * -----------------------------------------------------------------------------
 * - Aplicar las reglas de negocio sobre los posts.
 * - Coordinar la interacción entre repositorios y mappers.
 * - Controlar la visibilidad de los posts según su estado (Soft Delete).
 * - Gestionar las relaciones entre Post y User.
 * - Validar permisos de los usuarios sobre sus propios posts.
 *
 * FUNCIONALIDADES PRINCIPALES:
 * -----------------------------------------------------------------------------
 * - Crear nuevos posts asociados a un usuario activo.
 * - Obtener listas de posts activos para visualización.
 * - Consultar el detalle completo de un post específico.
 * - Actualizar el contenido de un post existente.
 * - Desactivar posts utilizando el patrón Soft Delete.
 * - Reactivar posts previamente desactivados.
 *
 * REGLAS DE NEGOCIO IMPORTANTES:
 * -----------------------------------------------------------------------------
 * - Solo usuarios con estado ACTIVATED pueden crear posts.
 * - Solo el autor de un post puede editarlo o eliminarlo.
 * - Los posts desactivados no se muestran en consultas públicas.
 * - Un post solo puede reactivarse si su autor sigue activo.
 * - La eliminación de posts se realiza mediante Soft Delete
 *   cambiando el estado a DESACTIVATED.
 *
 * ARQUITECTURA Y RESPONSABILIDADES:
 * -----------------------------------------------------------------------------
 * - Controller:
 *      Maneja las solicitudes HTTP y delega la lógica al Service.
 *
 * - Service (esta clase):
 *      Implementa las reglas de negocio y coordina las operaciones.
 *
 * - Repository:
 *      Accede a la base de datos utilizando Spring Data JPA.
 *
 * - Mapper:
 *      Convierte entre entidades del dominio y DTOs utilizados
 *      en las respuestas de la API.
 *
 * TRANSACCIONALIDAD:
 * -----------------------------------------------------------------------------
 * Los métodos que modifican datos utilizan la anotación @Transactional
 * para asegurar consistencia en las operaciones de base de datos.
 *
 * ENTIDADES RELACIONADAS:
 * -----------------------------------------------------------------------------
 * - PostEntity
 * - UserEntity
 *
 * DTOs UTILIZADOS:
 * -----------------------------------------------------------------------------
 * - CreatePostRequestDTO
 * - UpdatePostRequestDTO
 * - PostResponseDTO
 * - PostSummaryResponseDTO
 *
 * PATRONES UTILIZADOS:
 * -----------------------------------------------------------------------------
 * - DTO Pattern
 * - Soft Delete Pattern
 * - Service Layer Pattern
 * - Repository Pattern
 */
@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    // Inyección por constructor
    public PostService(PostRepository postRepository,
                       UserRepository userRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }


    /**
     * Obtiene todos los posts que se encuentran en estado ACTIVATED.
     *
     * Funcionalidad:
     * - Consulta el repositorio buscando únicamente los posts activos
     *   (aplicando la lógica de soft delete).
     * - Transforma cada entidad PostEntity en un PostSummaryResponseDTO.
     * - Devuelve una lista resumida de posts para visualización en listados.
     *
     * Reglas aplicadas:
     * - Solo se devuelven posts cuyo estado sea ACTIVATED.
     * - No se exponen entidades directamente, solo DTOs.
     *
     * Rol en la arquitectura:
     * - El Service define la regla de negocio (solo activos).
     * - El Repository ejecuta la consulta.
     * - El Mapper transforma entidad → DTO.
     *
     * @return Lista de PostSummaryResponseDTO con los posts activos.
     */
    public List<PostSummaryResponseDTO> findAllActivePosts() {
        List<PostEntity> activePosts = postRepository.findByState(State.ACTIVATED);

                return activePosts.stream()
                .map(PostMapper::toPostSummaryResponseDTO)
                .toList();
    }

    /**
     * Obtiene el detalle completo de un post específico por su ID,
     * siempre que se encuentre en estado ACTIVATED.
     *
     * Funcionalidad:
     * - Busca un post por su identificador y estado ACTIVATED.
     * - Si el post no existe o está desactivado, lanza una excepción.
     * - Convierte la entidad encontrada en un PostResponseDTO.
     *
     * Reglas aplicadas:
     * - No se pueden consultar posts desactivados (soft delete).
     * - Se utiliza búsqueda directa por ID y estado para evitar validaciones manuales.
     *
     * Rol en la arquitectura:
     * - El Service controla la lógica de visibilidad.
     * - El Repository filtra por ID y estado.
     * - El Mapper convierte la entidad en DTO de detalle.
     *
     * @param id Identificador único del post.
     * @return PostResponseDTO con la información completa del post.
     * @throws NotFoundException si el post no existe o no está activo.
     */
    public PostResponseDTO getPostById(Long id) {

        if(id == null){
            throw new IllegalArgumentException("El id no puede ser nulo");
        }

        PostEntity post = postRepository.findByIdAndState(id, State.ACTIVATED)
                .orElseThrow(() -> new NotFoundException("Post no encontrado con ID: " + id));

        return PostMapper.toPostResponseDTO(post);
    }

    /**
     * Obtiene todos los posts activos pertenecientes a un autor específico.
     *
     * Funcionalidad:
     * - Consulta el repositorio buscando posts por ID del autor y estado ACTIVATED.
     * - Convierte cada entidad PostEntity en un PostSummaryResponseDTO.
     * - Devuelve la lista resultante (puede estar vacía).
     *
     * Reglas aplicadas:
     * - Solo se muestran posts activos.
     * - No se lanza excepción si no existen posts; se devuelve lista vacía.
     * - Se asume que si un usuario fue desactivado correctamente,
     *   sus posts ya se encuentran desactivados.
     *
     * Rol en la arquitectura:
     * - El Service define qué se puede consultar (posts activos).
     * - El Repository ejecuta la consulta optimizada.
     * - El Mapper transforma entidad → DTO.
     *
     * @param userId Identificador del autor.
     * @return Lista de PostSummaryResponseDTO asociados al autor.
     */
    public List<PostSummaryResponseDTO> getPostByAuthor(Long userId) {

        // No validamos Usuario aquí.
        // Porque si el usuario fue desactivado correctamente, sus posts ya estarán desactivados.
        List<PostEntity> posts = postRepository.findByAuthorIdAndState(userId, State.ACTIVATED);

        if (posts.isEmpty()){
            throw new NotFoundException("No existen posts activos para el usuario con ID: " + userId);
        }

        return posts.stream()
                .map(PostMapper::toPostSummaryResponseDTO)
                .toList();
    }

    /**
     * CREATE POST
     * -----------------------------------------------------------------------------
     * Crea un nuevo post asociado a un usuario existente.
     *
     * Se utiliza en:
     * - Endpoint POST /posts
     *
     * Funcionalidad:
     * - Valida que el DTO recibido no sea nulo.
     * - Busca el usuario autor en la base de datos.
     * - Verifica que el usuario se encuentre en estado ACTIVATED.
     * - Convierte el DTO en una entidad PostEntity.
     * - Establece la relación bidireccional entre Post y User.
     * - Persiste el nuevo post utilizando la relación con el usuario.
     *
     * IMPORTANTE:
     * - Solo usuarios ACTIVATED pueden crear posts.
     * - La relación Post → User se establece en la capa Service.
     * - El autor del post se determina a partir del usuario autenticado,
     *   no desde el DTO enviado por el cliente.
     *
     * Responsabilidad en la arquitectura:
     * - El Service gestiona la lógica de negocio de creación.
     * - El Repository persiste los datos.
     * - El Mapper transforma DTO → Entidad → DTO.
     *
     * @param dto Datos necesarios para crear el post.
     * @param userId Identificador del usuario que crea el post.
     * @return PostResponseDTO con el post creado.
     */
    @Transactional
    public PostResponseDTO createPost(CreatePostRequestDTO dto, Long userId) {

        // Validacion basica del DTO
        if (dto == null){
            throw new IllegalArgumentException("El DTO no puede ser nulo");
        }

        // Buscar author
        UserEntity author = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found with ID: " + userId));

        // Verificar que el usuario este activo
        if (author.getState() != State.ACTIVATED) {
            throw new IllegalArgumentException("Un usuario desactivado no puede crear posts");
        }

        // Mapear DTO -> Entidad
        PostEntity post = PostMapper.toEntity(dto);

        // Configurar relacion Bidireccional
        post.setAuthor(author);
        author.getPosts().add(post);    

        //Guardar usando cascade desde el usuario
        postRepository.save(post);

        // Devolver ResponseDTO
        return PostMapper.toPostResponseDTO(post);
    }

    /**
     * UPDATE POST
     * -----------------------------------------------------------------------------
     * Actualiza el contenido de un post existente.
     *
     * Se utiliza en:
     * - Endpoint PUT /posts/{id}
     *
     * Funcionalidad:
     * - Valida que el DTO no sea nulo.
     * - Busca el post por su ID y estado ACTIVATED.
     * - Verifica que el usuario que realiza la operación sea el autor del post.
     * - Actualiza los campos permitidos (title y content).
     *
     * IMPORTANTE:
     * - Solo el autor del post puede editarlo.
     * - No se permite modificar el autor ni otros campos sensibles.
     * - La actualización se realiza sobre la entidad existente.
     *
     * Responsabilidad en la arquitectura:
     * - El Service aplica las reglas de negocio de edición.
     * - El Repository proporciona la entidad a modificar.
     * - JPA se encarga de persistir los cambios mediante Dirty Checking.
     *
     * @param dto Datos actualizados del post.
     * @param postId Identificador del post.
     * @param editorUserId Identificador del usuario que realiza la edición.
     * @return PostResponseDTO con la información actualizada.
     */
    @Transactional
    public PostResponseDTO updatePost(UpdatePostRequestDTO dto, Long postId, Long editorUserId) {

        // Validación básica del DTO
        if (dto == null) {
            throw new IllegalArgumentException("El DTO no puede ser nulo");
        }

        // Buscar el post activo
        PostEntity post = postRepository.findByIdAndState(postId, State.ACTIVATED)
                .orElseThrow(() ->
                        new NotFoundException("No existen posts con ese ID o no están activos: " + postId)
                );

        // Validación de que el editor sea el autor
        if (!post.getAuthor().getId().equals(editorUserId)) {
            throw new IllegalStateException("Solo el autor puede editar el post");
        }

        // Aplicar cambios
        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());

        PostMapper.updateEntityFromDTO(dto, post);

        // Devolver ResponseDTO
        return PostMapper.toPostResponseDTO(post);
    }

    /**
     * SOFT DELETE POST
     * -----------------------------------------------------------------------------
     * Desactiva un post existente sin eliminarlo físicamente de la base de datos.
     *
     * Se utiliza en:
     * - Endpoint DELETE /posts/{id}
     *
     * Funcionalidad:
     * - Verifica que el ID del post sea válido.
     * - Busca el post en estado ACTIVATED.
     * - Valida que el usuario que realiza la operación sea el autor.
     * - Cambia el estado del post a DESACTIVATED.
     *
     * IMPORTANTE:
     * - Se aplica el patrón Soft Delete.
     * - El post permanece en la base de datos pero deja de ser visible.
     * - Solo el autor puede eliminar su propio post.
     *
     * Responsabilidad en la arquitectura:
     * - El Service controla las reglas de negocio de eliminación.
     * - El Repository obtiene la entidad a modificar.
     * - JPA persiste el cambio de estado automáticamente.
     *
     * @param postId Identificador del post a desactivar.
     * @param userId Identificador del usuario que realiza la acción.
     */
    @Transactional
    public void softDelete(Long postId, Long userId) {

        // Verificamos que si el post existe o es correcto el ID
        if (postId == null) {
            throw new IllegalArgumentException("El id del post no puede ser nulo");
        }

        // Buscamos si el post esta ACTIVATED
        PostEntity post = postRepository.findByIdAndState(postId, State.ACTIVATED)
                .orElseThrow(() ->
                        new NotFoundException("No existe un post activo con ese id: " + postId)
                );

        // Verificamos quien puede eliminar el post
        if (!post.getAuthor().getId().equals(userId)) {
            throw new IllegalArgumentException("Solo el autor puede eliminar el post");
        }

        // Cambiamos el estado
        post.setState(State.DESACTIVATED);
    }

    /**
     * ACTIVATE POST
     * -----------------------------------------------------------------------------
     * Reactiva un post previamente desactivado.
     *
     * Se utiliza en:
     * - Endpoint PATCH /posts/{id}/activate
     *
     * Funcionalidad:
     * - Verifica que el ID del post sea válido.
     * - Busca el post en estado DESACTIVATED.
     * - Valida que el usuario que realiza la operación sea el autor.
     * - Verifica que el autor se encuentre en estado ACTIVATED.
     * - Cambia el estado del post a ACTIVATED.
     *
     * IMPORTANTE:
     * - Un post solo puede ser reactivado si su autor está activo.
     * - Se mantiene la consistencia del dominio:
     *   usuario desactivado → posts desactivados.
     *
     * Responsabilidad en la arquitectura:
     * - El Service controla la lógica de reactivación.
     * - El Repository obtiene el post a modificar.
     * - JPA persiste el cambio mediante Dirty Checking.
     *
     * @param postId Identificador del post a reactivar.
     * @param userId Identificador del usuario que realiza la acción.
     */
    @Transactional
    public PostResponseDTO activatePost(Long postId, Long userId) {

        // Validamos que postId no sea invalido
        if (postId == null){
            throw new RuntimeException("El id del post no puede ser nulo");
        }

        // Buscamos si el post esta ACTIVATED
        PostEntity post = postRepository.findByIdAndState(postId, State.DESACTIVATED)
                .orElseThrow(() ->
                        new NotFoundException("No existe un post desactivado con id:" + postId)
                );

        // Verificamos quien puede reactivar el post
        if (!post.getAuthor().getId().equals(userId)) {
            throw new IllegalArgumentException("Solor el autor puede activar el post");
        }

        // Verificamos el estado del usurario
        if(post.getAuthor().getState() != State.ACTIVATED) {
            throw new IllegalArgumentException("Un usuario desactivado no puede activar sus posts");
        }

        // Cambiamos el estado
        post.setState(State.ACTIVATED);

        // Devolvemos respuesta
        return PostMapper.toPostResponseDTO(post);
    }

    /**
     * SOFT DELETE POSTS BY USER
     * -----------------------------------------------------------------------------
     * Desactiva todos los posts pertenecientes a un usuario específico mediante
     * una operación de actualización en bloque.
     *
     * Se utiliza en:
     * - UserService.softDeleteUser(Long userId)
     *
     * Funcionalidad:
     * - Ejecuta una operación de actualización directa en base de datos.
     * - Cambia el estado de todos los posts del usuario a DESACTIVATED.
     * - Evita cargar las entidades PostEntity en memoria.
     *
     * IMPORTANTE:
     * - Este metodo se utiliza cuando un usuario es desactivado en el sistema.
     * - Garantiza la consistencia del dominio:
     *      usuario desactivado → sus posts también se desactivan.
     * - Utiliza una query de actualización masiva para mejorar el rendimiento.
     *
     * RENDIMIENTO:
     * - Se ejecuta una única consulta UPDATE en base de datos.
     * - Es más eficiente que recuperar todos los posts y actualizarlos
     *   individualmente mediante múltiples operaciones.
     *
     * TRANSACCIONALIDAD:
     * - El metodo está anotado con @Transactional para asegurar que la
     *   operación se ejecute dentro de una transacción consistente.
     *
     * @param userId Identificador del usuario cuyos posts serán desactivados.
     */
    @Transactional
    public void desactivarPostsDeUsuario(Long userId) {

        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        postRepository.softDeleteByAuthorId(userId);
    }
}