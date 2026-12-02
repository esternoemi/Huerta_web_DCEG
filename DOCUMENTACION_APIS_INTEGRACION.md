# Documentación de APIs e integración - Huerto Hogar

## Información general

- Frontend: React 19 y Vite.
- Backend: Spring Boot.
- Persistencia: JPA con base relacional.
- Seguridad: Spring Security y JWT.
- URL base local: `http://localhost:8080`.
- Swagger: `http://localhost:8080/swagger-ui/index.html`.

La URL Swagger real debe confirmarse al implementar el backend.

## Flujo de integración

```text
React -> apiClient.js -> HTTP REST -> Controller -> Service -> JPA -> Base de datos
Base de datos -> JPA -> DTO -> Controller -> React
```

## Contrato de endpoints preparado

| Método | Ruta | Autenticación | Rol |
|---|---|---|---|
| POST | `/v1/auth/login` | No | Público |
| POST | `/v1/auth/register` | No | Público |
| GET | `/v1/auth/me` | Sí | Usuario autenticado |
| GET | `/v1/products` | Configurable | Catálogo |
| POST, PUT, DELETE | `/v1/products/**` | Sí | Administrador |
| GET | `/v1/categories` | Configurable | Catálogo |
| POST, PUT, DELETE | `/v1/categories/**` | Sí | Administrador |
| GET, POST, PUT | `/v1/users/**` | Sí | Administrador |
| GET, POST | `/v1/orders/**` | Sí | Administrador, Vendedor, Cliente propio |

## Respuestas esperadas

| Estado | Significado |
|---|---|
| 200 | Operación exitosa |
| 201 | Recurso creado |
| 400 | Datos inválidos |
| 401 | Token ausente, vencido o inválido |
| 403 | Usuario sin permisos |
| 404 | Recurso no encontrado |
| 500 | Error interno |

## Evidencias pendientes

Capturar:

1. Swagger con los endpoints reales.
2. Login exitoso y token recibido.
3. CRUD administrativo en el frontend.
4. Lista y detalle para vendedor.
5. Compra exitosa para cliente.
6. Error 400 por datos inválidos.
7. Error 401 por token ausente o vencido.
8. Error 403 por rol no autorizado.
9. Error 404 por recurso inexistente.

Debajo de cada captura, registrar acción realizada, ruta, rol, estado HTTP y resultado.
