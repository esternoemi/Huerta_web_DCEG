package cl.huertohogar.service;

import cl.huertohogar.dto.LoginResponse;
import cl.huertohogar.dto.UsuarioResponse;
import cl.huertohogar.entity.Usuario;
import cl.huertohogar.exception.ApiException;
import cl.huertohogar.repository.UsuarioRepository;
import cl.huertohogar.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarios;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, UsuarioRepository usuarios, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.usuarios = usuarios;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse iniciarSesion(String correo, String contrasena) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(correo, contrasena));
        Usuario usuario = usuarios.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado."));
        return new LoginResponse(jwtService.generar(usuario), "Bearer", jwtService.getExpirationMs(),
                UsuarioResponse.from(usuario));
    }

    @Transactional(readOnly = true)
    public Usuario porCorreo(String correo) {
        return usuarios.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado."));
    }
}
