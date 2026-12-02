package cl.huertohogar.config;

import cl.huertohogar.entity.Categoria;
import cl.huertohogar.entity.Producto;
import cl.huertohogar.entity.Rol;
import cl.huertohogar.entity.Usuario;
import cl.huertohogar.repository.CategoriaRepository;
import cl.huertohogar.repository.ProductoRepository;
import cl.huertohogar.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner initializeData(
            CategoriaRepository categorias,
            ProductoRepository productos,
            UsuarioRepository usuarios,
            PasswordEncoder passwordEncoder,
            @Value("${app.seed.admin-email:}") String adminEmail,
            @Value("${app.seed.admin-password:}") String adminPassword) {
        return args -> {
            seedCatalogo(categorias, productos);
            if (adminEmail.isBlank() != adminPassword.isBlank()) {
                throw new IllegalStateException("SEED_ADMIN_EMAIL y SEED_ADMIN_PASSWORD deben configurarse juntos.");
            }
            if (!adminEmail.isBlank() && !usuarios.existsByCorreoIgnoreCase(adminEmail.trim())) {
                Usuario administrador = new Usuario("SEED-ADMIN", "Administración", "Huerto Hogar",
                        adminEmail.trim().toLowerCase(), passwordEncoder.encode(adminPassword), Rol.ADMINISTRADOR);
                usuarios.save(administrador);
            }
        };
    }

    private void seedCatalogo(CategoriaRepository categorias, ProductoRepository productos) {
        List<Categoria> categoriasIniciales = List.of(
                new Categoria("frutas-frescas", "Frutas Frescas"),
                new Categoria("verduras-organicas", "Verduras Orgánicas"),
                new Categoria("productos-organicos", "Productos Orgánicos"),
                new Categoria("productos-lacteos", "Productos Lácteos"));
        categoriasIniciales.forEach(categoria -> categorias.findById(categoria.getId())
                .orElseGet(() -> categorias.save(categoria)));

        List<Producto> productosIniciales = List.of(
                producto(categorias, "FR001", "Manzana Fuji", "frutas-frescas", "1200", "por kilo", 150, "kilos", false),
                producto(categorias, "FR002", "Naranjas Valencia", "frutas-frescas", "1000", "por kilo", 200, "kilos", false),
                producto(categorias, "FR003", "Plátanos Cavendish", "frutas-frescas", "800", "por kilo", 250, "kilos", false),
                producto(categorias, "VR001", "Zanahorias Organicas", "verduras-organicas", "900", "por kilo", 250, "kilos", false),
                producto(categorias, "VR002", "Espinaca Fresca", "verduras-organicas", "700", "por bolsa de 500 g", 250, "kilos", false),
                producto(categorias, "VR003", "Pimientos Tricolor", "verduras-organicas", "1500", "por kilo", 120, "kilos", false),
                producto(categorias, "PO001", "Miel Orgánica", "productos-organicos", "5000", "por frasco de 500 g", 120, "kilos", false),
                producto(categorias, "PO002", "Quinoa Orgánica", "productos-organicos", null, "", 0, "", true),
                producto(categorias, "PL001", "Leche Entera", "productos-lacteos", null, "", 0, "litros", true));

        productosIniciales.forEach(producto -> {
            if (!productos.existsById(producto.getId())) {
                productos.save(producto);
            }
        });
    }

    private Producto producto(CategoriaRepository categorias, String id, String nombre, String categoriaId,
                              String precio, String unidadVenta,
                              int stock, String unidadStock, boolean proximo) {
        Categoria categoria = categorias.getReferenceById(categoriaId);
        String imagen = switch (id) {
            case "FR001" -> "/images/FR001 - manzanaFuji.png";
            case "FR002" -> "/images/FR002 - naranjasValencia.png";
            case "FR003" -> "/images/FR003 - platanosCavendish.png";
            case "VR001" -> "/images/VR001 - zanahoriasOrganicas.png";
            case "VR002" -> "/images/VR002 - espinacaFresca.png";
            case "VR003" -> "/images/VR003 - pimientosTricilor.png";
            case "PO001" -> "/images/PO001 - mielOrganica.png";
            case "PO002" -> "/images/PO002 - QuinoaOrganica.png";
            case "PL001" -> "/images/PL001 - lecheEntera.png";
            default -> "";
        };
        String descripcion = switch (id) {
            case "FR001" -> "Manzanas Fuji dulces y crujientes, cultivadas en el Valle del Maule.";
            case "FR002" -> "Naranjas Valencia jugosas, ideales para consumir frescas o preparar jugos.";
            case "FR003" -> "Plátanos Cavendish maduros y dulces, ricos en potasio.";
            case "VR001" -> "Zanahorias frescas y crujientes, cultivadas en la Región de O'Higgins.";
            case "VR002" -> "Espinacas frescas y nutritivas, perfectas para ensaladas y batidos.";
            case "VR003" -> "Pimientos rojos, amarillos y verdes, ricos en vitaminas.";
            case "PO001" -> "Miel orgánica producida por apicultores locales.";
            case "PO002" -> "Quinoa orgánica; producto próximamente disponible.";
            case "PL001" -> "Leche entera natural; producto próximamente disponible.";
            default -> "";
        };
        return new Producto(id, nombre, categoria,
                precio == null ? null : new BigDecimal(precio), unidadVenta, stock, unidadStock,
                descripcion, "Valle del Maule", imagen, true, proximo, null);
    }
}
