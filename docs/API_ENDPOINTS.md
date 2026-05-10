# MentorMind API Endpoints

Documentacion completa de los endpoints del backend de MentorMind.

Base URL:

```
http://localhost:8080
```

Autenticacion:

- Endpoints publicos: no requieren token.
- Endpoints protegidos: requieren header `Authorization: Bearer <token>`.
- Token: `POST /auth/login` o `POST /auth/register`.

---

## Auth

### POST `/auth/register`

Registra un usuario nuevo. No requiere autenticacion.

Request body:

```json
{
  "username": "JuanitoElpillo",
  "email": "dev_JuanitoElPillo@mentormind.com",
  "password": "Password123!",
  "profileImageUrl": "https://example.com/avatar.png",
  "rol": "STUDENT",
  "programmingLanguages": ["JAVA", "PYTHON", "JAVASCRIPT"]
}
```

| Campo | Tipo | Requerido | Descripcion |
|---|---|---|---|
| `username` | `String` | Si | Nombre visible. |
| `email` | `String` | Si | Email unico para login. |
| `password` | `String` | Si | Password en texto plano; el backend la cifra. |
| `profileImageUrl` | `String` | No | URL de imagen de perfil. |
| `rol` | `Rol` | Si | `STUDENT`, `TEACHER` o `ADMIN`. |
| `programmingLanguages` | `List<ProgrammingLanguage>` | No | Lenguajes conocidos. |

Response: `RegisterResponseDTO` con datos del usuario + token JWT.

### POST `/auth/login`

Autentica un usuario existente. No requiere autenticacion.

Request body:

```json
{
  "email": "dev_JuanitoElPillo@mentormind.com",
  "password": "Password123!"
}
```

| Campo | Tipo | Requerido | Descripcion |
|---|---|---|---|
| `email` | `String` | Si | Email del usuario. |
| `password` | `String` | Si | Password del usuario. |

Response: `LoginResponseDTO` con datos basicos + token JWT.

---

## Users

Todos los endpoints requieren autenticacion.

### GET `/users/me`

Devuelve el perfil completo del usuario autenticado.

Response: `UserMeResponseDTO`

```json
{
  "id": 1,
  "username": "JuanitoElpillo",
  "email": "dev_JuanitoElPillo@mentormind.com",
  "profileImageUrl": "https://example.com/avatar.png",
  "description": "Apasionado por Java y Spring Boot",
  "rol": "STUDENT",
  "programmingLanguages": ["JAVA", "PYTHON"],
  "puntuation": 75,
  "medal": "PLATA",
  "nextRankPoints": 150,
  "progressToNextRank": 50.0,
  "state": "ACTIVATED"
}
```

### GET `/users/{id}`

Devuelve el perfil publico de otro usuario. No incluye email.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID del usuario. |

Response: `UserProfileResponseDTO`

```json
{
  "id": 2,
  "username": "ProfesorGarcia",
  "profileImageUrl": "https://example.com/prof.png",
  "description": "Docente de programacion con 10 anios de experiencia",
  "rol": "TEACHER",
  "programmingLanguages": ["JAVA", "C"],
  "puntuation": 300,
  "medal": "PLATINO",
  "nextRankPoints": 600,
  "progressToNextRank": 75.0
}
```

### PATCH `/users/me`

Actualiza datos editables del usuario autenticado.

Request body:

```json
{
  "username": "JuanitoActualizado",
  "profileImageUrl": "https://example.com/new-avatar.png",
  "description": "Ahora me gusta mas Python"
}
```

| Campo | Tipo | Requerido | Descripcion |
|---|---|---|---|
| `username` | `String` | No | Nuevo nombre visible. |
| `profileImageUrl` | `String` | No | Nueva imagen de perfil. |
| `description` | `String` | No | Descripcion del perfil. |

Response: `UserMeResponseDTO`

### PATCH `/users/me/deactivate`

Desactiva la cuenta del usuario autenticado (soft delete).

Response: `ApiMessageResponseDTO` — `"Usuario desactivado correctamente"`

Notas: Desactiva tambien todos los posts activos del usuario en cascada.

### GET `/users/me/medals`

Devuelve las medallas obtenidas por el usuario autenticado.

Response: `List<UserMedalResponseDTO>`

```json
[
  {
    "condition": "FIRST_POST",
    "name": "Primera publicacion",
    "description": "Crea tu primera publicacion",
    "tier": "BRONCE",
    "awardedAt": "2026-05-10T14:30:00"
  },
  {
    "condition": "FIRST_FRIEND",
    "name": "Primer amigo",
    "description": "Acepta tu primera solicitud de amistad",
    "tier": "PLATA",
    "awardedAt": "2026-05-11T09:15:00"
  }
]
```

