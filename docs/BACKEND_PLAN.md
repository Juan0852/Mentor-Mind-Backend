# Plan de Implementacion Backend

> Basado en `docs/THINGS_TO_DO.md` — seccion **Backend**.
> Arquitectura: Layered (Controller → Service → Repository) con Mappers estaticos, DTOs inmutables para response y mutables para request, soft delete con `State`, JWT stateless.

---

## Flujo de Git

Todas las ramas nacen desde `develop` y se mergean de vuelta a `develop` una vez completadas.

### Convencion de nombres de ramas

| Prefijo | Uso | Ejemplo |
|---|---|---|
| `refactor/` | Cambios en codigo existente sin agregar funcionalidad nueva (reorganizar, renombrar, simplificar, cambiar validaciones) | `refactor/post-type-category` |
| `feature/` | Nueva funcionalidad que agrega endpoints, entidades o comportamiento que no existia | `feature/course-classes`, `feature/notifications` |
| `bugfix/` | Correccion de un bug encontrado en develop | `bugfix/comment-pagination` |
| `hotfix/` | Correccion urgente en produccion | `hotfix/login-crash` |

### Flujo paso a paso

```
1. Posicionarse en develop y actualizar
   git checkout develop
   git pull origin develop

2. Crear la rama con el prefijo correspondiente
   git checkout -b feature/course-classes

3. Desarrollar en la rama (hacer commits, pushear)
   git add .
   git commit -m "feat: agregar CourseEntity y CourseClassEntity"
   git push origin feature/course-classes

4. Al terminar, volver a develop y mergear
   git checkout develop
   git pull origin develop
   git merge feature/course-classes
   git push origin develop
```

### Convencion de commits

- **Idioma:** Ingles siempre.
- **Estilo:** Lo mas detallado posible. No `fix bug` ni `update stuff`. Explicar el QUE y el PORQUE.
- **Tono:** Un poquito de ironia cuando el contexto lo permita. Se codigo, no un acta legal.
- **Formato:** `tipo: descripcion detallada` — donde tipo = `feat`, `fix`, `refactor`, `docs`, `chore`, etc.

**Ejemplos:**
```
refactor: remove COURSE and ANNOUNCEMENT from PostCategory because 
courses have their own endpoint now and these values are orphans 
that nobody loves anymore

feat: add paginated endpoint for post comments so the frontend 
can actually read what people wrote instead of guessing

feat: add description field to UserEntity because believe it or not, 
users want to tell the world about themselves and their coffee preferences

feat: create CourseClassEntity because a course without a schedule 
is just a really expensive PDF

fix: prevent COURSE_ANNOUNCEMENT from being created via POST /posts 
because courses deserve their own VIP entrance, not the back door
```

```
                              develop
                                │
                 ┌──────────────┼──────────────┐
                 │              │              │
          refactor/       feature/        feature/
         post-type-      course-         notifications
          category        classes            │
                 │              │              │
                 │   commits    │   commits    │   commits
                 │              │              │
                 ▼              ▼              ▼
           (push +       (push +         (push +
            merge         merge           merge
           back to       back to         back to
           develop)      develop)        develop)
                 │              │              │
                 ▼              ▼              ▼
                              develop
                         (con todo integrado)
                                │
                          mas ramas...
```

### Ramas asignadas a cada paso del plan

| Paso | Que | Rama |
|---|---|---|
| 1 | Refactor PostType/PostCategory | `refactor/post-type-category` |
| 2 | Comentarios paginados | `feature/post-comments` |
| 3 | Perfil publico + descripcion | `feature/user-profile` |
| 4 | Amigos (listar, mutuos) | `feature/friend-list` |
| 5 | Rangos y Puntos (progreso) | `feature/rank-progress` |
| 6 | Modulo de Cursos | `feature/course-classes` |
| 7 | Curso genera Post | `feature/course-post-link` |
| 8 | Mensajes/Chat por Curso | `feature/course-messages` |
| 9 | Notificaciones | `feature/notifications` |
| 10 | Medallas con condiciones | `feature/medal-conditions` |

---

## Fase 0 — Refactor de PostType y PostCategory (PREVIO a todo lo demas)

> **Prioridad:** Inmediata. Debe hacerse antes de la Fase 2 (Cursos) porque cambia como funciona la creacion de posts.

### Contexto del problema

Ahora mismo existen estos enums:

```java
// PostType.java
COMMUNITY_POST, COURSE_ANNOUNCEMENT

// PostCategory.java
GENERAL, ACHIEVEMENT, QUESTION, PROJECT, RESOURCE, COURSE, ANNOUNCEMENT
```

Con el nuevo flujo:
- **`COMMUNITY_POST`** → el usuario elige primero que quiere publicar en la comunidad → ahi se despliega el selector de categorias.
- **`COURSE_ANNOUNCEMENT`** → el usuario va a `POST /courses` para crear un curso. NO se despliegan categorias porque un curso no tiene `PostCategory`.
- Los valores `COURSE` y `ANNOUNCEMENT` en `PostCategory` ya no tienen sentido: los cursos se crean por separado y no necesitan categoria.

### Cambios necesarios

1. **Eliminar `COURSE` y `ANNOUNCEMENT` del enum `PostCategory`:**
   ```java
   // ANTES
   GENERAL, ACHIEVEMENT, QUESTION, PROJECT, RESOURCE, COURSE, ANNOUNCEMENT

   // DESPUES
   GENERAL, ACHIEVEMENT, QUESTION, PROJECT, RESOURCE
   ```
   - **Migracion de BD:** Los posts existentes con `category = 'COURSE'` o `category = 'ANNOUNCEMENT'` deben actualizarse a `GENERAL` o eliminarse si son datos de prueba. Se necesita una migracion SQL:
     ```sql
     UPDATE posts SET category = 'GENERAL' WHERE category IN ('COURSE', 'ANNOUNCEMENT');
     ```

2. **Hacer `category` nullable en `PostEntity` y validarlo por PostType en el service:**
   - `PostEntity.category` → nullable (`@Column(nullable = true)`)
   - En `CreatePostRequestDTO` y `UpdatePostRequestDTO` → `category` ya no es `@NotNull`, pasa a ser nullable
   - **Validacion en PostService:** Si `postType == COURSE_ANNOUNCEMENT`, category debe ser `null` (se ignora). Si `postType == COMMUNITY_POST`, category es obligatoria (`@NotNull`).

3. **Rechazar `COURSE_ANNOUNCEMENT` en `POST /posts`:**
   - En `PostService.createPost()`: si `postType == COURSE_ANNOUNCEMENT`, lanzar `BadRequestException("Use POST /courses to create course announcements")`.
   - En `UpdatePostRequestDTO`: solo permitir `COMMUNITY_POST` (o eliminar `postType` del update si no se permite cambiar tipo).
   - Los anuncios de curso se crean exclusivamente via `POST /courses` y el `PostEntity` se genera automaticamente en el `CourseService`.

