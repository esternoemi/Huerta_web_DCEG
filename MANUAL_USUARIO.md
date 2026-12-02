# Manual de usuario - Huerto Hogar

## Propósito

Describe cómo ejecutar y utilizar la tienda Huerto Hogar con los perfiles administrador,
vendedor y cliente.

## Requisitos

- Node.js 20 o superior.
- npm.
- Backend Spring Boot disponible.
- Base de datos configurada por Daniela.

## Inicio

1. Ejecutar `npm install`.
2. Copiar `.env.example` como `.env`.
3. Configurar `VITE_API_URL`.
4. Ejecutar `npm run dev`.
5. Abrir la dirección entregada por Vite.

## Registro de cliente

1. Abrir **Ingresar**.
2. Seleccionar **Regístrate aquí**.
3. Completar datos personales, dirección y contraseña.
4. Usar el correo permitido por la aplicación.
5. Iniciar sesión nuevamente.

## Navegación del cliente

- Consultar productos y categorías.
- Abrir el detalle de un producto.
- Agregar cantidades disponibles al carrito.
- Realizar el checkout y revisar el resultado.

## Panel de administrador

Accesible en `/admin` para usuarios con rol administrador.

- Usuarios.
- Productos.
- Categorías.
- Órdenes.
- Reportes.
- Perfil.

## Panel de vendedor

Accesible en `/vendedor/productos` y `/vendedor/ordenes`.

- Lista y detalle de productos.
- Lista y detalle de órdenes.

## Solución de problemas

| Problema | Acción |
|---|---|
| Backend no responde | Verificar puerto y `VITE_API_URL` |
| Sesión vencida | Iniciar sesión nuevamente |
| Acceso denegado | Verificar el rol del usuario |
| Datos no aparecen | Verificar Swagger y base de datos |
| Puerto ocupado | Cambiar el puerto de Vite |
