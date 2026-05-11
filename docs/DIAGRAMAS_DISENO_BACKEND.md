# Diseño del Backend - MentorMind

Documento de diseño del backend basado en el código del proyecto `src/main/java/com/mentormind/backend`.

---

## 1. Diagrama de clases — Entidades del dominio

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
  -passwordHash: String
  -profileImageUrl: String
  -description: String
  -puntuation: Integer
  -medal: Medal
  -rol: Rol
  -state: State
  -programmingLanguages: List~ProgrammingLanguage~
  +posts: List~PostEntity~
  +friends: List~FriendshipEntity~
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
  -course: CourseEntity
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

class CourseEntity {
  -id: Long
  -teacher: UserEntity
  -title: String
  -description: String
  -imageUrl: String
  -price: BigDecimal
  -maxParticipants: Integer
  -state: State
  -classes: List~CourseClassEntity~
}

class CourseClassEntity {
  -id: Long
  -course: CourseEntity
  -title: String
  -runDay: DayOfWeek
  -startTime: LocalTime
  -endTime: LocalTime
  -classType: CourseClassType
  -orderIndex: Integer
  -description: String
}

class CourseEnrollmentEntity {
  -id: Long
  -course: CourseEntity
  -student: UserEntity
  -status: CourseEnrollmentStatus
}

class CourseMessageEntity {
  -id: Long
  -course: CourseEntity
  -author: UserEntity
  -content: String
  -isPinned: Boolean
  -state: CourseMessageState
}

class NotificationEntity {
  -id: Long
  -user: UserEntity
  -type: NotificationType
  -title: String
  -message: String
  -isRead: Boolean
  -referenceId: Long
}

class UserMedalEntity {
  -id: Long
  -user: UserEntity
  -medalCondition: MedalCondition
  -awardedAt: LocalDateTime
}

BaseEntity <|-- UserEntity
BaseEntity <|-- FriendshipEntity
BaseEntity <|-- PostEntity
BaseEntity <|-- CommentEntity
BaseEntity <|-- PostStarEntity
BaseEntity <|-- PostReportEntity
BaseEntity <|-- CourseEntity
BaseEntity <|-- CourseClassEntity
BaseEntity <|-- CourseEnrollmentEntity
BaseEntity <|-- CourseMessageEntity
BaseEntity <|-- NotificationEntity
BaseEntity <|-- UserMedalEntity