### Archivos a modificar

| Archivo | Cambio |
|---|---|
| `PostCategory.java` | Eliminar valores `COURSE` y `ANNOUNCEMENT` |
| `PostEntity.java` | Cambiar `category` a nullable |
| `CreatePostRequestDTO.java` | Cambiar `category` de `@NotNull` a nullable con validacion condicional |
| `UpdatePostRequestDTO.java` | Mismo cambio que arriba |
| `PostService.java` | Agregar validacion: `COURSE_ANNOUNCEMENT` rechazado en `createPost()`, `COMMUNITY_POST` requiere `category`, `COURSE_ANNOUNCEMENT` ignora `category` |
| `PostMapper.java` | Ajustar mapeo para `category` nullable |
| `PostResponseDTO.java` | `category` pasa a ser nullable |
| `PostSummaryResponseDTO.java` | `category` pasa a ser nullable |
| Migracion SQL | `UPDATE posts SET category = 'GENERAL' WHERE category IN ('COURSE', 'ANNOUNCEMENT')` |

---

## Fase 1 — Mejoras a lo existente (sin nuevas entidades)

> **Prioridad:** Alta. Son extensiones sobre entidades y endpoints que ya existen. No requieren crear nuevas tablas, solo agregar campos y ajustar DTOs/services.

### 1.1 Rangos y Puntos — Exponer progreso en respuestas

**Que hay ahora:** `UserProgressService` ya tiene los umbrales (`BRONCE:0, PLATA:50, ORO:150, PLATINO:300, ESMERALDA:600, RUBI:1000, DIAMANTE:1500`). No estan expuestos en ningun DTO.

**Que falta:**
- Agregar `puntuation` y `medal` ya estan en `UserMeResponseDTO`, pero falta:
  - `nextRankPoints` — puntos necesarios para el siguiente rango
  - `progressToNextRank` — porcentaje o puntos actuales hacia el siguiente rango

**Como hacerlo:**
1. Agregar metodo en `UserProgressService`:
   ```java
   public Integer getNextRankThreshold(Medal currentMedal) { ... }
   public Double getProgressToNextRank(Integer puntuation, Medal currentMedal) { ... }
   ```
   - Usar el mapa de umbrales que ya existe implicitamente en `resolveMedal()`.
   - Si el usuario ya es DIAMANTE (rango maximo), `nextRankPoints` sera `null` y `progressToNextRank` sera `100.0` (o `null`).
   - `progressToNextRank` = `((puntuation - currentThreshold) / (nextThreshold - currentThreshold)) * 100`, clamped a [0, 100].

2. Modificar `UserMeResponseDTO` — agregar campos:
   ```java
   private final Integer nextRankPoints;
   private final Double progressToNextRank;
   ```

3. Modificar `UserMapper.toUserMeResponseDto()` — calcular los nuevos campos llamando a `UserProgressService`.

4. **Nota:** `UserMapper` es estatico hoy. Para inyectar `UserProgressService`, convertir `UserMapper` en un componente Spring (`@Component`) con inyeccion por constructor, o pasar los valores calculados como parametros al metodo del mapper (patron actual). **Recomiendo pasar parametros** para mantener consistencia con el patron actual.

5. **En el controller:** `UserController.getMe()` debera pedir los valores a `UserProgressService` antes de mapear.

---

### 1.2 Perfiles y Usuarios — Perfil publico y descripcion

**Que hay ahora:** Solo existe `GET /users/me` (perfil propio) y `PATCH /users/me` (actualizar username e imagen). No hay endpoint para ver el perfil de otro usuario ni campo de descripcion.

**Que falta:**
- Campo `description` en `UserEntity`
- Endpoint `GET /users/{id}` para ver perfil publico de otro usuario
- Endpoint para actualizar `description` en `PATCH /users/me`
- Diferenciar respuesta de perfil propio vs perfil publico

**Como hacerlo:**
1. Agregar campo en `UserEntity`:
   ```java
   @Column(columnDefinition = "TEXT")
   private String description;
   ```
   - Nullable por defecto (no obligatorio).

2. Crear `UserProfileResponseDTO` (inmutable):
   ```java
   private final Long id;
   private final String username;
   private final String profileImageUrl;
   private final String description;
   private final Medal medal;
   private final Rol rol;
   private final Integer puntuation;
   private final Integer nextRankPoints;
   private final Double progressToNextRank;
   private final List<ProgrammingLanguage> programmingLanguages;
   ```
   - Perfil publico de otro usuario: misma info que `UserMeResponseDTO` pero **sin email** ni datos sensibles.

3. Agregar campo `description` a `UpdateUserRequestDTO`.

4. Agregar metodo en `UserService`:
   ```java
   public UserProfileResponseDTO getUserProfile(Long userId) { ... }
   ```
   - Buscar usuario por ID con state=ACTIVATED.
   - Retornar exception si no existe o esta DESACTIVADO.

5. Agregar endpoint en `UserController`:
   ```java
   GET /users/{id} → getUserProfile(@PathVariable Long id)
   ```

6. Agregar metodo en `UserMapper`:
   ```java
   public static UserProfileResponseDTO toUserProfileResponseDTO(UserEntity user, Integer nextRankPoints, Double progressToNextRank) { ... }
   ```

7. Modificar `UserMapper.toUserMeResponseDto()` para incluir `description`.

---

### 1.3 Amigos — Listar amigos propios y de otros, amigos en comun

**Que hay ahora:** `GET /friendships/me` retorna ACCEPTED friendships del usuario autenticado. `GET /friendships/requests` retorna PENDING.

**Que falta:**
- Endpoint para listar amigos de otro usuario
- Endpoint para listar amigos disponibles (solo los ACCEPTED) bajo `/me`
- Calculo de amigos en comun entre el usuario autenticado y otro perfil
- Decidir info publica de cada amigo en la lista

**Como hacerlo:**
1. Crear `FriendListResponseDTO` (inmutable):
   ```java
   private final Long id;
   private final String username;
   private final String profileImageUrl;
   private final Medal medal;
   ```
   - Info publica de cada amigo, sin email ni datos sensibles.

2. Agregar metodos en `FriendshipService`:
   ```java
   public List<FriendListResponseDTO> getFriendsOfUser(Long userId) { ... }
   public List<FriendListResponseDTO> getMyFriends(Long authenticatedUserId) { ... }
   public List<FriendListResponseDTO> getMutualFriends(Long authenticatedUserId, Long otherUserId) { ... }
   ```
   - `getMutualFriends`: buscar ACCEPTED friendships de ambos usuarios y comparar (interseccion de sets de IDs).

3. Agregar query en `FriendshipRepository`:
   ```java
   @Query("SELECT f FROM FriendshipEntity f WHERE (f.requester.id = :userId OR f.addressee.id = :userId) AND f.status = 'ACCEPTED'")
   List<FriendshipEntity> findAcceptedFriendshipsByUserId(@Param("userId") Long userId);
   ```

