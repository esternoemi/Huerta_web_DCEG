package cl.huertohogar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductoRequest(
        @NotBlank @Size(max = 40) String id,
        @NotBlank @Size(max = 140) String nombre,
        @NotBlank @Size(max = 80) String categoriaId,
        @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal precio,
        @Size(max = 80) String unidadVenta,
        @NotNull @PositiveOrZero Integer stock,
        @Size(max = 40) String unidadStock,
        @Size(max = 2000) String descripcion,
        @Size(max = 120) String origen,
        @Size(max = 500) String imagen,
        @NotNull Boolean activo,
        @NotNull Boolean proximo,
        @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal precioOferta) {
}
