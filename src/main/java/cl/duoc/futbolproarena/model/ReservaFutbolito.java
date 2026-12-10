package cl.duoc.futbolproarena.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class ReservaFutbolito extends Reserva {
    public static final int TARIFA_60_MIN = 25000;
    public static final int TARIFA_80_MIN = 32000;
    public static final int RECARGO_NOCTURNO = 5000;
    public static final int VALOR_POR_PETO = 500;

    private int duracionMinutos;
    private int cantidadPetos;

    public ReservaFutbolito(String codigo, Cliente cliente, String nombreEquipo,
                            LocalDate fechaPartido, LocalTime horaInicio,
                            TipoHorario horario, int numeroCancha, EstadoReserva estado,
                            int duracionMinutos, int cantidadPetos) {
        super(codigo, cliente, nombreEquipo, fechaPartido, horaInicio, horario, numeroCancha, estado);
        this.duracionMinutos = duracionMinutos;
        this.cantidadPetos = cantidadPetos;
    }

    @Override
    public String getTipoModalidad() {
        return "Futbolito";
    }

    @Override
    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }

    public int getCantidadPetos() {
        return cantidadPetos;
    }

    public void setCantidadPetos(int cantidadPetos) {
        this.cantidadPetos = cantidadPetos;
    }

    @Override
    public int calcularCostoSinDescuento() {
        int base = (duracionMinutos == 80) ? TARIFA_80_MIN : TARIFA_60_MIN;
        int recargoHorario = (getHorario() == TipoHorario.NOCTURNO) ? RECARGO_NOCTURNO : 0;
        int costoPetos = cantidadPetos * VALOR_POR_PETO;
        return base + recargoHorario + costoPetos;
    }

    @Override
    public String getDetalleEspecifico() {
        return duracionMinutos + " min | Pasto sintético | Petos: " + cantidadPetos;
    }
}