UserEntity "1" --> "0..*" PostEntity : author
UserEntity "1" --> "0..*" FriendshipEntity : requester
UserEntity "1" --> "0..*" FriendshipEntity : addressee
UserEntity "1" --> "0..*" CommentEntity : author
UserEntity "1" --> "0..*" PostStarEntity : user
UserEntity "1" --> "0..*" PostReportEntity : reporter
UserEntity "1" --> "0..*" CourseEntity : teacher
UserEntity "1" --> "0..*" CourseEnrollmentEntity : student
UserEntity "1" --> "0..*" CourseMessageEntity : author
UserEntity "1" --> "0..*" NotificationEntity : user
UserEntity "1" --> "0..*" UserMedalEntity : user
PostEntity "0..1" --> "1" CourseEntity : course
PostEntity "1" --> "0..*" CommentEntity : comments
PostEntity "1" --> "0..*" PostStarEntity : stars
PostEntity "1" --> "0..*" PostReportEntity : reports
CourseEntity "1" --> "0..*" CourseClassEntity : classes
CourseEntity "1" --> "0..*" CourseEnrollmentEntity : enrollments
CourseEntity "1" --> "0..*" CourseMessageEntity : messages
```

---

## 2. Diagrama de clases — DTOs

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
  +description: String
}

class UserMeResponseDTO {
  +id: Long
  +username: String
  +email: String
  +profileImageUrl: String
  +description: String
  +rol: Rol
  +programmingLanguages: List~ProgrammingLanguage~
  +puntuation: Integer
  +medal: Medal
  +nextRankPoints: Integer
  +progressToNextRank: Double
  +state: State
}

class UserProfileResponseDTO {
  +id: Long
  +username: String
  +profileImageUrl: String
  +description: String
  +rol: Rol
  +programmingLanguages: List~ProgrammingLanguage~
  +puntuation: Integer
  +medal: Medal
  +nextRankPoints: Integer
  +progressToNextRank: Double
}

class UserSummaryResponseDTO {
  +id: Long
  +username: String
  +profileImageUrl: String
  +medal: Medal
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
  +course: CourseSummaryResponseDTO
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
  +course: CourseSummaryResponseDTO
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

class FriendListResponseDTO {
  +id: Long
  +username: String
  +profileImageUrl: String
  +medal: Medal
}

class CreateCourseRequestDTO {
  +title: String
  +description: String
  +imageUrl: String
  +price: BigDecimal
  +maxParticipants: Integer
  +classes: List~CourseClassRequestDTO~
}

class CourseClassRequestDTO {
  +title: String
  +runDay: DayOfWeek
  +startTime: LocalTime
  +endTime: LocalTime
  +classType: CourseClassType
  +orderIndex: Integer
  +description: String
}

class UpdateCourseRequestDTO {
  +title: String
  +description: String
  +imageUrl: String
  +price: BigDecimal
  +maxParticipants: Integer
  +classes: List~CourseClassRequestDTO~
}

class CourseResponseDTO {
  +id: Long
  +teacher: UserSummaryResponseDTO
  +title: String
  +description: String
  +imageUrl: String
  +price: BigDecimal
  +maxParticipants: Integer
  +enrollmentCount: Long
  +state: State
  +nextClassStart: LocalDateTime
  +nextClassTitle: String
  +classes: List~CourseClassResponseDTO~
  +createdAt: LocalDateTime
  +updatedAt: LocalDateTime
}

class CourseSummaryResponseDTO {
  +id: Long
  +title: String
  +imageUrl: String
  +price: BigDecimal
  +nextClassStart: LocalDateTime
  +nextClassTitle: String
  +teacher: UserSummaryResponseDTO
  +enrollmentCount: Long
}

class CourseClassResponseDTO {
  +id: Long
  +title: String
  +runDay: DayOfWeek
  +startTime: LocalTime
  +endTime: LocalTime
  +classType: CourseClassType
  +orderIndex: Integer
  +description: String
}

class CourseEnrollmentResponseDTO {
  +id: Long
  +student: UserSummaryResponseDTO
  +course: CourseSummaryResponseDTO
  +status: CourseEnrollmentStatus
  +enrolledAt: LocalDateTime
}

class CreateCourseMessageRequestDTO {
  +content: String
}

class CourseMessageResponseDTO {
  +id: Long
  +courseId: Long
  +author: UserSummaryResponseDTO
  +content: String
  +isPinned: Boolean
  +createdAt: LocalDateTime
  +updatedAt: LocalDateTime
}

class NotificationResponseDTO {
  +id: Long
  +type: NotificationType
  +title: String
  +message: String
  +isRead: Boolean
  +referenceId: Long
  +createdAt: LocalDateTime
}

class NotificationsSummaryDTO {
  +unreadCount: Long
  +notifications: List~NotificationResponseDTO~
}

class UserMedalResponseDTO {
  +condition: String
  +name: String
  +description: String
  +tier: Medal
  +awardedAt: LocalDateTime
}

class MedalProgressResponseDTO {
  +earnedMedals: List~UserMedalResponseDTO~
  +pendingMedals: List~MedalPendingDTO~
}

class MedalPendingDTO {
  +condition: String
  +name: String
  +description: String
  +tier: Medal
  +progress: Double
}

class ApiMessageResponseDTO {
  +message: String
}

PostResponseDTO --> UserSummaryResponseDTO
PostResponseDTO --> CourseSummaryResponseDTO
PostSummaryResponseDTO --> UserSummaryResponseDTO
PostSummaryResponseDTO --> CourseSummaryResponseDTO
CommentResponseDTO --> UserSummaryResponseDTO
PostReportResponseDTO --> UserSummaryResponseDTO
FriendshipResponseDTO --> UserSummaryResponseDTO
CourseResponseDTO --> UserSummaryResponseDTO
CourseResponseDTO --> CourseClassResponseDTO
CourseSummaryResponseDTO --> UserSummaryResponseDTO
CourseEnrollmentResponseDTO --> UserSummaryResponseDTO
CourseEnrollmentResponseDTO --> CourseSummaryResponseDTO
CourseMessageResponseDTO --> UserSummaryResponseDTO
CreateCourseRequestDTO --> CourseClassRequestDTO
```

