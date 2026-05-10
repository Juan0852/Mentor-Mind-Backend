# Diseño del Backend - MentorMind

Documento de diseño del backend basado en el código real del proyecto ubicado en `src/main/java/com/mentormind/backend`.

## Alcance y criterio de modelado

- Los diagramas se han construido a partir de entidades JPA, controladores, servicios, repositorios, mappers y DTOs existentes.
- Cuando una pieza aparece en el código pero no está expuesta por un caso de uso completo, se marca como `pendiente` o `modelo propuesto`.
- Los diagramas de secuencia reflejan el flujo real entre `Controller -> Service -> Repository -> Entity/DB`.
- Para no volver ilegible el diagrama de clases, se muestran los DTOs principales y las relaciones relevantes.

## 1. Diagrama de clases

Para mejorar la legibilidad, el diagrama de clases se presenta por capas. En vez de concentrar todo en un único diagrama con demasiadas relaciones cruzadas, se separan:

- modelo de dominio (`entities`)
- contratos de entrada/salida (`DTOs`)
- lógica de aplicación (`services`, `repositories`, `mappers`)
- capa de exposición (`controllers`)

### 1.1 Entidades del dominio

```mermaid
classDiagram

class BaseEntity {
  -createdAt: LocalDateTime
  -updatedAt: LocalDateTime
  -deletedAt: LocalDateTime
}

class UserEntity {
  -id: Long
  -username: String
  -email: String
  -password_hash: String
  -profileImageUrl: String
  -puntuation: Integer
  -medal: Medal
  -rol: Rol
  -state: State
  -programmingLanguages: List~ProgrammingLanguage~
}

class FriendshipEntity {
  -id: Long
  -requester: UserEntity
  -addressee: UserEntity
  -status: FriendshipStatus
}

class PostEntity {
  -id: Long
  -author: UserEntity
  -title: String
  -category: PostCategory
  -description: String
  -imageUrl: String
  -postType: PostType
  -price: BigDecimal
  -state: State
}

class CommentEntity {
  -id: Long
  -post: PostEntity
  -author: UserEntity
  -content: String
}

class PostStarEntity {
  -id: Long
  -post: PostEntity
  -user: UserEntity
}

class PostReportEntity {
  -id: Long
  -post: PostEntity
  -reporter: UserEntity
  -reason: PostReportReason
  -details: String
}

BaseEntity <|-- UserEntity
BaseEntity <|-- FriendshipEntity
BaseEntity <|-- PostEntity
BaseEntity <|-- CommentEntity
BaseEntity <|-- PostStarEntity
BaseEntity <|-- PostReportEntity

UserEntity "1" --> "0..*" PostEntity : author
UserEntity "1" --> "0..*" FriendshipEntity : requester
UserEntity "1" --> "0..*" FriendshipEntity : addressee
UserEntity "1" --> "0..*" CommentEntity : author
UserEntity "1" --> "0..*" PostStarEntity : user
UserEntity "1" --> "0..*" PostReportEntity : reporter
PostEntity "1" --> "0..*" CommentEntity : comments
PostEntity "1" --> "0..*" PostStarEntity : stars
PostEntity "1" --> "0..*" PostReportEntity : reports
```

### 1.2 DTOs principales