### GET `/users/me/medals/progress`

Devuelve las medallas obtenidas y el progreso hacia las pendientes.

Response: `MedalProgressResponseDTO`

```json
{
  "earnedMedals": [
    {
      "condition": "FIRST_POST",
      "name": "Primera publicacion",
      "description": "Crea tu primera publicacion",
      "tier": "BRONCE",
      "awardedAt": "2026-05-10T14:30:00"
    }
  ],
  "pendingMedals": [
    {
      "condition": "FIVE_POSTS",
      "name": "Escritor activo",
      "description": "Publica 5 veces",
      "tier": "PLATA",
      "progress": 40.0
    },
    {
      "condition": "FIFTY_STARS",
      "name": "Popular en la comunidad",
      "description": "Recibe 50 estrellas en tus publicaciones",
      "tier": "PLATINO",
      "progress": 12.0
    }
  ]
}
```

---

## Admin Users

Todos los endpoints requieren autenticacion con rol `ADMIN`.

### PATCH `/users/admin/{id}/activate`

Reactiva un usuario desactivado.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID del usuario a reactivar. |

Response: `ApiMessageResponseDTO` — `"Usuario activado correctamente"`

### PATCH `/users/admin/{id}/role`

Cambia el rol de un usuario.

Request body:

```json
{
  "rol": "TEACHER"
}
```

| Campo | Tipo | Requerido | Descripcion |
|---|---|---|---|
| `rol` | `Rol` | Si | `STUDENT`, `TEACHER` o `ADMIN`. |

Response: `ApiMessageResponseDTO` — `"Rol de usuario actualizado correctamente"`

### PATCH `/users/admin/{id}/medal`

Actualiza manualmente la medalla de un usuario.

Request body:

```json
{
  "medal": "ORO"
}
```

| Campo | Tipo | Requerido | Descripcion |
|---|---|---|---|
| `medal` | `Medal` | Si | Nueva medalla. |

Response: `ApiMessageResponseDTO` — `"Medalla de usuario actualizada correctamente"`

### PATCH `/users/admin/{id}/puntuation`

Actualiza la puntuacion de un usuario y recalcula su medalla.

Request body:

```json
{
  "puntuation": 150
}
```

| Campo | Tipo | Requerido | Descripcion |
|---|---|---|---|
| `puntuation` | `Integer` | Si | Nueva puntuacion. |

Response: `ApiMessageResponseDTO` — `"Puntuacion de usuario actualizada correctamente"`

---

## Posts

Todos los endpoints requieren autenticacion.

### GET `/posts`

Devuelve el feed paginado.

Query params:

| Param | Tipo | Default | Descripcion |
|---|---|---|---|
| `filter` | `FeedFilterTab` | `FEATURED` | Tipo de feed. |
| `page` | `int` | `0` | Pagina zero-based. |
| `size` | `int` | `10` | Cantidad por pagina (max 50). |

Valores de `filter`:
- `FEATURED` — Todos los posts activos.
- `NEW` — Posts activos de los ultimos 15 dias, ordenados por fecha descendente.
- `FRIENDS` — Posts de amigos con amistad aceptada.

Response: `Page<PostSummaryResponseDTO>`

```json
{
  "content": [
    {
      "id": 1,
      "postType": "COMMUNITY_POST",
      "title": "Termine mi primera API",
      "category": "ACHIEVEMENT",
      "imageUrl": "https://example.com/image.png",
      "price": null,
      "description": "Hoy por fin deje Spring Security funcionando.",
      "commentCount": 5,
      "starCount": 12,
      "createdAt": "2026-05-10T14:30:00",
      "author": {
        "id": 1,
        "username": "JuanitoElpillo",
        "profileImageUrl": "https://example.com/avatar.png",
        "medal": "PLATA"
      },
      "course": null
    },
    {
      "id": 2,
      "postType": "COURSE_ANNOUNCEMENT",
      "title": "Curso de Spring Boot",
      "category": null,
      "imageUrl": "https://example.com/course.png",
      "price": 29.99,
      "description": "Curso completo de APIs con JWT, JPA y MySQL.",
      "commentCount": 3,
      "starCount": 8,
      "createdAt": "2026-05-09T10:00:00",
      "author": {
        "id": 5,
        "username": "ProfesorGarcia",
        "profileImageUrl": "https://example.com/prof.png",
        "medal": "ORO"
      },
      "course": {
        "id": 1,
        "title": "Curso de Spring Boot",
        "imageUrl": "https://example.com/course.png",
        "price": 29.99,
        "nextClassStart": "2026-05-12T10:00:00",
        "nextClassTitle": "Introduccion a Spring",
        "teacher": {
          "id": 5,
          "username": "ProfesorGarcia",
          "profileImageUrl": "https://example.com/prof.png",
          "medal": "ORO"
        },
        "enrollmentCount": 15
      }
    }
  ],
  "pageable": { ... },
  "totalElements": 25,
  "totalPages": 3,
  "last": false
}
```

