package cl.huertohogar.dto;

import cl.huertohogar.entity.Usuario;

public record UsuarioResponse(
        Long id,
        String run,
        String nombre,
        String apellido,
        String correo,
        String rol,
        boolean activo,
        String telefono,
        String fechaNacimiento,
        String region,
        String comuna,
        String direccion) {
    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(), usuario.getRun(), usuario.getNombre(), usuario.getApellido(),
                usuario.getCorreo(), usuario.getRol().name().toLowerCase(), usuario.isActivo(),
                usuario.getTelefono(), usuario.getFechaNacimiento(), usuario.getRegion(),
                usuario.getComuna(), usuario.getDireccion());
    }
}
