package cl.huertohogar.service;

import cl.huertohogar.dto.UsuarioRequest;
import cl.huertohogar.entity.Rol;
import cl.huertohogar.entity.Usuario;
import cl.huertohogar.exception.ApiException;
import cl.huertohogar.repository.UsuarioRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarios.findAll();
    }

    @Transactional(readOnly = true)
    public Usuario buscar(Long id) {
        return usuarios.findById(id).orElseThrow(() -> ApiException.notFound("No existe el usuario " + id + "."));
    }

    public Usuario registrarCliente(UsuarioRequest request) {
        return crear(request, Rol.CLIENTE);
    }

    public Usuario crear(UsuarioRequest request) {
        if (request.rol() == null) {
            throw ApiException.badRequest("El rol es obligatorio.");
        }
        return crear(request, request.rol());
    }

    private Usuario crear(UsuarioRequest request, Rol rol) {
        String correo = normalizarCorreo(request.correo());
        String run = request.run().trim().toUpperCase(Locale.ROOT);
        validarUnicidad(correo, run, null);
        validarPassword(request.contrasena());
        Usuario usuario = new Usuario(run, request.nombre().trim(), request.apellido().trim(), correo,
                passwordEncoder.encode(request.contrasena()), rol);
        actualizarDatos(usuario, request);
        return usuarios.save(usuario);
    }

    public Usuario actualizar(Long id, UsuarioRequest request) {
        Usuario usuario = buscar(id);
        String correo = normalizarCorreo(request.correo());
        String run = request.run().trim().toUpperCase(Locale.ROOT);
        validarUnicidad(correo, run, id);
        if (request.rol() == null) {
            throw ApiException.badRequest("El rol es obligatorio.");
        }
        usuario.setRun(run);
        usuario.setNombre(request.nombre().trim());
        usuario.setApellido(request.apellido().trim());
        usuario.setCorreo(correo);
        usuario.setRol(request.rol());
        actualizarDatos(usuario, request);
        if (request.contrasena() != null && !request.contrasena().isBlank()) {
            validarPassword(request.contrasena());
            usuario.setPasswordHash(passwordEncoder.encode(request.contrasena()));
        }
        return usuarios.save(usuario);
    }

    public Usuario cambiarEstado(Long id, boolean activo) {
        Usuario usuario = buscar(id);
        usuario.setActivo(activo);
        return usuarios.save(usuario);
    }

    private void actualizarDatos(Usuario usuario, UsuarioRequest request) {
        usuario.setTelefono(request.telefono());
        usuario.setFechaNacimiento(request.fechaNacimiento());
        usuario.setRegion(request.region());
        usuario.setComuna(request.comuna());
        usuario.setDireccion(request.direccion());
    }

    private void validarUnicidad(String correo, String run, Long id) {
        boolean correoDuplicado = id == null
                ? usuarios.existsByCorreoIgnoreCase(correo)
                : usuarios.existsByCorreoIgnoreCaseAndIdNot(correo, id);
        boolean runDuplicado = id == null
                ? usuarios.existsByRunIgnoreCase(run)
                : usuarios.existsByRunIgnoreCaseAndIdNot(run, id);
        if (correoDuplicado || runDuplicado) {
            throw ApiException.conflict("Ya existe un usuario con ese correo o RUN.");
        }
    }

    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }

    private void validarPassword(String password) {
        if (password == null || password.length() < 8) {
            throw ApiException.badRequest("La contraseña debe tener al menos 8 caracteres.");
        }
    }
}
