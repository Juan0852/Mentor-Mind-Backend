# MentorMind API Endpoints

Documentacion interna de los endpoints disponibles actualmente en el backend de MentorMind.

Base URL local:

```text
http://localhost:8080
```

Autenticacion:

- Los endpoints publicos no requieren token.
- Los endpoints protegidos requieren header `Authorization: Bearer <token>`.
- El token se obtiene desde `POST /auth/login` o `POST /auth/register`.

Variables utiles para Postman:

```text
baseUrl=http://localhost:8080
token=<jwt>
userId=<id_usuario>
postId=<id_post>
friendshipId=<id_amistad_o_solicitud>
```

## Auth

### POST `/auth/register`

Registra un usuario nuevo en la aplicacion.

No requiere autenticacion.

Espera:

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

Campos esperados:

| Campo | Tipo | Requerido | Funcion |
| --- | --- | --- | --- |
| `username` | `String` | Si | Nombre visible del usuario. |
| `email` | `String` | Si | Email unico para login. |
| `password` | `String` | Si | Password en texto plano; el backend la cifra. |
| `profileImageUrl` | `String` | No | URL de imagen de perfil. |
| `rol` | `Rol` | Si | Tipo de usuario: `STUDENT`, `TEACHER`, `ADMIN`. |
| `programmingLanguages` | `List<ProgrammingLanguage>` | No | Lenguajes conocidos por el usuario. |

Entrega:

- Datos del usuario registrado.
- Token JWT para consumir rutas protegidas.

Notas:

- `puntuation` se inicializa en `0`.
- `medal` se inicializa segun la logica interna, actualmente desde `BRONCE`.
- `state` y `deletedAt` son controlados por el backend.

### POST `/auth/login`

Autentica un usuario existente.

No requiere autenticacion.

Espera:

```json
{
  "email": "dev_JuanitoElPillo@mentormind.com",
  "password": "Password123!"
}
```

Campos esperados:

| Campo | Tipo | Requerido | Funcion |
| --- | --- | --- | --- |
| `email` | `String` | Si | Email del usuario. |
| `password` | `String` | Si | Password del usuario. |

Entrega:

- Datos basicos del usuario autenticado.
- Token JWT.

## Users

### GET `/users/me`

Devuelve el perfil del usuario autenticado.

Requiere autenticacion.

Espera:

- Header `Authorization: Bearer <token>`.

Entrega:

- `id`
- `username`
- `email`
- `profileImageUrl`
- `rol`
- `programmingLanguages`
- `puntuation`
- `medal`
- Otros datos publicos definidos en `UserMeResponseDTO`.

### PATCH `/users/me`

Actualiza datos editables del usuario autenticado.

Requiere autenticacion.

Espera:

```json
{
  "username": "JuanitoActualizado",
  "profileImageUrl": "https://example.com/new-avatar.png"
}
```

Campos esperados:

| Campo | Tipo | Requerido | Funcion |
| --- | --- | --- | --- |
| `username` | `String` | No | Nuevo nombre visible. |
| `profileImageUrl` | `String` | No | Nueva imagen de perfil. |

Entrega:

- Perfil actualizado del usuario.

Notas:

- No permite cambiar `rol`.
- No permite cambiar `state`.
- No permite cambiar `puntuation`.
- No permite cambiar `medal`.

### PATCH `/users/me/deactivate`

Desactiva la cuenta del usuario autenticado mediante soft delete.

Requiere autenticacion.

Espera:

- Header `Authorization: Bearer <token>`.

Entrega:

```json
{
  "message": "Usuario desactivado correctamente"
}
```

Notas:

- No elimina fisicamente el usuario.
- Desactiva tambien los posts activos del usuario en cascada desde el servicio.

## Admin Users

Todos los endpoints de esta seccion requieren autenticacion con rol `ADMIN`.

### PATCH `/users/admin/{id}/activate`

Reactiva un usuario desactivado.

Espera:

| Parametro | Tipo | Funcion |
| --- | --- | --- |
| `id` | `Long` | ID del usuario a reactivar. |

Entrega:

```json
{
  "message": "Usuario activado correctamente"
}
```

Notas:

- Limpia `deletedAt`.
- Actualmente no reactiva posts en cascada.

### PATCH `/users/admin/{id}/role`

