package com.mentormind.backend.entities;

import com.mentormind.backend.entities.enums.ProgrammingLanguage;
import com.mentormind.backend.entities.enums.State;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "posts")
public class PostEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Autor del post
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private UserEntity author;

    @NotBlank
    @Column(nullable = false, length = 500)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private State state;

    // Tecnologías usadas en el post (enum)
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "post_programming_languages",
            joinColumns = @JoinColumn(name = "post_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "language", nullable = false)
    private List<ProgrammingLanguage> programmingLanguages = new ArrayList<>();

    // ====== Constructores ======

    public PostEntity() {
    }

    public PostEntity(UserEntity author,
                      String title,
                      String content,
                      String imageUrl,
                      State state,
                      List<ProgrammingLanguage> programmingLanguages) {
        this.author = author;
        this.title = title;
        this.content = content;
        this.imageUrl = imageUrl;
        this.state = state;
        this.programmingLanguages = programmingLanguages;
    }

    // ====== Getters y setters ======

    public Long getId() {
        return id;
    }

    public UserEntity getAuthor() {
        return author;
    }

    public void setAuthor(UserEntity author) {
        this.author = author;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public List<ProgrammingLanguage> getProgrammingLanguages() {
        return programmingLanguages;
    }

    public void setProgrammingLanguages(List<ProgrammingLanguage> programmingLanguages) {
        this.programmingLanguages = programmingLanguages;
    }
}