```mermaid
classDiagram

class RegisterUserRequestDTO {
  +username: String
  +email: String
  +password: String
  +profileImageUrl: String
  +rol: Rol
  +programmingLanguages: List~ProgrammingLanguage~
}

class RegisterUserResponseDTO {
  +token: String
  +id: Long
  +username: String
  +email: String
  +profileImageUrl: String
  +rol: Rol
  +programmingLanguages: List~ProgrammingLanguage~
}

class LoginUserRequestDTO {
  +email: String
  +password: String
}

class LoginUserResponseDTO {
  +token: String
  +user: UserSummaryResponseDTO
}

class UpdateUserRequestDTO {
  +username: String
  +profileImageUrl: String
}

class UserMeResponseDTO {
  +id: Long
  +username: String
  +email: String
  +profileImageUrl: String
  +puntuation: Integer
  +rol: Rol
  +medal: Medal
  +programmingLanguages: List~ProgrammingLanguage~
}

class UserSummaryResponseDTO {
  +id: Long
  +username: String
  +profileImageUrl: String
  +rol: Rol
}

class CreatePostRequestDTO {
  +postType: PostType
  +title: String
  +category: PostCategory
  +imageUrl: String
  +price: BigDecimal
  +description: String
}

class UpdatePostRequestDTO {
  +postType: PostType
  +title: String
  +category: PostCategory
  +imageUrl: String
  +price: BigDecimal
  +description: String
}

class PostResponseDTO {
  +id: Long
  +postType: PostType
  +title: String
  +category: PostCategory
  +imageUrl: String
  +price: BigDecimal
  +description: String
  +commentCount: Long
  +starCount: Long
  +createdAt: LocalDateTime
  +updatedAt: LocalDateTime
  +author: UserSummaryResponseDTO
}

class PostSummaryResponseDTO {
  +id: Long
  +postType: PostType
  +title: String
  +category: PostCategory
  +imageUrl: String
  +price: BigDecimal
  +description: String
  +commentCount: Long
  +starCount: Long
  +createdAt: LocalDateTime
  +author: UserSummaryResponseDTO
}

class CreateCommentRequestDTO {
  +content: String
}

class CommentResponseDTO {
  +id: Long
  +postId: Long
  +content: String
  +createdAt: LocalDateTime
  +author: UserSummaryResponseDTO
}

class CreatePostReportRequestDTO {
  +reason: PostReportReason
  +details: String
}

class PostReportResponseDTO {
  +id: Long
  +postId: Long
  +reason: PostReportReason
  +details: String
  +createdAt: LocalDateTime
  +reporter: UserSummaryResponseDTO
}

class FriendshipResponseDTO {
  +id: Long
  +status: FriendshipStatus
  +requester: UserSummaryResponseDTO
  +addressee: UserSummaryResponseDTO
  +createdAt: LocalDateTime
  +updatedAt: LocalDateTime
}

class ApiMessageResponseDTO {
  +message: String
}

class HealthResponseDTO {
  +status: HealthStatus
  +timestamp: LocalDateTime
  +modules: List~ModuleHealthResponseDTO~
}

class ModuleHealthResponseDTO {
  +module: HealthModule
  +status: HealthStatus
  +message: String
  +timestamp: LocalDateTime
}

LoginUserResponseDTO --> UserSummaryResponseDTO
PostResponseDTO --> UserSummaryResponseDTO
PostSummaryResponseDTO --> UserSummaryResponseDTO
CommentResponseDTO --> UserSummaryResponseDTO
PostReportResponseDTO --> UserSummaryResponseDTO
FriendshipResponseDTO --> UserSummaryResponseDTO
HealthResponseDTO --> ModuleHealthResponseDTO
```

### 1.3 Servicios de aplicacion

```mermaid
classDiagram

class AuthService {
  +registerAndLogin(dto) RegisterUserResponseDTO
  +login(dto) LoginUserResponseDTO
}

class UserService {
  +softDeleteUser(userId)
  +getMe(id) UserMeResponseDTO
  +updateUser(id, request) UserMeResponseDTO
}

class AdminUserService {
  +activateUser(userId)
  +updateUserRole(userId, rol)
  +updateUserMedal(userId, medal)
  +updateUserPuntuation(userId, puntuation)
}

class PostService {
  +findFeedPosts(filter, userId, pageable)
  +getPostById(id)
  +getPostByAuthor(userId)
  +createPost(dto, userId)
  +updatePost(dto, postId, editorUserId)
  +addComment(dto, postId, userId)
  +addStar(postId, userId)
  +reportPost(dto, postId, reporterId)
  +softDelete(postId, userId)
  +activatePost(postId, userId)
  +desactivarPostsDeUsuario(userId)
}

class FriendshipService {
  +sendFriendRequest(requesterId, addresseeId)
  +acceptFriendRequest(friendshipId, authenticatedUserId)
  +rejectFriendRequest(friendshipId, authenticatedUserId)
  +deleteFriendship(friendshipId, authenticatedUserId)
  +findMyFriends(authenticatedUserId)
  +findMyPendingRequests(authenticatedUserId)
}

class UserProgressService {
  +initializeProgress(user)
  +rewardPostCreation(userId)
  +rewardAcceptedFriendship(requesterId, addresseeId)
  +rewardCoursePurchase(studentId, teacherId)
  +updatePuntuation(userId, puntuation)
  +resolveMedal(puntuation) Medal
}

class HealthService {
  +getHealth()
  +getModuleHealth(module)
}

AuthService --> UserProgressService
PostService --> UserProgressService
FriendshipService --> UserProgressService
AdminUserService --> UserProgressService
```