4. Agregar endpoints en `FriendshipController`:
   ```java
   GET /friendships/me/friends       → getMyFriends()         // lista de amigos del auth user
   GET /friendships/users/{id}/friends → getFriendsOfUser()   // lista de amigos de otro usuario
   GET /friendships/mutual/{id}       → getMutualFriends()    // amigos en comun
   ```

5. Crear `FriendMapper`:
   ```java
   public static FriendListResponseDTO toFriendListResponseDTO(UserEntity friend) { ... }
   ```

---

### 1.4 Posts — Endpoint de comentarios paginado

**Que hay ahora:**
- `CommentEntity` ya tiene todos los campos necesarios: `id`, `post`, `author`, `content` (+ `createdAt` heredado)
- `CommentResponseDTO` ya tiene: `id`, `postId`, `content`, `createdAt`, `author` (UserSummaryResponseDTO)
- `CommentRepository` solo tiene `countByPostId()` — falta query paginado
- `PostService.addComment()` ya crea comentarios — falta metodo de lectura
- `POST /posts/{id}/comments` ya existe — falta `GET`
- `CommentMapper.toCommentResponseDTO()` ya existe

**Que falta:**
- Endpoint `GET /posts/{id}/comments` con paginacion para listar comentarios de un post
- Query paginado en el repository
- Metodo en el service para obtener comentarios por post

**Decision:** Los comentarios se cargan via endpoint separado (`GET /posts/{id}/comments`), NO embebidos en el detalle del post. Esto evita respuestas pesadas y permite paginacion. El `PostResponseDTO` no cambia.

**Archivos a MODIFICAR:**

1. **`CommentRepository.java`** — agregar query paginado:
   ```java
   Page<CommentEntity> findByPostIdOrderByCreatedAtAsc(Long postId, Pageable pageable);
   ```

2. **`PostService.java`** — agregar metodo:
   ```java
   public Page<CommentResponseDTO> getCommentsByPostId(Long postId, Pageable pageable) {
       findActivePostEntity(postId); // validar que el post existe y esta ACTIVATED
       Page<CommentEntity> comments = commentRepository.findByPostIdOrderByCreatedAtAsc(postId, pageable);
       return comments.map(comment -> CommentMapper.toCommentResponseDTO(comment));
   }
   ```

**Archivos a CREAR:** Ninguno. Se reutiliza `CommentResponseDTO` y `CommentMapper` existentes.

3. **`PostController.java`** — agregar endpoint:
   ```java
   @GetMapping("/{id}/comments")
   public ResponseEntity<Page<CommentResponseDTO>> getCommentsByPostId(
           @PathVariable Long id,
           @RequestParam(defaultValue = "0") int page,
           @RequestParam(defaultValue = "20") int size) {
       Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").ascending());
       return ResponseEntity.ok(postService.getCommentsByPostId(id, pageable));
   }
   ```

**Resultado:** `GET /posts/{id}/comments?page=0&size=20` retorna una pagina de `CommentResponseDTO`. El `GET /posts/{id}` no se modifica.

---

### 1.5 Posts — Listar posts de un usuario determinado

**Que hay ahora:** `GET /posts/author/{userId}` ya existe y retorna posts de un usuario.

**Que falta:**
- Verificar que incluye la info social necesaria (no aplica mucho para posts, pero si para el perfil del usuario que los crea).
- El endpoint ya funciona, solo hay que asegurarse de que la respuesta tiene los campos necesarios.

**Como hacerlo:**
- No se requiere cambio backend. El endpoint `GET /posts/author/{userId}` ya retorna `List<PostSummaryResponseDTO>`. Validar con el frontend si necesitan campos adicionales.

---

## Fase 2 — Modulo de Cursos (nuevas entidades)

> **Prioridad:** Alta. Es la feature mas grande y tiene dependencias con mensajes y publicacion.

### 2.1 Entidades de Curso

**Que hay ahora:** No existe ningun entity/modelo/tabla de curso. Solo existe `PostType.COURSE_ANNOUNCEMENT` que indica que un post es un anuncio de curso.

**Que falta:**
- Entidad `CourseEntity` con info general del curso
- Entidad `CourseClassEntity` (cada clase del curso: dia, hora, tipo principal/secundaria)
- Entidad `CourseEnrollmentEntity` (inscripciones de estudiantes)
- Exponer el horario de clases en la respuesta del curso

**Modelo de datos:**
- Las clases se repiten **semanalmente** (dia de la semana + hora de inicio + hora de fin)
- Cada clase tiene un tipo: `PRIMARY` (nucleo del curso) o `SECONDARY` (complemento: repaso, practica, profundizacion)
- Cada clase tiene un `orderIndex` para mantener el orden en que se dictan

**Como hacerlo:**

1. Crear `CourseEntity`:
   ```java
   @Entity
   @Table(name = "courses")
   public class CourseEntity extends BaseEntity {
       @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
       private Long id;

       @ManyToOne(fetch = FetchType.LAZY)
       @JoinColumn(name = "teacher_id", nullable = false)
       private UserEntity teacher;

       @Column(nullable = false, length = 200)
       private String title;

       @Column(columnDefinition = "TEXT")
       private String description;

       @Column(name = "image_url")
       private String imageUrl;

       @Column(precision = 10, scale = 2)
       private BigDecimal price;

       @Column(name = "max_participants")
       private Integer maxParticipants;               // Limite de participantes (nullable = sin limite)

       @Enumerated(EnumType.STRING)
       @Column(nullable = false, length = 30)
       private State state;                            // ACTIVATED / DESACTIVATED

       @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
       @OrderBy("orderIndex ASC")
       private List<CourseClassEntity> classes;
   }
   ```
   - Se eliminan `nextClassStart` y `nextClassTitle` del CourseEntity porque esa informacion se calcula dinamicamente a partir de las clases del curso y el dia/hora actual.

2. Crear `CourseClassEntity`:
   ```java
   @Entity
   @Table(name = "course_classes")
   public class CourseClassEntity extends BaseEntity {
       @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
       private Long id;

       @ManyToOne(fetch = FetchType.LAZY)
       @JoinColumn(name = "course_id", nullable = false)
       private CourseEntity course;

       @Column(nullable = false, length = 200)
       private String title;                           // "Introduccion a Java", "Repaso de herencia"

       @Enumerated(EnumType.STRING)
       @Column(nullable = false, length = 15)
       private DayOfWeek runDay;                       // LUNES, MARTES, MIERCOLES, etc.

       @Column(nullable = false)
       private LocalTime startTime;                    // 10:00

       @Column(nullable = false)
       private LocalTime endTime;                      // 11:30

       @Enumerated(EnumType.STRING)
       @Column(nullable = false, length = 15)
       private CourseClassType classType;              // PRIMARY o SECONDARY

       @Column(name = "order_index", nullable = false)
       private Integer orderIndex;                     // Orden en la linea del curso (1, 2, 3...)

       @Column(name = "description", columnDefinition = "TEXT")
       private String description;                     // Descripcion opcional de la clase
   }
   ```

   **Ejemplo de datos:**
   | orderIndex | title | runDay | startTime | endTime | classType |
   |---|---|---|---|---|---|
   | 1 | Fundamentos de Java | LUNES | 10:00 | 11:30 | PRIMARY |
   | 2 | Practica de variables | MIERCOLES | 10:00 | 11:00 | SECONDARY |
   | 3 | Herencia y polimorfismo | LUNES | 10:00 | 11:30 | PRIMARY |
   | 4 | Repaso y ejercicios | MIERCOLES | 10:00 | 11:00 | SECONDARY |