---

## 3. Diagrama de clases — Servicios

```mermaid
classDiagram

class AuthService {
  +registerAndLogin(dto) RegisterUserResponseDTO
  +login(dto) LoginUserResponseDTO
}

class UserService {
  +softDeleteUser(userId)
  +getMe(id) UserMeResponseDTO
  +getUserProfile(id) UserProfileResponseDTO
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
  +getCommentsByPostId(postId, pageable)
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
  +getMyFriends(authenticatedUserId)
  +getFriendsOfUser(userId)
  +getMutualFriends(authenticatedUserId, otherUserId)
}

class UserProgressService {
  +initializeProgress(user)
  +rewardPostCreation(userId)
  +rewardAcceptedFriendship(requesterId, addresseeId)
  +rewardCoursePurchase(studentId, teacherId)
  +updatePuntuation(userId, puntuation)
  +resolveMedal(puntuation) Medal
  +getNextRankThreshold(medal) Integer
  +getProgressToNextRank(puntuation, medal) Double
}

class CourseService {
  +getCourseCatalog(pageable)
  +getCourseById(courseId)
  +createCourse(dto, teacherId)
  +updateCourse(dto, courseId, teacherId)
  +softDeleteCourse(courseId, teacherId)
  +enrollInCourse(courseId, studentId)
  +cancelEnrollment(courseId, studentId)
  +getCoursesByTeacher(teacherId)
  +getMyEnrollments(studentId)
  +isUserEnrolled(courseId, userId)
}

class CourseMessageService {
  +getMessagesByCourse(courseId, userId, pageable)
  +sendMessage(courseId, authorId, dto)
  +deleteMessage(courseId, messageId, userId)
  +togglePinMessage(courseId, messageId, userId)
  +getPinnedMessages(courseId, userId)
}

class NotificationService {
  +createNotification(userId, type, title, message, referenceId)
  +getNotifications(userId, pageable)
  +getUnreadCount(userId)
  +markAsRead(notificationId, userId)
  +markAllAsRead(userId)
}

class MedalService {
  +checkAndAwardMedals(userId)
  +getMyMedals(userId)
  +getMedalProgress(userId)
}

class HealthService {
  +getHealth()
  +getModuleHealth(module)
}

AuthService --> UserProgressService
AuthService --> NotificationService
PostService --> UserProgressService
PostService --> NotificationService
PostService --> MedalService
FriendshipService --> UserProgressService
FriendshipService --> NotificationService
FriendshipService --> MedalService
CourseService --> NotificationService
CourseService --> MedalService
CourseMessageService --> NotificationService
UserService --> UserProgressService
```

---

## 4. Diagrama de clases — Repositorios y mappers

