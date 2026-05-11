package com.mentormind.backend.services;

import com.mentormind.backend.dtos.courseDto.CourseSummaryResponseDTO;
import com.mentormind.backend.dtos.postDto.CommentResponseDTO;
import com.mentormind.backend.dtos.postDto.CreateCommentRequestDTO;
import com.mentormind.backend.dtos.postDto.CreatePostRequestDTO;
import com.mentormind.backend.dtos.postDto.CreatePostReportRequestDTO;
import com.mentormind.backend.entities.enums.FeedFilterTab;
import com.mentormind.backend.dtos.postDto.PostResponseDTO;
import com.mentormind.backend.dtos.postDto.PostReportResponseDTO;
import com.mentormind.backend.dtos.postDto.PostSummaryResponseDTO;
import com.mentormind.backend.dtos.postDto.UpdatePostRequestDTO;
import com.mentormind.backend.entities.course.CourseEntity;
import com.mentormind.backend.entities.enums.NotificationType;
import com.mentormind.backend.entities.enums.PostType;
import com.mentormind.backend.entities.post.PostEntity;
import com.mentormind.backend.entities.post.PostStarEntity;
import com.mentormind.backend.entities.user.UserEntity;
import com.mentormind.backend.entities.enums.FriendshipStatus;
import com.mentormind.backend.entities.enums.State;
import com.mentormind.backend.exceptions.BadRequestException;
import com.mentormind.backend.exceptions.ForbiddenActionException;
import com.mentormind.backend.exceptions.NotFoundException;
import com.mentormind.backend.mappers.CommentMapper;
import com.mentormind.backend.mappers.CourseMapper;
import com.mentormind.backend.mappers.PostMapper;
import com.mentormind.backend.mappers.PostReportMapper;
import com.mentormind.backend.repositories.course.CourseEnrollmentRepository;
import com.mentormind.backend.repositories.course.CourseRepository;
import com.mentormind.backend.repositories.post.CommentRepository;
import com.mentormind.backend.repositories.post.PostReportRepository;
import com.mentormind.backend.repositories.post.PostRepository;
import com.mentormind.backend.repositories.post.PostStarRepository;
import com.mentormind.backend.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * POST SERVICE
 * =============================================================================
 * Servicio encargado de gestionar toda la lógica de negocio relacionada
 * con los posts dentro de la aplicación.
 * Se utiliza en:
 * - Controladores REST relacionados con la gestión de posts.
 * - Operaciones de creación, consulta, actualización y gestión de estado.
 * RESPONSABILIDADES PRINCIPALES:
 * -----------------------------------------------------------------------------
 * - Aplicar las reglas de negocio sobre los posts.
 * - Coordinar la interacción entre repositorios y mappers.
 * - Controlar la visibilidad de los posts según su estado (Soft Delete).
 * - Gestionar las relaciones entre Post y User.
 * - Validar permisos de los usuarios sobre sus propios posts.
 * FUNCIONALIDADES PRINCIPALES:
 * -----------------------------------------------------------------------------
 * - Crear nuevos posts asociados a un usuario activo.
 * - Obtener listas de posts activos para visualización.
 * - Consultar el detalle completo de un post específico.
 * - Actualizar el contenido de un post existente.
 * - Desactivar posts utilizando el patrón Soft Delete.
 * - Reactivar posts previamente desactivados.
 * REGLAS DE NEGOCIO IMPORTANTES:
 * -----------------------------------------------------------------------------
 * - Solo usuarios con estado ACTIVATED pueden crear posts.
 * - Solo el autor de un post puede editarlo o eliminarlo.
 * - Los posts desactivados no se muestran en consultas públicas.
 * - Un post solo puede reactivarse si su autor sigue activo.
 * - La eliminación de posts se realiza mediante Soft Delete
 *   cambiando el estado a DESACTIVATED.
 * ARQUITECTURA Y RESPONSABILIDADES:
 * -----------------------------------------------------------------------------
 * - Controller:
 *      Maneja las solicitudes HTTP y delega la lógica al Service.
 * - Service (esta clase):
 *      Implementa las reglas de negocio y coordina las operaciones.
 * - Repository:
 *      Accede a la base de datos utilizando Spring Data JPA.
 * - Mapper:
 *      Convierte entre entidades del dominio y DTOs utilizados
 *      en las respuestas de la API.
 * TRANSACCIONALIDAD:
 * -----------------------------------------------------------------------------
 * Los métodos que modifican datos utilizan la anotación @Transactional
 * para asegurar consistencia en las operaciones de base de datos.
 * ENTIDADES RELACIONADAS:
 * -----------------------------------------------------------------------------
 * - PostEntity
 * - UserEntity
 * DTOs UTILIZADOS:
 * -----------------------------------------------------------------------------
 * - CreatePostRequestDTO
 * - UpdatePostRequestDTO
 * - PostResponseDTO
 * - PostSummaryResponseDTO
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
    private final CommentRepository commentRepository;
    private final PostStarRepository postStarRepository;
    private final PostReportRepository postReportRepository;
    private final UserProgressService userProgressService;
    private final CourseRepository courseRepository;
    private final CourseEnrollmentRepository courseEnrollmentRepository;
    private final NotificationService notificationService;
    private final MedalService medalService;

    public PostService(PostRepository postRepository,
                       UserRepository userRepository,
                       CommentRepository commentRepository,
                       PostStarRepository postStarRepository,
                       PostReportRepository postReportRepository,
                       UserProgressService userProgressService,
                       CourseRepository courseRepository,
                       CourseEnrollmentRepository courseEnrollmentRepository,
                       NotificationService notificationService,
                       MedalService medalService) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.commentRepository = commentRepository;
        this.postStarRepository = postStarRepository;
        this.postReportRepository = postReportRepository;
        this.userProgressService = userProgressService;
        this.courseRepository = courseRepository;
        this.courseEnrollmentRepository = courseEnrollmentRepository;
        this.notificationService = notificationService;
        this.medalService = medalService;
    }


    /**
     * Obtiene todos los posts que se encuentran en estado ACTIVATED.
     * Funcionalidad:
     * - Consulta el repositorio buscando únicamente los posts activos
     *   (aplicando la lógica de soft delete).
     * - Transforma cada entidad PostEntity en un PostSummaryResponseDTO.
     * - Devuelve una lista resumida de posts para visualización en listados.
     * Reglas aplicadas:
     * - Solo se devuelven posts cuyo estado sea ACTIVATED.
     * - No se exponen entidades directamente, solo DTOs.
     * Rol en la arquitectura:
     * - El Service define la regla de negocio (solo activos).
     * - El Repository ejecuta la consulta.
     * - El Mapper transforma entidad → DTO.
     * @return Lista de PostSummaryResponseDTO con los posts activos.
     */
    public Page<PostSummaryResponseDTO> findFeedPosts(FeedFilterTab filter, Long userId, Pageable pageable) {
        FeedFilterTab selectedFilter = filter == null ? FeedFilterTab.FEATURED : filter;

        Page<PostEntity> activePosts = switch (selectedFilter) {
            case FEATURED -> postRepository.findByState(State.ACTIVATED, pageable);
            case NEW -> postRepository.findByStateAndCreatedAtAfterOrderByCreatedAtDesc(
                    State.ACTIVATED,
                    LocalDateTime.now().minusDays(15),
                    pageable
            );
            case FRIENDS -> postRepository.findFriendFeedPosts(
                    userId,
                    State.ACTIVATED,
                    FriendshipStatus.ACCEPTED,
                    pageable
            );
        };

        return activePosts.map(this::toPostSummaryResponseDTO);
    }

    /**
     * Obtiene el detalle completo de un post específico por su ID,
     * siempre que se encuentre en estado ACTIVATED.
     * Funcionalidad:
     * - Busca un post por su identificador y estado ACTIVATED.
     * - Si el post no existe o está desactivado, lanza una excepción.
     * - Convierte la entidad encontrada en un PostResponseDTO.
     * Reglas aplicadas:
     * - No se pueden consultar posts desactivados (soft delete).
     * - Se utiliza búsqueda directa por ID y estado para evitar validaciones manuales.
     * Rol en la arquitectura:
     * - El Service controla la lógica de visibilidad.
     * - El Repository filtra por ID y estado.
     * - El Mapper convierte la entidad en DTO de detalle.
     * @param id Identificador único del post.
     * @return PostResponseDTO con la información completa del post.
     * @throws NotFoundException si el post no existe o no está activo.
     */
    public PostResponseDTO getPostById(Long id) {

        if(id == null){
            throw new BadRequestException("El id no puede ser nulo");
        }

        PostEntity post = postRepository.findByIdAndState(id, State.ACTIVATED)
                .orElseThrow(() -> new NotFoundException("Post no encontrado con ID: " + id));

        return toPostResponseDTO(post);
    }

    /**
     * Obtiene todos los posts activos pertenecientes a un autor específico.
     * Funcionalidad:
     * - Consulta el repositorio buscando posts por ID del autor y estado ACTIVATED.
     * - Convierte cada entidad PostEntity en un PostSummaryResponseDTO.
     * - Devuelve la lista resultante (puede estar vacía).
     * Reglas aplicadas:
     * - Solo se muestran posts activos.
     * - No se lanza excepción si no existen posts; se devuelve lista vacía.
     * - Se asume que si un usuario fue desactivado correctamente,
     *   sus posts ya se encuentran desactivados.
     * Rol en la arquitectura:
     * - El Service define qué se puede consultar (posts activos).
     * - El Repository ejecuta la consulta optimizada.
     * - El Mapper transforma entidad → DTO.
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
                .map(this::toPostSummaryResponseDTO)
                .toList();
    }

    /**
     * CREATE POST
     * -----------------------------------------------------------------------------
     * Crea un nuevo post asociado a un usuario existente.
     * Se utiliza en:
     * - Endpoint POST /posts
     * Funcionalidad:
     * - Valida que el DTO recibido no sea nulo.
     * - Busca el usuario autor en la base de datos.
     * - Verifica que el usuario se encuentre en estado ACTIVATED.
     * - Convierte el DTO en una entidad PostEntity.
     * - Establece la relación bidireccional entre Post y User.
     * - Persiste el nuevo post utilizando la relación con el usuario.
     * IMPORTANTE:
     * - Solo usuarios ACTIVATED pueden crear posts.
     * - La relación Post → User se establece en la capa Service.
     * - El autor del post se determina a partir del usuario autenticado,
     *   no desde el DTO enviado por el cliente.
     * Responsabilidad en la arquitectura:
     * - El Service gestiona la lógica de negocio de creación.
     * - El Repository persiste los datos.
     * - El Mapper transforma DTO → Entidad → DTO.
     * @param dto Datos necesarios para crear el post.
     * @param userId Identificador del usuario que crea el post.
     * @return PostResponseDTO con el post creado.
     */
    @Transactional
    public PostResponseDTO createPost(CreatePostRequestDTO dto, Long userId) {

        // Validacion basica del DTO
        if (dto == null){
            throw new BadRequestException("El DTO no puede ser nulo");
        }

        // Buscar author
        UserEntity author = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found with ID: " + userId));

        // Verificar que el usuario este activo
        if (author.getState() != State.ACTIVATED) {
            throw new BadRequestException("Un usuario desactivado no puede crear posts");
        }

        validatePostTypeByRole(dto.getPostType(), dto.getPrice());

        if (dto.getPostType() == PostType.COMMUNITY_POST && dto.getCategory() == null) {
            throw new BadRequestException("La categoria es obligatoria para publicaciones de comunidad");
        }

        // Mapear DTO -> Entidad
        PostEntity post = PostMapper.toEntity(dto);

        // Configurar relacion Bidireccional
        post.setAuthor(author);
        post.setState(State.ACTIVATED);
        author.getPosts().add(post);    

        //Guardar usando cascade desde el usuario
        postRepository.save(post);
        userProgressService.rewardPostCreation(author.getId());
        medalService.checkAndAwardMedals(author.getId());

        // Devolver ResponseDTO
        return toPostResponseDTO(post);
    }

    /**
     * UPDATE POST
     * -----------------------------------------------------------------------------
     * Actualiza el contenido de un post existente.
     * Se utiliza en:
     * - Endpoint PUT /posts/{id}
     * Funcionalidad:
     * - Valida que el DTO no sea nulo.
     * - Busca el post por su ID y estado ACTIVATED.
     * - Verifica que el usuario que realiza la operación sea el autor del post.
     * - Actualiza los campos permitidos del post.
     * IMPORTANTE:
     * - Solo el autor del post puede editarlo.
     * - No se permite modificar el autor ni otros campos sensibles.
     * - La actualización se realiza sobre la entidad existente.
     * Responsabilidad en la arquitectura:
     * - El Service aplica las reglas de negocio de edición.
     * - El Repository proporciona la entidad a modificar.
     * - JPA se encarga de persistir los cambios mediante Dirty Checking.
     * @param dto Datos actualizados del post.
     * @param postId Identificador del post.
     * @param editorUserId Identificador del usuario que realiza la edición.
     * @return PostResponseDTO con la información actualizada.
     */
    @Transactional
    public PostResponseDTO updatePost(UpdatePostRequestDTO dto, Long postId, Long editorUserId) {

        // Validación básica del DTO
        if (dto == null) {
            throw new BadRequestException("El DTO no puede ser nulo");
        }

        // Buscar el post activo
        PostEntity post = postRepository.findByIdAndState(postId, State.ACTIVATED)
                .orElseThrow(() ->
                        new NotFoundException("No existen posts con ese ID o no están activos: " + postId)
                );

        // Validación de que el editor sea el autor
        if (!post.getAuthor().getId().equals(editorUserId)) {
            throw new ForbiddenActionException("Solo el autor puede editar el post");
        }

        if (dto.getPostType() != null) {
            validatePostTypeByRole(dto.getPostType(), dto.getPrice());
            if (dto.getPostType() == PostType.COMMUNITY_POST && dto.getCategory() == null) {
                throw new BadRequestException("La categoria es obligatoria para publicaciones de comunidad");
            }
        }

        PostMapper.updateEntityFromDTO(dto, post);

        // Devolver ResponseDTO
        return toPostResponseDTO(post);
    }

    @Transactional
    public CommentResponseDTO addComment(CreateCommentRequestDTO dto, Long postId, Long userId) {

        if (dto == null) {
            throw new BadRequestException("El DTO no puede ser nulo");
        }

        PostEntity post = findActivePostEntity(postId);
        UserEntity author = findActiveUserEntity(userId);

        var comment = CommentMapper.toEntity(dto, post, author);
        var savedComment = commentRepository.save(comment);

        if (!post.getAuthor().getId().equals(userId)) {
            notificationService.createNotification(
                    post.getAuthor().getId(),
                    NotificationType.NEW_COMMENT_ON_POST,
                    "Nuevo comentario en tu publicacion",
                    author.getUsername() + " ha comentado tu publicacion",
                    post.getId()
            );
        }

        return CommentMapper.toCommentResponseDTO(savedComment);
    }

    public Page<CommentResponseDTO> getCommentsByPostId(Long postId, Pageable pageable) {
        findActivePostEntity(postId);
        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId, pageable)
                .map(CommentMapper::toCommentResponseDTO);
    }

    @Transactional
    public void addStar(Long postId, Long userId) {

        PostEntity post = findActivePostEntity(postId);
        UserEntity user = findActiveUserEntity(userId);

        if (postStarRepository.existsByPostIdAndUserId(postId, userId)) {
            return;
        }

        PostStarEntity star = new PostStarEntity();
        star.setPost(post);
        star.setUser(user);

        postStarRepository.save(star);

        if (!post.getAuthor().getId().equals(userId)) {
            notificationService.createNotification(
                    post.getAuthor().getId(),
                    NotificationType.NEW_STAR_ON_POST,
                    "Nueva estrella en tu publicacion",
                    user.getUsername() + " le ha dado estrella a tu publicacion",
                    post.getId()
            );
        }

        medalService.checkAndAwardMedals(post.getAuthor().getId());
    }

    @Transactional
    public void removeStar(Long postId, Long userId) {

        PostEntity post = findActivePostEntity(postId);
        UserEntity user = findActiveUserEntity(userId);

        postStarRepository.findByPostIdAndUserId(postId, userId)
                .ifPresent(postStarRepository::delete);
    }

    @Transactional
    public PostReportResponseDTO reportPost(CreatePostReportRequestDTO dto, Long postId, Long reporterId) {

        if (dto == null) {
            throw new BadRequestException("El DTO no puede ser nulo");
        }

        PostEntity post = findActivePostEntity(postId);
        UserEntity reporter = findActiveUserEntity(reporterId);

        if (post.getAuthor().getId().equals(reporterId)) {
            throw new BadRequestException("No puedes reportar tu propio post");
        }

        if (postReportRepository.existsByPostIdAndReporterId(postId, reporterId)) {
            throw new BadRequestException("Ya reportaste este post");
        }

        var report = PostReportMapper.toEntity(dto, post, reporter);
        var savedReport = postReportRepository.save(report);

        return PostReportMapper.toPostReportResponseDTO(savedReport);
    }

    /**
     * SOFT DELETE POST
     * -----------------------------------------------------------------------------
     * Desactiva un post existente sin eliminarlo físicamente de la base de datos.
     * Se utiliza en:
     * - Endpoint DELETE /posts/{id}
     * Funcionalidad:
     * - Verifica que el ID del post sea válido.
     * - Busca el post en estado ACTIVATED.
     * - Valida que el usuario que realiza la operación sea el autor.
     * - Cambia el estado del post a DESACTIVATED.
     * IMPORTANTE:
     * - Se aplica el patrón Soft Delete.
     * - El post permanece en la base de datos pero deja de ser visible.
     * - Solo el autor puede eliminar su propio post.
     * Responsabilidad en la arquitectura:
     * - El Service controla las reglas de negocio de eliminación.
     * - El Repository obtiene la entidad a modificar.
     * - JPA persiste el cambio de estado automáticamente.
     * @param postId Identificador del post a desactivar.
     * @param userId Identificador del usuario que realiza la acción.
     */
    @Transactional
    public void softDelete(Long postId, Long userId) {

        // Verificamos que si el post existe o es correcto el ID
        if (postId == null) {
            throw new BadRequestException("El id del post no puede ser nulo");
        }

        // Buscamos si el post esta ACTIVATED
        PostEntity post = postRepository.findByIdAndState(postId, State.ACTIVATED)
                .orElseThrow(() ->
                        new NotFoundException("No existe un post activo con ese id: " + postId)
                );

        // Verificamos quien puede eliminar el post
        if (!post.getAuthor().getId().equals(userId)) {
            throw new ForbiddenActionException("Solo el autor puede eliminar el post");
        }

        // Cambiamos el estado
        post.setState(State.DESACTIVATED);

        if (post.getPostType() == PostType.COURSE_ANNOUNCEMENT && post.getCourse() != null) {
            CourseEntity course = courseRepository.findById(post.getCourse().getId()).orElse(null);
            if (course != null && course.getState() == State.ACTIVATED) {
                course.setState(State.DESACTIVATED);
                courseRepository.save(course);
            }
        }
    }

    /**
     * ACTIVATE POST
     * -----------------------------------------------------------------------------
     * Reactiva un post previamente desactivado.
     * Se utiliza en:
     * - Endpoint PATCH /posts/{id}/activate
     * Funcionalidad:
     * - Verifica que el ID del post sea válido.
     * - Busca el post en estado DESACTIVATED.
     * - Valida que el usuario que realiza la operación sea el autor.
     * - Verifica que el autor se encuentre en estado ACTIVATED.
     * - Cambia el estado del post a ACTIVATED.
     * IMPORTANTE:
     * - Un post solo puede ser reactivado si su autor está activo.
     * - Se mantiene la consistencia del dominio:
     *   usuario desactivado → posts desactivados.
     * Responsabilidad en la arquitectura:
     * - El Service controla la lógica de reactivación.
     * - El Repository obtiene el post a modificar.
     * - JPA persiste el cambio mediante Dirty Checking.
     * @param postId Identificador del post a reactivar.
     * @param userId Identificador del usuario que realiza la acción.
    */
    @Transactional
    public void activatePost(Long postId, Long userId) {

        // Validamos que postId no sea invalido
        if (postId == null){
            throw new BadRequestException("El id del post no puede ser nulo");
        }

        // Buscamos si el post esta ACTIVATED
        PostEntity post = postRepository.findByIdAndState(postId, State.DESACTIVATED)
                .orElseThrow(() ->
                        new NotFoundException("No existe un post desactivado con id:" + postId)
                );

        // Verificamos quien puede reactivar el post
        if (!post.getAuthor().getId().equals(userId)) {
            throw new ForbiddenActionException("Solo el autor puede activar el post");
        }

        // Verificamos el estado del usurario
        if(post.getAuthor().getState() != State.ACTIVATED) {
            throw new BadRequestException("Un usuario desactivado no puede activar sus posts");
        }

        // Cambiamos el estado
        post.setState(State.ACTIVATED);
    }

    /**
     * SOFT DELETE POSTS BY USER
     * -----------------------------------------------------------------------------
     * Desactiva todos los posts pertenecientes a un usuario específico mediante
     * una operación de actualización en bloque.
     * Se utiliza en:
     * - UserService.softDeleteUser(Long userId)
     * Funcionalidad:
     * - Ejecuta una operación de actualización directa en base de datos.
     * - Cambia el estado de todos los posts del usuario a DESACTIVATED.
     * - Evita cargar las entidades PostEntity en memoria.
     * IMPORTANTE:
     * - Este metodo se utiliza cuando un usuario es desactivado en el sistema.
     * - Garantiza la consistencia del dominio:
     *      usuario desactivado → sus posts también se desactivan.
     * - Utiliza una query de actualización masiva para mejorar el rendimiento.
     * RENDIMIENTO:
     * - Se ejecuta una única consulta UPDATE en base de datos.
     * - Es más eficiente que recuperar todos los posts y actualizarlos
     *   individualmente mediante múltiples operaciones.
     * TRANSACCIONALIDAD:
     * - El metodo está anotado con @Transactional para asegurar que la
     *   operación se ejecute dentro de una transacción consistente.
     * @param userId Identificador del usuario cuyos posts serán desactivados.
     */
    @Transactional
    public void desactivarPostsDeUsuario(Long userId) {

        if (userId == null) {
            throw new BadRequestException("El id del usuario no puede ser nulo");
        }

        postRepository.softDeleteByAuthorId(userId);
    }

    private PostResponseDTO toPostResponseDTO(PostEntity post) {
        CourseSummaryResponseDTO courseSummary = buildCourseSummary(post);
        return PostMapper.toPostResponseDTO(
                post,
                commentRepository.countByPostId(post.getId()),
                postStarRepository.countByPostId(post.getId()),
                courseSummary
        );
    }

    private PostSummaryResponseDTO toPostSummaryResponseDTO(PostEntity post) {
        CourseSummaryResponseDTO courseSummary = buildCourseSummary(post);
        return PostMapper.toPostSummaryResponseDTO(
                post,
                commentRepository.countByPostId(post.getId()),
                postStarRepository.countByPostId(post.getId()),
                courseSummary
        );
    }

    private CourseSummaryResponseDTO buildCourseSummary(PostEntity post) {
        CourseEntity course = post.getCourse();
        if (course == null) {
            return null;
        }
        Long enrollmentCount = courseEnrollmentRepository.countByCourseId(course.getId());
        LocalDateTime nextStart = calculateNextClassStart(course);
        String nextTitle = getNextClassTitle(course);
        return CourseMapper.toSummaryResponseDTO(course, enrollmentCount, nextStart, nextTitle);
    }

    private LocalDateTime calculateNextClassStart(CourseEntity course) {
        if (course.getClasses() == null || course.getClasses().isEmpty()) {
            return null;
        }
        LocalDateTime nextClass = null;
        for (var classEntity : course.getClasses()) {
            LocalDateTime candidate = nextOccurrence(classEntity.getRunDay(), classEntity.getStartTime());
            if (nextClass == null || candidate.isBefore(nextClass)) {
                nextClass = candidate;
            }
        }
        return nextClass;
    }

    private String getNextClassTitle(CourseEntity course) {
        if (course.getClasses() == null || course.getClasses().isEmpty()) {
            return null;
        }
        LocalDateTime nextTime = null;
        String nextTitle = null;
        for (var classEntity : course.getClasses()) {
            LocalDateTime candidate = nextOccurrence(classEntity.getRunDay(), classEntity.getStartTime());
            if (nextTime == null || candidate.isBefore(nextTime)) {
                nextTime = candidate;
                nextTitle = classEntity.getTitle();
            }
        }
        return nextTitle;
    }

    private LocalDateTime nextOccurrence(java.time.DayOfWeek dayOfWeek, java.time.LocalTime startTime) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime sameDayThisWeek = now.with(dayOfWeek).with(startTime);
        if (sameDayThisWeek.isAfter(now)) {
            return sameDayThisWeek;
        }
        return sameDayThisWeek.plusWeeks(1);
    }

    private PostEntity findActivePostEntity(Long postId) {
        if (postId == null) {
            throw new BadRequestException("El id del post no puede ser nulo");
        }

        return postRepository.findByIdAndState(postId, State.ACTIVATED)
                .orElseThrow(() -> new NotFoundException("No existe un post activo con ese id: " + postId));
    }

    private UserEntity findActiveUserEntity(Long userId) {
        if (userId == null) {
            throw new BadRequestException("El id del usuario no puede ser nulo");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado con ID: " + userId));

        if (user.getState() != State.ACTIVATED) {
            throw new BadRequestException("Un usuario desactivado no puede realizar esta accion");
        }

        return user;
    }

    private void validatePostTypeByRole(PostType postType, BigDecimal price) {
        if (postType == null) {
            throw new BadRequestException("El tipo de post es obligatorio");
        }

        if (postType == PostType.COURSE_ANNOUNCEMENT) {
            throw new BadRequestException("Los anuncios de curso se crean exclusivamente a traves de POST /courses");
        }

        if (postType == PostType.COMMUNITY_POST && price != null) {
            throw new BadRequestException("Una publicacion de comunidad no debe tener precio");
        }
    }
}
