package com.mentormind.backend.services;
/*
import com.mentormind.backend.repositories.PostRepository;
import com.mentormind.backend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PostService implements IPostService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;


    /// Listar solo Posts Activos
    @Override
    public List<PostDTO> mostrarPostsActivos() {

        // Solo posts activos
        return postRepository.findByState(State.ACTIVATED)
                .stream()
                .map(Mappers::toPostDTO)
                .toList();
    }


    /// Obtener Post por ID (pero primero si esta activado)
    @Override
    public PostDTO obtenerPostPorId(Long id) {

        //Buscar directamente por Id y si esta activo
        PostEntity post = postRepository.findByIdAndState(id, State.ACTIVATED)
                .orElseThrow(() -> new NotFoundException("Post no encontrado con ID: " + id));

        return Mappers.toPostDTO(post);
    }

    /// Obtener Post por Usuario
    @Override
    public List<PostDTO> obtenerPostsPorUsuario(Long userId) {
        // Verificar que el usuario existe
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado con ID: " + userId));

        // Obtener sus posts menos los desactivados
        List<PostEntity> posts = postRepository.findByAuthorIdAndState(userId, State.ACTIVATED);

        // Convertir a DTOs
        return posts.stream()
                .map(Mappers::toPostDTO)
                .collect(Collectors.toList());
    }

    /// Crear un Post
    @Override
    public PostDTO crearPost(PostDTO postDTO) {

        // PASO 1: Validar que existe el autor
        UserEntity author = userRepository.findById(postDTO.getAuthor().getId())
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));

        // PASO 2: Crear nueva entidad
        PostEntity post = PostEntity.builder()
                .title(postDTO.getTitle())
                .content(postDTO.getContent())
                .author(author)
                .state(State.ACTIVATED)
                .build();

        // Sincroniza relación bidireccional
        author.addPost(post);

        // Guardar autor cascada guardará también el post
        userRepository.save(author);

        // PASO 5: Devolver DTO
        return Mappers.toPostDTO(post);
    }

    /// Actualizar un Post
    @Override
    public PostDTO actualizarPost(Long id, PostDTO postDTO) {

        // PASO 1: Buscar el post existente
        PostEntity post = postRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Post no encontrado"));

        // PASO 2: Actualizar campos
        post.setTitle(postDTO.getTitle());
        post.setContent(postDTO.getContent());

        // NO cambiamos el author - esto es importante por seguridad
        // Un usuario no debería poder cambiar el autor de un post al editarlo

        // PASO 3: Guardar cambios
        PostEntity updatedPost = postRepository.save(post);

        // PASO 4: Devolver DTO actualizado
        return Mappers.toPostDTO(updatedPost);
    }

    ///  "Eliminar" un Post (simplemente se hace un softDelete actualiza por asi decirlo el estado)
    @Override
    public void eliminarPost(Long id) {
        // PASO 1: Buscar el post
        PostEntity post = postRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Post no encontrado"));

        // PASO 2: "Eliminar"
        post.deactivate();
        postRepository.save(post);

    }

    /// Opcional para reactivar post (TODO PONERLO EN EL CONTROLLER)
    public void activarPost(Long id) {
        PostEntity post = postRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Post no encontrado"));

        post.activate();
        postRepository.save(post);
    }

}
*/