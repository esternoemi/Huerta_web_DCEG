package cl.huertohogar.repository;

import cl.huertohogar.entity.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreoIgnoreCase(String correo);
    boolean existsByCorreoIgnoreCase(String correo);
    boolean existsByRunIgnoreCase(String run);
    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Long id);
    boolean existsByRunIgnoreCaseAndIdNot(String run, Long id);
}