3. Crear enums:
   ```java
   public enum CourseClassType { PRIMARY, SECONDARY }

   public enum CourseEnrollmentStatus { ACTIVE, COMPLETED, CANCELLED }
   ```
   - `PRIMARY` = clase principal del nucleo del curso
   - `SECONDARY` = clase complementaria (repaso, practica, profundizacion, tutoria)

4. Crear `CourseEnrollmentEntity`:
   ```java
   @Entity
   @Table(name = "course_enrollments", uniqueConstraints = {
       @UniqueConstraint(columnNames = {"course_id", "student_id"})
   })
   public class CourseEnrollmentEntity extends BaseEntity {
       @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
       private Long id;

       @ManyToOne(fetch = FetchType.LAZY)
       @JoinColumn(name = "course_id", nullable = false)
       private CourseEntity course;

       @ManyToOne(fetch = FetchType.LAZY)
       @JoinColumn(name = "student_id", nullable = false)
       private UserEntity student;

       @Enumerated(EnumType.STRING)
       @Column(nullable = false, length = 20)
       private CourseEnrollmentStatus status;  // ACTIVE, COMPLETED, CANCELLED
   }
   ```

5. **Calculo de `nextClassStart` dinamicamente:** En vez de guardarlo en la BD, se calcula en el service:
   - Buscar todas las clases del curso (`CourseClassEntity`)
   - A partir de `DayOfWeek` + `LocalTime` + fecha actual, calcular la proxima fecha de clase
   - Incluir `nextClassStart` y `nextClassTitle` solo en los DTOs de respuesta

### 2.2 Relacion Post ↔ Course

**Estrategia:** Un `COURSE_ANNOUNCEMENT` es un Post que **referencia** a un Course. Esto permite que el post funcione como "cartel de anuncio" en el feed, mientras que el Course tiene toda la estructura detallada.

- Agregar en `PostEntity`:
  ```java
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "course_id")
  private CourseEntity course;   // Nullable — solo para COURSE_ANNOUNCEMENT
  ```

- Cuando se crea un `COURSE_ANNOUNCEMENT`, se crea el Course al mismo tiempo y se vincula al Post.

### 2.3 DTOs de Curso

**Request DTOs (mutables):**
- `CreateCourseRequestDTO` — title (@NotBlank), description, imageUrl, price (@NotNull @PositiveOrZero), maxParticipants, classes (lista @Valid de CreateCourseClassRequestDTO, @NotEmpty)
- `CreateCourseClassRequestDTO` — title (@NotBlank), runDay (@NotNull DayOfWeek), startTime (@NotNull LocalTime), endTime (@NotNull LocalTime), classType (@NotNull CourseClassType), orderIndex (@NotNull), description
- `UpdateCourseRequestDTO` — title, description, imageUrl, price, maxParticipants, classes (lista de CreateCourseClassRequestDTO opcional — si se envia, reemplaza todas las clases)

**Response DTOs (inmutables):**
- `CourseResponseDTO` — id, teacher (UserSummaryResponseDTO), title, description, imageUrl, price, maxParticipants, enrollmentCount, state, nextClassStart (LocalDateTime calculado), nextClassTitle (String calculado), classes (lista de CourseClassResponseDTO), createdAt, updatedAt
- `CourseSummaryResponseDTO` — id, title, imageUrl, price, nextClassStart, nextClassTitle, teacher (UserSummaryResponseDTO), enrollmentCount
- `CourseClassResponseDTO` — id, title, runDay (DayOfWeek), startTime (LocalTime), endTime (LocalTime), classType (CourseClassType), orderIndex, description
- `CourseEnrollmentResponseDTO` — id, student (UserSummaryResponseDTO), courseSummary (CourseSummaryResponseDTO), status, enrolledAt

**Nota sobre `nextClassStart` y `nextClassTitle`:** No se almacenan en la BD. Se calculan dinamicamente en el service a partir de las clases del curso (`CourseClassEntity.runDay` + `startTime`) y la fecha/hora actual. Se incluyen solo en los DTOs de respuesta.

### 2.4 Calculo de proxima clase (logica en service)

```java
// En CourseService
private LocalDateTime calculateNextClassStart(CourseEntity course) {
    DayOfWeek today = LocalDate.now().getDayOfWeek();
    LocalTime now = LocalTime.now();

    // Buscar la clase cuyo runDay es hoy o el mas cercano en el futuro
    // Ordenar: clases de hoy whose startTime > now primero, luego las de los proximos dias
    return course.getClasses().stream()
        .filter(c -> c.getClassType() == CourseClassType.PRIMARY)
        .min((c1, c2) -> {
            LocalDateTime next1 = nextOccurrence(c1.getRunDay(), c1.getStartTime());
            LocalDateTime next2 = nextOccurrence(c2.getRunDay(), c2.getStartTime());
            return next1.compareTo(next2);
        })
        .map(c -> nextOccurrence(c.getRunDay(), c.getStartTime()))
        .orElse(null);
}

private String getNextClassTitle(CourseEntity course) {
    // Similar al anterior pero retorna el title de la clase mas cercana
}
```

### 2.5 Mappers de Curso

- `CourseMapper` — con metodos:
  - `toEntity(CreateCourseRequestDTO dto)` → `CourseEntity` (sin las clases, se agregan por cascada)
  - `toResponseDTO(CourseEntity, Long enrollmentCount, LocalDateTime nextClassStart, String nextClassTitle)` → `CourseResponseDTO`
  - `toSummaryResponseDTO(CourseEntity, Long enrollmentCount, LocalDateTime nextClassStart, String nextClassTitle)` → `CourseSummaryResponseDTO`
- `CourseClassMapper` — `toEntity(CreateCourseClassRequestDTO, CourseEntity)`, `toResponseDTO(CourseClassEntity)` → `CourseClassResponseDTO`
- `CourseEnrollmentMapper` — `toEntity`, `toResponseDTO`

### 2.6 Repositories de Curso

- `CourseRepository` extends `JpaRepository<CourseEntity, Long>`
  - `findByState(State, Pageable)`
  - `findByIdAndState(Long, State)`
  - `findByTeacherIdAndState(Long, State)`
