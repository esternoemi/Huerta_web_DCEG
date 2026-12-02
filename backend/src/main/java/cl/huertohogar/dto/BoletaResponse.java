package cl.huertohogar.dto;

import cl.huertohogar.entity.Boleta;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record BoletaResponse(
        String id,
        Instant creadoEn,
        String estado,
        BigDecimal total,
        UsuarioResponse cliente,
        EntregaRequest entrega,
        List<BoletaDetalleResponse> lineas) {
    public static BoletaResponse from(Boleta boleta) {
        return new BoletaResponse(
                boleta.getId(), boleta.getCreadoEn(), boleta.getEstado(), boleta.getTotal(),
                UsuarioResponse.from(boleta.getUsuario()),
                new EntregaRequest(boleta.getCalle(), boleta.getDepartamento(), boleta.getRegion(),
                        boleta.getComuna(), boleta.getIndicaciones()),
                boleta.getDetalles().stream().map(BoletaDetalleResponse::from).toList());
    }
}