**Notas sobre `course`:** Solo esta presente cuando `postType` es `COURSE_ANNOUNCEMENT`. En `COMMUNITY_POST` siempre es `null`.

### GET `/posts/{id}`

Devuelve el detalle completo de un post activo.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID del post. |

Response: `PostResponseDTO`

```json
{
  "id": 2,
  "postType": "COURSE_ANNOUNCEMENT",
  "title": "Curso de Spring Boot",
  "category": null,
  "imageUrl": "https://example.com/course.png",
  "price": 29.99,
  "description": "Curso completo de APIs con JWT, JPA y MySQL.",
  "commentCount": 3,
  "starCount": 8,
  "createdAt": "2026-05-09T10:00:00",
  "updatedAt": "2026-05-09T10:00:00",
  "author": {
    "id": 5,
    "username": "ProfesorGarcia",
    "profileImageUrl": "https://example.com/prof.png",
    "medal": "ORO"
  },
  "course": {
    "id": 1,
    "title": "Curso de Spring Boot",
    "imageUrl": "https://example.com/course.png",
    "price": 29.99,
    "nextClassStart": "2026-05-12T10:00:00",
    "nextClassTitle": "Introduccion a Spring",
    "teacher": {
      "id": 5,
      "username": "ProfesorGarcia",
      "profileImageUrl": "https://example.com/prof.png",
      "medal": "ORO"
    },
    "enrollmentCount": 15
  }
}
```

### GET `/posts/author/{userId}`

Devuelve los posts activos de un autor.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `userId` | `Long` | ID del autor. |

Response: `List<PostSummaryResponseDTO>`

### POST `/posts`

Crea un post de tipo `COMMUNITY_POST`.

**IMPORTANTE:** `COURSE_ANNOUNCEMENT` no se puede crear por este endpoint. Los cursos se crean via `POST /courses`, y el post se genera automaticamente.

Request body:

```json
{
  "postType": "COMMUNITY_POST",
  "title": "Termine mi primera API",
  "category": "ACHIEVEMENT",
  "imageUrl": "https://example.com/image.png",
  "description": "Hoy por fin deje Spring Security funcionando."
}
```

| Campo | Tipo | Requerido | Descripcion |
|---|---|---|---|
| `postType` | `PostType` | Si | Solo `COMMUNITY_POST`. Si mandas `COURSE_ANNOUNCEMENT` devuelve error. |
| `title` | `String` | Si | Titulo del post. |
| `category` | `PostCategory` | Si (para COMMUNITY_POST) | Categoria obligatoria para posts comunitarios. |
| `imageUrl` | `String` | No | Imagen del post. |
| `price` | `BigDecimal` | No | Solo permitido si es... pero como solo se permite COMMUNITY_POST, no se debe enviar. Si se envia, devuelve error. |
| `description` | `String` | Si | Contenido del post. |

Response: `PostResponseDTO` — HTTP `201 Created`

### PUT `/posts/{id}`

Actualiza un post existente. Solo el autor puede editar.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID del post. |

Request body: Mismos campos que `POST /posts`.

Response: `PostResponseDTO`

### GET `/posts/{id}/comments`

Devuelve los comentarios de un post, paginados.

| Parametro | Tipo | Default | Descripcion |
|---|---|---|---|
| `id` | `Long` | — | ID del post (path param). |
| `page` | `int` | `0` | Pagina zero-based. |
| `size` | `int` | `20` | Cantidad por pagina. |

Response: `Page<CommentResponseDTO>`

```json
{
  "content": [
    {
      "id": 1,
      "postId": 5,
      "content": "Muy buen avance!",
      "createdAt": "2026-05-10T15:00:00",
      "author": {
        "id": 3,
        "username": "MariaLopez",
        "profileImageUrl": "https://example.com/maria.png",
        "medal": "BRONCE"
      }
    }
  ],
  "totalElements": 5,
  "totalPages": 1,
  "last": true
}
```

### POST `/posts/{id}/comments`

Agrega un comentario a un post.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID del post. |

Request body:

```json
{
  "content": "Muy buen avance!"
}
```

| Campo | Tipo | Requerido | Descripcion |
|---|---|---|---|
| `content` | `String` | Si | Texto del comentario. |

Response: `CommentResponseDTO` — HTTP `201 Created`

### POST `/posts/{id}/stars`

Agrega una estrella a un post. Es idempotente (si ya existe, no crea duplicado).

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID del post. |

Response: `ApiMessageResponseDTO` — `"Star registrado correctamente"`

