package cl.huertohogar.dto;

import cl.huertohogar.entity.Producto;
import java.math.BigDecimal;

public record ProductoResponse(
        String id,
        String nombre,
        String categoriaId,
        BigDecimal precio,
        String unidadVenta,
        Integer stock,
        String unidadStock,
        String descripcion,
        String origen,
        String imagen,
        boolean activo,
        boolean proximo,
        BigDecimal precioOferta) {
    public static ProductoResponse from(Producto producto) {
        return new ProductoResponse(
                producto.getId(), producto.getNombre(), producto.getCategoria().getId(),
                producto.getPrecio(), producto.getUnidadVenta(), producto.getStock(),
                producto.getUnidadStock(), producto.getDescripcion(), producto.getOrigen(),
                producto.getImagen(), producto.isActivo(), producto.isProximo(), producto.getPrecioOferta());
    }
}
