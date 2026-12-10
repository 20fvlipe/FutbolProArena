package cl.duoc.futbolproarena.repository;

import cl.duoc.futbolproarena.dao.ClienteDao;
import cl.duoc.futbolproarena.exception.DatosInvalidosException;
import cl.duoc.futbolproarena.exception.PersistenciaException;
import cl.duoc.futbolproarena.exception.ReglaNegocioException;
import cl.duoc.futbolproarena.model.Cliente;

import java.util.List;
import java.util.Optional;

public class ClienteRepository {
    private final ClienteDao clienteDao;

    public ClienteRepository(ClienteDao clienteDao) {
        this.clienteDao = clienteDao;
    }

    public List<Cliente> obtenerTodos() throws PersistenciaException {
        return clienteDao.listarTodos();
    }

    public Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException {
        return clienteDao.buscarPorRut(rut);
    }

    public void registrarCliente(Cliente cliente)
            throws DatosInvalidosException, ReglaNegocioException, PersistenciaException {
        validarCliente(cliente);
        if (clienteDao.buscarPorRut(cliente.getRut()).isPresent()) {
            throw new ReglaNegocioException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        clienteDao.insertar(cliente);
    }

    public void actualizarCliente(Cliente cliente)
            throws DatosInvalidosException, PersistenciaException {
        validarCliente(cliente);
        clienteDao.actualizar(cliente);
    }

    public void eliminarCliente(String rut) throws DatosInvalidosException, PersistenciaException {
        if (rut == null || rut.isBlank()) {
            throw new DatosInvalidosException("Debes seleccionar un cliente válido para eliminar.");
        }
        clienteDao.eliminar(rut);
    }

    private void validarCliente(Cliente c) throws DatosInvalidosException {
        if (c == null) {
            throw new DatosInvalidosException("Los datos del cliente son obligatorios.");
        }
        if (c.getRut() == null || !c.getRut().matches("^[0-9]{7,8}-[0-9Kk]$")) {
            throw new DatosInvalidosException("El RUT debe ir sin puntos y con guion (ej: 18452310-4).");
        }
        if (c.getNombreCompleto() == null || c.getNombreCompleto().trim().length() < 3
                || c.getNombreCompleto().trim().length() > 60) {
            throw new DatosInvalidosException("El nombre del cliente debe tener entre 3 y 60 caracteres.");
        }
        if (c.getTelefono() == null || !c.getTelefono().matches("^[0-9]{9}$")) {
            throw new DatosInvalidosException("El teléfono debe contener exactamente 9 dígitos numéricos.");
        }
    }
}