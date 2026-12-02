package cl.huertohogar.service;

import cl.huertohogar.dto.BoletaRequest;
import cl.huertohogar.dto.OrderLineRequest;
import cl.huertohogar.entity.Boleta;
import cl.huertohogar.entity.DetalleBoleta;
import cl.huertohogar.entity.Producto;
import cl.huertohogar.entity.Rol;
import cl.huertohogar.entity.Usuario;
import cl.huertohogar.exception.ApiException;
import cl.huertohogar.repository.BoletaRepository;
import cl.huertohogar.repository.ProductoRepository;
import cl.huertohogar.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.Year;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BoletaService {
    private final BoletaRepository boletas;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;

    public BoletaService(BoletaRepository boletas, ProductoRepository productos, UsuarioRepository usuarios) {
        this.boletas = boletas;
        this.productos = productos;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public List<Boleta> listar(Usuario usuario) {
        if (usuario.getRol() == Rol.CLIENTE) {
            return boletas.findByUsuarioIdOrderByCreadoEnDesc(usuario.getId());
        }
        return boletas.findAll().stream()
                .sorted(Comparator.comparing(Boleta::getCreadoEn).reversed()).toList();
    }

    @Transactional(readOnly = true)
    public Boleta buscar(String id, Usuario usuario) {
        Boleta boleta = boletas.findWithDetailsById(id)
                .orElseThrow(() -> ApiException.notFound("No existe la boleta " + id + "."));
        if (usuario.getRol() == Rol.CLIENTE && !boleta.getUsuario().getId().equals(usuario.getId())) {
            throw new ApiException(org.springframework.http.HttpStatus.FORBIDDEN,
                    "No tienes permiso para consultar esta boleta.");
        }
        return boleta;
    }

    public Boleta crear(BoletaRequest request, Usuario cliente) {
        Usuario clienteGestionado = usuarios.findById(cliente.getId())
                .orElseThrow(() -> ApiException.notFound("Usuario cliente no encontrado."));
        Map<String, Integer> cantidades = new LinkedHashMap<>();
        for (OrderLineRequest linea : request.lineas()) {
            cantidades.merge(linea.productoId(), linea.cantidad(), Math::addExact);
        }
        List<String> ids = cantidades.keySet().stream().sorted().toList();
        Map<String, Producto> productosBloqueados = new LinkedHashMap<>();
        for (String id : ids) {
            Producto producto = productos.findByIdForUpdate(id)
                    .orElseThrow(() -> ApiException.notFound("No existe el producto " + id + "."));
            productosBloqueados.put(id, producto);
        }

        BigDecimal total = BigDecimal.ZERO;
        List<DetalleBoleta> detalles = new ArrayList<>();
        for (String id : ids) {
            Producto producto = productosBloqueados.get(id);
            int cantidad = cantidades.get(id);
            if (!producto.isActivo() || producto.isProximo() || producto.getPrecio() == null) {
                throw ApiException.badRequest("El producto " + id + " no está disponible para compra.");
            }
            if (cantidad <= 0 || producto.getStock() < cantidad) {
                throw ApiException.badRequest("Stock insuficiente para el producto " + id + ".");
            }
            BigDecimal precio = precioVigente(producto);
            BigDecimal subtotal = precio.multiply(BigDecimal.valueOf(cantidad)).setScale(2, RoundingMode.HALF_UP);
            total = total.add(subtotal);
            detalles.add(new DetalleBoleta(producto, cantidad, precio, subtotal));
        }

        var entrega = request.entrega();
        String id = "ORD-" + Year.now().getValue() + "-" + UUID.randomUUID();
        Boleta boleta = new Boleta(id, clienteGestionado, total.setScale(2, RoundingMode.HALF_UP),
                Instant.now(), entrega.calle().trim(), limpio(entrega.departamento()),
                entrega.region().trim(), entrega.comuna().trim(), limpio(entrega.indicaciones()));
        detalles.forEach(boleta::agregarDetalle);
        detalles.forEach(detalle -> {
            Producto producto = productosBloqueados.get(detalle.getProducto().getId());
            producto.setStock(producto.getStock() - detalle.getCantidad());
        });
        return boletas.save(boleta);
    }

    private BigDecimal precioVigente(Producto producto) {
        BigDecimal oferta = producto.getPrecioOferta();
        return oferta != null && oferta.compareTo(producto.getPrecio()) < 0 ? oferta : producto.getPrecio();
    }

    private String limpio(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
