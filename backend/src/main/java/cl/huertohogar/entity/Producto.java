package cl.huertohogar.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;

@Entity
@Table(name = "productos", uniqueConstraints = @UniqueConstraint(name = "uk_producto_nombre", columnNames = "nombre"))
public class Producto {
    @Id
    @Column(length = 40)
    private String id;

    @Column(nullable = false, length = 140)
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(length = 80)
    private String unidadVenta;

    @Column(nullable = false)
    private Integer stock;

    @Column(length = 40)
    private String unidadStock;

    @Column(length = 2000)
    private String descripcion;

    @Column(length = 120)
    private String origen;

    @Column(length = 500)
    private String imagen;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(nullable = false)
    private boolean proximo;

    @Column(precision = 12, scale = 2)
    private BigDecimal precioOferta;

    protected Producto() {
    }

    public Producto(String id, String nombre, Categoria categoria, BigDecimal precio, String unidadVenta,
                    Integer stock, String unidadStock, String descripcion, String origen, String imagen,
                    boolean activo, boolean proximo, BigDecimal precioOferta) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.unidadVenta = unidadVenta;
        this.stock = stock;
        this.unidadStock = unidadStock;
        this.descripcion = descripcion;
        this.origen = origen;
        this.imagen = imagen;
        this.activo = activo;
        this.proximo = proximo;
        this.precioOferta = precioOferta;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public String getUnidadVenta() { return unidadVenta; }
    public void setUnidadVenta(String unidadVenta) { this.unidadVenta = unidadVenta; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public String getUnidadStock() { return unidadStock; }
    public void setUnidadStock(String unidadStock) { this.unidadStock = unidadStock; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public boolean isProximo() { return proximo; }
    public void setProximo(boolean proximo) { this.proximo = proximo; }
    public BigDecimal getPrecioOferta() { return precioOferta; }
    public void setPrecioOferta(BigDecimal precioOferta) { this.precioOferta = precioOferta; }
}
