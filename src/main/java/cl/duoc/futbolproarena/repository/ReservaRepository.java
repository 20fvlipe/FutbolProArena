package cl.duoc.futbolproarena.repository;

import cl.duoc.futbolproarena.dao.ReservaDao;
import cl.duoc.futbolproarena.exception.DatosInvalidosException;
import cl.duoc.futbolproarena.exception.PersistenciaException;
import cl.duoc.futbolproarena.exception.ReglaNegocioException;
import cl.duoc.futbolproarena.model.EstadoReserva;
import cl.duoc.futbolproarena.model.Facturable;
import cl.duoc.futbolproarena.model.Reserva;
import cl.duoc.futbolproarena.model.ReservaFutbol11;
import cl.duoc.futbolproarena.model.ReservaFutbolito;
import cl.duoc.futbolproarena.model.TipoHorario;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class ReservaRepository {
    private final ReservaDao reservaDao;

    public ReservaRepository(ReservaDao reservaDao) {
        this.reservaDao = reservaDao;
    }

    public List<Reserva> obtenerTodas() throws PersistenciaException {
        return reservaDao.listarTodas();
    }

    public void registrarReserva(Reserva nueva)
            throws DatosInvalidosException, ReglaNegocioException, PersistenciaException {
        validarDatosReserva(nueva, true);
        if (reservaDao.buscarPorCodigo(nueva.getCodigo()).isPresent()) {
            throw new ReglaNegocioException("El código " + nueva.getCodigo() + " ya está registrado.");
        }
        validarDisponibilidadCancha(nueva);
        reservaDao.insertar(nueva);
    }
    public void validarReservaPrevia(Reserva reserva, boolean esNueva)
            throws DatosInvalidosException, ReglaNegocioException, PersistenciaException {
        validarDatosReserva(reserva, esNueva);
        if (esNueva && reservaDao.buscarPorCodigo(reserva.getCodigo()).isPresent()) {
            throw new ReglaNegocioException("El código " + reserva.getCodigo() + " ya está registrado.");
        }
        validarDisponibilidadCancha(reserva);
    }

    public void actualizarReserva(Reserva editada)
            throws DatosInvalidosException, ReglaNegocioException, PersistenciaException {
        validarDatosReserva(editada, false);
        validarDisponibilidadCancha(editada);
        reservaDao.actualizar(editada);
    }

    public EstadoReserva avanzarEstado(Reserva reserva)
            throws ReglaNegocioException, PersistenciaException {
        if (reserva.getEstado() == EstadoReserva.FINALIZADA) {
            throw new ReglaNegocioException("La reserva " + reserva.getCodigo() + " ya está FINALIZADA y no puede avanzar.");
        }
        EstadoReserva siguiente = reserva.getEstado().siguienteEstado();
        reservaDao.actualizarEstado(reserva.getCodigo(), siguiente);
        reserva.setEstado(siguiente);
        return siguiente;
    }

    public void eliminarReserva(String codigo) throws DatosInvalidosException, PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            throw new DatosInvalidosException("Debes seleccionar una reserva válida para eliminar.");
        }
        reservaDao.eliminar(codigo);
    }

    public boolean esClienteFrecuente(String rutCliente, List<Reserva> todas) {
        if (rutCliente == null) return false;
        long total = todas.stream()
                .filter(r -> r.getCliente() != null && rutCliente.equalsIgnoreCase(r.getCliente().getRut()))
                .count();
        return total >= Facturable.MINIMO_RESERVAS_FRECUENTE;
    }

    public int calcularTotalGeneral(List<Reserva> todas) {
        int suma = 0;
        for (Reserva r : todas) {
            boolean frecuente = esClienteFrecuente(r.getCliente().getRut(), todas);
            suma += r.calcularCostoFinal(frecuente);
        }
        return suma;
    }

    public String generarSiguienteCodigo(List<Reserva> existentes) {
        int max = 0;
        for (Reserva r : existentes) {
            String num = r.getCodigo().replace("RES-", "");
            try {
                int val = Integer.parseInt(num);
                if (val > max) max = val;
            } catch (NumberFormatException ignored) {
            }
        }
        return String.format("RES-%04d", max + 1);
    }

    private void validarDatosReserva(Reserva r, boolean esNueva)
            throws DatosInvalidosException, ReglaNegocioException {
        if (r == null) {
            throw new DatosInvalidosException("Los datos de la reserva son obligatorios.");
        }
        if (r.getCodigo() == null || !r.getCodigo().matches("^RES-[0-9]{4}$")) {
            throw new DatosInvalidosException("El código debe tener formato RES-0001.");
        }
        if (r.getCliente() == null || r.getCliente().getRut() == null) {
            throw new DatosInvalidosException("Debes seleccionar o registrar un cliente.");
        }
        if (r.getNombreEquipo() == null || r.getNombreEquipo().trim().length() < 2
                || r.getNombreEquipo().trim().length() > 40) {
            throw new DatosInvalidosException("El nombre del equipo debe tener entre 2 y 40 caracteres.");
        }
        if (r.getFechaPartido() == null) {
            throw new DatosInvalidosException("Debes indicar la fecha del partido.");
        }
        if (esNueva && r.getFechaPartido().isBefore(LocalDate.now())) {
            throw new ReglaNegocioException("No se pueden crear reservas con fecha anterior a hoy.");
        }
        if (r.getHoraInicio() == null) {
            throw new DatosInvalidosException("Debes seleccionar la hora de inicio.");
        }
        if (r.getHoraInicio() == null) {
            throw new DatosInvalidosException("Debes seleccionar la hora de inicio.");
        }
        r.setHorario(TipoHorario.desdeHora(r.getHoraInicio()));

        if (r.getNumeroCancha() < 1 || r.getNumeroCancha() > 8) {
            throw new DatosInvalidosException("El número de cancha debe estar entre 1 y 8.");
        }
        if (r instanceof ReservaFutbolito rf) {
            if (rf.getDuracionMinutos() != 60 && rf.getDuracionMinutos() != 80) {
                throw new DatosInvalidosException("En Futbolito la duración debe ser 60 u 80 minutos.");
            }
            if (rf.getCantidadPetos() < 0 || rf.getCantidadPetos() > 14) {
                throw new DatosInvalidosException("La cantidad de petos debe estar entre 0 y 14.");
            }
        } else if (r instanceof ReservaFutbol11 r11) {
            if (r11.getCategoria() == null || r11.getTipoSuperficie() == null) {
                throw new DatosInvalidosException("Debes elegir categoría y superficie para Fútbol 11.");
            }
            if (r11.getCantidadCamarines() < 0 || r11.getCantidadCamarines() > 2) {
                throw new DatosInvalidosException("La cantidad de camarines debe estar entre 0 y 2.");
            }
        }
    }

    private void validarDisponibilidadCancha(Reserva candidata)
            throws ReglaNegocioException, PersistenciaException {
        List<Reserva> existentes = reservaDao.listarTodas();
        LocalTime iniA = candidata.getHoraInicio();
        LocalTime finA = candidata.getHoraTermino();

        for (Reserva otra : existentes) {
            if (otra.getCodigo().equalsIgnoreCase(candidata.getCodigo())) {
                continue;
            }
            if (otra.getNumeroCancha() == candidata.getNumeroCancha()
                    && otra.getFechaPartido().equals(candidata.getFechaPartido())) {
                LocalTime iniB = otra.getHoraInicio();
                LocalTime finB = otra.getHoraTermino();
                boolean seSolapan = iniA.isBefore(finB) && finA.isAfter(iniB);
                if (seSolapan) {
                    throw new ReglaNegocioException(String.format(
                            "La cancha %d ya está ocupada el %s en el bloque %s (%s).",
                            otra.getNumeroCancha(), otra.getFechaPartido(),
                            otra.getBloqueHorarioFormateado(), otra.getCodigo()));
                }
            }
        }
    }
}
