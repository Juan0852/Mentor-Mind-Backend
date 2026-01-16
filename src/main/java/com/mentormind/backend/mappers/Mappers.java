package com.mentormind.backend.mappers;

public class Mappers {

    // Mapeo de UserEntity a UserService
    public static UserDTO toDTO(UserEntity userEntity) {
        if (userEntity == null) return null;

        return UserDTO.builder()
                .id(userEntity.getId())
                .username(userEntity.getUsername())
                .email(userEntity.getEmail())
                .rol(userEntity.getRol())
                .build();
    }


    // Mapeo de PostEntity a PostService
    public static PostDTO toPostDTO(PostEntity postEntity) {
        if (postEntity == null) return null;

        return PostDTO.builder()
                .id(postEntity.getId())
                .title(postEntity.getTitle())
                .content(postEntity.getContent())
                .createdAt(postEntity.getCreatedAt())
                .updatedAt(postEntity.getUpdatedAt())
                .stateChangedAt(postEntity.getStateChangedAt())
                .author(postEntity.getAuthor() != null ? toAuthorDTO(postEntity.getAuthor()) : null)
                .build();
    }


    // UserEntity → AuthorDTO
    private static AuthorDTO toAuthorDTO(UserEntity user) {
        if (user == null) return null;

        return AuthorDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .rol(user.getRol())
                .build();
    }
}
