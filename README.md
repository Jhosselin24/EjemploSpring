# 🎬 EjemploSpring — Catálogo de Películas

API REST simple para gestionar un catálogo de películas (CRUD), construida con **Spring Boot 3**, **Spring Data JPA** y **MySQL**.

---

## 📑 Tabla de contenidos

- [Tecnologías](#-tecnologías)
- [Estructura del proyecto](#-estructura-del-proyecto)
- [Requisitos previos](#-requisitos-previos)
- [Configuración](#-configuración)
- [Levantar la base de datos con Docker](#-levantar-la-base-de-datos-con-docker)
- [Ejecutar la aplicación](#-ejecutar-la-aplicación)
- [Modelo de datos](#-modelo-de-datos)
- [Endpoints de la API](#-endpoints-de-la-api)
- [Ejemplos con curl](#-ejemplos-con-curl)
- [Frontend](#-frontend)
- [Construir y ejecutar con Docker](#-construir-y-ejecutar-con-docker)
- [Problemas conocidos](#-problemas-conocidos)

---

## 🛠 Tecnologías

| Componente        | Detalle                          |
|--------------------|-----------------------------------|
| Lenguaje           | Java 17                           |
| Framework          | Spring Boot 3.5.4                 |
| Persistencia       | Spring Data JPA (Hibernate)       |
| Base de datos      | MySQL 8.4                         |
| Build              | Maven                             |
| Frontend           | HTML + CSS + JavaScript           |
| Contenedores       | Docker / Docker Compose           |

---

## 📂 Estructura del proyecto

```
EjemploSpring/
├── src/
│   ├── main/
│   │   ├── java/epn/esfot/
│   │   │   ├── DemoApplication.java       # Clase principal (arranque de Spring Boot)
│   │   │   ├── Pelicula.java              # Entidad JPA
│   │   │   ├── PeliculaRepository.java    # Repositorio JPA (CRUD sobre la BD)
│   │   │   ├── PeliculaService.java       # Lógica de negocio
│   │   │   └── PeliculaController.java    # Controlador REST (endpoints /peliculas)
│   │   └── resources/
│   │       ├── application.properties     # Configuración de conexión a MySQL
│   │       └── static/index.html          # Frontend (catálogo + formulario CRUD)
├── Dockerfile                             # Imagen de la aplicación
├── docker-compose.yml                     # Levanta el contenedor de MySQL
├── pom.xml                                # Dependencias y build de Maven
└──
```

---

## ✅ Requisitos previos

- **JDK 17** o superior instalado (`java -version`)
- **Maven** (o usar el wrapper `./mvnw` si está incluido en tu IDE)
- **Docker** y **Docker Compose** (para levantar MySQL fácilmente), o una instancia de **MySQL 8.x** propia
- Un IDE como IntelliJ IDEA (el proyecto trae configuración `.idea`) o cualquier editor de tu preferencia

---

## ⚙️ Configuración

La conexión a la base de datos se define en `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/peliculas?useSSL=false&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=root

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

- `ddl-auto=update`: Hibernate crea/actualiza automáticamente la tabla `peliculas` según la entidad `Pelicula`, no necesitas escribir el script SQL a mano.
- `show-sql=true`: imprime en consola las sentencias SQL ejecutadas (útil para depurar).

> ⚠️ Ver la sección [Problemas conocidos](#-problemas-conocidos): el nombre de la base de datos en `docker-compose.yml` no coincide con el de `application.properties`.

---

## 🐳 Levantar la base de datos con Docker

El proyecto incluye un `docker-compose.yml` que levanta MySQL 8.4 en un contenedor:

```bash
docker compose up -d
```

Esto crea:
- Un contenedor `mysql` escuchando en el puerto `3306`
- Usuario `root` con contraseña `root`
- Un volumen persistente `mysql_data`

Antes de correr la app, **crea la base de datos `peliculas`** (ver nota en Problemas conocidos), por ejemplo:

```bash
docker exec -it mysql mysql -uroot -proot -e "CREATE DATABASE IF NOT EXISTS peliculas;"
```

Para detener y eliminar el contenedor:

```bash
docker compose down
```

---

## ▶️ Ejecutar la aplicación

Con Maven instalado:

```bash
mvn spring-boot:run
```

O compilando el `.jar` y ejecutándolo directamente:

```bash
mvn clean package
java -jar target/EjemploSpring-1.0-SNAPSHOT.jar
```

También puedes correr `DemoApplication.java` directamente desde tu IDE.

La aplicación queda disponible en:

```
http://localhost:8080
```

<img width="1896" height="693" alt="image" src="https://github.com/user-attachments/assets/246d3c23-ccf3-4a32-93e4-db96d3093aae" />

<img width="1897" height="742" alt="image" src="https://github.com/user-attachments/assets/ad318a3d-0230-4f93-b086-bdf535b36f20" />


- **Frontend (catálogo visual):** `http://localhost:8080/`
- **API REST:** `http://localhost:8080/peliculas`

---

## 🗃 Modelo de datos

Entidad `Pelicula` (tabla `peliculas`):

| Campo          | Tipo     | Descripción                          |
|----------------|----------|----------------------------------------|
| `id`           | Integer  | Identificador autogenerado (PK)        |
| `titulo`       | String   | Título de la película                  |
| `genero`       | String   | Género (drama, acción, comedia, etc.)  |
| `anio`         | Integer  | Año de estreno                         |
| `calificacion` | Double   | Calificación (0–10)                    |
| `imagenUrl`    | String   | URL del póster de la película          |

---

## 🔌 Endpoints de la API

Base URL: `/peliculas`

| Método   | Ruta               | Descripción                          | Body (JSON)                | Respuesta                    |
|----------|---------------------|----------------------------------------|------------------------------|-------------------------------|
| `GET`    | `/peliculas`        | Lista todas las películas              | —                             | `200 OK` + array de películas |
| `GET`    | `/peliculas/{id}`   | Obtiene una película por id            | —                             | `200 OK` / `404 Not Found`    |
| `POST`   | `/peliculas`        | Crea una nueva película                | Objeto `Pelicula` (sin `id`) | `201 Created` + película creada |
| `PUT`    | `/peliculas/{id}`   | Actualiza una película existente       | Objeto `Pelicula`            | `200 OK` / `404 Not Found`    |
| `DELETE` | `/peliculas/{id}`   | Elimina una película                   | —                             | `204 No Content` / `404 Not Found` |

### Ejemplo de body (POST / PUT)

```json
{
  "titulo": "Inception",
  "genero": "Ciencia ficción",
  "anio": 2010,
  "calificacion": 8.8,
  "imagenUrl": "https://ejemplo.com/posters/inception.jpg"
}
```

---

## 💻 Ejemplos con curl

**Listar todas:**
```bash
curl http://localhost:8080/peliculas
```

**Obtener una por id:**
```bash
curl http://localhost:8080/peliculas/1
```

**Crear una nueva:**
```bash
curl -X POST http://localhost:8080/peliculas \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Interstellar","genero":"Ciencia ficción","anio":2014,"calificacion":8.6,"imagenUrl":"https://ejemplo.com/posters/interstellar.jpg"}'
```

**Actualizar (id=1):**
```bash
curl -X PUT http://localhost:8080/peliculas/1 \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Interstellar (Edición especial)","genero":"Ciencia ficción","anio":2014,"calificacion":9.0,"imagenUrl":"https://ejemplo.com/posters/interstellar.jpg"}'
```

**Eliminar (id=1):**
```bash
curl -X DELETE http://localhost:8080/peliculas/1
```

---

## 🐋 Construir y ejecutar con Docker

1. Empaqueta el `.jar`:
   ```bash
   mvn clean package
   ```
2. Construye la imagen:
   ```bash
   docker build -t ejemplo-spring .
   ```
3. Levanta MySQL (si no lo tienes corriendo ya):
   ```bash
   docker compose up -d
   ```
4. Corre el contenedor de la app conectándolo a la red de MySQL:
   ```bash
   docker run --rm -p 8080:8080 \
     --network ejemplospring_default \
     -e SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/peliculas?useSSL=false&allowPublicKeyRetrieval=true \
     ejemplo-spring
   ```

> El nombre de la red (`ejemplospring_default`) depende del nombre de la carpeta del proyecto; verifícalo con `docker network ls`.

---

## ⚠️ Problemas conocidos

- **Nombre de base de datos inconsistente:** `docker-compose.yml` crea la base `tienda`, pero `application.properties` se conecta a `peliculas`. Antes de levantar la app, crea manualmente la base `peliculas` (ver comando en la sección de Docker) o iguala ambos nombres.
- **Dockerfile:** el comentario dice "JDK 25" pero la imagen usada es `eclipse-temurin:21-jdk`. Java 17 (usado por el proyecto) es totalmente compatible con esta imagen; el comentario es solo un detalle a corregir si quieres mantenerlo preciso.
- **Credenciales en texto plano:** `application.properties` trae usuario/contraseña de MySQL hardcodeados (`root`/`root`), pensado solo para entorno de desarrollo local. Para producción, usa variables de entorno o un gestor de secretos.

---

## 📄 Autores
Dilan Obando - Jhosselin Naula
