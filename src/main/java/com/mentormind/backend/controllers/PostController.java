package com.mentormind.backend.controllers;

import com.mentormind.backend.services.IPostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private IPostService postService;


    // ============ LISTAR TODOS LOS POSTS ============
    /**
     * GET /api/posts
     * Obtiene todos los posts
     */
    @GetMapping
    public ResponseEntity<List<PostDTO>> obtenerTodosLosPosts() {
        List<PostDTO> posts = postService.mostrarPostsActivos();

        if (posts.isEmpty()) {
            return ResponseEntity.noContent().build();  // 204 si no hay posts
        }

        return ResponseEntity.ok(posts);
    }


    // ============ OBTENER UN POST POR ID ============
    /**
     * GET /api/posts/{id}
     * Obtiene un post específico por su ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<PostDTO> obtenerPostPorId(@PathVariable Long id) {
        PostDTO post = postService.obtenerPostPorId(id);
        return ResponseEntity.ok(post);
    }


    // ============ OBTENER POSTS DE UN USUARIO ============
    /**
     * GET /api/posts/author/{userId}
     * Obtiene todos los posts de un usuario específico
     */
    @GetMapping("/author/{userId}")
    public ResponseEntity<List<PostDTO>> obtenerPostsPorUsuario(@PathVariable Long userId) {
        List<PostDTO> posts = postService.obtenerPostsPorUsuario(userId);

        if (posts.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(posts);
    }


    // ============ CREAR POST ============
    /**
     * POST /api/posts
     * Crea un nuevo post
     */
    @PostMapping
    public ResponseEntity<PostDTO> crearPost(@RequestBody PostDTO postDTO) {
        PostDTO nuevoPost = postService.crearPost(postDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoPost);  // 201 Created
    }


    // ============ ACTUALIZAR POST ============
    /**
     * PUT /api/posts/{id}
     * Actualiza un post existente
     */
    @PutMapping("/{id}")
    public ResponseEntity<PostDTO> actualizarPost(
            @PathVariable Long id,
            @RequestBody PostDTO postDTO) {

        PostDTO postActualizado = postService.actualizarPost(id, postDTO);
        return ResponseEntity.ok(postActualizado);  // 200 OK
    }


    // ============ ELIMINAR POST ============
    /**
     * DELETE /api/posts/{id}
     * Elimina un post (soft delete)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarPost(@PathVariable Long id) {
        postService.eliminarPost(id);
        return ResponseEntity.noContent().build();  // 204 No Content
    }
}