- `CourseClassRepository` extends `JpaRepository<CourseClassEntity, Long>`
  - `findByCourseIdOrderByOrderIndexAsc(Long courseId)`
- `CourseEnrollmentRepository` extends `JpaRepository<CourseEnrollmentEntity, Long>`
  - `existsByCourseIdAndStudentId(Long, Long)`
  - `countByCourseId(Long)`
  - `findByCourseIdAndStatus(Long, CourseEnrollmentStatus)`
  - `findByStudentIdAndStatus(Long, CourseEnrollmentStatus)`

### 2.7 Service de Curso — `CourseService`

```java
// Catalogo
CourseSummaryResponseDTO getCourseCatalog(Pageable)                // lista paginada de cursos activos
CourseResponseDTO getCourseById(Long courseId)                     // detalle completo con classes + nextClass calculado

// Gestion (solo TEACHER)
CourseResponseDTO createCourse(CreateCourseRequestDTO, Long teacherId)
CourseResponseDTO updateCourse(UpdateCourseRequestDTO, Long courseId, Long teacherId)
void softDeleteCourse(Long courseId, Long teacherId)

// Inscripcion (STUDENT)
CourseEnrollmentResponseDTO enrollInCourse(Long courseId, Long studentId)  // validaciones: no duplicado, cupo disponible
void cancelEnrollment(Long courseId, Long studentId)

// Utilitarios
List<CourseSummaryResponseDTO> getCoursesByTeacher(Long teacherId)
List<CourseEnrollmentResponseDTO> getMyEnrollments(Long studentId)
boolean isUserEnrolled(Long courseId, Long userId)                  // usado por el modulo de mensajes

// Calculo de proxima clase
private LocalDateTime calculateNextClassStart(CourseEntity course)
private String getNextClassTitle(CourseEntity course)
```

### 2.8 Controller de Curso — `CourseController`

```
GET    /courses                              → getCourseCatalog(page, size)
GET    /courses/{id}                         → getCourseById(id)
POST   /courses                              → createCourse(@Valid CreateCourseRequestDTO, auth)     // TEACHER only
PUT    /courses/{id}                         → updateCourse(id, @Valid UpdateCourseRequestDTO, auth) // TEACHER owner only
DELETE /courses/{id}                         → softDeleteCourse(id, auth)                            // TEACHER owner only

POST   /courses/{id}/enroll                 → enrollInCourse(id, auth)                              // STUDENT only
DELETE /courses/{id}/enroll                  → cancelEnrollment(id, auth)

GET    /courses/teacher/{teacherId}          → getCoursesByTeacher(teacherId)
GET    /courses/me/enrollments               → getMyEnrollments(auth)
```

### 2.9 Validaciones de negocio

- Solo usuarios con rol `TEACHER` pueden crear cursos.
- Solo el teacher duenio del curso puede editarlo/eliminarlo.
- Solo usuarios con rol `STUDENT` pueden inscribirse (un teacher no se inscribe en su propio curso).
- No se puede inscribir dos veces al mismo curso.
- Si `maxParticipants` no es null, verificar que hay cupo antes de inscribir.
- `price` es obligatorio para cursos (> 0).
- `startTime` debe ser anterior a `endTime` en cada clase.
- `orderIndex` debe ser unico dentro del mismo curso.
- Al actualizar un curso, si se envia la lista de clases, se reemplazan todas las clases existentes (borrar las viejas y crear las nuevas).
- Al crear un `COURSE_ANNOUNCEMENT` en el post, si se incluye info de curso, se crea el Course y se vincula al Post.

---

## Fase 3 — Modulo de Mensajes / Chat por Curso (Sala de reunion)

> **Prioridad:** Alta. Depende de Fase 2 (Cursos) para saber quienes estan inscritos.
>
> **Distincion importante:** Hay dos sistemas de mensajes distintos en la app:
> - **Comentarios de Post** (`CommentEntity`) → Ya existe. Se crean en `POST /posts/{id}/comments`. Estan ligados a un `PostEntity`. Son comentarios publicos bajo una publicacion.
> - **Mensajes de la Sala del Curso** (`CourseMessageEntity`) → Nuevo. Se crean en `POST /courses/{courseId}/messages`. Estan ligados a un `CourseEntity`. Son mensajes del chat de la sala del curso, solo visibles para inscritos y profesor. No tienen nada que ver con los comentarios de un post.

### 3.1 Entidad de Mensaje de Sala

```java
@Entity
@Table(name = "course_messages")
public class CourseMessageEntity extends BaseEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private CourseEntity course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private UserEntity author;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "is_pinned", nullable = false)
    private Boolean isPinned = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CourseMessageState state;    // ACTIVE, DELETED
}
```

```java
public enum CourseMessageState { ACTIVE, DELETED }
```

- **Soft delete:** Cuando un usuario "elimina" un mensaje, se marca como `DELETED`. El mensaje desaparece para todos pero **se conserva en la BD** por si se necesita consultar en el futuro. Los mensajes eliminados NO se retornan en los endpoints de lista.
- `isPinned`: los mensajes fijados se persisten en backend. Solo el profesor puede fijar.

### 3.2 Endpoints

| Metodo | Endpoint | Descripcion | Permisos |
|---|---|---|---|
| GET | `/courses/{courseId}/messages` | Listar mensajes de la sala (paginado) | Inscritos + profesor |
| POST | `/courses/{courseId}/messages` | Enviar un mensaje | Inscritos + profesor |
| DELETE | `/courses/{courseId}/messages/{messageId}` | Eliminar mensaje (soft delete para todos) | Autor del mensaje, profesor del curso o ADMIN |
| PATCH | `/courses/{courseId}/messages/{messageId}/pin` | Fijar/desfijar mensaje | Solo profesor del curso |
| GET | `/courses/{courseId}/messages/pinned` | Listar mensajes fijados | Inscritos + profesor |

### 3.3 Reglas de eliminacion

- **Quien puede eliminar un mensaje?**
  - El autor del mensaje (mensaje propio)
  - El profesor del curso (puede eliminar cualquier mensaje de su sala)
  - Un ADMIN (puede eliminar cualquier mensaje)
- **Como se elimina?** Soft delete: se cambia `state` a `DELETED`. No se borra fisicamente.
- **Que se retorna al listar?** Solo mensajes con `state = ACTIVE`. Los `DELETED` ni se muestran ni se cuentan.

### 3.4 DTOs

**Request:**
- `CreateCourseMessageRequestDTO` — `content` (@NotBlank)
- `PinMessageRequestDTO` — `pinned` (boolean, true para fijar, false para desfijar)

**Response:**
- `CourseMessageResponseDTO` — id, courseId, author (UserSummaryResponseDTO), content, isPinned, createdAt, updatedAt

### 3.5 Repository

- `CourseMessageRepository` extends `JpaRepository<CourseMessageEntity, Long>`:
  - `Page<CourseMessageEntity> findByCourseIdAndStateOrderByCreatedAtAsc(Long courseId, CourseMessageState state, Pageable pageable)`
  - `List<CourseMessageEntity> findByCourseIdAndIsPinnedTrueAndState(Long courseId, CourseMessageState state)`