### 1.4 Repositorios, mappers y utilidades de soporte

```mermaid
classDiagram

class JwtUtil {
  +generateToken(email) String
  +extractEmail(token) String
  +validateToken(token, email) boolean
}

class UserRepository
class FriendshipRepository
class PostRepository
class CommentRepository
class PostStarRepository
class PostReportRepository

class AuthMapper
class UserMapper
class PostMapper
class CommentMapper
class PostReportMapper
class FriendshipMapper

class AuthService
class UserService
class AdminUserService
class PostService
class FriendshipService
class HealthService
class UserProgressService

AuthService --> UserRepository
AuthService --> PasswordEncoder
AuthService --> JwtUtil
AuthService --> AuthMapper

UserService --> UserRepository
UserService --> PostService
UserService --> UserMapper

AdminUserService --> UserRepository

PostService --> PostRepository
PostService --> UserRepository
PostService --> CommentRepository
PostService --> PostStarRepository
PostService --> PostReportRepository
PostService --> PostMapper
PostService --> CommentMapper
PostService --> PostReportMapper

FriendshipService --> FriendshipRepository
FriendshipService --> UserRepository
FriendshipService --> FriendshipMapper

HealthService --> UserRepository
HealthService --> FriendshipRepository
HealthService --> PostRepository
HealthService --> CommentRepository
HealthService --> PostStarRepository
HealthService --> PostReportRepository

UserProgressService --> UserRepository
```

### 1.5 Controllers y nombres de servicios asociados

```mermaid
flowchart LR
    AuthController["AuthController"] --> AuthService["AuthService"]
    UserController["UserController"] --> UserService["UserService"]
    AdminUserController["AdminUserController"] --> AdminUserService["AdminUserService"]
    PostController["PostController"] --> PostService["PostService"]
    FriendshipController["FriendshipController"] --> FriendshipService["FriendshipService"]
    HealthController["HealthController"] --> HealthService["HealthService"]
```

### Observaciones sobre los diagramas de clases

- `UserEntity`, `PostEntity`, `FriendshipEntity`, `CommentEntity`, `PostStarEntity` y `PostReportEntity` son entidades persistentes reales.
- Los `ResponseDTO` siguen una línea inmutable en gran parte del proyecto; los `RequestDTO` son mutables con constructor vacío y setters.
- `rewardCoursePurchase()` existe en `UserProgressService`, pero no hay todavía un flujo REST implementado de compra de curso en este backend. Por tanto, se considera una capacidad preparada pero `pendiente de caso de uso`.
- Los `controllers` se representan solo con el nombre del servicio principal al que delegan, para evitar un grafo excesivamente cargado y poco util para lectura academica.

## 2. Diagramas de secuencia

### 2.1 Registro de usuario

```mermaid
sequenceDiagram
    autonumber
    actor Cliente
    participant AuthController
    participant AuthService
    participant PasswordEncoder
    participant AuthMapper
    participant UserProgressService
    participant UserRepository
    participant JwtUtil
    participant DB

    Cliente->>AuthController: POST /auth/register (RegisterUserRequestDTO)
    AuthController->>AuthService: registerAndLogin(dto)
    AuthService->>PasswordEncoder: encode(dto.password)
    PasswordEncoder-->>AuthService: passwordHash
    AuthService->>AuthMapper: toEntity(dto, passwordHash)
    AuthMapper-->>AuthService: UserEntity
    AuthService->>UserProgressService: initializeProgress(user)
    UserProgressService-->>AuthService: user con puntuation y medal inicial
    AuthService->>UserRepository: save(user)
    UserRepository->>DB: INSERT users + user_programming_languages
    DB-->>UserRepository: user persistido
    UserRepository-->>AuthService: savedUser
    AuthService->>JwtUtil: generateToken(savedUser.email)
    JwtUtil-->>AuthService: token
    AuthService->>AuthMapper: toResponseDTO(savedUser, token)
    AuthMapper-->>AuthService: RegisterUserResponseDTO
    AuthService-->>AuthController: RegisterUserResponseDTO
    AuthController-->>Cliente: 201 Created + token + datos usuario
```

