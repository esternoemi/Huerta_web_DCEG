package cl.huertohogar.service;

import cl.huertohogar.dto.CategoriaRequest;
import cl.huertohogar.entity.Categoria;
import cl.huertohogar.exception.ApiException;
import cl.huertohogar.repository.CategoriaRepository;
import cl.huertohogar.repository.ProductoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CategoriaService {
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    public CategoriaService(CategoriaRepository categorias, ProductoRepository productos) {
        this.categorias = categorias;
        this.productos = productos;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listar() {
        return categorias.findAll().stream().sorted((a, b) -> a.getNombre().compareToIgnoreCase(b.getNombre())).toList();
    }

    @Transactional(readOnly = true)
    public Categoria buscar(String id) {
        return categorias.findById(id).orElseThrow(() -> ApiException.notFound("No existe la categoría " + id + "."));
    }

    public Categoria crear(CategoriaRequest request) {
        if (categorias.existsById(request.id())) {
            throw ApiException.conflict("Ya existe la categoría " + request.id() + ".");
        }
        if (categorias.existsByNombreIgnoreCase(request.nombre().trim())) {
            throw ApiException.conflict("Ya existe una categoría con ese nombre.");
        }
        return categorias.save(new Categoria(request.id().trim(), request.nombre().trim()));
    }

    public Categoria actualizar(String id, CategoriaRequest request) {
        Categoria categoria = buscar(id);
        if (!id.equals(request.id())) {
            throw ApiException.badRequest("El ID del cuerpo debe coincidir con el de la ruta.");
        }
        if (categorias.existsByNombreIgnoreCaseAndIdNot(request.nombre().trim(), id)) {
            throw ApiException.conflict("Ya existe una categoría con ese nombre.");
        }
        categoria.setNombre(request.nombre().trim());
        return categorias.save(categoria);
    }

    public void eliminar(String id) {
        Categoria categoria = buscar(id);
        if (productos.existsByCategoriaId(id)) {
            throw ApiException.conflict("No se puede eliminar una categoría con productos asociados.");
        }
        categorias.delete(categoria);
    }
}
