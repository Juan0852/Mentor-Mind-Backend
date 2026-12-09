<div align="center">

# MentorMind · Backend

**API REST de una plataforma social para aprender programación: publicaciones, cursos, amistades, mensajería y un sistema de rangos por puntos.**

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-JWT-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![Hibernate](https://img.shields.io/badge/JPA-Hibernate-59666C?style=for-the-badge&logo=hibernate&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

</div>

---

## Descripción

MentorMind es una red social educativa en la que estudiantes y profesores de programación publican contenido, se inscriben en cursos y progresan de rango según su actividad. Este repositorio contiene el backend: una API REST *stateless* construida con Spring Boot, que consume la [app Android en Kotlin](https://github.com/Juan0852/Mentor-Mind).

Es el proyecto final del ciclo de Desarrollo de Aplicaciones Multiplataforma (DAM).

| Indicador | Detalle |
|:--|:--|
| **Endpoints** | 52, documentados en [`docs/API_ENDPOINTS.md`](docs/API_ENDPOINTS.md) |
| **Código** | 128 clases Java, unas 8.200 líneas |
| **Modelo** | 12 entidades JPA |
| **Documentación de diseño** | Diagramas de clases, entidad-relación y secuencia en Mermaid |

## Puntos técnicos

- **Arquitectura por capas (MVC).** Flujo `controller → service → repository`, con DTOs de entrada y salida y mappers dedicados, de modo que el contrato HTTP queda desacoplado del modelo de persistencia.
- **Seguridad *stateless*.** Spring Security con un filtro `OncePerRequestFilter` que valida el JWT en cada petición, política de sesión `STATELESS`, contraseñas con BCrypt, CORS configurado y autorización por rol (`STUDENT`, `TEACHER`, `ADMIN`).
- **Persistencia.** JPA/Hibernate sobre MySQL, con consultas derivadas y JPQL (`@Query`), paginación con `Pageable` y servicios transaccionales (`@Transactional`).
- **Entidad base.** Todas las entidades heredan de una `@MappedSuperclass` que aporta auditoría de fechas (`@PrePersist`, `@PreUpdate`) y borrado lógico (`deletedAt`).
- **Validación y errores.** Peticiones validadas con Bean Validation (`@Valid`) y un `@RestControllerAdvice` global que traduce las excepciones de dominio (`NotFoundException`, `DuplicateResourceException`, `ForbiddenActionException`, entre otras) a respuestas 400, 401, 403, 404 y 409 con un formato único.
- **Reglas de propiedad.** Los servicios comprueban que el usuario autenticado es dueño del recurso antes de modificarlo o borrarlo.

## Arquitectura

```mermaid
flowchart LR
    APP["App Android"] -->|"HTTP + Bearer JWT"| FILTER["JwtAuthenticationFilter"]
    FILTER --> CTRL["Controllers"]
    CTRL -->|"DTO de petición"| SVC["Services"]
    SVC --> REPO["Repositories · Spring Data JPA"]
    REPO --> DB[("MySQL")]
    SVC -->|"Entidad a DTO"| MAP["Mappers"]
    MAP -->|"DTO de respuesta"| CTRL
    CTRL -.->|"excepciones"| ADVICE["GlobalExceptionHandler"]
```

```
src/main/java/com/mentormind/backend/
├── controllers/     Endpoints REST
├── services/        Lógica de negocio y reglas de propiedad
├── repositories/    Acceso a datos con Spring Data JPA
├── entities/        Entidades JPA, entidad base y enums
├── dtos/            Objetos de petición y respuesta
├── mappers/         Conversión entre entidades y DTOs
├── config/          Seguridad, filtro JWT, CORS y manejo global de errores
├── exceptions/      Excepciones de dominio
└── seeders/         Datos de prueba
```

## Módulos

| Módulo | Qué resuelve |
|---|---|
| **Autenticación** | Registro e inicio de sesión con emisión de JWT. |
| **Usuarios** | Perfil propio y perfil público (sin exponer el email), descripción y lenguajes de programación. |
| **Publicaciones** | CRUD de posts por categoría, estrellas, comentarios paginados y denuncias. |
| **Amistades** | Solicitudes, lista de amigos propios y ajenos, y amigos en común. |
| **Cursos** | Cursos con clases semanales (día y franja horaria), inscripciones y cálculo de la próxima clase. |
| **Mensajes de curso** | Sala de mensajes por curso. |
| **Notificaciones** | Avisos de amistades, comentarios, estrellas, inscripciones y subidas de rango. |
| **Rangos** | Progreso del usuario calculado por puntos. |
| **Administración** | Gestión de usuarios restringida al rol `ADMIN`. |
| **Salud** | Endpoint de estado general y por módulo. |

### Sistema de rangos

Cada respuesta de usuario incluye el rango actual, los puntos del siguiente y el progreso hacia él.

| Rango | Bronce | Plata | Oro | Platino | Esmeralda | Rubí | Diamante |
|---|---|---|---|---|---|---|---|
| **Puntos** | 0 | 50 | 150 | 300 | 600 | 1000 | 1500 |

## Tecnologías

- **Java 21** y **Spring Boot 4**
- **Spring Web MVC** para la API REST
- **Spring Security** con **JWT** (jjwt)
- **Spring Data JPA** e **Hibernate** sobre **MySQL**
- **Bean Validation**
- **Maven** (incluye wrapper)

## Puesta en marcha

Requisitos: Java 21 y MySQL.

1. Crea la base de datos:

   ```sql
   CREATE DATABASE MentorMind;
   ```

2. Define las variables de entorno:

   | Variable | Descripción |
   |---|---|
   | `DB_USERNAME` | Usuario de MySQL. Si no se define, usa `root`. |
   | `DB_PASSWORD` | Contraseña de MySQL. |
   | `JWT_SECRET` | Clave de firma de los tokens. En local es opcional: hay una clave de desarrollo por defecto. |

3. Arranca la aplicación:

   ```bash
   ./mvnw spring-boot:run
   ```

La API queda disponible en `http://localhost:8080` e Hibernate genera el esquema al arrancar.

## Ejemplo de uso

```http
POST /auth/login
Content-Type: application/json

{
  "email": "usuario@ejemplo.com",
  "password": "Password123!"
}
```

La respuesta incluye un token JWT. El resto de endpoints protegidos lo esperan en la cabecera `Authorization: Bearer <token>`.

## Documentación

- [`docs/API_ENDPOINTS.md`](docs/API_ENDPOINTS.md): referencia completa de la API, con cuerpo de petición, respuesta y permisos de cada endpoint.
- [`docs/DIAGRAMAS_DISENO_BACKEND.md`](docs/DIAGRAMAS_DISENO_BACKEND.md): diagramas de clases, entidad-relación y secuencia.
- [`docs/BACKEND_PLAN.md`](docs/BACKEND_PLAN.md): plan de desarrollo.

## Autoría

Desarrollado por **Juan José Montero** ([@Juan0852](https://github.com/Juan0852)), con la colaboración de Juan Giraldo en el módulo de publicaciones.
