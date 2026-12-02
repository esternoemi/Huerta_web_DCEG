package cl.huertohogar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EntregaRequest(
        @NotBlank @Size(max = 180) String calle,
        @Size(max = 80) String departamento,
        @NotBlank @Size(max = 100) String region,
        @NotBlank @Size(max = 100) String comuna,
        @Size(max = 500) String indicaciones) {
}
