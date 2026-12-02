package cl.huertohogar.dto;

import cl.huertohogar.entity.Categoria;

public record CategoriaResponse(String id, String nombre) {
    public static CategoriaResponse from(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNombre());
    }
}
