# Pendientes

Este documento registra problemas visuales, mejoras pendientes y detalles pequenos para revisar despues.

## Frontend

### Cursos

- Conectar el temporizador de la proxima clase con datos reales del horario del curso.
- Reemplazar el plan de clases estatico por datos del backend.
- Definir el comportamiento visual final de las clases activas, completadas y proximas en la linea vertical de clases.
- Agregar en la UI de creacion/publicacion de cursos los campos necesarios para configurar:
  - Fecha y hora de inicio de la proxima clase.
  - Clases principales.
  - Subclases o secciones de cada clase.
- Definir el CTA de entrada a la sala del curso, por ejemplo "Unirme a la sala" o "Mensajes".
- Crear una pantalla de sala/chat por curso para que estudiantes inscritos y profesor puedan conversar.
- Mostrar el acceso a la sala solo cuando el usuario pertenezca al curso o tenga permisos para entrar.
- Definir si el acceso a la sala vive en el `CourseCatalogCard`, en el detalle del curso o en una pantalla posterior.

### Mensajes

- Agregar menu de tres puntos por mensaje.
- Permitir fijar/desfijar mensajes desde frontend para destacar mensajes importantes dentro de la sala.
- Permitir eliminar mensajes solo para el usuario actual como estado local/frontend.
- Definir el comportamiento visual de mensajes fijados.
- Definir si los mensajes fijados se muestran arriba, se resaltan en la lista o ambas cosas.
- Revisar permisos visuales para acciones sobre mensajes propios y mensajes de otros usuarios.
- Cargar y mostrar datos del autor de cada mensaje:
  - Nombre visible.
  - Foto/avatar.
  - Indicador visual de mensaje propio.
- Preparar el mapper UI para consumir mensajes reales desde backend sin depender de seeders.

### Publicacion

- Agregar un selector real de archivos de imagen.
- Reemplazar la vista previa mock actual por un `Uri` real o una URL de imagen del backend.
- Definir si `imageUrl` es opcional u obligatorio para cada tipo de publicacion.
- Agregar estados de validacion para los campos de titulo, categoria, imagen, precio y descripcion.
- Agregar un snackbar o mensaje visual cuando el usuario intente publicar un formulario invalido.
- Agregar estado de carga mientras se publica.
- Separar los desplegables/categorias de publicacion para que `COMMUNITY_POST` y `COURSE_ANNOUNCEMENT` tengan opciones independientes.
- En la creacion de anuncios de curso, mostrar y editar lo que se esta vendiendo:
  - Fases principales del curso.
  - Subclases o secciones.
  - Horario o proxima clase.
  - Descripcion del recorrido del curso.
- En el feed, limitar la descripcion visible del post y mostrar el contenido completo dentro del lightbox/detalle.
- Agregar lightbox/dialog de publicacion con:
  - Autor.
  - Hora de publicacion.
  - Imagen.
  - Descripcion completa.
  - Plan de estudio cuando sea anuncio de curso.
  - Comentarios de usuarios.
  - Accion de contratar cuando aplique.
- Refinar el `PublishPostTypeDialog`; funciona, pero puede verse mas personalizado y menos como un dialogo Material por defecto.
- Revisar el comportamiento responsive de la fila que contiene:
  - Selector de categoria.
  - Selector de imagen.
  - Input de precio.
- Mejorar el espaciado en el visualizador/vista previa de imagen; el lado derecho actualmente se ve visualmente incomodo.
- Pulir el contenedor de vista previa de imagen cuando se soporten imagenes reales.
- Ajustar el texto placeholder de la descripcion si cambia el tono final del producto.
- Revisar el espaciado del bottom bar cuando mas pantallas empiecen a usarlo.

### Imagenes

- Implementar el flujo de image picker real.
- Agregar un crop screen/dialog para que el usuario seleccione que parte de la imagen se vera.
- Soportar recorte para imagenes muy anchas o muy largas antes de mostrarlas en posts, cursos o perfiles.

### Boton Del Carrito

- El contador/badge del carrito todavia no se ve convincente.
- Revisar su posicion, tamano, color y tipografia porque actualmente se siente visualmente incomodo.

## Backend

### Rangos Y Puntos

- Definir la cantidad de puntos necesaria para subir en cada rango.
- Hacer que los puntos necesarios aumenten a medida que el usuario sube de rango.
- Evitar que todos los rangos usen el mismo limite, por ejemplo `150`.
- Exponer en el JSON del usuario:
  - Rango actual.
  - Puntos actuales del usuario.
  - Puntos necesarios para subir al siguiente rango.
  - Progreso hacia el siguiente rango.
- Revisar si el limite de puntos debe venir calculado desde backend o si la app solo debe renderizar el valor recibido.

### Cursos

- Agregar campos de horario del curso para que la app pueda calcular `nextClassStartsIn`.
- Exponer el titulo de la proxima clase en la respuesta del catalogo de cursos.
- Exponer el plan ordenado de clases del curso con clases principales y subclases.
- Definir si el progreso de clases pertenece a la estructura global del curso, al progreso especifico del usuario o a ambos.
- Extender el endpoint de publicacion de cursos para recibir el horario de la proxima clase y el plan de clases.
- Revisar si las entidades de cursos deben incluir salas o canales de mensajes.
- Agregar soporte para una sala de chat por curso donde puedan hablar las personas inscritas.
- Definir si cada curso crea una unica sala de mensajes compartida por estudiantes inscritos y profesor.
- Definir el limite maximo de participantes por curso/sala, si aplica.
- Agregar endpoints para:
  - Obtener la sala de un curso.
  - Listar mensajes de la sala.
  - Enviar un mensaje a la sala.
  - Validar que el usuario pertenece al curso antes de leer o escribir.