```mermaid
classDiagram

class JwtUtil

class UserRepository
class FriendshipRepository
class PostRepository
class CommentRepository
class PostStarRepository
class PostReportRepository
class CourseRepository
class CourseClassRepository
class CourseEnrollmentRepository
class CourseMessageRepository
class NotificationRepository
class UserMedalRepository

class AuthMapper
class UserMapper
class PostMapper
class CommentMapper
class PostReportMapper
class FriendshipMapper
class CourseMapper
class CourseClassMapper
class CourseEnrollmentMapper
class CourseMessageMapper
class NotificationMapper
class MedalMapper

AuthService --> UserRepository
AuthService --> AuthMapper
AuthService --> PasswordEncoder
AuthService --> JwtUtil

UserService --> UserRepository
UserService --> PostService
UserService --> UserMapper
UserService --> UserProgressService

AdminUserService --> UserRepository

PostService --> PostRepository
PostService --> UserRepository
PostService --> CommentRepository
PostService --> PostStarRepository
PostService --> PostReportRepository
PostService --> CourseRepository
PostService --> CourseEnrollmentRepository
PostService --> PostMapper
PostService --> CommentMapper
PostService --> PostReportMapper
PostService --> CourseMapper

FriendshipService --> FriendshipRepository
FriendshipService --> UserRepository
FriendshipService --> FriendshipMapper

CourseService --> CourseRepository
CourseService --> CourseClassRepository
CourseService --> CourseEnrollmentRepository
CourseService --> UserRepository
CourseService --> PostRepository
CourseService --> CourseMapper
CourseService --> CourseClassMapper
CourseService --> CourseEnrollmentMapper

CourseMessageService --> CourseMessageRepository
CourseMessageService --> CourseRepository
CourseMessageService --> CourseEnrollmentRepository
CourseMessageService --> UserRepository
CourseMessageService --> CourseMessageMapper

NotificationService --> NotificationRepository
NotificationService --> UserRepository
NotificationService --> NotificationMapper

MedalService --> UserMedalRepository
MedalService --> UserRepository
MedalService --> PostRepository
MedalService --> PostStarRepository
MedalService --> FriendshipRepository
MedalService --> CourseRepository
MedalService --> CourseEnrollmentRepository

HealthService --> UserRepository
HealthService --> FriendshipRepository
HealthService --> PostRepository
HealthService --> CommentRepository
HealthService --> PostStarRepository
HealthService --> PostReportRepository
```

---

## 5. Diagrama de clases — Controllers

```mermaid
flowchart LR
    AuthController["AuthController\n/auth"] --> AuthService
    UserController["UserController\n/users"] --> UserService
    UserController --> MedalService
    AdminUserController["AdminUserController\n/users/admin"] --> AdminUserService
    PostController["PostController\n/posts"] --> PostService
    FriendshipController["FriendshipController\n/friendships"] --> FriendshipService
    CourseController["CourseController\n/courses"] --> CourseService
    CourseMessageController["CourseMessageController\n/courses/{id}/messages"] --> CourseMessageService
    NotificationController["NotificationController\n/notifications"] --> NotificationService
    HealthController["HealthController\n/health"] --> HealthService
```

---

## 6. Diagrama Entidad-Relación (E/R)

