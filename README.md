# ArteMuro · Sistema de Gestión de Decoración Mural

Aplicación de escritorio en **Java 21 + JavaFX + Maven + JDBC (MySQL)** para gestionar solicitudes de decoración mural de tipo **Pintura** y **Vinilo**.

## Reglas de negocio principales
- Máximo 5 solicitudes por cliente considerando todos los estados (`Pendiente`, `En proceso`, `Finalizada`).
- Visualización permanente de la cantidad total de solicitudes y la suma total de sus valores calculados.

## Estructura del proyecto
- `src/main/java/cl/artemuro/model`: Entidades (`Cliente`, `OrdenDecoracion`, `Pintura`, `Vinilo`), enumeraciones, interfaz `Resumible` y excepciones de negocio/persistencia.
- `src/main/java/cl/artemuro/dao`: `DatabaseConnection`, interfaces DAO (`ClienteDAO`, `OrdenDecoracionDAO`) e implementaciones JDBC (`ClienteDAOImpl`, `OrdenDecoracionDAOImpl`).
- `src/main/java/cl/artemuro/repository`: `ArteMuroRepository` (centraliza validaciones, reglas de negocio, búsquedas y colecciones observables).
- `src/main/java/cl/artemuro/controller`: Controladores MVC (`MainController`, `OrdenFormController`).
- `src/main/resources/fxml`: Vistas FXML (`main_view.fxml`, `orden_form.fxml`).
- `src/main/resources/css`: Hoja de estilos `styles.css`.
- `database/artemuro_schema_and_data.sql`: Script de creación de esquema normalizado y datos iniciales de prueba.
- `docs/MER_ArteMuro.md`: Modelo Entidad-Relación normalizado.

## Configuración de base de datos (MySQL)
1. Ejecutar el script [artemuro_schema_and_data.sql](database/artemuro_schema_and_data.sql) en su servidor MySQL.
2. Ajustar credenciales si es necesario en `src/main/resources/db.properties` (o mediante variables de entorno `ARTEMURO_DB_URL`, `ARTEMURO_DB_USER`, `ARTEMURO_DB_PASSWORD`).

## Ejecución y pruebas
```bash
mvn test
mvn javafx:run
```