### 3.6 Service — `CourseMessageService`

```java
Page<CourseMessageResponseDTO> getMessagesByCourse(Long courseId, Long userId, Pageable)  // valida inscripcion
CourseMessageResponseDTO sendMessage(Long courseId, Long authorId, CreateCourseMessageRequestDTO)
void deleteMessage(Long messageId, Long userId)                  // soft delete, autor/profesor/admin
CourseMessageResponseDTO togglePinMessage(Long messageId, Long userId, boolean pinned)  // solo profesor
List<CourseMessageResponseDTO> getPinnedMessages(Long courseId, Long userId)
```

```java
public enum CourseMessageState { ACTIVE, DELETED }
```

- Soft delete: un mensaje se marca como `DELETED` en vez de eliminarse fisicamente.
- `isPinned`: los mensajes fijados se persisten en backend. Solo el profesor puede fijar.

### 3.2 Entidad de Mensaje Eliminado para Mi (Opcional)

**Decision:** Inicialmente NO persistir "eliminar para mi". Se maneja como estado local en frontend. Si en el futuro se necesita, se crea una tabla `course_message_hidden` con `(message_id, user_id)`.

### 3.3 DTOs de Mensaje

**Request:**
- `CreateCourseMessageRequestDTO` — `content` (@NotBlank)
- `PinMessageRequestDTO` — `pinned` (boolean, true para fijar, false para desfijar)

**Response:**
- `CourseMessageResponseDTO` — id, courseId, author (UserSummaryResponseDTO), content, isPinned, createdAt, updatedAt

### 3.4 Repository

- `CourseMessageRepository` extends `JpaRepository<CourseMessageEntity, Long>`:
  - `Page<CourseMessageEntity> findByCourseIdAndStateOrderByCreatedAtDesc(Long courseId, CourseMessageState state, Pageable)`
  - `List<CourseMessageEntity> findByCourseIdAndIsPinnedTrueAndState(Long courseId, CourseMessageState state)`

### 3.5 Service — `CourseMessageService`

```java
Page<CourseMessageResponseDTO> getMessagesByCourse(Long courseId, Long userId, Pageable)  // valida inscripcion
CourseMessageResponseDTO sendMessage(Long courseId, Long authorId, CreateCourseMessageRequestDTO)
void deleteMessage(Long messageId, Long userId)            // autor del mensaje o profesor del curso
CourseMessageResponseDTO togglePinMessage(Long messageId, Long userId)  // solo profesor del curso
List<CourseMessageResponseDTO> getPinnedMessages(Long courseId, Long userId)
```

Validaciones:
- Para leer/escribir mensajes, el usuario debe estar inscrito en el curso O ser el profesor del curso.
- Para eliminar un mensaje: el autor del mensaje O el profesor del curso O un ADMIN.
- Para fijar/desfijar: solo el profesor del curso o ADMIN.

### 3.6 Controller — `CourseMessageController`

```
GET    /courses/{courseId}/messages                    → getMessagesByCourse(courseId, page, size, auth)
POST   /courses/{courseId}/messages                    → sendMessage(courseId, @Valid CreateCourseMessageRequestDTO, auth)
DELETE /courses/{courseId}/messages/{messageId}        → deleteMessage(courseId, messageId, auth)
PATCH  /courses/{courseId}/messages/{messageId}/pin    → togglePinMessage(courseId, messageId, auth, @Valid PinMessageRequestDTO)
GET    /courses/{courseId}/messages/pinned             → getPinnedMessages(courseId, auth)
```

---

## Fase 4 — Modulo de Notificaciones

> **Prioridad:** Media. Es cross-cutting y se puede implementar despues de los modulos principales.

### 4.1 Entidad de Notificacion

```java
@Entity
@Table(name = "notifications")
public class NotificationEntity extends BaseEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;                 // Destinatario

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private NotificationType type;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(name = "is_read", nullable = false)
    private Boolean isRead = false;

    @Column(name = "reference_id")           // ID del recurso relacionado (postId, courseId, friendshipId, etc.)
    private Long referenceId;
}
```

```java
public enum NotificationType {
    FRIEND_REQUEST,
    FRIEND_ACCEPTED,
    NEW_COMMENT_ON_POST,
    NEW_STAR_ON_POST,
    COURSE_ENROLLMENT,
    NEW_COURSE_MESSAGE,
    RANK_UP,
    MEDAL_EARNED
}
```

### 4.2 DTOs

- `NotificationResponseDTO` — id, type, title, message, isRead, referenceId, createdAt
- `NotificationsSummaryDTO` — unreadCount, notifications (List)

### 4.3 Repository

- `NotificationRepository` extends `JpaRepository<NotificationEntity, Long>`
  - `List<NotificationEntity> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Long userId)`
  - `Page<NotificationEntity> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable)`
  - `Long countByUserIdAndIsReadFalse(Long userId)`

### 4.4 Service — `NotificationService`

```java
void createNotification(Long userId, NotificationType type, String title, String message, Long referenceId)
Page<NotificationResponseDTO> getNotifications(Long userId, Pageable)
Long getUnreadCount(Long userId)
void markAsRead(Long notificationId, Long userId)
void markAllAsRead(Long userId)
```

### 4.5 Donde disparar notificaciones

Se llama a `notificationService.createNotification(...)` desde los services existentes:

| Accion | Tipo | Destinatario |
|---|---|---|
| `FriendshipService.sendFriendRequest()` | FRIEND_REQUEST | addressee |
| `FriendshipService.acceptFriendRequest()` | FRIEND_ACCEPTED | requester |
| `PostService.addComment()` | NEW_COMMENT_ON_POST | post.author |
| `PostService.addStar()` | NEW_STAR_ON_POST | post.author |
| `CourseService.enrollInCourse()` | COURSE_ENROLLMENT | course.teacher |
| `UserProgressService` (rank up) | RANK_UP | user |

### 4.6 Controller — `NotificationController`

```
GET    /notifications                → getNotifications(page, size, auth)
GET    /notifications/unread-count   → getUnreadCount(auth)
PATCH  /notifications/{id}/read       → markAsRead(id, auth)
PATCH  /notifications/read-all       → markAllAsRead(auth)
```

---

## Fase 5 — Modulo de Medallas (Conditions y Progreso)

> **Prioridad:** Media-Baja. Los rangos ya existen. Las medallas son una capa adicional de gamificacion.

### 5.1 Enfoque

**Decision de diseno:** Las medallas por ahora se modelan como condiciones evaluadas en backend, no como una tabla de configuracion. Se implementan como un `enum` con metadata en vez de una tabla nueva.

**Razon:** Las condiciones de medallas no cambian en runtime — son reglas de negocio fijas. Si en el futuro se necesita admin-configurabilidad, se migra a tabla.

