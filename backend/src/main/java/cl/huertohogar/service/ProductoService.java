package cl.huertohogar.service;

import cl.huertohogar.dto.ProductoRequest;
import cl.huertohogar.entity.Categoria;
import cl.huertohogar.entity.Producto;
import cl.huertohogar.exception.ApiException;
import cl.huertohogar.repository.CategoriaRepository;
import cl.huertohogar.repository.DetalleBoletaRepository;
import cl.huertohogar.repository.ProductoRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductoService {
    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    private final DetalleBoletaRepository detalles;

    public ProductoService(ProductoRepository productos, CategoriaRepository categorias,
                           DetalleBoletaRepository detalles) {
        this.productos = productos;
        this.categorias = categorias;
        this.detalles = detalles;
    }

    @Transactional(readOnly = true)
    public List<Producto> listar() {
        return productos.findAll().stream().sorted((a, b) -> a.getNombre().compareToIgnoreCase(b.getNombre())).toList();
    }

    @Transactional(readOnly = true)
    public Producto buscar(String id) {
        return productos.findById(id).orElseThrow(() -> ApiException.notFound("No existe el producto " + id + "."));
    }

    public Producto crear(ProductoRequest request) {
        if (productos.existsById(request.id())) {
            throw ApiException.conflict("Ya existe el producto " + request.id() + ".");
        }
        validarNombreUnico(request.nombre(), null);
        return productos.save(mapear(null, request, true));
    }

    public Producto actualizar(String id, ProductoRequest request) {
        Producto producto = buscar(id);
        if (!id.equals(request.id())) {
            throw ApiException.badRequest("El ID del cuerpo debe coincidir con el de la ruta.");
        }
        validarNombreUnico(request.nombre(), id);
        return productos.save(mapear(producto, request, false));
    }

    public void eliminar(String id) {
        Producto producto = buscar(id);
        if (detalles.existsByProductoId(id)) {
            throw ApiException.conflict("No se puede eliminar un producto incluido en boletas existentes.");
        }
        productos.delete(producto);
    }

    private Producto mapear(Producto producto, ProductoRequest request, boolean nuevo) {
        String nombre = request.nombre().trim();
        int stock = request.stock();
        BigDecimal precio = request.precio();
        BigDecimal oferta = request.precioOferta();
        if (precio == null && !request.proximo()) {
            throw ApiException.badRequest("Un producto sin precio debe estar marcado Próximamente.");
        }
        if (request.proximo() && (precio != null || stock != 0)) {
            throw ApiException.badRequest("Un producto Próximamente debe tener precio null y stock cero.");
        }
        if (oferta != null && (precio == null || oferta.compareTo(precio) >= 0)) {
            throw ApiException.badRequest("El precio de oferta debe ser menor que el precio normal.");
        }
        Categoria categoria = categorias.findById(request.categoriaId())
                .orElseThrow(() -> ApiException.badRequest("La categoría indicada no existe."));
        if (nuevo) {
            return new Producto(request.id().trim(), nombre, categoria, precio, request.unidadVenta(),
                    stock, request.unidadStock(), request.descripcion(), request.origen(), request.imagen(),
                    request.activo(), request.proximo(), oferta);
        }
        producto.setNombre(nombre);
        producto.setCategoria(categoria);
        producto.setPrecio(precio);
        producto.setUnidadVenta(request.unidadVenta());
        producto.setStock(stock);
        producto.setUnidadStock(request.unidadStock());
        producto.setDescripcion(request.descripcion());
        producto.setOrigen(request.origen());
        producto.setImagen(request.imagen());
        producto.setActivo(request.activo());
        producto.setProximo(request.proximo());
        producto.setPrecioOferta(oferta);
        return producto;
    }

    private void validarNombreUnico(String nombre, String id) {
        boolean duplicado = id == null
                ? productos.existsByNombreIgnoreCase(nombre.trim())
                : productos.existsByNombreIgnoreCaseAndIdNot(nombre.trim(), id);
        if (duplicado) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un producto con ese nombre.");
        }
    }
}