### POST `/posts/{id}/reports`

Reporta un post.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID del post. |

Request body:

```json
{
  "reason": "POINT_FARMING",
  "details": "Parece que esta persona publica contenido vacio para inflarse puntos."
}
```

| Campo | Tipo | Requerido | Descripcion |
|---|---|---|---|
| `reason` | `PostReportReason` | Si | Razon del reporte. |
| `details` | `String` | No | Explicacion adicional. Max 1000 caracteres. |

Response: `PostReportResponseDTO` — HTTP `201 Created`

### DELETE `/posts/{id}`

Desactiva un post (soft delete). Solo el autor puede desactivarlo.

Si el post es `COURSE_ANNOUNCEMENT`, tambien desactiva el curso vinculado.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID del post. |

Response: `ApiMessageResponseDTO` — `"Post desactivado correctamente"`

### PATCH `/posts/{id}/activate`

Reactiva un post desactivado. Solo el autor. El autor debe estar activo.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID del post. |

Response: `ApiMessageResponseDTO` — `"Post activado correctamente"`

---

## Friendships

Todos los endpoints requieren autenticacion.

### POST `/friendships/{userId}`

Envia una solicitud de amistad.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `userId` | `Long` | ID del usuario que recibira la solicitud. |

Response: `FriendshipResponseDTO` — HTTP `201 Created`

Notas: No permite enviarse solicitud a uno mismo. Evita solicitudes duplicadas.

### PATCH `/friendships/{id}/accept`

Acepta una solicitud de amistad pendiente. Solo el destinatario.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID de la solicitud de amistad. |

Response: `FriendshipResponseDTO`

### PATCH `/friendships/{id}/reject`

Rechaza una solicitud pendiente. Solo el destinatario.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID de la solicitud. |

Response: `FriendshipResponseDTO`

### DELETE `/friendships/{id}`

Elimina una amistad o cancela una solicitud. Cualquier participante.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID de la amistad/solicitud. |

Response: `ApiMessageResponseDTO` — `"Amistad o solicitud eliminada correctamente"`

### GET `/friendships/me`

Lista las amistades aceptadas del usuario autenticado.

Response: `List<FriendshipResponseDTO>`

### GET `/friendships/requests`

Lista las solicitudes pendientes recibidas.

Response: `List<FriendshipResponseDTO>`

### GET `/friendships/me/friends`

Lista los amigos del usuario autenticado (solo ACCEPTED).

Response: `List<FriendListResponseDTO>`

```json
[
  {
    "id": 3,
    "username": "MariaLopez",
    "profileImageUrl": "https://example.com/maria.png",
    "medal": "BRONCE"
  }
]
```

### GET `/friendships/users/{id}/friends`

Lista los amigos de otro usuario.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID del usuario. |

Response: `List<FriendListResponseDTO>`

### GET `/friendships/mutual/{id}`

Lista los amigos en comun entre el usuario autenticado y otro usuario.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID del otro usuario. |

Response: `List<FriendListResponseDTO>`

---

## Courses

Todos los endpoints requieren autenticacion.

### GET `/courses`

Devuelve el catalogo de cursos activos, paginado.

| Param | Tipo | Default | Descripcion |
|---|---|---|---|
| `page` | `int` | `0` | Pagina zero-based. |
| `size` | `int` | `10` | Cantidad por pagina (max 50). |

Response: `Page<CourseSummaryResponseDTO>`

```json
{
  "content": [
    {
      "id": 1,
      "title": "Curso de Spring Boot",
      "imageUrl": "https://example.com/course.png",
      "price": 29.99,
      "nextClassStart": "2026-05-12T10:00:00",
      "nextClassTitle": "Introduccion a Spring",
      "teacher": {
        "id": 5,
        "username": "ProfesorGarcia",
        "profileImageUrl": "https://example.com/prof.png",
        "medal": "ORO"
      },
      "enrollmentCount": 15
    }
  ],
  "totalElements": 8,
  "totalPages": 1
}
```

**Nota:** `nextClassStart` y `nextClassTitle` se calculan dinamicamente a partir de las clases semanales del curso y la fecha/hora actual. Pueden ser `null` si el curso no tiene clases.

### GET `/courses/{id}`

Devuelve el detalle completo de un curso activo.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID del curso. |

Response: `CourseResponseDTO`

