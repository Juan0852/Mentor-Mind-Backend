package com.mentormind.backend.entities.enums;

/**
 * Opciones de filtro para el feed principal.
 *
 * FEATURED representa destacados, el feed tipo "para ti". Por ahora devuelve
 * todos los posts activos porque todavía no existe algoritmo de recomendacion.
 * NEW representa publicaciones nuevas de los ultimos 15 dias ordenadas por
 * fecha de creacion descendente.
 * FRIENDS representa publicaciones de usuarios con amistad aceptada.
 */
public enum FeedFilterTab {
    FEATURED,
    NEW,
    FRIENDS
}
