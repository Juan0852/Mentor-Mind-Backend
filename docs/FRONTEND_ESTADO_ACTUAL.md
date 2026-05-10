# Estado actual del frontend - MentorMind

Este documento resume lo que el frontend Android tiene listo hasta el momento para poder contrastarlo con el backend.

## Resumen general

El frontend esta construido en Android con Jetpack Compose y sigue una organizacion por pantallas, rutas, `ViewModel`, `UiState` y componentes reutilizables.

Actualmente la app tiene implementado el flujo visual principal, navegacion entre pantallas y estados locales/mock para simular comportamiento. La integracion real con backend todavia esta pendiente en varias pantallas.

## Navegacion implementada

El grafo principal esta en `AppNavGraph` y usa rutas definidas en `NavRoutes`.

Rutas disponibles:

- `SPLASH`
- `ONBOARDING`
- `LOGIN`
- `REGISTER`
- `REGISTER_ROLE`
- `FEED`
- `PUBLISH`
- `CART`
- `PROFILE`

Flujo actual:

```mermaid
flowchart TD
    Splash --> Onboarding
    Splash --> Login
    Splash --> Feed
    Onboarding --> Login
    Login --> Feed
    Login --> Register
    Register --> RegisterRole
    RegisterRole --> Feed
    Feed --> Publish
    Feed --> Cart
    Feed --> Profile
    Publish --> Feed
    Publish --> Cart
    Publish --> Profile
    Cart --> Feed
    Cart --> Publish
    Cart --> Profile
    Profile --> Feed
    Profile --> Publish
    Profile --> Cart
    Profile --> Login
```

## Pantallas listas

### Splash

Pantalla inicial con `SplashRoute`, `SplashScreen`, `SplashViewModel` y `SplashUiState`.

Estado actual:

- Tiene destinos posibles: onboarding, login y home/feed.
- La decision real de destino aun esta pendiente de persistencia de sesion/onboarding.

Pendiente backend/persistencia:

- Resolver si hay sesion activa.
- Resolver si el onboarding ya fue completado.

### Onboarding

Pantallas de bienvenida y preparacion de rol.

Estado actual:

- Flujo visual disponible.
- Al finalizar navega a login.

Pendiente:

- Persistir que el onboarding fue completado.

### Login

Pantalla de inicio de sesion con `LoginViewModel`, `LoginUiState`, `LoginFormState` y eventos UI.

Estado actual:

- Validacion local de email.
- Validacion local de password.
- Manejo de loading local.
- Evento de snackbar.
- Navegacion mock a `FEED` cuando el formulario es valido.

Validaciones actuales:

- Email debe contener `@`.
- Email debe contener dominio con `.`.
- Password debe tener al menos 8 caracteres.
- Password debe tener mayuscula.
- Password debe tener numero.
- Password debe tener caracter especial.

Pendiente backend:

- Conectar con `POST /auth/login`.
- Guardar token JWT.
- Manejar errores reales de credenciales.
- Manejar usuario desactivado/no autorizado.

### Registro

Pantalla de registro inicial con `RegisterViewModel`, `RegisterUiState` y `RegisterFormState`.

Estado actual:

- Formulario con nombre completo, email, password y confirmacion.
- Validacion local del formulario.
- Navegacion a seleccion de rol cuando el formulario es valido.

Validaciones actuales:

- Nombre obligatorio.
- Nombre minimo de 3 caracteres.
- Email obligatorio con `@` y dominio.
- Password obligatoria con reglas equivalentes a login.
- Confirmacion de password obligatoria.
- Password y confirmacion deben coincidir.

Pendiente backend:

- Enviar datos al backend junto con rol e idiomas si aplica.
- Validar email duplicado con respuesta real del backend.
- Persistir token si el registro devuelve JWT.

### Seleccion de rol

Pantalla `RegisterRoleRoute` con `RegisterRoleViewModel` y `RegisterRoleFormState`.

Estado actual:

- Seleccion de estudiante.
- Seleccion de profesor.
- Para profesor se muestra flujo de adjunto/acreditacion.
- El adjunto es un estado local simulado.
- Al continuar navega a `FEED`.

Pendiente backend:

- Definir si el backend requiere adjunto para profesor.
- Enviar rol real: `STUDENT` o `TEACHER`.
- Integrar subida de archivo si aplica.

