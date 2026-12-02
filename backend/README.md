# Huerto Hogar API

Backend REST para Huerto Hogar: Spring Boot 3, Java 21, Maven, MySQL, Spring Data JPA, Spring Security, JWT y SpringDoc.
La API está versionada bajo `/v1`; la configuración de base de datos, CORS y JWT se obtiene del entorno.

## Requisitos

- JDK 21 o superior
- Maven 3.9+
- MySQL 8+ (la base `huerto_hogar` se crea si el usuario de MySQL tiene permiso)

## Configuración y ejecución

En PowerShell, desde `backend`, configura variables antes de iniciar. No se guardan secretos ni credenciales en el repositorio:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/huerto_hogar?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "tu-clave-local"
$env:FRONTEND_ORIGIN = "http://localhost:5173"
$env:JWT_SECRET = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
$env:SEED_ADMIN_EMAIL = "admin@huertohogar.local"
$env:SEED_ADMIN_PASSWORD = "cambia-esta-clave-por-una-segura"
mvn spring-boot:run
```

`SEED_ADMIN_EMAIL` y `SEED_ADMIN_PASSWORD` son opcionales, pero se deben configurar juntos. Si están presentes, el primer arranque crea esa cuenta administradora con contraseña BCrypt. No se crea una cuenta con contraseña predeterminada. Se puede registrar una cuenta cliente sin autenticación mediante `POST /v1/auth/register`; las cuentas vendedor y administrador solo las crea un administrador.

La aplicación inicia en `http://localhost:8080`. `SERVER_PORT`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `FRONTEND_ORIGIN`, `JWT_SECRET` y `JWT_EXPIRATION_MS` son configurables por entorno. `JWT_SECRET` debe ser Base64 y decodificar al menos 32 bytes. `spring.jpa.hibernate.ddl-auto=update` crea/actualiza el esquema; el inicializador agrega, de forma idempotente, las cuatro categorías y el catálogo de demostración.

Para validar cambios:

```powershell
mvn test
mvn package
```

## Swagger y health check

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`
- Health: `http://localhost:8080/v1/health`

Usa **Authorize** en Swagger con el valor `Bearer <accessToken>` obtenido de `POST /v1/auth/login`. El token firmado contiene el correo, rol y expiración; el servidor consulta el estado y rol actuales de la cuenta en cada solicitud. La duración predeterminada es una hora.

## Autenticación y roles

Los roles aceptados en JSON son `administrador`, `vendedor` y `cliente` (también se aceptan sus nombres en mayúsculas).

- **Administrador:** CRUD de productos y categorías; consulta y gestión de usuarios; consulta de todas las boletas.
- **Vendedor:** lectura de productos y boletas.
- **Cliente:** navegación pública del catálogo; creación de compras y consulta exclusiva de sus boletas.
- **Invitado:** lectura del catálogo y categorías, login y registro de cliente.

JWT se envía en `Authorization: Bearer <token>`. El acceso protegido sin token produce `401`; el rol insuficiente produce `403`. Los precios y stock de las compras se recalculan/validan en una transacción del backend; el stock solo se descuenta si la boleta completa se confirma.

## Endpoints

| Método | Ruta | Acceso |
|---|---|---|
| GET | `/v1/health` | Público |
| POST | `/v1/auth/login` | Público |
| POST | `/v1/auth/register` | Público; registra cliente |
| GET | `/v1/auth/me` | Autenticado |
| GET | `/v1/products`, `/v1/products/{id}` | Público |
| POST, PUT, DELETE | `/v1/products[/{id}]` | Administrador |
| GET | `/v1/categories`, `/v1/categories/{id}` | Público |
| POST, PUT, DELETE | `/v1/categories[/{id}]` | Administrador |
| GET | `/v1/users`, `/v1/users/{id}` | Administrador |
| POST, PUT | `/v1/users[/{id}]` | Administrador |
| PATCH | `/v1/users/{id}/estado` | Administrador |
| GET | `/v1/orders`, `/v1/orders/{id}`, `/v1/orders/{id}/details` | Autenticado; cliente solo propios |
| POST | `/v1/orders` | Cliente |

Las peticiones y respuestas están documentadas en Swagger. Las respuestas de usuario nunca incluyen hashes de contraseñas. Las boletas conservan la relación al usuario, las líneas a su producto y una instantánea del nombre/precio; no se puede borrar una categoría con productos ni un producto incluido en boletas.
