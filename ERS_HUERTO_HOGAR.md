# ERS - Huerto Hogar

## Objetivo

Definir los requerimientos de la tienda integrada con backend Spring Boot, React,
base de datos relacional, JWT y restricciones por rol.

## Actores

| Actor | Responsabilidad |
|---|---|
| Administrador | Gestión completa |
| Vendedor | Consulta de productos y órdenes |
| Cliente | Compra y consulta de tienda |

## Requerimientos funcionales

| ID | Requerimiento | Actor |
|---|---|---|
| RF-01 | Registrar y autenticar usuarios | Cliente |
| RF-02 | Mantener sesión tras recargar | Todos |
| RF-03 | Consultar catálogo y categorías | Invitado, Cliente |
| RF-04 | Gestionar productos | Administrador |
| RF-05 | Gestionar categorías | Administrador |
| RF-06 | Gestionar usuarios | Administrador |
| RF-07 | Consultar productos y detalle | Vendedor |
| RF-08 | Consultar órdenes y detalle | Administrador, Vendedor |
| RF-09 | Crear una compra con validación de stock | Cliente |
| RF-10 | Registrar boleta y detalles | Cliente |

## Requerimientos no funcionales

- Backend desarrollado en Spring Boot.
- Persistencia mediante JPA y base relacional.
- API REST versionada.
- Documentación OpenAPI/Swagger.
- Autenticación JWT y autorización por rol.
- Protección de rutas en frontend y backend.
- Manejo consistente de errores HTTP.
- Configuración mediante variables de entorno.

## Restricciones

- El frontend no es la única barrera de seguridad.
- Las contraseñas no deben almacenarse en texto plano.
- El stock y el total deben validarse en el backend.
- Un vendedor no puede administrar usuarios ni editar productos.
- Un cliente no puede entrar al panel administrativo.

## Criterios de aceptación

- El backend inicia y conecta con la base.
- CRUD disponible según rol.
- Swagger documenta los endpoints reales.
- JWT permite y rechaza solicitudes según permisos.
- React mantiene la sesión y restringe rutas.
- La compra persiste en base de datos.
