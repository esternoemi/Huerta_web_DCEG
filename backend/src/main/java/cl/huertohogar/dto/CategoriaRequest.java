package cl.huertohogar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(@NotBlank @Size(max = 80) String id,
                               @NotBlank @Size(max = 120) String nombre) {
}
