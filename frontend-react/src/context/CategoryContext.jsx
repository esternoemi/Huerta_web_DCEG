import { useCallback, useEffect, useState } from "react";
import { CategoryContext } from "./categoryContext.js";
import { categoryService } from "../services/categoryService.js";
import { apiHabilitada } from "../services/apiClient.js";

function obtenerMensaje(error) {
  return error instanceof Error ? error.message : "Error desconocido.";
}

function cargarCategorias() {
  try {
    return { categorias: categoryService.listar(), error: null };
  } catch (error) {
    return { categorias: [], error: obtenerMensaje(error) };
  }
}

export function CategoryProvider({ children }) {
  const [estado, setEstado] = useState(cargarCategorias);

  useEffect(() => {
    if (!apiHabilitada()) {
      return;
    }
    let activo = true;
    categoryService
      .listarApi()
      .then((categorias) => {
        if (activo) setEstado({ categorias, error: null });
      })
      .catch((error) => {
        if (activo) setEstado({ categorias: [], error: obtenerMensaje(error) });
      });
    return () => {
      activo = false;
    };
  }, []);

  const recargar = useCallback(async () => {
    if (apiHabilitada()) {
      const categorias = await categoryService.listarApi();
      setEstado({ categorias, error: null });
      return categorias;
    }
    try {
      const categorias = categoryService.listar();
      setEstado({ categorias, error: null });
      return categorias;
    } catch (error) {
      setEstado((actual) => ({ ...actual, error: obtenerMensaje(error) }));
      throw error;
    }
  }, []);

  const crear = useCallback(async (categoria) => {
    const creada = apiHabilitada()
      ? await categoryService.crearApi(categoria)
      : categoryService.crear(categoria);
    setEstado({
      categorias: apiHabilitada()
        ? await categoryService.listarApi()
        : categoryService.listar(),
      error: null,
    });
    return creada;
  }, []);

  const actualizar = useCallback(async (id, cambios) => {
    const actualizada = apiHabilitada()
      ? await categoryService.actualizarApi(id, cambios)
      : categoryService.actualizar(id, cambios);
    setEstado({
      categorias: apiHabilitada()
        ? await categoryService.listarApi()
        : categoryService.listar(),
      error: null,
    });
    return actualizada;
  }, []);

  const eliminar = useCallback(async (id) => {
    if (apiHabilitada()) {
      await categoryService.eliminarApi(id);
      setEstado({ categorias: await categoryService.listarApi(), error: null });
      return;
    }
    categoryService.eliminar(id);
    setEstado({ categorias: categoryService.listar(), error: null });
  }, []);

  return (
    <CategoryContext.Provider
      value={{ ...estado, recargar, crear, actualizar, eliminar }}
    >
      {children}
    </CategoryContext.Provider>
  );
}