### 5.2 Enum de Medalla con condiciones

```java
public enum MedalCondition {
    // Medalla: Primera publicacion
    FIRST_POST("Primera publicacion", "Crea tu primera publicacion", Medal.BRONCE),
    // Medalla: 5 publicaciones
    FIVE_POSTS("Escritor activo", "Publica 5 veces", Medal.PLATA),
    // Medalla: Primer amigo
    FIRST_FRIEND("Primer amigo", "Acepta tu primera solicitud de amistad", Medal.PLATA),
    // Medalla: 10 amigos
    TEN_FRIENDS("Popular", "Ten 10 amigos aceptados", Medal.ORO),
    // Medalla: Primer curso publicado (teacher)
    FIRST_COURSE_PUBLISHED("Profesor principiante", "Publica tu primer curso", Medal.ORO),
    // Medalla: Primer curso comprado (student)
    FIRST_COURSE_ENROLLED("Estudiante dedicado", "Inscribete en tu primer curso", Medal.PLATA),
    // Medalla: 50 estrellas recibidas
    FIFTY_STARS("Popular en la comunidad", "Recibe 50 estrellas en tus publicaciones", Medal.PLATINO);
    // ... se pueden agregar mas

    private final String name;
    private final String description;
    private final Medal tier;  // Tier aproximado de la medalla
}
```

### 5.3 Entidad de Medalla Obtenida

```java
@Entity
@Table(name = "user_medals", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "medal_condition"})
})
public class UserMedalEntity extends BaseEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Enumerated(EnumType.STRING)
    @Column(name = "medal_condition", nullable = false, length = 50)
    private MedalCondition medalCondition;

    @Column(name = "awarded_at", nullable = false)
    private LocalDateTime awardedAt;
}
```

### 5.4 Service — `MedalService`

```java
void checkAndAwardMedals(Long userId)           // Evalua todas las condiciones y otorga las que falten
List<UserMedalResponseDTO> getMyMedals(Long userId)
MedalProgressResponseDTO getMedalProgress(Long userId) // Medallas obtenidas + progreso hacia las pendientes
```

Metodos privados para verificar cada condicion:
- `hasCreatedPost(Long userId)` → count posts by author > 0
- `hasFivePosts(Long userId)` → count >= 5
- `hasFirstFriend(Long userId)` → has ACCEPTED friendship
- etc.

Se llama a `checkAndAwardMedals` despues de acciones que podrizar desbloquear medallas (crear post, aceptar amistad, inscribirse en curso, recibir estrella).

### 5.5 DTOs

- `MedalResponseDTO` — condition (name), tier, description, awardedAt (nullable = no obtenida)
- `MedalProgressResponseDTO` — earnedMedals (List), pendingMedals (List con progress)

### 5.6 Repository

- `UserMedalRepository` extends `JpaRepository<UserMedalEntity, Long>`
  - `List<UserMedalEntity> findByUserId(Long userId)`
  - `boolean existsByUserIdAndMedalCondition(Long userId, MedalCondition)`

### 5.7 Controller

```
GET  /users/me/medals        → getMyMedals(auth)
GET  /users/me/medals/progress → getMedalProgress(auth)
```

---

## Fase 6 — Creacion de Curso genera automaticamente el Post

> **Prioridad:** Media. Depende de Fase 2 (Course entity).
>
> **Decision de diseno:** La creacion de un curso se hace via `POST /courses` (endpoint separado). NO se usa el endpoint `POST /posts` para crear cursos. Al crear un curso, el `CourseService` genera automaticamente un `PostEntity` de tipo `COURSE_ANNOUNCEMENT` vinculado al curso. El frontend solo llama a `POST /courses` y el post se crea solo.

### 6.1 Flujo de creacion

```
POST /courses  (JSON con datos del curso + clases)
     │
     ▼
CourseService.createCourse()
     │
     ├── 1. Crear CourseEntity con sus CourseClassEntity
     ├── 2. Crear automaticamente un PostEntity:
     │       - postType = COURSE_ANNOUNCEMENT
     │       - title = course.title
     │       - description = course.description
     │       - imageUrl = course.imageUrl
     │       - price = course.price
     │       - category = COURSE (por defecto)
     │       - author = course.teacher (el teacher del curso)
     │       - state = ACTIVATED
     │       - course = courseEntity (vinculo bidireccional)
     │
     └── 3. Retornar CourseResponseDTO (con nextClassStart calculado)
```

- El `POST /posts` existente solo se usa para `COMMUNITY_POST`. Si alguien manda `postType = COURSE_ANNOUNCEMENT` por ese endpoint, se rechaza con error.
- Para eliminar/actualizar el curso, se hace via los endpoints de curso (`PUT/DELETE /courses/{id}`). El post vinculado se maneja en cascada.

### 6.2 DTOs

**Creacion de curso** — `CreateCourseRequestDTO` (el mismo de la Fase 2):
```java
public class CreateCourseRequestDTO {
    @NotBlank private String title;
    private String description;
    private String imageUrl;
    @NotNull @PositiveOrZero private BigDecimal price;
    private Integer maxParticipants;

    @NotEmpty @Valid
    private List<CreateCourseClassRequestDTO> classes;
}
```

**Respuesta de creacion** — `CourseResponseDTO` incluye los datos del curso + las clases + `nextClassStart` calculado. El post asociado se puede obtener via `GET /posts/{id}` si el frontend lo necesita.

### 6.3 Modificaciones al PostService existente

- En `PostService.createPost()`: agregar validacion de que si `postType == COURSE_ANNOUNCEMENT`, lanzar `BadRequestException("Use POST /courses to create course announcements")`.
- En `PostService.softDelete()`: si el post tiene un `course` vinculado, tambien desactivar el curso.

### 6.4 Extension de PostEntity

Agregar relacion inversa:
```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "course_id")
private CourseEntity course;   // Nullable — solo para COURSE_ANNOUNCEMENT
```

### 6.5 Extension de PostResponseDTO

Agregar campo:
```java
private final CourseSummaryResponseDTO course;  // null para COMMUNITY_POST
```

Cuando el post tiene un `course` vinculado, el mapper consulta `CourseService` para obtener el resumen del curso (incluyendo `nextClassStart` calculado).

---

## Orden de Implementacion (prioridad de ejecucion)

> Se ordena de primero a ultimo, considering dependencias, impacto en el frontend y riesgo de romper lo existente.

### Paso 1 — Refactor PostType / PostCategory
> **Porque primero:** Cambia como funciona la creacion de posts. Si no hacemos esto primero, despues hay que refactorizar los DTOs y validaciones dos veces. Ademas el frontend necesita saber que `COMMUNITY_POST` tiene categorias y `COURSE_ANNOUNCEMENT` se va a `POST /courses`.

