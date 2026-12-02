# Huerto Hogar - Frontend React

Aplicación React de la tienda Huerto Hogar. Incluye catálogo público, carrito, checkout,
registro, administración y panel de vendedor.

## Requisitos

- Node.js 20 o superior.
- Backend Spring Boot iniciado si se activa el modo API.
- npm.

## Instalación

```bash
npm install
npm run dev
```

La aplicación abre normalmente en `http://localhost:5173`.

## Conectar el backend

Copia `.env.example` como `.env` y configura la URL real:

```env
VITE_API_URL=http://localhost:8080
```

Sin `VITE_API_URL`, el frontend conserva el modo de demostración local.
No debe usarse el modo local como autenticación real.

## Integración HTTP

Las solicitudes están centralizadas en `src/services/apiClient.js`.

- Envía `Authorization: Bearer <token>` cuando existe una sesión JWT.
- Maneja respuestas `400`, `401`, `403`, `404` y `500`.
- Inicia cierre de sesión ante `401`.
- Los contratos de servicios están preparados en `src/services`.

Rutas REST previstas:

- `/v1/auth/login`
- `/v1/auth/register`
- `/v1/auth/me`
- `/v1/products`
- `/v1/categories`
- `/v1/users`
- `/v1/orders`

## Roles

- Administrador: acceso a `/admin`.
- Vendedor: acceso a `/vendedor/productos` y `/vendedor/ordenes`.
- Cliente: navegación pública, carrito y compra.

Las rutas React son una protección de interfaz. Spring Security debe proteger también
todos los recursos administrativos en el backend.

## Comandos

```bash
npm test
npm run lint
npm run build
npm run dev
```
