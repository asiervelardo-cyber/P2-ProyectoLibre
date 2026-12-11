# Once Ideal · Proyecto de persistencia

Aplicación web para gestionar jugadores, equipos y plantillas del modo Carrera de **EA SPORTS FC 26**. Es la parte de persistencia del proyecto intermodular *Once Ideal* (2º DAW).

Permite:

- **Jugadores:** listado paginado y ordenable, con búsqueda por nombre y filtros por equipo, posición y estado de mercado. Se pueden crear, editar, liberar (pasan a agente libre) y eliminar.
- **Equipos:** listado con el número de jugadores y el valor total de cada equipo. Se pueden crear y eliminar.
- **Plantillas:** listado con la formación, el número de jugadores y el valor total. Al crear una plantilla se eligen sus jugadores con buscador y filtros. Se pueden crear y eliminar.

## Tecnologías

| Parte | Versión |
|---|---|
| Java | 23 |
| Spring Boot | 4.2.0 (Web MVC, Data JPA, Validation, Thymeleaf) |
| Hibernate | 7.4 |
| Base de datos | MariaDB 10.4 (XAMPP) o MySQL / MariaDB más nuevos |
| Lombok | `@Getter`, `@Setter` y `@NoArgsConstructor` (sin `@Data`) |
| Maven | Con el wrapper incluido (`mvnw`) |

## Puesta en marcha

### 1. Arrancar la base de datos

Con XAMPP, abre el panel de control y pulsa **Start** en **MySQL**. No hace falta arrancar Apache ni Tomcat.

### 2. Crear la base de datos

Desde phpMyAdmin (`http://localhost/phpmyadmin`, pestaña SQL) o desde la consola de MySQL:

```sql
CREATE DATABASE fc26 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Las tablas no hace falta crearlas: Hibernate las crea al arrancar (`ddl-auto=update`).

### 3. Configuración

La conexión se lee de variables de entorno. Si no existen, se usan los valores por defecto de XAMPP:

| Variable | Valor por defecto | Para qué sirve |
|---|---|---|
| `DB_URL` | `jdbc:mariadb://localhost:3306/fc26` | URL de la base de datos |
| `DB_USERNAME` | `root` | Usuario |
| `DB_PASSWORD` | *(vacía)* | Contraseña |
| `DB_DIALECT` | `org.hibernate.community.dialect.MariaDBLegacyDialect` | Dialecto de Hibernate (ver abajo) |

La contraseña nunca se escribe en `application.properties`.

### 4. Arrancar la aplicación

Desde IntelliJ, ejecuta `P2ProyectoLibreApplication`. O desde la terminal:

```bash
./mvnw spring-boot:run        # Linux / macOS
mvnw.cmd spring-boot:run      # Windows
```

Después abre **http://localhost:8080**, que lleva al listado de jugadores.

### Datos iniciales

En el primer arranque, `DatosInicialesRunner` carga datos de prueba:

- **7 equipos.** Real Madrid, FC Barcelona, PSG, Como 1907, Real Betis y Borussia Dortmund llevan los onces que jugaron la jornada 6 de la Champions 2026/27. El Sevilla FC no tiene jugadores, para poder probar un borrado correcto.
- **68 jugadores:** los 66 de esos onces y 2 agentes libres inventados.
- **3 plantillas**, una de ellas vacía.

Las medias, potenciales, valores y alturas son estimados, no son los datos oficiales del juego.

La carga solo se hace si la tabla de equipos está vacía (`count() == 0`), así que reiniciar la aplicación no duplica los datos.

## Rutas

| Método | Ruta | Qué hace |
|---|---|---|
| GET | `/` | Redirige a `/jugadores` |
| GET | `/jugadores` | Listado con búsqueda, filtros, orden y paginación (`?texto=&equipoId=&posicion=&estado=&page=&sort=`) |
| GET | `/jugadores/nuevo` | Formulario de alta |
| POST | `/jugadores` | Crear jugador |
| GET | `/jugadores/{id}/editar` | Formulario de edición |
| POST | `/jugadores/{id}/editar` | Guardar cambios |
| POST | `/jugadores/{id}/liberar` | Dejar al jugador sin equipo y como agente libre |
| POST | `/jugadores/{id}/eliminar` | Eliminar jugador |
| GET | `/equipos` | Listado con número de jugadores y valor total |
| GET | `/equipos/nuevo` | Formulario de alta |
| POST | `/equipos` | Crear equipo |
| POST | `/equipos/{id}/eliminar` | Eliminar equipo |
| GET | `/plantillas` | Listado con formación, número de jugadores y valor total |
| GET | `/plantillas/nueva` | Formulario de alta con selección de jugadores |
| POST | `/plantillas` | Crear plantilla |
| POST | `/plantillas/{id}/eliminar` | Eliminar plantilla |

Todas las acciones que cambian datos van por POST. Ningún enlace GET borra ni modifica nada.

## Modelo de datos

```
Equipo 1 ──── N Jugador N ──── M Plantilla
```

