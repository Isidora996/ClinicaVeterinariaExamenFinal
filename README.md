# Clínica veterinaria

Proyecto de POO hecho en JavaFX con el patrón MVC y conexión a una base de datos Oracle.

## De qué se trata

La aplicación es para una clínica veterinaria que necesita llevar las fichas de las mascotas que atiende. Antes esto se anotaba a mano o en planillas, y era difícil encontrar una ficha, corregirla o borrarla.

Con el sistema se pueden registrar perros, gatos y conejos, cada uno con sus datos propios (por ejemplo el tamaño del perro, el pelaje del gato o la raza y el largo de orejas del conejo). Las fichas se ven en una tabla donde se pueden editar, eliminar, filtrar y buscar por ID. La app también calcula la edad y la etapa de vida de cada mascota.

El código está separado en model, view (FXML y CSS), controller, repository y dao. El controller recibe lo que hace el usuario y llama al repository, que usa el dao para hacer las consultas a Oracle.

## Qué se necesita

- Java 21 (sirve desde Java 17)
- IntelliJ IDEA
- Docker Desktop, para levantar Oracle sin instalarlo

Maven no hace falta instalarlo porque el proyecto trae el wrapper, y las dependencias (JavaFX, el driver de Oracle, etc.) se descargan solas al abrir el proyecto.

## Cómo levantar la base de datos

En la carpeta del proyecto ejecutar:

```
docker compose up -d
```

La primera vez demora unos minutos porque descarga la imagen. Con `docker ps` se puede ver si el contenedor `oracle-free` ya aparece como healthy.

Después hay que crear la tabla con el archivo `db/script.sql`. Ese script borra la tabla `mascotas` si existe, la crea de nuevo y le agrega algunas mascotas de ejemplo. Se puede correr desde un cliente como SQL Developer o DBeaver, o desde la terminal:

```
docker exec -i oracle-free sqlplus -s system/TuPassword123@//localhost:1521/FREEPDB1 < db/script.sql
```

En PowerShell sería:

```
Get-Content db/script.sql | docker exec -i oracle-free sqlplus -s system/TuPassword123@//localhost:1521/FREEPDB1
```

Si ya tenían la tabla de antes (sin conejos) igual hay que correr el script de nuevo, porque se agregaron columnas.

## Configuración de la conexión

Los datos de conexión están en `src/main/java/com/duoc/veterinaria/database/ConexionDB.java`:

```java
private static final String URL = "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
private static final String USER = "system";
private static final String PASS = "TuPassword123";
```

Son los mismos que usa el `docker-compose.yml`, así que si no se cambia nada debería conectar directo. Si cambian la contraseña o el puerto en Docker, hay que cambiarlo aquí también. Para probar solo la conexión se puede ejecutar el main de `ConexionDB`, que imprime "éxito al conectar".

## Cómo ejecutar

1. Abrir la carpeta del proyecto en IntelliJ y esperar a que cargue Maven.
2. Revisar que el SDK del proyecto sea Java 21 (o 17 o más).
3. Ejecutar `MascotasApplication`. Si da error de que faltan componentes de JavaFX, ejecutar `Launcher` en su lugar.

También se puede correr desde la terminal con `./mvnw clean javafx:run` (en Windows `mvnw.cmd clean javafx:run`).

Si al abrir la app sale el mensaje de que no se pudo cargar la tabla, lo más probable es que Oracle no esté levantado o que los datos de `ConexionDB` no coincidan.