```mermaid
erDiagram
    USERS ||--o{ POSTS : crea
    USERS ||--o{ COMMENTS : escribe
    USERS ||--o{ POST_STARS : da
    USERS ||--o{ POST_REPORTS : reporta
    USERS ||--o{ FRIENDSHIPS : requester
    USERS ||--o{ FRIENDSHIPS : addressee
    USERS ||--o{ COURSES : enseña
    USERS ||--o{ COURSE_ENROLLMENTS : inscrito
    USERS ||--o{ COURSE_MESSAGES : envia
    USERS ||--o{ NOTIFICATIONS : recibe
    USERS ||--o{ USER_MEDALS : obtiene
    USERS ||--o{ USER_PROGRAMMING_LANGUAGES : tiene
    POSTS ||--o{ COMMENTS : recibe
    POSTS ||--o{ POST_STARS : recibe
    POSTS ||--o{ POST_REPORTS : recibe
    POSTS }o--o| COURSES : anuncia
    COURSES ||--o{ COURSE_CLASSES : tiene
    COURSES ||--o{ COURSE_ENROLLMENTS : inscribe
    COURSES ||--o{ COURSE_MESSAGES : contiene

    USERS {
        bigint id PK
        varchar username
        varchar email UK
        varchar password_hash
        varchar profile_image_url
        text description
        integer puntuation
        varchar medal
        varchar rol
        varchar state
        timestamp created_at
        timestamp updated_at
        timestamp deleted_at
    }

    POSTS {
        bigint id PK
        bigint author_id FK
        varchar title
        varchar category
        text description
        varchar image_url
        varchar post_type
        decimal price
        bigint course_id FK
        varchar state
        timestamp created_at
        timestamp updated_at
        timestamp deleted_at
    }

    COMMENTS {
        bigint id PK
        bigint post_id FK
        bigint author_id FK
        text content
        timestamp created_at
        timestamp updated_at
        timestamp deleted_at
    }

    POST_STARS {
        bigint id PK
        bigint post_id FK
        bigint user_id FK
        timestamp created_at
        timestamp updated_at
        timestamp deleted_at
    }

    POST_REPORTS {
        bigint id PK
        bigint post_id FK
        bigint reporter_id FK
        varchar reason
        text details
        timestamp created_at
        timestamp updated_at
        timestamp deleted_at
    }

    FRIENDSHIPS {
        bigint id PK
        bigint requester_id FK
        bigint addressee_id FK
        varchar status
        timestamp created_at
        timestamp updated_at
        timestamp deleted_at
    }

    COURSES {
        bigint id PK
        bigint teacher_id FK
        varchar title
        text description
        varchar image_url
        decimal price
        integer max_participants
        varchar state
        timestamp created_at
        timestamp updated_at
        timestamp deleted_at
    }

    COURSE_CLASSES {
        bigint id PK
        bigint course_id FK
        varchar title
        varchar run_day
        time start_time
        time end_time
        varchar class_type
        integer order_index
        text description
        timestamp created_at
        timestamp updated_at
        timestamp deleted_at
    }

    COURSE_ENROLLMENTS {
        bigint id PK
        bigint course_id FK
        bigint student_id FK
        varchar status
        timestamp created_at
        timestamp updated_at
        timestamp deleted_at
    }

    COURSE_MESSAGES {
        bigint id PK
        bigint course_id FK
        bigint author_id FK
        text content
        boolean is_pinned
        varchar state
        timestamp created_at
        timestamp updated_at
        timestamp deleted_at
    }

    NOTIFICATIONS {
        bigint id PK
        bigint user_id FK
        varchar type
        varchar title
        text message
        boolean is_read
        bigint reference_id
        timestamp created_at
        timestamp updated_at
        timestamp deleted_at
    }

    USER_MEDALS {
        bigint id PK
        bigint user_id FK
        varchar medal_condition
        timestamp awarded_at
        timestamp created_at
        timestamp updated_at
        timestamp deleted_at
    }

    USER_PROGRAMMING_LANGUAGES {
        bigint user_id FK
        varchar language
    }
```

### Restricciones y reglas de integridad

#### `users`
- `id` PK. `email` UNIQUE NOT NULL. `username` NOT NULL. `password_hash` NOT NULL. `rol` NOT NULL. `state` NOT NULL. `description` nullable.

#### `posts`
- `author_id` FK → `users.id`. `course_id` FK → `courses.id` (nullable, solo para `COURSE_ANNOUNCEMENT`).
- `category` nullable (obligatorio para `COMMUNITY_POST`, null para `COURSE_ANNOUNCEMENT`).
- `post_type` NOT NULL. `state` NOT NULL.

#### `courses`
- `teacher_id` FK → `users.id`. `state` NOT NULL. `price` NOT NULL.

#### `course_classes`
- `course_id` FK → `courses.id`. `run_day` NOT NULL. `start_time` NOT NULL. `end_time` NOT NULL. `class_type` NOT NULL. `order_index` NOT NULL.

#### `course_enrollments`
- `course_id` FK → `courses.id`. `student_id` FK → `users.id`. `status` NOT NULL.
- `UNIQUE(course_id, student_id)`.

#### `course_messages`
- `course_id` FK → `courses.id`. `author_id` FK → `users.id`. `content` NOT NULL. `is_pinned` NOT NULL (default false). `state` NOT NULL.

#### `notifications`
- `user_id` FK → `users.id`. `type` NOT NULL. `title` NOT NULL. `is_read` NOT NULL (default false).

#### `user_medals`
- `user_id` FK → `users.id`. `medal_condition` NOT NULL. `awarded_at` NOT NULL.
- `UNIQUE(user_id, medal_condition)`.