```json
{
  "id": 1,
  "teacher": {
    "id": 5,
    "username": "ProfesorGarcia",
    "profileImageUrl": "https://example.com/prof.png",
    "medal": "ORO"
  },
  "title": "Curso de Spring Boot",
  "description": "Curso completo de APIs con JWT, JPA y MySQL.",
  "imageUrl": "https://example.com/course.png",
  "price": 29.99,
  "maxParticipants": 30,
  "enrollmentCount": 15,
  "state": "ACTIVATED",
  "nextClassStart": "2026-05-12T10:00:00",
  "nextClassTitle": "Introduccion a Spring",
  "classes": [
    {
      "id": 1,
      "title": "Clase 1 - Introduccion a Spring",
      "runDay": "MONDAY",
      "startTime": "10:00:00",
      "endTime": "11:30:00",
      "classType": "PRIMARY",
      "orderIndex": 1,
      "description": "Primera clase del nucleo del curso"
    },
    {
      "id": 2,
      "title": "Practica de variables",
      "runDay": "WEDNESDAY",
      "startTime": "10:00:00",
      "endTime": "11:00:00",
      "classType": "SECONDARY",
      "orderIndex": 2,
      "description": "Sesion de repaso y ejercicios"
    }
  ],
  "createdAt": "2026-05-09T10:00:00",
  "updatedAt": "2026-05-09T10:00:00"
}
```

### POST `/courses`

Crea un nuevo curso. **Solo rol TEACHER.**

Tambien crea automaticamente un `PostEntity` de tipo `COURSE_ANNOUNCEMENT` vinculado al curso.

Request body:

```json
{
  "title": "Curso de Spring Boot",
  "description": "Curso completo de APIs con JWT, JPA y MySQL.",
  "imageUrl": "https://example.com/course.png",
  "price": 29.99,
  "maxParticipants": 30,
  "classes": [
    {
      "title": "Clase 1 - Introduccion a Spring",
      "runDay": "MONDAY",
      "startTime": "10:00:00",
      "endTime": "11:30:00",
      "classType": "PRIMARY",
      "orderIndex": 1,
      "description": "Primera clase del nucleo del curso"
    },
    {
      "title": "Practica de variables",
      "runDay": "WEDNESDAY",
      "startTime": "10:00:00",
      "endTime": "11:00:00",
      "classType": "SECONDARY",
      "orderIndex": 2,
      "description": "Sesion de repaso y ejercicios"
    }
  ]
}
```

| Campo | Tipo | Requerido | Descripcion |
|---|---|---|---|
| `title` | `String` | Si | Titulo del curso. |
| `description` | `String` | No | Descripcion del curso. |
| `imageUrl` | `String` | No | Imagen de portada. |
| `price` | `BigDecimal` | Si | Precio del curso. Debe ser >= 0. |
| `maxParticipants` | `Integer` | No | Cupo maximo. `null` = sin limite. |
| `classes` | `List<CourseClassRequestDTO>` | Si | Lista de clases semanales del curso. |

**CourseClassRequestDTO:**

| Campo | Tipo | Requerido | Descripcion |
|---|---|---|---|
| `title` | `String` | Si | Titulo de la clase. |
| `runDay` | `DayOfWeek` | Si | Dia de la semana: `MONDAY`, `TUESDAY`, `WEDNESDAY`, `THURSDAY`, `FRIDAY`, `SATURDAY`, `SUNDAY`. |
| `startTime` | `LocalTime` | Si | Hora de inicio (ej: `"10:00:00"`). |
| `endTime` | `LocalTime` | Si | Hora de fin (ej: `"11:30:00"`). |
| `classType` | `CourseClassType` | Si | `PRIMARY` (clase principal) o `SECONDARY` (complementaria). |
| `orderIndex` | `Integer` | Si | Orden de la clase en el curso. |
| `description` | `String` | No | Descripcion de la clase. |

Response: `CourseResponseDTO` — HTTP `201 Created`

### PUT `/courses/{id}`

Actualiza un curso. Solo el profesor dueno.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID del curso. |

Request body: Mismos campos que `POST /courses`, todos opcionales. Si se envia `classes`, se reemplazan todas las clases existentes.

Response: `CourseResponseDTO`

### DELETE `/courses/{id}`

Desactiva un curso (soft delete). Solo el profesor dueno.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID del curso. |

Response: `ApiMessageResponseDTO` — `"Curso desactivado correctamente"`

### POST `/courses/{id}/enroll`

Inscribe al usuario autenticado en un curso. **Solo rol STUDENT.**

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID del curso. |

Response: `CourseEnrollmentResponseDTO` — HTTP `201 Created`

```json
{
  "id": 1,
  "student": {
    "id": 2,
    "username": "JuanitoElpillo",
    "profileImageUrl": "https://example.com/avatar.png",
    "medal": "PLATA"
  },
  "course": {
    "id": 1,
    "title": "Curso de Spring Boot",
    "imageUrl": "https://example.com/course.png",
    "price": 29.99,
    "nextClassStart": "2026-05-12T10:00:00",
    "nextClassTitle": "Introduccion a Spring",
    "teacher": {
      "id": 5,
      "username": "ProfesorGarcia",
      "profileImageUrl": "https://example.com/prof.png",
      "medal": "ORO"
    },
    "enrollmentCount": 16
  },
  "status": "ACTIVE",
  "enrolledAt": "2026-05-10T16:00:00"
}
```