- Eliminar `COURSE` y `ANNOUNCEMENT` de `PostCategory`
- Hacer `category` nullable, validar segun `PostType`
- Rechazar `COURSE_ANNOUNCEMENT` en `POST /posts`
- Migracion SQL para datos existentes
- **Archivos:** PostCategory.java, PostEntity.java, CreatePostRequestDTO.java, UpdatePostRequestDTO.java, PostService.java, PostMapper.java, PostResponseDTO.java, PostSummaryResponseDTO.java
- **Riesgo:** Bajo. No agrega tablas, no agrega endpoints. Solo ajusta validaciones y enum.

### Paso 2 — Comentarios paginados de post
> **Porque segundo:** Endpendiente mas pequeno y de mayor impacto inmediato para el frontend (necesitan mostrar comentarios en el lightbox). Solo modifica 3 archivos existentes, no crea entities nuevas.

- `GET /posts/{id}/comments?page=0&size=20`
- **Archivos:** CommentRepository.java, PostService.java, PostController.java
- **Riesgo:** Minimo. Solo agrega un endpoint de lectura.

### Paso 3 — Perfil publico + descripcion de usuario
> **Porque tercero:** El frontend seguro necesita ver perfiles de otros usuarios (al clickear en un autor, al ver amigos). Es un cambio chico que desbloquea varias pantallas.

- Agregar `description` a `UserEntity`
- `GET /users/{id}` (perfil publico, sin email)
- `PATCH /users/me` ahora acepta `description`
- **Archivos:** UserEntity.java, UserProfileResponseDTO.java (nuevo), UserMapper.java, UserService.java, UserController.java
- **Riesgo:** Bajo. Un campo nuevo nullable + un endpoint nuevo.

### Paso 4 — Amigos: listar, amigos de otros, amigos en comun
> **Porque cuarto:** El frontend necesita mostrar amigos en perfiles y calcular amigos en comun. Todo se hace con la `FriendshipEntity` que ya existe.

- `GET /friendships/me/friends`
- `GET /friendships/users/{id}/friends`
- `GET /friendships/mutual/{id}`
- **Archivos:** FriendshipRepository.java, FriendshipService.java, FriendshipController.java, FriendMapper.java (nuevo), FriendListResponseDTO.java (nuevo)
- **Riesgo:** Bajo. Solo agrega endpoints de lectura sobre datos existentes.

### Paso 5 — Rangos y Puntos (progreso en respuestas)
> **Porque quinto:** Es un agregar campos al response que ya existe. No cambia tablas ni crea endpoints. Pero el frontend lo necesita para mostrar la barra de progreso de rango.

- Agregar `nextRankPoints` y `progressToNextRank` a `UserMeResponseDTO` y `UserProfileResponseDTO`
- **Archivos:** UserMeResponseDTO.java, UserMapper.java, UserProgressService.java, UserService.java
- **Riesgo:** Minimo. Solo agrega campos a respuestas existentes.

### Paso 6 — Modulo de Cursos (entidad completa)
> **Porque sexto:** Es la feature mas grande. Depende de que el refactor (Paso 1) este hecho. A partir de aca se crean nuevas tablas y endpoints.

- Crear `CourseEntity`, `CourseClassEntity`, `CourseEnrollmentEntity`
- Todos los DTOs, mappers, repositories, service, controller
- Calculo dinamico de `nextClassStart`
- **Riesgo:** Medio. Entidades nuevas, migracion de BD, logica de negocio nueva.

### Paso 7 — Creacion de curso genera Post automaticamente
> **Porque septimo:** Depende del Paso 6 (necesita CourseEntity) y del Paso 1 (el refactor de PostType). Es la conexion entre cursos y posts.

- Agregar `course` a `PostEntity`
- `CourseService.createCourse()` genera automaticamente el `PostEntity`
- Agregar `course` a `PostResponseDTO`
- **Archivos:** PostEntity.java, PostResponseDTO.java, PostService.java, CourseService.java, PostMapper.java
- **Riesgo:** Medio. Toca el Post existente y el Course nuevo.

### Paso 8 — Mensajes / Chat por Curso (Sala de reunion)
> **Porque octavo:** Depende del Paso 6 (necesita CourseEntity y CourseEnrollmentEntity para validar quien puede leer/escribir).

- Crear `CourseMessageEntity`
- CRUD de mensajes + fijar/desfijar + validar inscripcion
- **Riesgo:** Medio. Nueva entidad, validaciones de permisos por inscripcion.

### Paso 9 — Notificaciones
> **Porque noveno:** Es cross-cutting pero no es requisito de nada. Se beneficia de tener cursos y mensajes (para generar notificaciones de inscripcion, nuevo mensaje, etc.) pero se puede implementar en cualquier momento despues del Paso 8.

- Crear `NotificationEntity`
- Disparar notificaciones desde los services existentes
- **Riesgo:** Bajo. Es agregado puro, no modifica lo existente.

### Paso 10 — Medallas con condiciones
> **Porque ultimo:** Depende de tener cursos (Paso 6) para medallas como "primer curso publicado". Es la feature con menor urgencia.

- Crear `MedalCondition` enum y `UserMedalEntity`
- Logica de evaluacion de condiciones en `MedalService`
- **Riesgo:** Bajo. Es agregado puro, no modifica lo existente.

---

### Diagrama de dependencias

```
Paso 1 (Refactor PostType)
  │
  ├──→ Paso 2 (Comentarios) ────── independiente
  ├──→ Paso 3 (Perfil publico) ─── independiente
  ├──→ Paso 4 (Amigos) ────────── independiente
  ├──→ Paso 5 (Rangos/Puntos) ─── independiente
  │
  └──→ Paso 6 (Cursos)
         ├──→ Paso 7 (Curso → Post)
         ├──→ Paso 8 (Mensajes de sala)
         │
         └──→ Paso 9 (Notificaciones) ─── independiente pero se beneficia
              └──→ Paso 10 (Medallas) ──── depende de cursos
```

Los Pasos 2, 3, 4 y 5 se pueden hacer en paralelo o en cualquier orden entre si — no dependen uno del otro.

### Convenciones a mantener
- **Request DTOs**: mutables, con validacion Jakarta, sin campos de sistema (id, state, createdAt).
- **Response DTOs**: inmutables, campos `final`, copias defensivas de colecciones.
- **Mappers**: clases estaticas con constructor privado, metodos `toEntity()` y `toResponseDTO()`. Datos extra (contadores, referencias) se pasan como parametros.
- **Services**: inyeccion por constructor, `@Transactional` en metodos de escritura, nunca acceder repositorios desde controllers.
- **Controllers**: finos, delegan al service, retornan `ResponseEntity<DTO>`.
- **Soft delete**: siempre `state = DESACTIVATED`, nunca DELETE fisico.
- **Excepciones**: usar las custom existentes (`NotFoundException`, `ForbiddenActionException`, `BadRequestException`, `DuplicateResourceException`).
- **Seguridad**: usar `@AuthenticationPrincipal CustomUserDetails` para obtener el usuario autenticado. Validar permisos en el service.