### 2.2 Login de usuario

```mermaid
sequenceDiagram
    autonumber
    actor Cliente
    participant AuthController
    participant AuthService
    participant UserRepository
    participant DB
    participant PasswordEncoder
    participant JwtUtil
    participant AuthMapper

    Cliente->>AuthController: POST /auth/login (LoginUserRequestDTO)
    AuthController->>AuthService: login(dto)
    AuthService->>UserRepository: findByEmail(dto.email)
    UserRepository->>DB: SELECT user by email
    DB-->>UserRepository: UserEntity / vacio
    UserRepository-->>AuthService: UserEntity
    AuthService->>AuthService: validar state == ACTIVATED
    AuthService->>PasswordEncoder: matches(dto.password, user.password_hash)
    PasswordEncoder-->>AuthService: true/false
    AuthService->>JwtUtil: generateToken(user.email)
    JwtUtil-->>AuthService: token
    AuthService->>AuthMapper: toLoginResponseDTO(user, token)
    AuthMapper-->>AuthService: LoginUserResponseDTO
    AuthService-->>AuthController: LoginUserResponseDTO
    AuthController-->>Cliente: 200 OK + token + user summary
```

### 2.3 Creación de post

```mermaid
sequenceDiagram
    autonumber
    actor Cliente
    participant PostController
    participant PostService
    participant UserRepository
    participant PostMapper
    participant PostRepository
    participant UserProgressService
    participant DB

    Cliente->>PostController: POST /posts (CreatePostRequestDTO, JWT)
    PostController->>PostService: createPost(dto, authenticatedUserId)
    PostService->>UserRepository: findById(userId)
    UserRepository->>DB: SELECT user by id
    DB-->>UserRepository: UserEntity
    UserRepository-->>PostService: author
    PostService->>PostService: validar usuario activo
    PostService->>PostService: validar postType, price y rol
    PostService->>PostMapper: toEntity(dto)
    PostMapper-->>PostService: PostEntity
    PostService->>PostService: setAuthor(author), setState(ACTIVATED)
    PostService->>PostRepository: save(post)
    PostRepository->>DB: INSERT post
    DB-->>PostRepository: post persistido
    PostRepository-->>PostService: post
    PostService->>UserProgressService: rewardPostCreation(author.id)
    UserProgressService->>UserRepository: findById(author.id)
    UserRepository->>DB: SELECT user by id
    DB-->>UserRepository: UserEntity
    UserRepository-->>UserProgressService: user
    UserProgressService->>DB: UPDATE users SET puntuation, medal
    PostService->>PostService: toPostResponseDTO(post)
    PostService-->>PostController: PostResponseDTO
    PostController-->>Cliente: 201 Created + post detallado
```

### 2.4 Dar star a un post

```mermaid
sequenceDiagram
    autonumber
    actor Cliente
    participant PostController
    participant PostService
    participant PostRepository
    participant UserRepository
    participant PostStarRepository
    participant DB

    Cliente->>PostController: POST /posts/{id}/stars (JWT)
    PostController->>PostService: addStar(postId, userId)
    PostService->>PostRepository: findByIdAndState(postId, ACTIVATED)
    PostRepository->>DB: SELECT active post
    DB-->>PostRepository: PostEntity
    PostRepository-->>PostService: PostEntity
    PostService->>UserRepository: findById(userId)
    UserRepository->>DB: SELECT user by id
    DB-->>UserRepository: UserEntity
    UserRepository-->>PostService: UserEntity
    PostService->>PostService: validar usuario activo
    PostService->>PostStarRepository: existsByPostIdAndUserId(postId, userId)
    PostStarRepository->>DB: SELECT exists star
    DB-->>PostStarRepository: true/false
    alt ya existe star
        PostStarRepository-->>PostService: true
        PostService-->>PostController: void
        PostController-->>Cliente: 200 OK + ApiMessageResponseDTO
    else no existe star
        PostStarRepository-->>PostService: false
        PostService->>PostStarRepository: save(PostStarEntity)
        PostStarRepository->>DB: INSERT post_stars
        DB-->>PostStarRepository: star persistida
        PostStarRepository-->>PostService: PostStarEntity
        PostService-->>PostController: void
        PostController-->>Cliente: 200 OK + ApiMessageResponseDTO
    end
```

