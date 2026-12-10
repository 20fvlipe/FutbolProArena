package cl.duoc.futbolproarena.dao;

import cl.duoc.futbolproarena.exception.PersistenciaException;
import cl.duoc.futbolproarena.model.Cliente;
import java.util.List;
import java.util.Optional;

public interface ClienteDao {
    List<Cliente> listarTodos() throws PersistenciaException;
    Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException;
    void insertar(Cliente cliente) throws PersistenciaException;
    void actualizar(Cliente cliente) throws PersistenciaException;
    void eliminar(String rut) throws PersistenciaException;
}
