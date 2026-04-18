package com.mentormind.backend.seeders;

import com.mentormind.backend.entities.enums.Medal;
import com.mentormind.backend.entities.enums.Rol;
import com.mentormind.backend.entities.enums.State;
import com.mentormind.backend.entities.user.UserEntity;
import com.mentormind.backend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
/*
@Component
@Order(1)
public class UserSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository repo;

    @Override
    public void run(String... args) {

        if (repo.count() == 0) {

            // Teacher
            UserEntity teacher = new UserEntity();
            teacher.setId(null);
            teacher.setUsername("prof_garcia");
            teacher.setEmail("garcia@school.com");
            teacher.setPassword_hash("hash123");  // TODO CAMBIAR TEXTO PLANO POR TIPO DE CONTRASEÑA ENCRIPTADA
            teacher.setPuntuation(10);
            teacher.setRol(Rol.TEACHER);
            teacher.setState(State.ACTIVATED);
            teacher.setMedal(Medal.DIAMANTE);

            // Student
            UserEntity student = new UserEntity();
            student.setId(null);
            student.setUsername("juan123");
            student.setEmail("juan@school.com");
            student.setPassword_hash("hash456");  // TODO CAMBIAR TEXTO PLANO POR TIPO DE CONTRASEÑA ENCRIPTADA
            student.setPuntuation(1);
            student.setRol(Rol.STUDENT);
            student.setState(State.ACTIVATED);
            student.setMedal(Medal.BRONCE);


            repo.saveAll(List.of(teacher, student));

            System.out.println(">> Usuarios insertados.");
        }
    }
}


 */