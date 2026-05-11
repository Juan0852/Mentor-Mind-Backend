package com.mentormind.backend.entities.enums;

public enum MedalCondition {

    FIRST_POST("Primera publicacion", "Crea tu primera publicacion", Medal.BRONCE),
    FIVE_POSTS("Escritor activo", "Publica 5 veces", Medal.PLATA),
    FIRST_FRIEND("Primer amigo", "Acepta tu primera solicitud de amistad", Medal.PLATA),
    TEN_FRIENDS("Popular", "Ten 10 amigos aceptados", Medal.ORO),
    FIRST_COURSE_PUBLISHED("Profesor principiante", "Publica tu primer curso", Medal.ORO),
    FIRST_COURSE_ENROLLED("Estudiante dedicado", "Inscribete en tu primer curso", Medal.PLATA),
    FIFTY_STARS("Popular en la comunidad", "Recibe 50 estrellas en tus publicaciones", Medal.PLATINO);

    private final String name;
    private final String description;
    private final Medal tier;

    MedalCondition(String name, String description, Medal tier) {
        this.name = name;
        this.description = description;
        this.tier = tier;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Medal getTier() { return tier; }
}