Cambia el rol de un usuario.

Espera:

```json
{
  "rol": "TEACHER"
}
```

Campos esperados:

| Campo | Tipo | Requerido | Funcion |
| --- | --- | --- | --- |
| `rol` | `Rol` | Si | Nuevo rol: `STUDENT`, `TEACHER`, `ADMIN`. |

Entrega:

```json
{
  "message": "Rol de usuario actualizado correctamente"
}
```

### PATCH `/users/admin/{id}/medal`

Actualiza manualmente la medalla de un usuario.

Espera:

```json
{
  "medal": "ORO"
}
```

Campos esperados:

| Campo | Tipo | Requerido | Funcion |
| --- | --- | --- | --- |
| `medal` | `Medal` | Si | Nueva medalla del usuario. |

Medallas disponibles:

```text
BRONCE
PLATA
ORO
PLATINO
ESMERALDA
RUBI
DIAMANTE
```

Entrega:

```json
{
  "message": "Medalla de usuario actualizada correctamente"
}
```

Notas:

- Este endpoint permite override manual.
- La progresion normal deberia venir de `puntuation`.

### PATCH `/users/admin/{id}/puntuation`

Actualiza la puntuacion de un usuario y recalcula su medalla.

Espera:

```json
{
  "puntuation": 150
}
```

Campos esperados:

| Campo | Tipo | Requerido | Funcion |
| --- | --- | --- | --- |
| `puntuation` | `Integer` | Si | Nueva puntuacion del usuario. |

Entrega:

```json
{
  "message": "Puntuacion de usuario actualizada correctamente"
}
```

Notas:

- Usa `UserProgressService` para recalcular la medalla.

## Posts

Todos los endpoints de esta seccion requieren autenticacion.

### GET `/posts`

Devuelve el feed paginado.

Espera query params:

| Query param | Tipo | Default | Funcion |
| --- | --- | --- | --- |
| `filter` | `FeedFilterTab` | `FEATURED` | Tipo de feed. |
| `page` | `int` | `0` | Pagina zero-based. |
| `size` | `int` | `10` | Cantidad por pagina. El backend limita el maximo a `10`. |

Valores de `filter`:

```text
FEATURED
NEW
FRIENDS
```

Funcion de cada filtro:

| Filtro | Funcion |
| --- | --- |
| `FEATURED` | Feed tipo destacados/para ti. Actualmente devuelve todos los posts activos. |
| `NEW` | Devuelve posts activos de los ultimos 15 dias ordenados por `createdAt` descendente. |
| `FRIENDS` | Devuelve posts activos de usuarios con amistad aceptada. |

Ejemplo:

```text
GET /posts?filter=FEATURED&page=0&size=10
```

Entrega:

- `Page<PostSummaryResponseDTO>`.
- Lista paginada de posts resumidos.

### GET `/posts/{id}`

Devuelve el detalle de un post activo.

Espera:

| Parametro | Tipo | Funcion |
| --- | --- | --- |
| `id` | `Long` | ID del post. |

Entrega:

- `PostResponseDTO`.
- Datos completos del post.

### GET `/posts/author/{userId}`

Devuelve los posts activos de un autor.

Espera:

| Parametro | Tipo | Funcion |
| --- | --- | --- |
| `userId` | `Long` | ID del autor. |

Entrega:

- `List<PostSummaryResponseDTO>`.

### POST `/posts`

Crea un post.

Espera para publicacion de comunidad:

```json
{
  "postType": "COMMUNITY_POST",
  "title": "Termine mi primera API",
  "category": "ACHIEVEMENT",
  "imageUrl": "https://example.com/image.png",
  "description": "Hoy por fin deje Spring Security funcionando."
}
```

Espera para anuncio de curso:

```json
{
  "postType": "COURSE_ANNOUNCEMENT",
  "title": "Curso de Spring Boot",
  "category": "COURSE",
  "imageUrl": "https://example.com/course.png",
  "price": 29.99,
  "description": "Curso completo de APIs con JWT, JPA y MySQL."
}
```

Campos esperados:

