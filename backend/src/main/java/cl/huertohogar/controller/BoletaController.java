package cl.huertohogar.controller;

import cl.huertohogar.dto.BoletaDetalleResponse;
import cl.huertohogar.dto.BoletaRequest;
import cl.huertohogar.dto.BoletaResponse;
import cl.huertohogar.service.AuthService;
import cl.huertohogar.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/orders")
@SecurityRequirement(name = "bearerAuth")
public class BoletaController {
    private final BoletaService boletaService;
    private final AuthService authService;

    public BoletaController(BoletaService boletaService, AuthService authService) {
        this.boletaService = boletaService;
        this.authService = authService;
    }

    @GetMapping
    @Operation(summary = "Listar boletas", description = "Administrador y vendedor ven todas; cliente solo las propias.")
    public List<BoletaResponse> listar(@AuthenticationPrincipal UserDetails principal) {
        var usuario = authService.porCorreo(principal.getUsername());
        return boletaService.listar(usuario).stream().map(BoletaResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar boleta", description = "Cliente solo consulta compras propias.")
    public BoletaResponse buscar(@PathVariable String id, @AuthenticationPrincipal UserDetails principal) {
        var usuario = authService.porCorreo(principal.getUsername());
        return BoletaResponse.from(boletaService.buscar(id, usuario));
    }

    @GetMapping("/{id}/details")
    @Operation(summary = "Consultar detalle de boleta")
    public List<BoletaDetalleResponse> detalles(@PathVariable String id,
                                                @AuthenticationPrincipal UserDetails principal) {
        var usuario = authService.porCorreo(principal.getUsername());
        return boletaService.buscar(id, usuario).getDetalles().stream()
                .map(BoletaDetalleResponse::from).toList();
    }

    @PostMapping
    @Operation(summary = "Crear compra", description = "Solo cliente; el precio y el stock se validan en el servidor.")
    public ResponseEntity<BoletaResponse> crear(@Valid @RequestBody BoletaRequest request,
                                                 @AuthenticationPrincipal UserDetails principal) {
        var usuario = authService.porCorreo(principal.getUsername());
        BoletaResponse response = BoletaResponse.from(boletaService.crear(request, usuario));
        return ResponseEntity.created(URI.create("/v1/orders/" + response.id())).body(response);
    }
}
