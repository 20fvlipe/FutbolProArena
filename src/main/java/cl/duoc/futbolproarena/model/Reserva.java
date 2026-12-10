package cl.duoc.futbolproarena.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public abstract class Reserva implements Facturable {
    public static final int TOLERANCIA_ATRASO_MINUTOS = 10;
    private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private String codigo;
    private Cliente cliente;
    private String nombreEquipo;
    private LocalDate fechaPartido;
    private LocalTime horaInicio;
    private TipoHorario horario;
    private int numeroCancha;
    private EstadoReserva estado;

    protected Reserva(String codigo, Cliente cliente, String nombreEquipo,
                      LocalDate fechaPartido, LocalTime horaInicio,
                      TipoHorario horario, int numeroCancha, EstadoReserva estado) {
        this.codigo = codigo;
        this.cliente = cliente;
        this.nombreEquipo = nombreEquipo;
        this.fechaPartido = fechaPartido;
        this.horaInicio = horaInicio;
        this.horario = horario;
        this.numeroCancha = numeroCancha;
        this.estado = estado;
    }

    public abstract String getTipoModalidad();

    public abstract int getDuracionMinutos();

    public abstract String getDetalleEspecifico();

    public LocalTime getHoraTermino() {
        return horaInicio.plusMinutes(getDuracionMinutos());
    }

    public LocalTime getHoraLimiteTolerancia() {
        return horaInicio.plusMinutes(TOLERANCIA_ATRASO_MINUTOS);
    }

    public String getBloqueHorarioFormateado() {
        return horaInicio.format(HORA_FMT) + " - " + getHoraTermino().format(HORA_FMT);
    }

    public int calcularCostoFinal() {
        return calcularCostoFinal(false);
    }

    @Override
    public int calcularCostoFinal(boolean esClienteFrecuente) {
        int subtotal = calcularCostoSinDescuento();
        if (esClienteFrecuente) {
            return (int) Math.round(subtotal * (1.0 - PORCENTAJE_DESCUENTO_FRECUENTE));
        }
        return subtotal;
    }

    public String generarResumenCobro() {
        return generarResumenCobro(false);
    }

    @Override
    public String generarResumenCobro(boolean esClienteFrecuente) {
        int subtotal = calcularCostoSinDescuento();
        int total = calcularCostoFinal(esClienteFrecuente);
        String descTexto = esClienteFrecuente
                ? " | Dcto. frecuente 10%: -$" + String.format("%,d", subtotal - total)
                : "";
        return String.format(
                "%s [%s] | Bloque: %s (Tolerancia hasta %s) | %s | Subtotal: $%,d",
                codigo, getTipoModalidad(), getBloqueHorarioFormateado(),
                getHoraLimiteTolerancia().format(HORA_FMT), getDetalleEspecifico(), subtotal)
                + descTexto
                + String.format(" | Total: $%,d", total);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getNombreEquipo() {
        return nombreEquipo;
    }

    public void setNombreEquipo(String nombreEquipo) {
        this.nombreEquipo = nombreEquipo;
    }

    public LocalDate getFechaPartido() {
        return fechaPartido;
    }

    public void setFechaPartido(LocalDate fechaPartido) {
        this.fechaPartido = fechaPartido;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public TipoHorario getHorario() {
        return horario;
    }

    public void setHorario(TipoHorario horario) {
        this.horario = horario;
    }

    public int getNumeroCancha() {
        return numeroCancha;
    }

    public void setNumeroCancha(int numeroCancha) {
        this.numeroCancha = numeroCancha;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public void setEstado(EstadoReserva estado) {
        this.estado = estado;
    }
}