### Feed

Pantalla principal con `FeedViewModel`, `FeedUiState` y tarjetas de publicaciones.

Estado actual:

- Lista de posts mock.
- Filtros visuales: destacados, nuevos y amigos.
- Accion de star local.
- Conteo visible de stars local.
- Accion de contratar que incrementa contador de carrito.
- Accion de mensaje simulada.
- Navegacion a carrito, publicar y perfil.

Modelo UI usado:

- `FeedPostUi`
- `FeedAuthorRole`
- `FeedFilter`

Pendiente backend:

- Conectar con `GET /posts`.
- Soportar filtros backend: `FEATURED`, `NEW`, `FRIENDS`.
- Conectar `POST /posts/{id}/stars`.
- Definir accion real de mensaje/chat si existira.
- Conectar cursos/post contratables con carrito real.

### Publicar

Pantalla de creacion de publicacion con `PublishViewModel`, `PublishUiState` y `PublishFormState`.

Estado actual:

- Seleccion de tipo de post:
  - `COMMUNITY_POST`
  - `COURSE_ANNOUNCEMENT`
- Campo titulo.
- Selector de categoria.
- Selector/mock de imagen.
- Campo precio para curso.
- Campo descripcion con limite de 500 caracteres.
- Validacion local de formulario.
- Navegacion de vuelta al publicar correctamente.

Categorias soportadas:

- `GENERAL`
- `ACHIEVEMENT`
- `QUESTION`
- `PROJECT`
- `RESOURCE`
- `COURSE`
- `ANNOUNCEMENT`

Reglas actuales:

- Titulo obligatorio.
- Categoria obligatoria.
- Descripcion obligatoria.
- Precio obligatorio solo si el tipo es `COURSE_ANNOUNCEMENT`.
- Si el tipo es `COMMUNITY_POST`, el precio se limpia.

Pendiente backend:

- Conectar con `POST /posts`.
- Enviar `postType`, `title`, `category`, `imageUrl`, `price` y `description`.
- Integrar selector real de imagen/URI.
- Definir subida de imagen o uso de URL externa.
- Mostrar errores reales de validacion backend.

### Carrito

Pantalla de carrito con `CartViewModel`, `CartUiState` y `CartItemUi`.

Estado actual:

- Lista de items mock.
- Calculo local de total de items.
- Calculo local de subtotal en centimos.
- Eliminar item.
- Vaciar carrito.
- Accion de checkout simulada.
- Navegacion inferior hacia feed, publicar y perfil.

Pendiente backend:

- Definir si existira entidad carrito en backend.
- Conectar items reales comprables/contratables.
- Conectar checkout real si aplica.
- Definir compra, contratacion o inscripcion a curso.

### Perfil

Pantalla de perfil con `ProfileViewModel`, `ProfileUiState` y modelos UI asociados.

Estado actual:

- Perfil mock cargado localmente.
- Username, email, imagen, rol, puntos y medalla.
- Lenguajes de programacion.
- Publicaciones del usuario.
- Amigos.
- Estadisticas: stars recibidas, cursos publicados, preguntas y proyectos.
- Dialogo de amigos.
- Dialogo de edicion de perfil.
- Validacion local de username duplicado simulado.
- Estado de error y loading.

Modelos UI:

- `ProfileUi`
- `ProfilePostUi`
- `ProfileFriendUi`
- `ProfileRole`
- `ProfileMedal`
- `ProfileProgrammingLanguage`
- `ProfileErrorType`

Pendiente backend:

- Conectar con `GET /users/me`.
- Conectar edicion con `PATCH /users/me`.
- Conectar desactivacion/cierre de sesion si aplica.
- Conectar posts del usuario con `GET /posts/author/{userId}`.
- Conectar amigos con `GET /friendships/me`.
- Mapear medallas, puntos e idiomas desde backend.

## Componentes reutilizables listos

Componentes principales disponibles:

- `MentorMindButton`
- `MentorMindTextField`
- `MentorMindPasswordTextField`
- `AppTopBar`
- `BottomNavFourActionsPanel`
- `ShoppingCartButton`
- `FeedPostCard`
- `FeedFilterTabs`
- `GameCard`
- `PublishBoxContainer`
- `PublishCategorySelector`
- `PublishDescriptionInput`
- `PublishImagePickerBox`
- `PublishPriceInput`
- `PublishPostTypeDialog`
- Componentes de perfil: header, stats, medallas, lenguajes, amigos, errores y skeleton.