### DELETE `/courses/{id}/enroll`

Cancela la inscripcion del usuario autenticado en un curso.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID del curso. |

Response: `ApiMessageResponseDTO` — `"Inscripcion cancelada correctamente"`

### GET `/courses/teacher/{teacherId}`

Lista los cursos activos de un profesor.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `teacherId` | `Long` | ID del profesor. |

Response: `List<CourseSummaryResponseDTO>`

### GET `/courses/me/enrollments`

Lista las inscripciones activas del usuario autenticado.

Response: `List<CourseEnrollmentResponseDTO>`

---

## Course Messages

Todos los endpoints requieren autenticacion. Solo pueden acceder: estudiantes inscritos y el profesor del curso.

### GET `/courses/{courseId}/messages`

Lista los mensajes de la sala de un curso, paginados. Solo mensajes `ACTIVE`.

| Param | Tipo | Default | Descripcion |
|---|---|---|---|
| `courseId` | `Long` | — | ID del curso (path param). |
| `page` | `int` | `0` | Pagina zero-based. |
| `size` | `int` | `20` | Cantidad por pagina (max 50). |

Response: `Page<CourseMessageResponseDTO>`

```json
{
  "content": [
    {
      "id": 1,
      "courseId": 1,
      "author": {
        "id": 2,
        "username": "JuanitoElpillo",
        "profileImageUrl": "https://example.com/avatar.png",
        "medal": "PLATA"
      },
      "content": "Hola, cuando empezamos?",
      "isPinned": false,
      "createdAt": "2026-05-10T16:30:00",
      "updatedAt": "2026-05-10T16:30:00"
    }
  ],
  "totalElements": 10,
  "totalPages": 1
}
```

### POST `/courses/{courseId}/messages`

Envia un mensaje a la sala de un curso. Solo inscritos o profesor.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `courseId` | `Long` | ID del curso (path param). |

Request body:

```json
{
  "content": "Hola, cuando empezamos?"
}
```

| Campo | Tipo | Requerido | Descripcion |
|---|---|---|---|
| `content` | `String` | Si | Texto del mensaje. |

Response: `CourseMessageResponseDTO` — HTTP `201 Created`

### DELETE `/courses/{courseId}/messages/{messageId}`

Elimina un mensaje (soft delete). El mensaje se marca como `DELETED` y desaparece para todos.

Pueden eliminar: el autor del mensaje, el profesor del curso, o un ADMIN.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `courseId` | `Long` | ID del curso (path param). |
| `messageId` | `Long` | ID del mensaje (path param). |

Response: `ApiMessageResponseDTO` — `"Mensaje eliminado correctamente"`

### PATCH `/courses/{courseId}/messages/{messageId}/pin`

Fija o desfija un mensaje. Solo el profesor del curso o ADMIN.

Si el mensaje estaba sin fijar, se fija (`isPinned` → `true`). Si ya estaba fijado, se desfija (`isPinned` → `false`).

| Parametro | Tipo | Descripcion |
|---|---|---|
| `courseId` | `Long` | ID del curso (path param). |
| `messageId` | `Long` | ID del mensaje (path param). |

Response: `CourseMessageResponseDTO`

### GET `/courses/{courseId}/messages/pinned`

Lista los mensajes fijados del curso. Solo inscritos o profesor.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `courseId` | `Long` | ID del curso (path param). |

Response: `List<CourseMessageResponseDTO>`

---

## Notifications

Todos los endpoints requieren autenticacion.

### GET `/notifications`

Lista las notificaciones del usuario autenticado, paginadas. Ordenadas por fecha descendente.

| Param | Tipo | Default | Descripcion |
|---|---|---|---|
| `page` | `int` | `0` | Pagina zero-based. |
| `size` | `int` | `20` | Cantidad por pagina (max 50). |

Response: `Page<NotificationResponseDTO>`

```json
{
  "content": [
    {
      "id": 1,
      "type": "FRIEND_REQUEST",
      "title": "Nueva solicitud de amistad",
      "message": "MariaLopez te ha enviado una solicitud de amistad",
      "isRead": false,
      "referenceId": 7,
      "createdAt": "2026-05-10T14:00:00"
    },
    {
      "id": 2,
      "type": "NEW_COMMENT_ON_POST",
      "title": "Nuevo comentario en tu publicacion",
      "message": "CarlosDev ha comentado tu publicacion",
      "isRead": true,
      "referenceId": 5,
      "createdAt": "2026-05-09T12:00:00"
    }
  ],
  "totalElements": 15,
  "totalPages": 1
}
```