- **Equipo:** nombre (único), liga, país, estadio, fecha de fundación y formación.
- **Jugador:** nombre, edad, media, potencial, altura, selección, posición, valor y estado de mercado. Pertenece a un equipo, o a ninguno si es agente libre. Es una relación `@ManyToOne(fetch = LAZY)` que admite null.
- **Plantilla:** nombre, fecha de creación y formación. Tiene muchos jugadores y un jugador puede estar en muchas plantillas: `@ManyToMany` con la tabla intermedia `plantilla_jugador`. La relación la gestiona `Plantilla`.
- **Enums** guardados como texto (`@Enumerated(STRING)`), cada uno con su etiqueta en español:
  - `Posicion`: 14 posiciones;
  - `EstadoMercado`: agente libre, pertenece a un club y cedido;
  - `Formacion`: las 31 formaciones del juego.

## Estructura del código

```
com.example.p2proyectolibre
├── config        DatosInicialesRunner (datos de prueba)
├── controlador   Controladores MVC: solo llaman a servicios
├── dto           Formularios con validación y DTO de listado (records)
├── excepcion     RecursoNoEncontradoException y el @ControllerAdvice
├── modelo        Entidades JPA y enums
├── repositorio   Interfaces Spring Data JPA
└── servicio      Lógica y transacciones
```

## Decisiones técnicas

- **Capas separadas.** Los controladores nunca usan repositorios: siempre pasan por un servicio. Los servicios llevan `@Transactional(readOnly = true)` a nivel de clase, y `@Transactional` en los métodos que escriben.
- **`open-in-view=false`.** La sesión de Hibernate se cierra al salir del servicio. Por eso las vistas reciben DTOs o campos simples, y nunca recorren relaciones LAZY.
- **DTOs para los listados.** Se crean directamente en la consulta JPQL (`SELECT new ...Dto(...)`) con `LEFT JOIN`. Así cada listado es una sola consulta y no hay problema N+1. Se puede comprobar en la consola con `show-sql=true`.
- **Totales calculados, no guardados.** El valor total y el número de jugadores de equipos y plantillas se calculan con `SUM` y `COUNT` en la consulta. No hay ninguna columna que se pueda quedar desactualizada.
- **Paginación y filtros** con `Pageable` y `@PageableDefault`: 10 por página, ordenado por media de mayor a menor. Los filtros son opcionales con `(:param IS NULL OR ...)`, y el listado lleva su propia `countQuery`. Los filtros y el orden se mantienen al cambiar de página y al liberar un jugador.
- **Validación** con Jakarta Validation en los formularios DTO, más dos reglas con `@AssertTrue`:
  - el potencial no puede ser menor que la media;
  - un agente libre no puede tener equipo, y un jugador sin equipo tiene que ser agente libre.

  El nombre de equipo repetido se comprueba en el controlador con `rejectValue`, para que el error salga junto al campo.
- **POST/Redirect/GET.** Después de crear, editar o borrar se redirige con un parámetro (`?creado=true`) que muestra el mensaje de éxito. Así, al recargar la página no se reenvía el formulario.
- **Errores centralizados** en `ManejadorGlobalExcepciones` (`@ControllerAdvice`):
  - `RecursoNoEncontradoException` muestra `error/404` con estado **404**;
  - `DataIntegrityViolationException` muestra `error/integridad` con estado **409**. Pasa, por ejemplo, al borrar un equipo que tiene jugadores.

  Las páginas de error no llevan menú, para que se distingan de las secciones normales.
- **Seguridad en las vistas.** Solo se usa `th:text`, que escapa el contenido; nunca `th:utext`.
- **Filtros del formulario de plantilla en el navegador.** No se puede meter un formulario dentro de otro, así que el buscador y los filtros de jugadores filtran la lista con JavaScript. Los jugadores marcados se conservan aunque queden ocultos.
- **Dialecto de MariaDB antiguo.** XAMPP trae MariaDB 10.4 y Hibernate 7 pide como mínimo la 10.6. Con el dialecto normal, las claves foráneas fallan al crearse (`ALTER TABLE IF EXISTS`). Por eso se usa `MariaDBLegacyDialect`, de la dependencia `hibernate-community-dialects`. Con MariaDB 10.6 o más nuevo se puede usar el normal: `DB_DIALECT=org.hibernate.dialect.MariaDBDialect`.
- **Diseño** basado en la guía de estilo de Once Ideal:
  - tema oscuro con acento lima;
  - tipografías Lexend e Inter;
  - la media de cada jugador sale con el color de su carta: bronce por debajo de 65, plata de 65 a 74 y oro desde 75.

  El listado de jugadores es más ancho que el resto para que la tabla quepa sin desplazamiento horizontal.

## Casos de prueba

| Caso | Resultado esperado |
|---|---|
| Crear un jugador, un equipo o una plantilla con datos correctos | Vuelve al listado con el mensaje de éxito |
| Enviar un formulario vacío o con datos fuera de rango | Vuelve al formulario con los errores en cada campo y lo escrito conservado |
| Jugador con potencial menor que la media | Error de la regla del potencial |
| Agente libre con equipo, o jugador sin equipo que no es agente libre | Error de coherencia del estado de mercado |
| Equipo con un nombre que ya existe | Error junto al campo nombre |
| Borrar el Real Madrid (tiene jugadores) | Página de error **409** |
| Borrar el Sevilla FC (sin jugadores) | Se borra y sale el mensaje de éxito |
| Entrar en `/jugadores/9999/editar` | Página de error **404** |
| Liberar un jugador con filtros aplicados | Pasa a agente libre y se mantienen la página, el orden y los filtros |
| Buscar, filtrar y ordenar jugadores | Una consulta con `LEFT JOIN` más la de `COUNT` (sin N+1) |
| Reiniciar la aplicación | No se duplican los datos iniciales |