## Datos mock actuales

El frontend usa seeders/mock data en varias zonas:

- `FeedSeeders` / posts mock definidos en `FeedViewModel`.
- `CartSeeders`.
- `ProfileSeeders` / perfil mock construido en `ProfileViewModel`.
- `LoginSeeders`.
- `RegisterSeeders`.
- `RegisterRoleSeeders`.
- `PublishSeeders`.
- `SplashSeeders`.

Estos datos permiten probar visualmente la app sin backend conectado.

## Contratos esperados del backend

Segun el frontend y `docs/API_ENDPOINTS.md`, los endpoints necesarios para completar integracion son:

### Auth

- `POST /auth/login`
- `POST /auth/register`

### Users

- `GET /users/me`
- `PATCH /users/me`
- `PATCH /users/me/deactivate`

### Posts

- `GET /posts`
- `GET /posts/{id}`
- `GET /posts/author/{userId}`
- `POST /posts`
- `PUT /posts/{id}`
- `DELETE /posts/{id}`
- `PATCH /posts/{id}/activate`
- `POST /posts/{id}/comments`
- `POST /posts/{id}/stars`
- `POST /posts/{id}/reports`

### Friendships

- `POST /friendships/{userId}`
- `PATCH /friendships/{id}/accept`
- `PATCH /friendships/{id}/reject`
- `DELETE /friendships/{id}`
- `GET /friendships/me`
- `GET /friendships/requests`

## Enums que deben coincidir con backend

### Rol

- `STUDENT`
- `TEACHER`
- `ADMIN` si backend lo soporta para administracion.

### ProgrammingLanguage

- `PYTHON`
- `JAVA`
- `C`
- `CPP`
- `CSHARP`
- `JAVASCRIPT`
- `HTML`
- `CSS`

### PostType

- `COMMUNITY_POST`
- `COURSE_ANNOUNCEMENT`

### PostCategory

- `GENERAL`
- `ACHIEVEMENT`
- `QUESTION`
- `PROJECT`
- `RESOURCE`
- `COURSE`
- `ANNOUNCEMENT`

### FeedFilter

Frontend visual:

- `DESTACADOS`
- `NUEVOS`
- `AMIGOS`

Backend esperado:

- `FEATURED`
- `NEW`
- `FRIENDS`

Se necesitara mapper entre ambos nombres.

## Pendientes principales de integracion

- Crear capa de red/API client.
- Definir DTOs Android para requests/responses.
- Mapear DTOs backend a modelos UI.
- Persistir token JWT.
- Manejar sesion expirada/no autorizada.
- Sustituir seeders por datos reales.
- Agregar estados de loading/error reales por pantalla.
- Implementar picker real de imagen.
- Definir si carrito/checkout existira realmente en backend.
- Definir flujo de acreditacion para profesor.
- Definir si existira mensajeria/chat.

## Estado para comparar con backend

| Area | Frontend | Backend esperado |
| --- | --- | --- |
| Login | UI + validacion local lista | `POST /auth/login` |
| Registro | UI + validacion local lista | `POST /auth/register` |
| Rol | Seleccion visual lista | Campo `rol` y posible acreditacion |
| Feed | UI + filtros mock listos | `GET /posts` con filtros |
| Stars | Toggle local listo | `POST /posts/{id}/stars` |
| Publicar | Formulario listo | `POST /posts` |
| Imagen post | Mock local | Subida o URL real |
| Carrito | UI mock lista | Definir modelo/backend |
| Perfil | UI mock + edicion local | `GET /users/me`, `PATCH /users/me` |
| Amigos | UI mock lista | Endpoints de friendships |
| Medallas/puntos | UI lista | Logica backend de gamificacion |

## Conclusion

El frontend ya tiene montado el flujo visual principal de MentorMind y esta preparado para integrarse con backend. La mayor parte del trabajo pendiente esta en sustituir estados mock por llamadas reales, definir DTOs/mappers y cerrar decisiones de producto como carrito, acreditacion de profesor, subida de imagenes y mensajeria.