### GET `/notifications/unread-count`

Devuelve la cantidad de notificaciones no leidas del usuario autenticado.

Response: `Long`

```json
7
```

### PATCH `/notifications/{id}/read`

Marca una notificacion como leida.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `id` | `Long` | ID de la notificacion. |

Response: `ApiMessageResponseDTO` — `"Notificacion marcada como leida"`

**Nota:** Solo el dueno de la notificacion puede marcarla.

### PATCH `/notifications/read-all`

Marca todas las notificaciones del usuario autenticado como leidas.

Response: `ApiMessageResponseDTO` — `"Todas las notificaciones marcadas como leidas"`

### Tipos de notificaciones (`NotificationType`)

| Tipo | Descripcion | Referencia (`referenceId`) |
|---|---|---|
| `FRIEND_REQUEST` | Solicitud de amistad recibida | ID de la amistad |
| `FRIEND_ACCEPTED` | Solicitud de amistad aceptada | ID de la amistad |
| `NEW_COMMENT_ON_POST` | Comentario en tu post | ID del post |
| `NEW_STAR_ON_POST` | Estrella en tu post | ID del post |
| `COURSE_ENROLLMENT` | Nuevo estudiante inscrito en tu curso | ID del curso |
| `NEW_COURSE_MESSAGE` | Nuevo mensaje en tu curso | ID del curso |
| `RANK_UP` | Subiste de rango | ID del usuario |
| `MEDAL_EARNED` | Ganaste una medalla | ID de la medalla |

**Disparadores automaticos:**

| Accion | Notificacion generada |
|---|---|
| Enviar solicitud de amistad | `FRIEND_REQUEST` al destinatario |
| Aceptar solicitud de amistad | `FRIEND_ACCEPTED` al solicitante |
| Comentar en un post (si no es propio) | `NEW_COMMENT_ON_POST` al autor del post |
| Dar estrella a un post (si no es propio) | `NEW_STAR_ON_POST` al autor del post |
| Inscribirse en un curso | `COURSE_ENROLLMENT` al profesor |
| Enviar mensaje en un curso (si no es el profesor) | `NEW_COURSE_MESSAGE` al profesor |

---

## Medallas

### Condiciones de medallas (`MedalCondition`)

| Condicion | Nombre | Descripcion | Tier | Como se desbloquea |
|---|---|---|---|---|
| `FIRST_POST` | Primera publicacion | Crea tu primera publicacion | BRONCE | Crear 1 post activo |
| `FIVE_POSTS` | Escritor activo | Publica 5 veces | PLATA | Crear 5 posts activos |
| `FIRST_FRIEND` | Primer amigo | Acepta tu primera solicitud de amistad | PLATA | Tener 1 amistad aceptada |
| `TEN_FRIENDS` | Popular | Ten 10 amigos aceptados | ORO | Tener 10 amistades aceptadas |
| `FIRST_COURSE_PUBLISHED` | Profesor principiante | Publica tu primer curso | ORO | Crear 1 curso activo (profesor) |
| `FIRST_COURSE_ENROLLED` | Estudiante dedicado | Inscribe en tu primer curso | PLATA | Inscribirse en 1 curso (estudiante) |
| `FIFTY_STARS` | Popular en la comunidad | Recibe 50 estrellas en tus publicaciones | PLATINO | Recibir 50 estrellas en posts propios |

### Evaluacion automatica

Las medallas se evaluan automaticamente despues de estas acciones:

| Accion | Medallas evaluadas |
|---|---|
| Crear un post | `FIRST_POST`, `FIVE_POSTS` |
| Dar estrella a un post | `FIFTY_STARS` (sobre el autor del post) |
| Aceptar una amistad | `FIRST_FRIEND`, `TEN_FRIENDS` (ambos usuarios) |
| Crear un curso | `FIRST_COURSE_PUBLISHED` |
| Inscribirse en un curso | `FIRST_COURSE_ENROLLED` |

---

## Enums

### `Rol`

```
STUDENT
TEACHER
ADMIN
```

### `State`

```
ACTIVATED
DESACTIVATED
```

### `ProgrammingLanguage`

```
PYTHON
JAVA
C
CPP
CSHARP
JAVASCRIPT
HTML
CSS
```

### `PostType`

```
COMMUNITY_POST     — Publicacion de comunidad. Se crea via POST /posts.
COURSE_ANNOUNCEMENT — Anuncio de curso. Se genera automaticamente via POST /courses.
```

**Importante:** `COURSE_ANNOUNCEMENT` **no se puede enviar por `POST /posts`**. Si se envia, el backend devuelve error. Los cursos se crean exclusivamente via `POST /courses`, y el post de tipo `COURSE_ANNOUNCEMENT` se genera automaticamente.