#### `post_stars`
- `UNIQUE(post_id, user_id)`.

#### `post_reports`
- `UNIQUE(post_id, reporter_id)`.

#### `friendships`
- `UNIQUE(requester_id, addressee_id)`.

---

## 7. Diagramas de secuencia

### 7.1 Creación de curso (genera Post automáticamente)

```mermaid
sequenceDiagram
    autonumber
    actor Teacher
    participant CourseController
    participant CourseService
    participant CourseMapper
    participant CourseRepository
    participant PostRepository
    participant MedalService
    participant DB

    Teacher->>CourseController: POST /courses (CreateCourseRequestDTO, JWT TEACHER)
    CourseController->>CourseService: createCourse(dto, teacherId)
    CourseService->>CourseService: validar teacher ACTIVATED y rol TEACHER
    CourseService->>CourseService: validar price != null
    CourseService->>CourseMapper: toEntity(dto)
    CourseMapper-->>CourseService: CourseEntity
    CourseService->>CourseService: setTeacher(teacher)
    CourseService->>CourseRepository: save(course)
    CourseRepository->>DB: INSERT courses
    DB-->>CourseRepository: course persistido
    CourseService->>CourseRepository: save(classEntity) por cada clase
    CourseRepository->>DB: INSERT course_classes
    CourseService->>PostRepository: save(PostEntity COURSE_ANNOUNCEMENT)
    PostRepository->>DB: INSERT posts (course_id vinculado)
    CourseService->>MedalService: checkAndAwardMedals(teacherId)
    MedalService->>DB: SELECT/INSERT user_medals si corresponde
    CourseService->>CourseEnrollmentRepository: countByCourseId
    CourseService->>CourseService: calculateNextClassStart, getNextClassTitle
    CourseService-->>CourseController: CourseResponseDTO
    CourseController-->>Teacher: 201 Created + curso detallado
```

### 7.2 Enviar mensaje en la sala de curso

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant CourseMessageController
    participant CourseMessageService
    participant CourseRepository
    participant CourseEnrollmentRepository
    participant CourseMessageMapper
    participant CourseMessageRepository
    participant NotificationService
    participant DB

    User->>CourseMessageController: POST /courses/{courseId}/messages (content, JWT)
    CourseMessageController->>CourseMessageService: sendMessage(courseId, userId, dto)
    CourseMessageService->>CourseRepository: findByIdAndState(courseId, ACTIVATED)
    CourseRepository->>DB: SELECT course
    DB-->>CourseRepository: CourseEntity
    CourseMessageService->>CourseEnrollmentRepository: existsByCourseIdAndStudentId(courseId, userId)
    CourseEnrollmentRepository->>DB: SELECT exists
    DB-->>CourseEnrollmentRepository: true/false
    CourseMessageService->>CourseMessageService: validar permiso (inscrito o profesor)
    CourseMessageService->>CourseMessageMapper: toEntity(dto, course, author) -- implícito
    CourseMessageService->>CourseMessageRepository: save(message)
    CourseMessageRepository->>DB: INSERT course_messages
    alt no es el profesor
        CourseMessageService->>NotificationService: createNotification(teacherId, NEW_COURSE_MESSAGE, ...)
        NotificationService->>DB: INSERT notifications
    end
    CourseMessageService-->>CourseMessageController: CourseMessageResponseDTO
    CourseMessageController-->>User: 201 Created + mensaje
