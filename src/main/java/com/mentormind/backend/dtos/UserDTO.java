package com.mentormind.backend.dtos;

import com.mentormind.backend.entities.Medal;
import com.mentormind.backend.entities.Rol;
import com.mentormind.backend.entities.State;

public class UserDTO {
    private Long id;
    private String username;
    private String email;
    /*private String password_hash;*/  // TODO CAMBIARLO CUANDO SE CREEN LOS DTOS DE REQUEST Y RESPONSE
    private Medal medal;
    private Rol rol;
    private State state;
}
