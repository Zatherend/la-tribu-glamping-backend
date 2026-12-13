package cl.duoc.latribuglamping.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "reservas")
public class Reserva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codigoReserva;

    private Long experienciaId;
    private String nombreExperiencia;
    private Integer precioNoche;

    @Column(nullable = false)
    private LocalDate checkIn;

    @Column(nullable = false)
    private LocalDate checkOut;

    private Integer noches;
    private Integer total;
    private String metodoPago;

    @Column(nullable = false)
    private String clienteNombre;

    @Column(nullable = false)
    private String clienteCorreo;

    private String clienteTelefono;
    private String region;
    private String comuna;
    private String direccion;

    @Column(length = 500)
    private String notasEspeciales;

    @Column(nullable = false)
    private String estado; // PENDIENTE_PAGO, PAGADA, RECHAZADA, CANCELADA

    private String tokenWebpay;
    private String codigoAutorizacion;
    private String ultimosDigitosTarjeta;
    private String tipoPagoWebpay;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigoReserva() { return codigoReserva; }
    public void setCodigoReserva(String codigoReserva) { this.codigoReserva = codigoReserva; }
    public Long getExperienciaId() { return experienciaId; }
    public void setExperienciaId(Long experienciaId) { this.experienciaId = experienciaId; }
    public String getNombreExperiencia() { return nombreExperiencia; }
    public void setNombreExperiencia(String nombreExperiencia) { this.nombreExperiencia = nombreExperiencia; }
    public Integer getPrecioNoche() { return precioNoche; }
    public void setPrecioNoche(Integer precioNoche) { this.precioNoche = precioNoche; }
    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }
    public Integer getNoches() { return noches; }
    public void setNoches(Integer noches) { this.noches = noches; }
    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }
    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }
    public String getClienteCorreo() { return clienteCorreo; }
    public void setClienteCorreo(String clienteCorreo) { this.clienteCorreo = clienteCorreo; }
    public String getClienteTelefono() { return clienteTelefono; }
    public void setClienteTelefono(String clienteTelefono) { this.clienteTelefono = clienteTelefono; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getComuna() { return comuna; }
    public void setComuna(String comuna) { this.comuna = comuna; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getNotasEspeciales() { return notasEspeciales; }
    public void setNotasEspeciales(String notasEspeciales) { this.notasEspeciales = notasEspeciales; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getTokenWebpay() { return tokenWebpay; }
    public void setTokenWebpay(String tokenWebpay) { this.tokenWebpay = tokenWebpay; }
    public String getCodigoAutorizacion() { return codigoAutorizacion; }
    public void setCodigoAutorizacion(String codigoAutorizacion) { this.codigoAutorizacion = codigoAutorizacion; }
    public String getUltimosDigitosTarjeta() { return ultimosDigitosTarjeta; }
    public void setUltimosDigitosTarjeta(String ultimosDigitosTarjeta) { this.ultimosDigitosTarjeta = ultimosDigitosTarjeta; }
    public String getTipoPagoWebpay() { return tipoPagoWebpay; }
    public void setTipoPagoWebpay(String tipoPagoWebpay) { this.tipoPagoWebpay = tipoPagoWebpay; }
}
