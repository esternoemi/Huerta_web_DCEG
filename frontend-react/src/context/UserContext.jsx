import { useCallback, useEffect, useState } from "react";
import { UserContext } from "./userContext.js";
import { userService } from "../services/userService.js";
import { apiHabilitada } from "../services/apiClient.js";

function obtenerMensaje(error) {
  return error instanceof Error ? error.message : "Error desconocido.";
}

function cargarUsuarios() {
  try {
    return { usuarios: userService.listar(), error: null };
  } catch (error) {
    return { usuarios: [], error: obtenerMensaje(error) };
  }
}

export function UserProvider({ children }) {
  const [estado, setEstado] = useState(cargarUsuarios);

  useEffect(() => {
    if (!apiHabilitada()) {
      return;
    }
    let activo = true;
    userService
      .listarApi()
      .then((usuarios) => {
        if (activo) setEstado({ usuarios, error: null });
      })
      .catch((error) => {
        if (activo) setEstado({ usuarios: [], error: obtenerMensaje(error) });
      });
    return () => {
      activo = false;
    };
  }, []);

  const recargar = useCallback(async () => {
    if (apiHabilitada()) {
      const usuarios = await userService.listarApi();
      setEstado({ usuarios, error: null });
      return usuarios;
    }
    try {
      const usuarios = userService.listar();
      setEstado({ usuarios, error: null });
      return usuarios;
    } catch (error) {
      setEstado((actual) => ({ ...actual, error: obtenerMensaje(error) }));
      throw error;
    }
  }, []);

  const crear = useCallback(async (datos) => {
    const usuario = apiHabilitada()
      ? await userService.crearApi(datos)
      : await userService.crear(datos);
    setEstado({
      usuarios: apiHabilitada()
        ? await userService.listarApi()
        : userService.listar(),
      error: null,
    });
    return usuario;
  }, []);

  const actualizar = useCallback(async (id, datos) => {
    const usuario = apiHabilitada()
      ? await userService.actualizarApi(id, datos)
      : await userService.actualizar(id, datos);
    setEstado({
      usuarios: apiHabilitada()
        ? await userService.listarApi()
        : userService.listar(),
      error: null,
    });
    return usuario;
  }, []);

  return (
    <UserContext.Provider value={{ ...estado, recargar, crear, actualizar }}>
      {children}
    </UserContext.Provider>
  );
}
