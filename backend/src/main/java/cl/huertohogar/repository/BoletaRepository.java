package cl.huertohogar.repository;

import cl.huertohogar.entity.Boleta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoletaRepository extends JpaRepository<Boleta, String> {
    @Override
    @EntityGraph(attributePaths = {"usuario", "detalles", "detalles.producto"})
    List<Boleta> findAll();

    @EntityGraph(attributePaths = {"usuario", "detalles", "detalles.producto"})
    Optional<Boleta> findWithDetailsById(String id);

    @EntityGraph(attributePaths = {"usuario", "detalles", "detalles.producto"})
    List<Boleta> findByUsuarioIdOrderByCreadoEnDesc(Long usuarioId);
}
