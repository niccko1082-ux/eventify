# Eventify

Aplicación web para gestionar eventos y los recintos donde se celebran. Ofrece una API REST documentada con Swagger y un panel de administración sencillo con Thymeleaf.

## Funcionalidades

- Alta, consulta, edición y borrado de eventos y recintos (*sites*).
- Búsqueda de eventos por ciudad, categoría, capacidad mínima y rango de fechas, combinables entre sí.
- Resultados paginados.
- Borrado lógico: los registros eliminados se marcan con `is_active = false` y dejan de aparecer en las consultas.
- Esquema y datos de ejemplo gestionados con Flyway (5 recintos, 5 categorías y 200 eventos).

## Tecnologías

Java 21 · Spring Boot 3.4.3 (Web, Data JPA, Validation, Thymeleaf) · Hibernate · H2 en memoria · Flyway · springdoc-openapi · Lombok · Maven

## Puesta en marcha

Solo necesitas JDK 21. Maven se descarga con el wrapper incluido.

```bash
git clone https://github.com/niccko1082-ux/eventify.git
cd eventify
./mvnw spring-boot:run
```

En Windows usa `mvnw.cmd spring-boot:run`.

| Recurso | URL |
|---|---|
| Catálogo de eventos | http://localhost:8080/admin/events |
| Formulario de registro | http://localhost:8080/admin/events/new |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Especificación OpenAPI | http://localhost:8080/v3/api-docs |
| Consola H2 | http://localhost:8080/h2-console |

Para entrar en la consola H2 usa la URL JDBC `jdbc:h2:mem:eventifydb`, el usuario `sa` y la contraseña vacía.

> La base de datos vive en memoria: al detener la aplicación se pierden los cambios y al arrancar se vuelven a cargar los datos de ejemplo.

## API REST

### Eventos: `/api/events`

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/events` | Lista eventos, con filtros y paginación |
| `GET` | `/api/events/{id}` | Detalle de un evento, con su recinto y categorías |
| `POST` | `/api/events` | Crea un evento |
| `PUT` | `/api/events/{id}` | Actualiza el nombre del evento |
| `DELETE` | `/api/events/{id}` | Borrado lógico |

Parámetros de `GET /api/events`, todos opcionales:

| Parámetro | Descripción |
|---|---|
| `city` | Ciudad exacta del recinto |
| `categoryId` | ID de la categoría |
| `minCapacity` | Capacidad mínima del recinto |
| `startDate`, `endDate` | Rango de fechas, en formato `YYYY-MM-DD` |
| `page`, `size` | Página (desde 0) y tamaño (10 por defecto) |

Los resultados se ordenan por fecha, de la más lejana a la más próxima.

```bash
# Conciertos en Cancún en recintos de 1000 personas o más
curl "http://localhost:8080/api/events?city=Cancun&categoryId=1&minCapacity=1000"

# Crear un evento
curl -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" \
  -d '{"eventName": "Festival de Jazz", "eventDate": "2027-03-15", "siteId": 1, "categoryIds": [1, 5]}'
```

El recinto y las categorías deben existir previamente. Todos los campos son obligatorios y hace falta al menos una categoría válida.

### Recintos: `/api/sites`

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/sites` | Lista recintos, con paginación |
| `GET` | `/api/sites/{id}` | Detalle de un recinto |
| `POST` | `/api/sites` | Crea un recinto |
| `PUT` | `/api/sites/{id}` | Actualiza nombre, dirección y ciudad |
| `DELETE` | `/api/sites/{id}` | Borrado lógico |

```bash
curl -X POST http://localhost:8080/api/sites \
  -H "Content-Type: application/json" \
  -d '{"siteName": "Sala Central", "address": "Calle 1", "city": "Bogota", "capacity": 300}'
```

La API responde `400` si los datos no son válidos y `404` si el recurso no existe.

## Modelo de datos

```mermaid
erDiagram
    SITE ||--o{ EVENTS : "acoge"
    EVENTS ||--o{ EVENT_CATEGORY : ""
    CATEGORY ||--o{ EVENT_CATEGORY : ""

    SITE {
        bigint id PK
        varchar site_name
        varchar address
        varchar city
        int capacity
        boolean is_active
    }
    EVENTS {
        bigint id PK
        varchar name
        date event_date
        bigint site_id FK
        boolean is_active
    }
    CATEGORY {
        bigint id PK
        varchar category
        varchar description
        boolean is_active
    }
    EVENT_CATEGORY {
        bigint event_id PK, FK
        bigint category_id PK, FK
    }
```

Hibernate solo valida el esquema (`ddl-auto=validate`). Cualquier cambio en las tablas requiere una nueva migración `V<n>__Descripcion.sql` en `src/main/resources/db/migration`.

## Estructura del proyecto

```text
src/main/java/org/eventify/
├── controller/      Controladores REST y del panel web
├── Service/         Lógica de negocio
├── Repository/      Acceso a datos con Spring Data JPA
├── models/          Entidades: Event, Site, Category
├── dto/             Objetos de entrada y salida
└── configuration/   Configuración de Spring
src/main/resources/
├── db/migration/    Migraciones de Flyway
└── templates/       Vistas Thymeleaf
```

## Tests y empaquetado

```bash
./mvnw test                          # ejecutar los tests
./mvnw clean package -DskipTests     # generar el JAR
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

## Limitaciones conocidas

- Parte de los tests está desactualizada y falla: 7 de 9. Por eso el empaquetado usa `-DskipTests`.
- En el catálogo web, buscar con el campo Ciudad vacío no devuelve resultados. La API no se ve afectada si se omite `city`.
- El panel y la API no tienen autenticación, y la consola H2 está habilitada. La configuración actual es solo para desarrollo.
