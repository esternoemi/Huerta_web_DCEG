package cl.huertohogar.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record BoletaRequest(
        @NotEmpty List<@Valid OrderLineRequest> lineas,
        @NotNull @Valid EntregaRequest entrega) {
}
