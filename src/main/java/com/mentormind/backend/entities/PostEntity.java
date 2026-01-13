package com.mentormind.backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

public class PostEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)   /// Indica que muchos Posts pertenecen a un Usuario
    @JoinColumn(name = "author_id", nullable = false)  /// Columna FK en la tabla "posts"
    private UserEntity author;


    @Column(nullable = false, length = 500)
    private String title;

    @Column(nullable = false)
    private String content;

    @Column
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private State state = State.ACTIVATED;

    // --- Soft delete basado en estado ---
    public void deactivate() {
        this.state = State.DESACTIVATED;
        this.setStateChangedAt(LocalDateTime.now());
    }

    public void activate() {
        this.state = State.ACTIVATED;
    }

}
