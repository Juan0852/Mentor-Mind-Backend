package com.mentormind.backend.entities.user;

import com.mentormind.backend.entities.BaseEntity;
import com.mentormind.backend.entities.enums.Medal;
import com.mentormind.backend.entities.post.PostEntity;
import com.mentormind.backend.entities.enums.Rol;
import com.mentormind.backend.entities.enums.State;
import com.mentormind.backend.entities.enums.ProgrammingLanguage;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;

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
    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password_hash;

    @Column(name = "profile_image_url")
    private String profileImageUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Integer puntuation;

    @OneToMany(
            mappedBy = "author",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY
    )
    private List<PostEntity> posts = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column
    private Medal medal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private State state;

    //Lista de lenguajes de programación (enum)
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "user_programming_languages",
            joinColumns = @JoinColumn(name = "user_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "language", nullable = false)
    private List<ProgrammingLanguage> programmingLanguages = new ArrayList<>();

    // ====== Constructores ======

    public UserEntity() {
    }

    public UserEntity(String username,
                      String email,
                      String password_hash,
                      String profileImageUrl,
                      Integer puntuation,
                      Medal medal,
                      Rol rol,
                      State state,
                      List<ProgrammingLanguage> programmingLanguages) {
        this.username = username;
        this.email = email;
        this.password_hash = password_hash;
        this.profileImageUrl = profileImageUrl;
        this.puntuation = puntuation;
        this.medal = medal;
        this.rol = rol;
        this.state = state;
        this.programmingLanguages = programmingLanguages;
    }

    // ====== Getters y setters ======

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword_hash() {
        return password_hash;
    }

    public void setPassword_hash(String password_hash) {
        this.password_hash = password_hash;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getPuntuation() {
        return puntuation;
    }

    public void setPuntuation(Integer puntuation) {
        this.puntuation = puntuation;
    }

    public List<PostEntity> getPosts() {
        return posts;
    }

    public void setPosts(List<PostEntity> posts) {
        this.posts = posts;
    }

    public Medal getMedal() {
        return medal;
    }

    public void setMedal(Medal medal) {
        this.medal = medal;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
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
