package cl.huertohogar.controller;

import cl.huertohogar.dto.ProductoRequest;
import cl.huertohogar.dto.ProductoResponse;
import cl.huertohogar.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/products")
public class ProductoController {
    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @Operation(summary = "Listar productos", description = "Catálogo público; administrador puede ver también inactivos.")
    public List<ProductoResponse> listar(Authentication authentication) {
        boolean administrador = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMINISTRADOR"));
        return productoService.listar().stream()
                .filter(producto -> administrador || producto.isActivo())
                .map(ProductoResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar producto")
    public ProductoResponse buscar(@PathVariable String id) {
        return ProductoResponse.from(productoService.buscar(id));
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crear producto", description = "Solo administrador.")
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        ProductoResponse response = ProductoResponse.from(productoService.crear(request));
        return ResponseEntity.created(URI.create("/v1/products/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Actualizar producto", description = "Solo administrador.")
    public ProductoResponse actualizar(@PathVariable String id, @Valid @RequestBody ProductoRequest request) {
        return ProductoResponse.from(productoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar producto", description = "Solo administrador; los productos vendidos se conservan.")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
