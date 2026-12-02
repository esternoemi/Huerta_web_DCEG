package cl.huertohogar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.huertohogar.dto.BoletaRequest;
import cl.huertohogar.dto.EntregaRequest;
import cl.huertohogar.dto.OrderLineRequest;
import cl.huertohogar.entity.Categoria;
import cl.huertohogar.entity.Producto;
import cl.huertohogar.entity.Rol;
import cl.huertohogar.entity.Usuario;
import cl.huertohogar.exception.ApiException;
import cl.huertohogar.repository.BoletaRepository;
import cl.huertohogar.repository.ProductoRepository;
import cl.huertohogar.repository.UsuarioRepository;
import cl.huertohogar.service.BoletaService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class BoletaServiceTest {
    @Mock
    private BoletaRepository boletas;
    @Mock
    private ProductoRepository productos;
    @Mock
    private UsuarioRepository usuarios;

    private BoletaService service;
    private Usuario cliente;
    private Producto disponible;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new BoletaService(boletas, productos, usuarios);
        cliente = new Usuario("12.345.678-9", "Ana", "Cliente", "ana@example.com", "hash", Rol.CLIENTE);
        setId(cliente, 10L);
        Categoria categoria = new Categoria("frutas", "Frutas");
        disponible = new Producto("APPLE", "Manzana", categoria, new BigDecimal("1200.00"),
                "por kilo", 4, "kilos", null, null, null, true, false, new BigDecimal("1000.00"));
        when(usuarios.findById(10L)).thenReturn(Optional.of(cliente));
    }

    @Test
    void recalculatesDiscountedTotalAndDeductsStock() {
        when(productos.findByIdForUpdate("APPLE")).thenReturn(Optional.of(disponible));
        when(boletas.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.crear(request(2), cliente);

        assertEquals(new BigDecimal("2000.00"), result.getTotal());
        assertEquals(2, disponible.getStock());
        verify(boletas).save(any());
    }

    @Test
    void rejectsInsufficientStockWithoutChangingInventory() {
        when(productos.findByIdForUpdate("APPLE")).thenReturn(Optional.of(disponible));

        assertThrows(ApiException.class, () -> service.crear(request(5), cliente));

        assertEquals(4, disponible.getStock());
        verify(boletas, never()).save(any());
    }

    private BoletaRequest request(int amount) {
        return new BoletaRequest(List.of(new OrderLineRequest("APPLE", amount)),
                new EntregaRequest("Calle 1", "", "Región", "Comuna", ""));
    }

    private void setId(Usuario usuario, Long id) {
        try {
            var field = Usuario.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(usuario, id);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