```

### 7.3 Notificación al aceptar amistad

```mermaid
sequenceDiagram
    autonumber
    actor Addressee
    participant FriendshipController
    participant FriendshipService
    participant FriendshipRepository
    participant NotificationService
    participant MedalService
    participant UserProgressService
    participant DB

    Addressee->>FriendshipController: PATCH /friendships/{id}/accept (JWT)
    FriendshipController->>FriendshipService: acceptFriendRequest(id, userId)
    FriendshipService->>FriendshipRepository: findById(id)
    FriendshipRepository->>DB: SELECT friendship
    DB-->>FriendshipRepository: FriendshipEntity
    FriendshipService->>FriendshipService: validar addressee == authenticatedUserId
    FriendshipService->>FriendshipService: validar status == PENDING
    FriendshipService->>FriendshipService: setStatus(ACCEPTED)
    FriendshipService->>UserProgressService: rewardAcceptedFriendship(requesterId, addresseeId)
    UserProgressService->>DB: UPDATE users SET puntuation, medal (x2)
    FriendshipService->>NotificationService: createNotification(requesterId, FRIEND_ACCEPTED, ...)
    NotificationService->>DB: INSERT notifications
    FriendshipService->>MedalService: checkAndAwardMedals(requesterId)
    MedalService->>DB: SELECT/INSERT user_medals si corresponde
    FriendshipService->>MedalService: checkAndAwardMedals(addresseeId)
    MedalService->>DB: SELECT/INSERT user_medals si corresponde
    FriendshipService-->>FriendshipController: FriendshipResponseDTO
    FriendshipController-->>Addressee: 200 OK + amistad ACCEPTED
```

### 7.4 Inscripción en curso

```mermaid
sequenceDiagram
    autonumber
    actor Student
    participant CourseController
    participant CourseService
    participant CourseRepository
    participant CourseEnrollmentRepository
    participant NotificationService
    participant MedalService
    participant DB

    Student->>CourseController: POST /courses/{id}/enroll (JWT)
    CourseController->>CourseService: enrollInCourse(courseId, studentId)
    CourseService->>CourseRepository: findByIdAndState(courseId, ACTIVATED)
    DB-->>CourseService: CourseEntity
    CourseService->>CourseService: validar rol STUDENT, no es propio curso, no duplicado, cupo
    CourseService->>CourseEnrollmentRepository: save(enrollment)
    DB-->>CourseEnrollmentRepository: enrollment persistido
    CourseService->>NotificationService: createNotification(teacherId, COURSE_ENROLLMENT, ...)
    NotificationService->>DB: INSERT notifications
    CourseService->>MedalService: checkAndAwardMedals(studentId)
    MedalService->>DB: SELECT/INSERT user_medals si FIRST_COURSE_ENROLLED
    CourseService-->>CourseController: CourseEnrollmentResponseDTO
    CourseController-->>Student: 201 Created + inscripción
```

### 7.5 Evaluación de medallas (checkAndAwardMedals)

```mermaid
sequenceDiagram
    autonumber
    participant MedalService
    participant UserMedalRepository
    participant PostRepository
    participant PostStarRepository
    participant FriendshipRepository
    participant CourseRepository
    participant CourseEnrollmentRepository
    participant DB

    MedalService->>MedalService: checkAndAwardMedals(userId)
    loop Para cada MedalCondition
        MedalService->>UserMedalRepository: existsByUserIdAndMedalCondition(userId, condition)
        UserMedalRepository->>DB: SELECT EXISTS
        alt no obtenida
            MedalService->>MedalService: evaluateCondition(userId, condition)
            alt condición cumplida
                MedalService->>UserMedalRepository: save(UserMedalEntity)
                UserMedalRepository->>DB: INSERT user_medals
            end
        end
    end