| Campo | Tipo | Requerido | Funcion |
| --- | --- | --- | --- |
| `postType` | `PostType` | Si | Tipo de publicacion. |
| `title` | `String` | Si | Titulo del post. |
| `category` | `PostCategory` | Si | Categoria del post. |
| `imageUrl` | `String` | No | Imagen del post. |
| `price` | `BigDecimal` | Depende | Precio si es anuncio de curso. |
| `description` | `String` | Si | Contenido principal del post. |

Valores de `PostType`:

```text
COMMUNITY_POST
COURSE_ANNOUNCEMENT
```

Valores de `PostCategory`:

```text
GENERAL
ACHIEVEMENT
QUESTION
PROJECT
RESOURCE
COURSE
ANNOUNCEMENT
```

Entrega:

- `PostResponseDTO`.
- HTTP `201 Created`.

Notas:

- `COMMUNITY_POST` no debe incluir `price`.
- `COURSE_ANNOUNCEMENT` esta pensado para profesores y requiere `price`.
- Crear post suma puntos al autor segun la logica de gamificacion.

### PUT `/posts/{id}`

Actualiza un post existente.

Espera:

```json
{
  "postType": "COMMUNITY_POST",
  "title": "API actualizada",
  "category": "PROJECT",
  "imageUrl": "https://example.com/updated.png",
  "description": "Actualice el contenido del post."
}
```

Campos esperados:

- Los mismos de `POST /posts`.

Entrega:

- `PostResponseDTO`.

Notas:

- Solo el autor puede editar su post.
- El post debe cumplir las mismas reglas de negocio que al crearlo.

### POST `/posts/{id}/comments`

Agrega un comentario a un post.

Espera:

```json
{
  "content": "Muy buen avance!"
}
```

Campos esperados:

| Campo | Tipo | Requerido | Funcion |
| --- | --- | --- | --- |
| `content` | `String` | Si | Texto del comentario. |

Entrega:

- `CommentResponseDTO`.
- HTTP `201 Created`.

Notas:

- El comentario pertenece al usuario autenticado.
- El post debe estar activo.

### POST `/posts/{id}/stars`

Agrega una star/like a un post.

Espera:

| Parametro | Tipo | Funcion |
| --- | --- | --- |
| `id` | `Long` | ID del post. |

Entrega:

```json
{
  "message": "Star registrado correctamente"
}
```

Notas:

- La operacion es idempotente.
- Si el usuario ya habia dado star, no debe crear duplicados.

### POST `/posts/{id}/reports`

Reporta un post.

Espera:

```json
{
  "reason": "POINT_FARMING",
  "details": "Parece que esta persona publica contenido vacio para inflarse puntos."
}
```

Campos esperados:

| Campo | Tipo | Requerido | Funcion |
| --- | --- | --- | --- |
| `reason` | `PostReportReason` | Si | Razon del reporte. |
| `details` | `String` | No | Explicacion adicional. Maximo 1000 caracteres. |

Valores de `PostReportReason`:

```text
SPAM
HARASSMENT
HATE_SPEECH
INAPPROPRIATE_CONTENT
SCAM_OR_FRAUD
POINT_FARMING
MISLEADING_COURSE
OTHER
```

Entrega:

- `PostReportResponseDTO`.
- HTTP `201 Created`.

Notas:

- No se permite reportar un post propio.
- No se permite mas de un reporte por usuario/post.

### DELETE `/posts/{id}`

Desactiva un post mediante soft delete.

Espera:

| Parametro | Tipo | Funcion |
| --- | --- | --- |
| `id` | `Long` | ID del post. |

Entrega:

```json
{
  "message": "Post desactivado correctamente"
}
```

Notas:

- No elimina fisicamente el registro.
- Solo el autor puede desactivar su post.

### PATCH `/posts/{id}/activate`

Reactiva un post desactivado.

Espera:

| Parametro | Tipo | Funcion |
| --- | --- | --- |
| `id` | `Long` | ID del post. |

Entrega:

```json
{
  "message": "Post activado correctamente"
}
```

Notas:

- Solo el autor puede reactivar su post.
- El autor debe estar activo.

## Friendships

Todos los endpoints de esta seccion requieren autenticacion.

### POST `/friendships/{userId}`

Envia una solicitud de amistad.

Espera:

| Parametro | Tipo | Funcion |
| --- | --- | --- |
| `userId` | `Long` | ID del usuario que recibira la solicitud. |

Entrega:

- `FriendshipResponseDTO`.
- HTTP `201 Created`.

