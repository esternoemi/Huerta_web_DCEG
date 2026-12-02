const API_BASE_URL = (
  import.meta.env.VITE_API_URL ?? "http://localhost:8080"
).replace(/\/$/u, "");

const CLAVE_TOKEN = "huertaTokenJwt";

export class ApiError extends Error {
  constructor(message, status, data = null) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.data = data;
  }
}

export function apiHabilitada() {
  return Boolean(import.meta.env.VITE_API_URL);
}

export function guardarToken(token) {
  if (typeof token !== "string" || token.trim() === "") {
    throw new Error("El token JWT recibido no es válido.");
  }
  window.sessionStorage.setItem(CLAVE_TOKEN, token);
}

export function leerToken() {
  return window.sessionStorage.getItem(CLAVE_TOKEN);
}

export function cerrarSesionApi() {
  window.sessionStorage.removeItem(CLAVE_TOKEN);
}

async function leerRespuesta(respuesta) {
  const texto = await respuesta.text();
  if (!texto) {
    return null;
  }

  try {
    return JSON.parse(texto);
  } catch {
    return texto;
  }
}

export async function apiRequest(ruta, opciones = {}) {
  const headers = new Headers(opciones.headers);
  const token = leerToken();

  if (token) {
    headers.set("Authorization", `Bearer ${token}`);
  }
  if (opciones.body !== undefined && !(opciones.body instanceof FormData)) {
    headers.set("Content-Type", "application/json");
  }

  let respuesta;
  try {
    respuesta = await fetch(`${API_BASE_URL}${ruta}`, {
      ...opciones,
      headers,
    });
  } catch (error) {
    throw new ApiError(
      "No fue posible conectar con el servidor. Verifica que el backend esté iniciado.",
      0,
      error,
    );
  }

  const datos = await leerRespuesta(respuesta);

  if (!respuesta.ok) {
    if (respuesta.status === 401) {
      cerrarSesionApi();
      window.dispatchEvent(new CustomEvent("huerta:sesion-expirada"));
    }

    const mensaje =
      datos?.message ||
      datos?.mensaje ||
      (typeof datos === "string" ? datos : null) ||
      obtenerMensajeHttp(respuesta.status);

    throw new ApiError(mensaje, respuesta.status, datos);
  }

  return datos;
}

function obtenerMensajeHttp(status) {
  const mensajes = {
    400: "Los datos enviados no son válidos.",
    403: "No tienes permisos para realizar esta acción.",
    404: "El recurso solicitado no existe.",
    500: "Ocurrió un error interno en el servidor.",
  };
  return mensajes[status] ?? `La solicitud falló con el estado ${status}.`;
}
