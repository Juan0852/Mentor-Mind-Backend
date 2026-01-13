package com.mentormind.backend.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "users")
public class UserEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String username;

    @Email
    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String password_hash;

    @Column(nullable = false)
    private Integer puntuation;


    @OneToMany(
            mappedBy = "author",      // Le dice a JPA: "La relación está mapeada (controlada) por el campo author en la clase PostEntity".
            cascade = CascadeType.ALL,   // propaga todas las operaciones del padre (usuario) a los hijos (posts).
            fetch = FetchType.LAZY    // Define CUÁNDO se cargan los posts desde la base de datos.
    )
    private List<PostEntity> posts = new ArrayList<>();  // Inicializar aquí

    // --- Métodos de sincronización de la relación ---
    public void addPost(PostEntity post) {
        posts.add(post);
        post.setAuthor(this);  // sincroniza el lado dueño
    }

    public void removePost(PostEntity post) {
        posts.remove(post);
        post.setAuthor(null);   // rompe la relación
    }


    // --- Soft delete basado en estado ---
    public void deactivate() {
        this.state = State.DESACTIVATED;
        this.setStateChangedAt(LocalDateTime.now()); // registramos la hora exacta
        this.posts.forEach(PostEntity::deactivate); // opcional: desactivar posts
    }

    public void activate() {
        this.state = State.ACTIVATED;
    }


    @Enumerated(EnumType.STRING)
    @Column
    private Medal medal;

    //Is STUDENT or TEACHER
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private State state = State.ACTIVATED;
}
