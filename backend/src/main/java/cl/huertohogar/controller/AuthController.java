package cl.huertohogar.controller;

import cl.huertohogar.dto.LoginRequest;
import cl.huertohogar.dto.LoginResponse;
import cl.huertohogar.dto.UsuarioRequest;
import cl.huertohogar.dto.UsuarioResponse;
import cl.huertohogar.service.AuthService;
import cl.huertohogar.service.UsuarioService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/auth")
public class AuthController {
    private final AuthService authService;
    private final UsuarioService usuarioService;

    public AuthController(AuthService authService, UsuarioService usuarioService) {
        this.authService = authService;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.iniciarSesion(request.correo(), request.contrasena());
    }

    @PostMapping("/register")
    public ResponseEntity<UsuarioResponse> register(@Valid @RequestBody UsuarioRequest request) {
        UsuarioResponse response = UsuarioResponse.from(usuarioService.registrarCliente(request));
        return ResponseEntity.created(URI.create("/v1/users/" + response.id())).body(response);
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    public UsuarioResponse me(@AuthenticationPrincipal UserDetails principal) {
        return UsuarioResponse.from(authService.porCorreo(principal.getUsername()));
    }
}