### `PostCategory`

```
GENERAL
ACHIEVEMENT
QUESTION
PROJECT
RESOURCE
```

**Nota:** `category` es **obligatorio** para `COMMUNITY_POST` y **null** para `COURSE_ANNOUNCEMENT`.

### `FeedFilterTab`

```
FEATURED  — Todos los posts activos
NEW       — Posts de los ultimos 15 dias
FRIENDS   — Posts de amigos aceptados
```

### `PostReportReason`

```
SPAM
HARASSMENT
HATE_SPEECH
INAPPROPRIATE_CONTENT
SCAM_OR_FRAUD
POINT_FARMING
MISLEADING_COURSE
OTHER
```

### `Medal`

```
BRONCE       — 0 puntos
PLATA        — 50 puntos
ORO          — 150 puntos
PLATINO      — 300 puntos
ESMERALDA    — 600 puntos
RUBI         — 1000 puntos
DIAMANTE     — 1500 puntos
```

### `CourseClassType`

```
PRIMARY     — Clase principal del nucleo del curso
SECONDARY   — Clase complementaria (repaso, practica, profundizacion)
```

### `CourseEnrollmentStatus`

```
ACTIVE      — Inscripcion activa
COMPLETED   — Curso completado
CANCELLED   — Inscripcion cancelada
```

### `CourseMessageState`

```
ACTIVE   — Mensaje visible
DELETED  — Mensaje eliminado (soft delete)
```

### `NotificationType`

```
FRIEND_REQUEST
FRIEND_ACCEPTED
NEW_COMMENT_ON_POST
NEW_STAR_ON_POST
COURSE_ENROLLMENT
NEW_COURSE_MESSAGE
RANK_UP
MEDAL_EARNED
```

### `MedalCondition`

```
FIRST_POST              — Primera publicacion (BRONCE)
FIVE_POSTS              — Escritor activo (PLATA)
FIRST_FRIEND            — Primer amigo (PLATA)
TEN_FRIENDS             — Popular (ORO)
FIRST_COURSE_PUBLISHED  — Profesor principiante (ORO)
FIRST_COURSE_ENROLLED   — Estudiante dedicado (PLATA)
FIFTY_STARS             — Popular en la comunidad (PLATINO)
```

### `FriendshipStatus`

```
PENDING    — Solicitud enviada, esperando respuesta
ACCEPTED   — Solicitud aceptada, son amigos
REJECTED   — Solicitud rechazada
```

### `DayOfWeek` (para clases de curso)

```
MONDAY
TUESDAY
WEDNESDAY
THURSDAY
FRIDAY
SATURDAY
SUNDAY
```

---

## Health

Endpoints publicos.

### GET `/health`

Devuelve la salud global del backend.

Response: `HealthResponseDTO`

### GET `/health/{module}`

Devuelve la salud de un modulo especifico.

| Parametro | Tipo | Descripcion |
|---|---|---|
| `module` | `HealthModule` | Modulo a consultar. |

Valores de `HealthModule`: `API`, `DATABASE`, `AUTH`, `USERS`, `POSTS`, `FRIENDSHIPS`

Response: `ModuleHealthResponseDTO`

---

## Respuestas de Mensaje (ApiMessageResponseDTO)

Algunos endpoints devuelven solo un mensaje de confirmacion:

```json
{
  "message": "Post desactivado correctamente"
}
```

Endpoints que usan `ApiMessageResponseDTO`:

- `PATCH /users/me/deactivate` — `"Usuario desactivado correctamente"`
- `PATCH /users/admin/{id}/activate` — `"Usuario activado correctamente"`
- `PATCH /users/admin/{id}/role` — `"Rol de usuario actualizado correctamente"`
- `PATCH /users/admin/{id}/medal` — `"Medalla de usuario actualizada correctamente"`
- `PATCH /users/admin/{id}/puntuation` — `"Puntuacion de usuario actualizada correctamente"`
- `POST /posts/{id}/stars` — `"Star registrado correctamente"`
- `DELETE /posts/{id}` — `"Post desactivado correctamente"`
- `PATCH /posts/{id}/activate` — `"Post activado correctamente"`
- `DELETE /friendships/{id}` — `"Amistad o solicitud eliminada correctamente"`
- `DELETE /courses/{id}` — `"Curso desactivado correctamente"`
- `DELETE /courses/{id}/enroll` — `"Inscripcion cancelada correctamente"`
- `DELETE /courses/{courseId}/messages/{messageId}` — `"Mensaje eliminado correctamente"`
- `PATCH /notifications/{id}/read` — `"Notificacion marcada como leida"`
- `PATCH /notifications/read-all` — `"Todas las notificaciones marcadas como leidas"`