import { useCallback, useEffect, useState } from "react";
import { ProductContext } from "./productContext.js";
import { productService } from "../services/productService.js";
import { apiHabilitada } from "../services/apiClient.js";

function obtenerMensaje(error) {
  return error instanceof Error ? error.message : "Error desconocido.";
}

function cargarProductos() {
  try {
    return { productos: productService.listar(), error: null };
  } catch (error) {
    return { productos: [], error: obtenerMensaje(error) };
  }
}

export function ProductProvider({ children }) {
  const [estado, setEstado] = useState(cargarProductos);

  useEffect(() => {
    if (!apiHabilitada()) {
      return;
    }

    let activo = true;
    productService
      .listarApi()
      .then((productos) => {
        if (activo) {
          setEstado({ productos, error: null });
        }
      })
      .catch((error) => {
        if (activo) {
          setEstado({ productos: [], error: obtenerMensaje(error) });
        }
      });

    return () => {
      activo = false;
    };
  }, []);

  const recargar = useCallback(async () => {
    if (apiHabilitada()) {
      const productos = await productService.listarApi();
      setEstado({ productos, error: null });
      return productos;
    }
    try {
      const productos = productService.listar();
      setEstado({ productos, error: null });
      return productos;
    } catch (error) {
      setEstado((actual) => ({ ...actual, error: obtenerMensaje(error) }));
      throw error;
    }
  }, []);

  const crear = useCallback(async (producto) => {
    const creado = apiHabilitada()
      ? await productService.crearApi(producto)
      : productService.crear(producto);
    if (apiHabilitada()) {
      setEstado({ productos: await productService.listarApi(), error: null });
    } else {
      setEstado({ productos: productService.listar(), error: null });
    }
    return creado;
  }, []);

  const actualizar = useCallback(async (id, cambios) => {
    const actualizado = apiHabilitada()
      ? await productService.actualizarApi(id, cambios)
      : productService.actualizar(id, cambios);
    if (apiHabilitada()) {
      setEstado({ productos: await productService.listarApi(), error: null });
    } else {
      setEstado({ productos: productService.listar(), error: null });
    }
    return actualizado;
  }, []);

  const eliminar = useCallback(async (id) => {
    if (apiHabilitada()) {
      await productService.eliminarApi(id);
      setEstado({ productos: await productService.listarApi(), error: null });
      return;
    }
    productService.eliminar(id);
    setEstado({ productos: productService.listar(), error: null });
  }, []);

  return (
    <ProductContext.Provider
      value={{ ...estado, recargar, crear, actualizar, eliminar }}
    >
      {children}
    </ProductContext.Provider>
  );
}
