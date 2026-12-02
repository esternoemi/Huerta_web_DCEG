package cl.huertohogar.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "boletas")
public class Boleta {
    @Id
    @Column(length = 50)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 30)
    private String estado;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Column(nullable = false)
    private Instant creadoEn;

    @Column(nullable = false, length = 180)
    private String calle;

    @Column(length = 80)
    private String departamento;

    @Column(nullable = false, length = 100)
    private String region;

    @Column(nullable = false, length = 100)
    private String comuna;

    @Column(length = 500)
    private String indicaciones;

    @OneToMany(mappedBy = "boleta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleBoleta> detalles = new ArrayList<>();

    protected Boleta() {
    }

    public Boleta(String id, Usuario usuario, BigDecimal total, Instant creadoEn, String calle,
                  String departamento, String region, String comuna, String indicaciones) {
        this.id = id;
        this.usuario = usuario;
        this.total = total;
        this.creadoEn = creadoEn;
        this.calle = calle;
        this.departamento = departamento;
        this.region = region;
        this.comuna = comuna;
        this.indicaciones = indicaciones;
        this.estado = "recibida";
    }

    public void agregarDetalle(DetalleBoleta detalle) {
        detalles.add(detalle);
        detalle.setBoleta(this);
    }

    public String getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public String getEstado() { return estado; }
    public BigDecimal getTotal() { return total; }
    public Instant getCreadoEn() { return creadoEn; }
    public String getCalle() { return calle; }
    public String getDepartamento() { return departamento; }
    public String getRegion() { return region; }
    public String getComuna() { return comuna; }
    public String getIndicaciones() { return indicaciones; }
    public List<DetalleBoleta> getDetalles() { return detalles; }
}
