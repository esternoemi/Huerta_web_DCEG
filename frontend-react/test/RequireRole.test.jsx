// @vitest-environment jsdom
import "@testing-library/jest-dom/vitest";
import { cleanup, render, screen } from "@testing-library/react";
import { afterEach, describe, expect, it } from "vitest";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { AuthContext } from "../src/context/authContext.js";
import { RequireRole } from "../src/routes/RequireRole.jsx";

afterEach(cleanup);

function renderRoute(usuario) {
  return render(
    <AuthContext.Provider
      value={{
        usuario,
        error: null,
        iniciarSesion: async () => null,
        registrarCliente: async () => null,
        actualizarPerfil: async () => null,
        cerrarSesion: () => true,
      }}
    >
      <MemoryRouter initialEntries={["/admin"]}>
        <Routes>
          <Route path="/" element={<h1>Inicio</h1>} />
          <Route element={<RequireRole role="administrador" />}>
            <Route path="/admin" element={<h1>Administración</h1>} />
          </Route>
        </Routes>
      </MemoryRouter>
    </AuthContext.Provider>,
  );
}

describe("RequireRole", () => {
  it("redirige al inicio cuando un cliente intenta abrir el panel administrativo", () => {
    renderRoute({ id: "1", nombre: "Cliente", rol: "cliente" });
    expect(screen.queryByText("Administración")).not.toBeInTheDocument();
  });

  it("permite el panel administrativo al administrador", () => {
    renderRoute({ id: "1", nombre: "Admin", rol: "administrador" });
    expect(screen.getByText("Administración")).toBeInTheDocument();
  });
});
