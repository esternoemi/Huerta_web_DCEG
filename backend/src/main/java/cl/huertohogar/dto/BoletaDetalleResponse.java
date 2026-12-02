package cl.huertohogar.dto;

import cl.huertohogar.entity.DetalleBoleta;
import java.math.BigDecimal;

public record BoletaDetalleResponse(
        String id,
        String nombre,
        BigDecimal precioUnitario,
        String unidadVenta,
        int cantidad,
        BigDecimal subtotal,
        String imagen) {
    public static BoletaDetalleResponse from(DetalleBoleta detalle) {
        return new BoletaDetalleResponse(
                detalle.getProducto().getId(), detalle.getNombreProducto(),
                detalle.getPrecioUnitario(), detalle.getUnidadVenta(), detalle.getCantidad(),
                detalle.getSubtotal(), detalle.getImagen());
    }
}
