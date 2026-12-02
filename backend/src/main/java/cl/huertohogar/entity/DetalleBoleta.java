package cl.huertohogar.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "detalles_boleta")
public class DetalleBoleta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boleta_id", nullable = false)
    private Boleta boleta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false, length = 140)
    private String nombreProducto;

    @Column(length = 80)
    private String unidadVenta;

    @Column(length = 500)
    private String imagen;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precioUnitario;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    protected DetalleBoleta() {
    }

    public DetalleBoleta(Producto producto, int cantidad, BigDecimal precioUnitario, BigDecimal subtotal) {
        this.producto = producto;
        this.nombreProducto = producto.getNombre();
        this.unidadVenta = producto.getUnidadVenta();
        this.imagen = producto.getImagen();
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.subtotal = subtotal;
    }

    public void setBoleta(Boleta boleta) { this.boleta = boleta; }
    public Long getId() { return id; }
    public Producto getProducto() { return producto; }
    public String getNombreProducto() { return nombreProducto; }
    public String getUnidadVenta() { return unidadVenta; }
    public String getImagen() { return imagen; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public Integer getCantidad() { return cantidad; }
    public BigDecimal getSubtotal() { return subtotal; }
}
