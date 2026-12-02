package cl.huertohogar.repository;

import cl.huertohogar.entity.Producto;
import java.util.List;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, String> {
    List<Producto> findByActivoTrueOrderByNombreAsc();
    boolean existsByCategoriaId(String categoriaId);
    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, String id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.id = :id")
    java.util.Optional<Producto> findByIdForUpdate(@Param("id") String id);
}
