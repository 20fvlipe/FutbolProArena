package cl.duoc.futbolproarena.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class ReservaFutbol11 extends Reserva {
    public static final int RECARGO_NOCTURNO = 12000;
    public static final int VALOR_ARBITRO = 20000;
    public static final int VALOR_POR_CAMARIN = 8000;

    private CategoriaFutbol11 categoria;
    private TipoSuperficie tipoSuperficie;
    private boolean incluyeArbitro;
    private int cantidadCamarines;

    public ReservaFutbol11(String codigo, Cliente cliente, String nombreEquipo,
                           LocalDate fechaPartido, LocalTime horaInicio,
                           TipoHorario horario, int numeroCancha, EstadoReserva estado,
                           CategoriaFutbol11 categoria, TipoSuperficie tipoSuperficie,
                           boolean incluyeArbitro, int cantidadCamarines) {
        super(codigo, cliente, nombreEquipo, fechaPartido, horaInicio, horario, numeroCancha, estado);
        this.categoria = categoria;
        this.tipoSuperficie = tipoSuperficie;
        this.incluyeArbitro = incluyeArbitro;
        this.cantidadCamarines = cantidadCamarines;
    }

    @Override
    public String getTipoModalidad() {
        return "Fútbol 11";
    }

    @Override
    public int getDuracionMinutos() {
        return categoria.getDuracionMinutos();
    }

    public CategoriaFutbol11 getCategoria() { return categoria; }
    public void setCategoria(CategoriaFutbol11 categoria) { this.categoria = categoria; }

    public TipoSuperficie getTipoSuperficie() { return tipoSuperficie; }
    public void setTipoSuperficie(TipoSuperficie tipoSuperficie) { this.tipoSuperficie = tipoSuperficie; }

    public boolean isIncluyeArbitro() { return incluyeArbitro; }
    public void setIncluyeArbitro(boolean incluyeArbitro) { this.incluyeArbitro = incluyeArbitro; }

    public int getCantidadCamarines() { return cantidadCamarines; }
    public void setCantidadCamarines(int cantidadCamarines) { this.cantidadCamarines = cantidadCamarines; }

    @Override
    public int calcularCostoSinDescuento() {
        int base = categoria.getTarifaBase();
        int recargoSuperficie = tipoSuperficie.getRecargoF11();
        int recargoHorario = (getHorario() == TipoHorario.NOCTURNO) ? RECARGO_NOCTURNO : 0;
        int costoArbitro = incluyeArbitro ? VALOR_ARBITRO : 0;
        int costoCamarines = cantidadCamarines * VALOR_POR_CAMARIN;
        return base + recargoSuperficie + recargoHorario + costoArbitro + costoCamarines;
    }

    @Override
    public String getDetalleEspecifico() {
        String catNombre = categoria.name().charAt(0) + categoria.name().substring(1).toLowerCase();
        String mitades = (categoria.getDuracionMinutos() / 2) + "+" + (categoria.getDuracionMinutos() / 2) + "m";
        String arbitroTxt = incluyeArbitro ? "Árbitro sí" : "Sin árbitro";
        return catNombre + " (" + mitades + ") | " + tipoSuperficie.getEtiqueta()
                + " | " + arbitroTxt + " | Camarines: " + cantidadCamarines;
    }
}
