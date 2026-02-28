package com.mentormind.backend.services;

import com.mentormind.backend.repositories.PostRepository;
import com.mentormind.backend.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PostService implements IPostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    // 🔹 Inyección por constructor
    public PostService(PostRepository postRepository,
                       UserRepository userRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<PostDTO> mostrarPostsActivos() {
        return postRepository.findByState(State.ACTIVATED)
                .stream()
                .map(Mappers::toPostDTO)
                .toList();
    }

    @Override
    public PostDTO obtenerPostPorId(Long id) {
        PostEntity post = postRepository.findByIdAndState(id, State.ACTIVATED)
                .orElseThrow(() -> new NotFoundException("Post no encontrado con ID: " + id));
        return Mappers.toPostDTO(post);
    }

    @Override
    public List<PostDTO> obtenerPostsPorUsuario(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado con ID: " + userId));

        List<PostEntity> posts = postRepository.findByAuthorIdAndState(userId, State.ACTIVATED);

        return posts.stream()
                .map(Mappers::toPostDTO)
                .collect(Collectors.toList());
    }

    @Override
    public PostDTO crearPost(PostDTO postDTO) {
        UserEntity author = userRepository.findById(postDTO.getAuthor().getId())
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));

        PostEntity post = PostEntity.builder()
                .title(postDTO.getTitle())
                .content(postDTO.getContent())
                .author(author)
                .state(State.ACTIVATED)
                .build();

        author.addPost(post);
        userRepository.save(author);

        return Mappers.toPostDTO(post);
    }

    @Override
    public PostDTO actualizarPost(Long id, PostDTO postDTO) {
        PostEntity post = postRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Post no encontrado"));

        post.setTitle(postDTO.getTitle());
        post.setContent(postDTO.getContent());

        PostEntity updatedPost = postRepository.save(post);
        return Mappers.toPostDTO(updatedPost);
    }

    @Override
    public void eliminarPost(Long id) {
        PostEntity post = postRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Post no encontrado"));

        post.deactivate();
        postRepository.save(post);
    }

    public void activarPost(Long id) {
        PostEntity post = postRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Post no encontrado"));

        post.activate();
        postRepository.save(post);
    }

    // Aquí luego podrías meter:
    // public void desactivarPostsDeUsuario(Long userId) { ... }
}