```

---

## 8. Enums del sistema

| Enum | Valores |
|---|---|
| `Rol` | `STUDENT`, `TEACHER`, `ADMIN` |
| `State` | `ACTIVATED`, `DESACTIVATED` |
| `ProgrammingLanguage` | `PYTHON`, `JAVA`, `C`, `CPP`, `CSHARP`, `JAVASCRIPT`, `HTML`, `CSS` |
| `PostType` | `COMMUNITY_POST`, `COURSE_ANNOUNCEMENT` |
| `PostCategory` | `GENERAL`, `ACHIEVEMENT`, `QUESTION`, `PROJECT`, `RESOURCE` |
| `FeedFilterTab` | `FEATURED`, `NEW`, `FRIENDS` |
| `PostReportReason` | `SPAM`, `HARASSMENT`, `HATE_SPEECH`, `INAPPROPRIATE_CONTENT`, `SCAM_OR_FRAUD`, `POINT_FARMING`, `MISLEADING_COURSE`, `OTHER` |
| `Medal` | `BRONCE` (0), `PLATA` (50), `ORO` (150), `PLATINO` (300), `ESMERALDA` (600), `RUBI` (1000), `DIAMANTE` (1500) |
| `FriendshipStatus` | `PENDING`, `ACCEPTED`, `REJECTED` |
| `CourseClassType` | `PRIMARY`, `SECONDARY` |
| `CourseEnrollmentStatus` | `ACTIVE`, `COMPLETED`, `CANCELLED` |
| `CourseMessageState` | `ACTIVE`, `DELETED` |
| `NotificationType` | `FRIEND_REQUEST`, `FRIEND_ACCEPTED`, `NEW_COMMENT_ON_POST`, `NEW_STAR_ON_POST`, `COURSE_ENROLLMENT`, `NEW_COURSE_MESSAGE`, `RANK_UP`, `MEDAL_EARNED` |
| `MedalCondition` | `FIRST_POST`, `FIVE_POSTS`, `FIRST_FRIEND`, `TEN_FRIENDS`, `FIRST_COURSE_PUBLISHED`, `FIRST_COURSE_ENROLLED`, `FIFTY_STARS` |
| `DayOfWeek` | `MONDAY`, `TUESDAY`, `WEDNESDAY`, `THURSDAY`, `FRIDAY`, `SATURDAY`, `SUNDAY` |
| `HealthModule` | `API`, `DATABASE`, `AUTH`, `USERS`, `POSTS`, `FRIENDSHIPS` |
| `HealthStatus` | `UP`, `DOWN` |

---

## 9. Observaciones de diseño

### Seguridad
- JWT mediante `JwtUtil`. `SecurityConfig` expone como públicas solo `/auth/**` y `/health/**`.
- `/users/admin/**` requiere rol `ADMIN`.
- `/courses`, `/posts`, `/friendships`, `/notifications`, `/users` requieren autenticacion.

### Soft delete
- `UserEntity`, `PostEntity`, `CourseEntity` usan `State` (`ACTIVATED`/`DESACTIVATED`).
- `CourseMessageEntity` usa `CourseMessageState` (`ACTIVE`/`DESACTIVATED`).
- `CourseEnrollmentEntity` usa `CourseEnrollmentStatus` (`ACTIVE`/`CANCELLED`/`COMPLETED`).
- Desactivar un usuario propaga desactivacion masiva a sus posts.
- Desactivar un post de tipo `COURSE_ANNOUNCEMENT` propaga desactivacion al curso vinculado.

### Progreso y gamificacion
- `UserProgressService`: recompensas por crear post, aceptar amistad, compra de curso.
- Umbrales de medalla: `BRONCE`(0), `PLATA`(50), `ORO`(150), `PLATINO`(300), `ESMERALDA`(600), `RUBI`(1000), `DIAMANTE`(1500).
- `nextRankPoints` y `progressToNextRank` se exponen en `GET /users/me` y `GET /users/{id}`.
- `MedalService`: evalua condiciones y otorga medallas automaticamente tras acciones clave.

### Notificaciones cross-service
- Se disparan automaticamente desde: `FriendshipService`, `PostService`, `CourseService`, `CourseMessageService`.

### Post-Course link
- `POST /posts` rechaza `COURSE_ANNOUNCEMENT`. Los cursos se crean via `POST /courses`.
- Al crear un curso, se genera un `PostEntity` de tipo `COURSE_ANNOUNCEMENT` vinculado al curso.
- `PostResponseDTO` y `PostSummaryResponseDTO` incluyen `course` (nullable) cuando el post es de tipo `COURSE_ANNOUNCEMENT`.

### Arquitectura
- Controller → Service → Repository → Entity/DB
- DTOs: request mutables con validacion Jakarta, response inmutables con constructor solo.
- Mappers: clases estaticas con constructor privado, metodos `toEntity()` y `toResponseDTO()`.
- Services: inyeccion por constructor, `@Transactional` en escrituras, nunca acceder repos desde controllers.