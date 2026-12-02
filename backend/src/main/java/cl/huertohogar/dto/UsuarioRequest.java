package cl.huertohogar.dto;

import cl.huertohogar.entity.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank @Size(max = 20) String run,
        @NotBlank @Size(max = 80) String nombre,
        @NotBlank @Size(max = 80) String apellido,
        @NotBlank @Email @Size(max = 160) String correo,
        String contrasena,
        Rol rol,
        @Size(max = 40) String telefono,
        @Size(max = 20) String fechaNacimiento,
        @Size(max = 80) String region,
        @Size(max = 80) String comuna,
        @Size(max = 180) String direccion) {
}
