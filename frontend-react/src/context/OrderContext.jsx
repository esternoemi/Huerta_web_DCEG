import { useCallback, useEffect, useState } from "react";
import { OrderContext } from "./orderContext.js";
import { orderService } from "../services/orderService.js";
import { apiHabilitada } from "../services/apiClient.js";

function obtenerMensaje(error) {
  return error instanceof Error ? error.message : "Error desconocido.";
}

function cargarOrdenes() {
  try {
    return { ordenes: orderService.listar(), error: null };
  } catch (error) {
    return { ordenes: [], error: obtenerMensaje(error) };
  }
}

export function OrderProvider({ children }) {
  const [estado, setEstado] = useState(cargarOrdenes);

  useEffect(() => {
    if (!apiHabilitada()) {
      return;
    }
    let activo = true;
    orderService
      .listarApi()
      .then((ordenes) => {
        if (activo) setEstado({ ordenes, error: null });
      })
      .catch((error) => {
        if (activo) setEstado({ ordenes: [], error: obtenerMensaje(error) });
      });
    return () => {
      activo = false;
    };
  }, []);

  const recargar = useCallback(async () => {
    if (apiHabilitada()) {
      const ordenes = await orderService.listarApi();
      setEstado({ ordenes, error: null });
      return ordenes;
    }
    try {
      const ordenes = orderService.listar();
      setEstado({ ordenes, error: null });
      return ordenes;
    } catch (error) {
      setEstado((actual) => ({ ...actual, error: obtenerMensaje(error) }));
      throw error;
    }
  }, []);

  const buscar = useCallback(
    (id) => apiHabilitada()
      ? orderService.buscarApi(id)
      : orderService.buscar(id),
    [],
  );

  const crear = useCallback(async (datosCheckout) => {
    try {
      const orden = apiHabilitada()
        ? await orderService.crearApi(datosCheckout)
        : orderService.crear(datosCheckout);
      setEstado({
        ordenes: apiHabilitada()
          ? await orderService.listarApi()
          : orderService.listar(),
        error: null,
      });
      return orden;
    } catch (error) {
      setEstado((actual) => ({ ...actual, error: obtenerMensaje(error) }));
      throw error;
    }
  }, []);

  return (
    <OrderContext.Provider value={{ ...estado, recargar, buscar, crear }}>
      {children}
    </OrderContext.Provider>
  );
}