### 2.5 Envío de solicitud de amistad

```mermaid
sequenceDiagram
    autonumber
    actor Cliente
    participant FriendshipController
    participant FriendshipService
    participant UserRepository
    participant FriendshipRepository
    participant FriendshipMapper
    participant DB

    Cliente->>FriendshipController: POST /friendships/{userId} (JWT)
    FriendshipController->>FriendshipService: sendFriendRequest(requesterId, addresseeId)
    FriendshipService->>FriendshipService: validar requesterId != addresseeId
    FriendshipService->>UserRepository: findById(requesterId)
    UserRepository->>DB: SELECT requester
    DB-->>UserRepository: UserEntity
    UserRepository-->>FriendshipService: requester
    FriendshipService->>UserRepository: findById(addresseeId)
    UserRepository->>DB: SELECT addressee
    DB-->>UserRepository: UserEntity
    UserRepository-->>FriendshipService: addressee
    FriendshipService->>FriendshipService: validar ambos usuarios activos
    FriendshipService->>FriendshipRepository: findBetweenUsers(requesterId, addresseeId)
    FriendshipRepository->>DB: SELECT friendship between users
    DB-->>FriendshipRepository: vacio / existente
    FriendshipRepository-->>FriendshipService: resultado
    FriendshipService->>FriendshipRepository: save(FriendshipEntity PENDING)
    FriendshipRepository->>DB: INSERT friendships
    DB-->>FriendshipRepository: amistad persistida
    FriendshipRepository-->>FriendshipService: FriendshipEntity
    FriendshipService->>FriendshipMapper: toFriendshipResponseDTO(entity)
    FriendshipMapper-->>FriendshipService: FriendshipResponseDTO
    FriendshipService-->>FriendshipController: FriendshipResponseDTO
    FriendshipController-->>Cliente: 201 Created + solicitud PENDING
```

### 2.6 Aceptación de solicitud de amistad

```mermaid
sequenceDiagram
    autonumber
    actor Cliente
    participant FriendshipController
    participant FriendshipService
    participant FriendshipRepository
    participant UserProgressService
    participant UserRepository
    participant FriendshipMapper
    participant DB

    Cliente->>FriendshipController: PATCH /friendships/{id}/accept (JWT)
    FriendshipController->>FriendshipService: acceptFriendRequest(friendshipId, authenticatedUserId)
    FriendshipService->>FriendshipRepository: findById(friendshipId)
    FriendshipRepository->>DB: SELECT friendship by id
    DB-->>FriendshipRepository: FriendshipEntity
    FriendshipRepository-->>FriendshipService: FriendshipEntity
    FriendshipService->>FriendshipService: validar addressee == authenticatedUserId
    FriendshipService->>FriendshipService: validar status == PENDING
    FriendshipService->>FriendshipService: validar requester/addressee activos
    FriendshipService->>FriendshipService: setStatus(ACCEPTED)
    FriendshipService->>UserProgressService: rewardAcceptedFriendship(requesterId, addresseeId)
    UserProgressService->>UserRepository: findById(requesterId)
    UserRepository->>DB: SELECT requester
    DB-->>UserRepository: UserEntity
    UserRepository-->>UserProgressService: requester
    UserProgressService->>DB: UPDATE users SET puntuation, medal
    UserProgressService->>UserRepository: findById(addresseeId)
    UserRepository->>DB: SELECT addressee
    DB-->>UserRepository: UserEntity
    UserRepository-->>UserProgressService: addressee
    UserProgressService->>DB: UPDATE users SET puntuation, medal
    FriendshipService->>FriendshipMapper: toFriendshipResponseDTO(friendship)
    FriendshipMapper-->>FriendshipService: FriendshipResponseDTO
    FriendshipService-->>FriendshipController: FriendshipResponseDTO
    FriendshipController-->>Cliente: 200 OK + solicitud ACCEPTED
```

