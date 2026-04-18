package com.mentormind.backend.seeders;

import com.mentormind.backend.entities.post.PostEntity;
import com.mentormind.backend.entities.user.UserEntity;
import com.mentormind.backend.repositories.post.PostRepository;
import com.mentormind.backend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
/*
@Component
@Order(2)
public class PostSeeder implements CommandLineRunner {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
        if (postRepository.count() == 0) {
            seedPosts();
        }
    }

    private void seedPosts() {
        UserEntity teacher = userRepository.findByUsername("prof_garcia")
                .orElseThrow(() -> new RuntimeException("Teacher no encontrado"));

        UserEntity student = userRepository.findByUsername("juan123")
                .orElseThrow(() -> new RuntimeException("Student no encontrado"));

        postRepository.save(PostEntity.builder()
                .title("Introducción a Spring Boot")
                .content("Spring Boot facilita la creación de aplicaciones Java...")
                .author(teacher)
                .build());

        postRepository.save(PostEntity.builder()
                .title("Patrones de diseño en Java")
                .content("Los patrones de diseño son soluciones reutilizables...")
                .author(teacher)
                .build());

        postRepository.save(PostEntity.builder()
                .title("Mi primer proyecto con Spring Boot")
                .content("Hoy completé mi primer proyecto...")
                .author(student)
                .build());

        System.out.println("PostSeeder: Posts creados");
    }
}

 */