Notas:

- No permite enviarse solicitud a uno mismo.
- Evita solicitudes duplicadas o inversas.
- Ambos usuarios deben estar activos.

### PATCH `/friendships/{id}/accept`

Acepta una solicitud de amistad pendiente.

Espera:

| Parametro | Tipo | Funcion |
| --- | --- | --- |
| `id` | `Long` | ID de la solicitud de amistad. |

Entrega:

- `FriendshipResponseDTO`.

Notas:

- Solo el usuario receptor puede aceptar.
- Al aceptar, se suman puntos de gamificacion a ambos usuarios.

### PATCH `/friendships/{id}/reject`

Rechaza una solicitud de amistad pendiente.

Espera:

| Parametro | Tipo | Funcion |
| --- | --- | --- |
| `id` | `Long` | ID de la solicitud de amistad. |

Entrega:

- `FriendshipResponseDTO`.

Notas:

- Solo el usuario receptor puede rechazar.

### DELETE `/friendships/{id}`

Elimina una amistad o cancela una solicitud.

Espera:

| Parametro | Tipo | Funcion |
| --- | --- | --- |
| `id` | `Long` | ID de la amistad o solicitud. |

Entrega:

```json
{
  "message": "Amistad o solicitud eliminada correctamente"
}
```

Notas:

- Puede hacerlo cualquiera de los dos participantes.

### GET `/friendships/me`

Lista las amistades aceptadas del usuario autenticado.

Espera:

- Header `Authorization: Bearer <token>`.

Entrega:

- `List<FriendshipResponseDTO>`.

Notas:

- Este endpoint alimenta la logica del feed `FRIENDS`.

### GET `/friendships/requests`

Lista las solicitudes de amistad pendientes recibidas por el usuario autenticado.

Espera:

- Header `Authorization: Bearer <token>`.

Entrega:

- `List<FriendshipResponseDTO>`.

## Health

Los endpoints de esta seccion son publicos.

### GET `/health`

Devuelve la salud global del backend.

No requiere autenticacion.

Entrega:

- `HealthResponseDTO`.
- Estado global.
- Estado de modulos monitoreados.

### GET `/health/{module}`

Devuelve la salud de un modulo especifico.

No requiere autenticacion.

Espera:

| Parametro | Tipo | Funcion |
| --- | --- | --- |
| `module` | `HealthModule` | Modulo a consultar. |

Valores de `HealthModule`:

```text
API
DATABASE
AUTH
USERS
POSTS
FRIENDSHIPS
```

Ejemplos:

```text
GET /health/API
GET /health/DATABASE
GET /health/AUTH
GET /health/USERS
GET /health/POSTS
GET /health/FRIENDSHIPS
```

Entrega:

- `ModuleHealthResponseDTO`.

## Enums

### `Rol`

```text
STUDENT
TEACHER
ADMIN
```

### `ProgrammingLanguage`

```text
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

```text
COMMUNITY_POST
COURSE_ANNOUNCEMENT
```

### `PostCategory`

```text
GENERAL
ACHIEVEMENT
QUESTION
PROJECT
RESOURCE
COURSE
ANNOUNCEMENT
```

### `FeedFilterTab`

```text
FEATURED
NEW
FRIENDS
```

### `PostReportReason`

```text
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

```text
BRONCE
PLATA
ORO
PLATINO
ESMERALDA
RUBI
DIAMANTE
```

### `HealthModule`

```text
API
DATABASE
AUTH
USERS
POSTS
FRIENDSHIPS
```

## Respuestas de Mensaje

Algunos endpoints devuelven `ApiMessageResponseDTO`.

Este DTO se usa cuando el backend no necesita devolver una entidad completa y solo necesita confirmar que la accion se realizo.

Ejemplo:

```json
{
  "message": "Post desactivado correctamente"
}
```

Endpoints que actualmente devuelven solo mensaje:

- `PATCH /users/me/deactivate`
- `PATCH /users/admin/{id}/activate`
- `PATCH /users/admin/{id}/role`
- `PATCH /users/admin/{id}/medal`
- `PATCH /users/admin/{id}/puntuation`
- `POST /posts/{id}/stars`
- `DELETE /posts/{id}`
- `PATCH /posts/{id}/activate`
- `DELETE /friendships/{id}`