## 3. Diagrama Entidad-Relación (E/R)

Diagrama conceptual basado en las entidades reales del backend:

```mermaid
erDiagram
    USER ||--o{ POST : crea
    USER ||--o{ COMMENT : escribe
    POST ||--o{ COMMENT : recibe
    USER ||--o{ POST_STAR : da
    POST ||--o{ POST_STAR : recibe
    USER ||--o{ POST_REPORT : reporta
    POST ||--o{ POST_REPORT : recibe
    USER ||--o{ FRIENDSHIP : requester
    USER ||--o{ FRIENDSHIP : addressee
    USER ||--o{ USER_PROGRAMMING_LANGUAGE : tiene

    USER {
        long id
        string username
        string email
        string password_hash
        string profile_image_url
        int puntuation
        string medal
        string rol
        string state
        datetime created_at
        datetime updated_at
        datetime deleted_at
    }

    POST {
        long id
        long author_id
        string title
        string category
        text description
        string image_url
        string post_type
        decimal price
        string state
        datetime created_at
        datetime updated_at
        datetime deleted_at
    }

    COMMENT {
        long id
        long post_id
        long author_id
        text content
        datetime created_at
        datetime updated_at
        datetime deleted_at
    }

    POST_STAR {
        long id
        long post_id
        long user_id
        datetime created_at
        datetime updated_at
        datetime deleted_at
    }

    POST_REPORT {
        long id
        long post_id
        long reporter_id
        string reason
        text details
        datetime created_at
        datetime updated_at
        datetime deleted_at
    }

    FRIENDSHIP {
        long id
        long requester_id
        long addressee_id
        string status
        datetime created_at
        datetime updated_at
        datetime deleted_at
    }

    USER_PROGRAMMING_LANGUAGE {
        long user_id
        string language
    }
```

### Observaciones del E/R

- `USER_PROGRAMMING_LANGUAGE` no es una entidad Java separada, pero sí existe como tabla de apoyo real por el uso de `@ElementCollection`.
- `POST_STAR` y `POST_REPORT` son entidades intermedias con restricciones de unicidad por usuario/post.
- `FRIENDSHIP` modela tanto solicitudes pendientes como amistades aceptadas o rechazadas a través del atributo `status`.

## 4. Diagrama relacional

Modelo relacional resultante a partir de las entidades JPA reales:

```mermaid
erDiagram
    USERS {
        BIGINT id PK
        VARCHAR username
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR profile_image_url
        INTEGER puntuation
        VARCHAR medal
        VARCHAR rol
        VARCHAR state
        TIMESTAMP created_at
        TIMESTAMP updated_at
        TIMESTAMP deleted_at
    }

    USER_PROGRAMMING_LANGUAGES {
        BIGINT user_id FK
        VARCHAR language
    }

    POSTS {
        BIGINT id PK
        BIGINT author_id FK
        VARCHAR title
        VARCHAR category
        TEXT description
        VARCHAR image_url
        VARCHAR post_type
        DECIMAL price
        VARCHAR state
        TIMESTAMP created_at
        TIMESTAMP updated_at
        TIMESTAMP deleted_at
    }

    COMMENTS {
        BIGINT id PK
        BIGINT post_id FK
        BIGINT author_id FK
        TEXT content
        TIMESTAMP created_at
        TIMESTAMP updated_at
        TIMESTAMP deleted_at
    }

    POST_STARS {
        BIGINT id PK
        BIGINT post_id FK
        BIGINT user_id FK
        TIMESTAMP created_at
        TIMESTAMP updated_at
        TIMESTAMP deleted_at
    }

    POST_REPORTS {
        BIGINT id PK
        BIGINT post_id FK
        BIGINT reporter_id FK
        VARCHAR reason
        TEXT details
        TIMESTAMP created_at
        TIMESTAMP updated_at
        TIMESTAMP deleted_at
    }

    FRIENDSHIPS {
        BIGINT id PK
        BIGINT requester_id FK
        BIGINT addressee_id FK
        VARCHAR status
        TIMESTAMP created_at
        TIMESTAMP updated_at
        TIMESTAMP deleted_at
    }

    USERS ||--o{ USER_PROGRAMMING_LANGUAGES : user_id
    USERS ||--o{ POSTS : author_id
    USERS ||--o{ COMMENTS : author_id
    USERS ||--o{ POST_STARS : user_id
    USERS ||--o{ POST_REPORTS : reporter_id
    USERS ||--o{ FRIENDSHIPS : requester_id
    USERS ||--o{ FRIENDSHIPS : addressee_id
    POSTS ||--o{ COMMENTS : post_id
    POSTS ||--o{ POST_STARS : post_id
    POSTS ||--o{ POST_REPORTS : post_id
```