- Definir la entidad/modelo de mensajes para cursos:
  - Curso asociado.
  - Usuario autor.
  - Contenido del mensaje.
  - Fecha de envio.
  - Participantes permitidos segun inscripcion al curso.
  - Estado de lectura o entrega, si aplica.

### Mensajes

- Definir endpoint para eliminar un mensaje para todos.
- Definir permisos para eliminar mensajes globalmente:
  - Autor del mensaje.
  - Profesor del curso.
  - Moderador/admin, si aplica.
- Definir si fijar mensajes debe persistir en backend o si inicialmente sera solo estado local/frontend.
- Si se persiste el fijado, agregar endpoint para fijar/desfijar mensajes por sala.
- Definir si "eliminar para mi" debe persistir por usuario en backend o si puede quedarse como estado local.
- Definir el paquete/DTO de mensajes de sala con la informacion minima para renderizar el chat:
  - `messageId`.
  - `courseId` o `roomId`.
  - `senderId`.
  - Nombre visible del autor.
  - Foto/avatar del autor.
  - Texto del mensaje.
  - Hora/fecha de envio.
  - Indicador para saber si el mensaje pertenece al usuario actual, o los datos necesarios para calcularlo desde frontend.
- Definir si la foto/avatar llega embebida en el DTO del mensaje o si frontend debe resolverla desde el perfil del usuario.
- Definir paginacion o limite inicial para listar mensajes de una sala.

### Notificaciones

- Agregar endpoint de notificaciones.
- Revisar si es necesario modificar entidades para soportar notificaciones.
- Definir tipos de notificacion, estado de lectura y fecha de creacion.

### Perfiles Y Usuarios

- Agregar endpoint para revisar el perfil de otra persona.
- Evaluar si la entidad `User` debe incluir un campo de descripcion de perfil.
- Exponer la descripcion del perfil en las respuestas necesarias.
- Diferenciar la respuesta del perfil propio y el perfil publico de otra persona cuando haga falta.

### Amigos

- Agregar endpoint para listar los amigos disponibles del usuario autenticado, probablemente bajo `/me`.
- Agregar endpoint para listar los amigos de otro usuario.
- Soportar la comparacion de amigos en comun entre el usuario autenticado y otro perfil.
- Definir que informacion publica de cada amigo se puede devolver.

### Posts

- Agregar endpoint para listar posts de un usuario determinado.
- Incluir la cantidad de amigos o relacion social necesaria en el listado de posts del usuario, si aplica al diseno.
- Definir si ese contador pertenece al usuario, al post o a una respuesta agregada del perfil.
- Definir endpoint o respuesta de detalle de post para el lightbox del feed.
- El detalle de post debe incluir:
  - `postId`.
  - Autor.
  - Avatar/foto del autor.
  - Fecha/hora de publicacion.
  - Descripcion completa.
  - Imagen.
  - Tipo de post.
  - Contadores de comentarios y estrellas.
  - Comentarios iniciales o endpoint separado para cargarlos.
- Para `COURSE_ANNOUNCEMENT`, incluir el plan de estudio completo:
  - Fases principales.
  - Subclases.
  - Orden de la linea/progress vertical.
- Definir paginacion o limite inicial para comentarios del post.
- Definir DTO de comentario de post con:
  - `commentId`.
  - `postId`.
  - `authorId`.
  - Nombre visible del autor.
  - Avatar/foto del autor.
  - Texto del comentario.
  - Fecha/hora del comentario.

### Medallas

- Definir la condicion de ganancia de cada medalla.
- Revisar si las medallas se ganan por publicar, completar cursos, recibir interacciones, subir de rango u otras acciones.
- Modelar las condiciones de medallas de forma que backend pueda evaluarlas y frontend pueda explicarlas.
- Exponer en el perfil las medallas ganadas y, si aplica, el progreso hacia medallas pendientes.

### Publicacion

- Conectar la pantalla con el endpoint del backend `POST /posts`.
- Crear el mapper de request para:
  - `COMMUNITY_POST`
  - `COURSE_ANNOUNCEMENT`
- Asegurar que `COURSE_ANNOUNCEMENT` envie `price`.
- Asegurar que `COMMUNITY_POST` no envie `price`.
- Revisar si `COMMUNITY_POST` y `COURSE_ANNOUNCEMENT` necesitan categorias/desplegables distintos desde backend.
- Extender el endpoint de anuncios de curso para recibir las fases que se muestran en el catalogo:
  - Fases principales.
  - Subclases.
  - Proxima clase.
  - Orden de la linea/progress vertical.

### Notas Tecnicas

- `PublishPostType` actualmente modela los tipos de publicacion del backend:
  - `COMMUNITY_POST`
  - `COURSE_ANNOUNCEMENT`
- `PublishCategory` actualmente replica las categorias del backend:
  - `GENERAL`
  - `ACHIEVEMENT`
  - `QUESTION`
  - `PROJECT`
  - `RESOURCE`
  - `COURSE`
  - `ANNOUNCEMENT`
- La vista previa actual de imagen es temporal a proposito y usa un drawable mock.
- El flujo de publicacion esta listo como MVP de UI, pero la integracion con backend y subida de archivos sigue pendiente.
