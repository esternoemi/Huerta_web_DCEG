import { useCallback, useEffect, useState } from "react";
import { AuthContext } from "./authContext.js";
import { useUsers } from "./useUsers.js";
import { authService } from "../services/authService.js";

function obtenerMensaje(error) {
  return error instanceof Error ? error.message : "Error desconocido.";
}

function cargarSesion() {
  try {
    return { usuario: authService.leerSesion(), error: null };
  } catch (error) {
    return { usuario: null, error: obtenerMensaje(error) };
  }
}

export function AuthProvider({ children }) {
  const { crear: crearUsuario, actualizar: actualizarUsuario } = useUsers();
  const [estado, setEstado] = useState(cargarSesion);

  useEffect(() => {
    let activo = true;

    authService
      .validarSesionRemota()
      .then((usuario) => {
        if (activo && usuario) {
          setEstado({ usuario, error: null });
        }
      })
      .catch((error) => {
        if (!activo) {
          return;
        }
        if (error?.status === 401) {
          authService.cerrarSesion();
          setEstado({ usuario: null, error: null });
          return;
        }
        setEstado((actual) => ({
          ...actual,
          error: obtenerMensaje(error),
        }));
      });

    const manejarSesionExpirada = () => {
      authService.cerrarSesion();
      setEstado({ usuario: null, error: null });
    };
    window.addEventListener("huerta:sesion-expirada", manejarSesionExpirada);

    return () => {
      activo = false;
      window.removeEventListener(
        "huerta:sesion-expirada",
        manejarSesionExpirada,
      );
    };
  }, []);

  const iniciarSesion = useCallback(async (datos) => {
    const usuarioAutenticado = await authService.iniciarSesion(datos);
    setEstado({ usuario: usuarioAutenticado, error: null });
    return usuarioAutenticado;
  }, []);

  const registrarCliente = useCallback(
    async (datos) => {
      if (!datos || typeof datos !== "object" || Array.isArray(datos)) {
        throw new TypeError("Los datos del registro deben ser un objeto.");
      }
      if (import.meta.env.VITE_API_URL) {
        return authService.registrar({ ...datos, rol: "cliente" });
      }
      return crearUsuario({ ...datos, rol: "cliente" });
    },
    [crearUsuario],
  );

  const actualizarPerfil = useCallback(
    async (datos) => {
      if (!estado.usuario) {
        throw new Error("Debes iniciar sesión para editar tu perfil.");
      }

      try {
        const usuarioActualizado = await actualizarUsuario(estado.usuario.id, {
          ...datos,
          rol: estado.usuario.rol,
        });
        authService.guardarSesion(usuarioActualizado);
        setEstado({ usuario: usuarioActualizado, error: null });
        return usuarioActualizado;
      } catch (error) {
        setEstado((actual) => ({ ...actual, error: obtenerMensaje(error) }));
        throw error;
      }
    },
    [actualizarUsuario, estado.usuario],
  );

  const cerrarSesion = useCallback(() => {
    try {
      authService.cerrarSesion();
      setEstado({ usuario: null, error: null });
      return true;
    } catch (error) {
      setEstado((actual) => ({ ...actual, error: obtenerMensaje(error) }));
      return false;
    }
  }, []);

  return (
    <AuthContext.Provider
      value={{
        usuario: estado.usuario,
        error: estado.error,
        iniciarSesion,
        registrarCliente,
        actualizarPerfil,
        cerrarSesion,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}
