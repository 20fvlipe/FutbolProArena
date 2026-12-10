package cl.duoc.futbolproarena.dao;

import cl.duoc.futbolproarena.exception.PersistenciaException;
import cl.duoc.futbolproarena.model.EstadoReserva;
import cl.duoc.futbolproarena.model.Reserva;
import java.util.List;
import java.util.Optional;

public interface ReservaDao {
    List<Reserva> listarTodas() throws PersistenciaException;
    Optional<Reserva> buscarPorCodigo(String codigo) throws PersistenciaException;
    void insertar(Reserva reserva) throws PersistenciaException;
    void actualizar(Reserva reserva) throws PersistenciaException;
    void actualizarEstado(String codigo, EstadoReserva nuevoEstado) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