### Restricciones y reglas de integridad

#### Tabla `users`

- `id` es clave primaria.
- `email` es `UNIQUE` y `NOT NULL`.
- `username` es `NOT NULL`.
- `password_hash` es `NOT NULL`.
- `rol` es `NOT NULL`.
- `state` es `NOT NULL`.

#### Tabla `user_programming_languages`

- `user_id` es clave foránea hacia `users.id`.
- `language` es `NOT NULL`.
- No existe en el código una entidad dedicada; es una tabla derivada de `@ElementCollection`.

#### Tabla `posts`

- `id` es clave primaria.
- `author_id` es clave foránea hacia `users.id`.
- `title` es `NOT NULL`.
- `category` es `NOT NULL`.
- `description` es `NOT NULL`.
- `post_type` es `NOT NULL`.
- `state` es `NOT NULL`.
- `price` puede ser `NULL` para publicaciones de comunidad.

#### Tabla `comments`

- `id` es clave primaria.
- `post_id` es clave foránea hacia `posts.id`.
- `author_id` es clave foránea hacia `users.id`.
- `content` es `NOT NULL`.

#### Tabla `post_stars`

- `id` es clave primaria.
- `post_id` es clave foránea hacia `posts.id`.
- `user_id` es clave foránea hacia `users.id`.
- Restricción `UNIQUE(post_id, user_id)` para evitar stars duplicadas.

#### Tabla `post_reports`

- `id` es clave primaria.
- `post_id` es clave foránea hacia `posts.id`.
- `reporter_id` es clave foránea hacia `users.id`.
- `reason` es `NOT NULL`.
- Restricción `UNIQUE(post_id, reporter_id)` para evitar más de un reporte por usuario sobre el mismo post.

#### Tabla `friendships`

- `id` es clave primaria.
- `requester_id` es clave foránea hacia `users.id`.
- `addressee_id` es clave foránea hacia `users.id`.
- Restricción `UNIQUE(requester_id, addressee_id)`.
- La lógica de negocio adicional para evitar solicitudes invertidas duplicadas no está en la restricción SQL, sino en `FriendshipRepository.findBetweenUsers()` y en `FriendshipService.sendFriendRequest()`.

## 5. Prototipo de la aplicación

Este documento corresponde al backend, por lo que el prototipo visual no se modela aqui como diagrama funcional del servidor. Aun asi, si existe una referencia valida del estado actual del frontend y conviene documentarla para contrastar contratos, pantallas y flujos.

### 5.1 Referencia localizada del frontend

En el repositorio actual si existe un documento de contraste del frontend:

- [FRONTEND_ESTADO_ACTUAL.md](/Users/juanmontero/IdeaProjects/Backend/docs/FRONTEND_ESTADO_ACTUAL.md)

Segun ese documento, el frontend actualmente identificado es:

- una aplicacion Android construida con `Jetpack Compose`
- organizada con rutas, `ViewModel`, `UiState` y componentes reutilizables
- con flujo visual principal ya montado, pero todavia con varios estados mock o seeders locales

