# 🎬 EjemploSpring — API de Películas

Taller de **Spring Boot + MySQL**: la aplicación lee/escribe datos desde un volumen de MySQL, los procesa con Spring Data JPA y los expone en un endpoint REST (`/peliculas`), consumido tanto por un cliente HTTP como por una interfaz web incluida en el propio proyecto.

## 📦 Tecnologías

- Java 17
- Spring Boot 3.5.4 (Web + Data JPA)
- MySQL 9.7 (en contenedor Docker)
- Maven
- HTML/CSS/JS vanilla (UI servida como recurso estático)

## 📁 Estructura del proyecto

```
EjemploSpring/
├── src/main/java/epn/esfot/
│   ├── DemoApplication.java       # Clase principal
│   ├── Pelicula.java              # Entidad JPA
│   ├── PeliculaRepository.java    # Repositorio (JpaRepository)
│   ├── PeliculaService.java       # Lógica de negocio
│   └── PeliculaController.java    # Controlador REST (/peliculas)
├── src/main/resources/
│   ├── application.properties     # Configuración de conexión a MySQL
│   └── static/index.html          # UI que consume la API
├── Dockerfile                     # Imagen de la app (opcional)
├── docker-compose.yml             # Definición de servicio MySQL
└── pom.xml
```

## ✅ Requisitos previos

- JDK 17+
- Maven (o el wrapper del IDE)
- Docker Desktop

## 🐳 Levantar la base de datos

El contenedor de MySQL debe llamarse `mysql-peliculas`, tener el puerto **publicado al host** y usar un volumen nombrado para persistencia:

```powershell
docker run -d `
  --name mysql-peliculas `
  -e MYSQL_ROOT_PASSWORD=root `
  -e MYSQL_DATABASE=peliculas `
  -p 3306:3306 `
  -v volumenBDD:/var/lib/mysql `
  mysql:9.7
```

Verifica que quedó publicado correctamente:

```powershell
docker ps --filter "name=mysql-peliculas"
```

Debe mostrar `0.0.0.0:3306->3306/tcp` en la columna `PORTS`.

## ⚙️ Configuración de la aplicación

`src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/peliculas?useSSL=false&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=root

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

> `ddl-auto=update` crea/actualiza la tabla `peliculas` automáticamente al arrancar la app, en base a la entidad `Pelicula`.

## ▶️ Ejecutar la aplicación

Desde el IDE, corre `DemoApplication` (configuración de tipo **Application**, no la de Docker/Dockerfile). También puedes usar:

```bash
mvn spring-boot:run
```

La app queda disponible en `http://localhost:8080`.

## 🧪 Cargar datos de prueba

```powershell
docker exec -it mysql-peliculas mysql -uroot -proot peliculas -e "INSERT INTO peliculas (titulo, genero, anio, calificacion) VALUES ('Inception','Ciencia Ficción',2010,8.8),('El Padrino','Drama',1972,9.2),('Coco','Animación',2017,8.4);"
```

Verificar:

```powershell
docker exec -it mysql-peliculas mysql -uroot -proot peliculas -e "SELECT * FROM peliculas;"
```

## 🌐 Endpoints

| Método | Ruta          | Descripción                          |
|--------|---------------|---------------------------------------|
| GET    | `/peliculas`  | Devuelve todas las películas en JSON |
| GET    | `/`           | Interfaz web (cartelera) que consume `/peliculas` |

Ejemplo de respuesta de `/peliculas`:

```json
[
  { "id": 1, "titulo": "Inception", "genero": "Ciencia Ficción", "anio": 2010, "calificacion": 8.8 },
  { "id": 2, "titulo": "El Padrino", "genero": "Drama", "anio": 1972, "calificacion": 9.2 },
  { "id": 3, "titulo": "Coco", "genero": "Animación", "anio": 2017, "calificacion": 8.4 }
]
```

## 🖥️ Interfaz web

<img width="1917" height="817" alt="image" src="https://github.com/user-attachments/assets/fbc2dd52-f759-4bc1-b948-72bc8975e17b" />


## 🛠️ Solución de problemas comunes

| Problema | Causa probable | Solución |
|---|---|---|
| `Access denied for user 'root'@'localhost'` | El volumen ya tenía datos de una inicialización previa; `MYSQL_ROOT_PASSWORD` fue ignorado | Eliminar contenedor y volumen, y recrear desde cero |
| La app no conecta a `localhost:3306` | El puerto del contenedor no está publicado al host | Recrear el contenedor con `-p 3306:3306` |
| `Unknown database 'peliculas'` | La base de datos no fue creada | `docker exec -it mysql-peliculas mysql -uroot -proot -e "CREATE DATABASE IF NOT EXISTS peliculas;"` |
| Datos duplicados en la tabla | El `INSERT` se ejecutó más de una vez | `DELETE FROM peliculas;` y volver a insertar una sola vez |
| `/` sigue mostrando JSON | Confusión de rutas o app no reiniciada tras agregar `index.html` | `/peliculas` siempre es JSON; la UI vive en `/`. Reiniciar la app tras guardar el archivo estático |

## 👤 Autor

Dilan Obando
Jhosselin Naula
