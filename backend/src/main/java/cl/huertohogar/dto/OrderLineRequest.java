package cl.huertohogar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record OrderLineRequest(@NotBlank String productoId, @Positive int cantidad) {
}