No se ha localizado en este workspace un frontend web implementado como proyecto independiente. Por tanto, la referencia valida y documentada a fecha de este diseno es el frontend movil en Compose.

### 5.2 Pantallas y flujo actualmente prototipados

Las pantallas descritas en el documento del frontend son:

- `Splash`
- `Onboarding`
- `Login`
- `Register`
- `RegisterRole`
- `Feed`
- `Publish`
- `Cart`
- `Profile`

Este estado confirma que el prototipo de aplicacion si existe, pero se encuentra del lado cliente y no del backend. El backend actual ya cubre buena parte de los contratos necesarios para integrar ese flujo.

### 5.3 Contraste backend vs prototipo actual

Las areas donde el prototipo frontend ya tiene soporte claro del backend actual son:

- autenticacion: `POST /auth/register` y `POST /auth/login`
- perfil propio: `GET /users/me`, `PATCH /users/me`, `PATCH /users/me/deactivate`
- publicaciones: `GET /posts`, `GET /posts/{id}`, `GET /posts/author/{userId}`, `POST /posts`, `PUT /posts/{id}`, `DELETE /posts/{id}`, `PATCH /posts/{id}/activate`
- interacciones sociales del post: comentarios, stars y reportes
- amistades: enviar, aceptar, rechazar, eliminar y consultar
- salud del sistema: `GET /health` y `GET /health/{module}`

Las areas donde el prototipo visual existe pero la integracion sigue parcial, pendiente o apoyada en mocks son:

- `Cart`, ya que no existe todavia un flujo de compra o checkout implementado en backend
- acreditacion de profesor, porque el frontend contempla adjunto o validacion adicional y el backend aun no modela ese proceso como caso cerrado
- subida real de imagenes, porque el backend actualmente trabaja con `imageUrl` y no con almacenamiento de archivos
- mensajeria o chat, que aparece como idea de producto pero no como modulo implementado
- persistencia de sesion y decisiones de onboarding completamente integradas en cliente

### 5.4 Conclusion del apartado de prototipo

Para este entregable, el prototipo de la aplicacion debe entenderse como un artefacto del frontend y su referencia vigente es el documento [FRONTEND_ESTADO_ACTUAL.md](/Users/juanmontero/IdeaProjects/Backend/docs/FRONTEND_ESTADO_ACTUAL.md).

En consecuencia:

- `Si aplica mencionar prototipo`, pero como referencia cruzada del cliente y no como componente implementado dentro del backend.
- El backend actual ya permite integrar las pantallas nucleares de autenticacion, feed, publicar, perfil y amistades.
- Las funcionalidades de carrito, acreditacion de profesor, mensajeria y subida real de archivos siguen siendo `pendientes` o `modelo propuesto`, no capacidades cerradas del sistema actual.

## Anexo: observaciones de diseño relevantes

### Seguridad

- El backend utiliza JWT mediante `JwtUtil`.
- `SecurityConfig` expone como públicas solo las rutas `/auth/**` y `/health/**`.
- `/users/admin/**` requiere rol `ADMIN`.
- `/users/**`, `/posts/**` y `/friendships/**` requieren autenticación.

### Soft delete

- `UserEntity` y `PostEntity` manejan estado lógico mediante `State`.
- `BaseEntity` aporta `deletedAt`, pero la visibilidad principal se gobierna por el atributo `state`.
- La desactivación de usuario propaga una desactivación masiva de sus posts con `PostRepository.softDeleteByAuthorId(...)`.

### Progreso y gamificación

- `UserProgressService` gestiona:
  - inicialización de puntos/medalla,
  - recompensa por crear post,
  - recompensa por aceptar amistad,
  - recompensa por compra de curso (`pendiente de flujo REST real`),
  - recalculo de medalla por puntuación.

### Alcance real implementado vs. preparado

Implementado de forma observable por API REST:

- Registro y login.
- Perfil propio.
- Administración básica de usuarios.
- Feed, posts, comentarios, stars y reportes.
- Amistades.
- Health global y por módulo.

Preparado pero no expuesto como caso de uso completo:

- Recompensa por compra de curso en `UserProgressService`.
- El documento no lo modela como funcionalidad cerrada del backend, sino como capacidad `pendiente`.
