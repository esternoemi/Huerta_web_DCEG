package cl.huertohogar.repository;

import cl.huertohogar.entity.DetalleBoleta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleBoletaRepository extends JpaRepository<DetalleBoleta, Long> {
    boolean existsByProductoId(String productoId);
}
