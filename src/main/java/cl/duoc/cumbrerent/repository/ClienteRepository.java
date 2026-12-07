package cl.duoc.cumbrerent.repository;

import cl.duoc.cumbrerent.dao.ClienteDao;
import cl.duoc.cumbrerent.model.Cliente;

import java.sql.SQLException;
import java.util.List;

public class ClienteRepository {

    private final ClienteDao clienteDao;

    public ClienteRepository(ClienteDao clienteDao) {
        this.clienteDao = clienteDao;
    }

    public List<Cliente> listarTodos() throws SQLException {
        return clienteDao.listarTodos();
    }

    public Cliente buscarPorRut(String rut) throws SQLException {
        if (rut == null || rut.trim().isEmpty()) {
            return null;
        }
        return clienteDao.buscarPorRut(rut);
    }

    public boolean registrar(Cliente cliente) throws SQLException {
        if (clienteDao.buscarPorRut(cliente.getRut()) != null) {
            throw new IllegalArgumentException(
                    "Ya existe un cliente registrado con el RUT " + cliente.getRut() + "."
            );
        }
        return clienteDao.insertar(cliente);
    }

    public boolean actualizar(Cliente cliente) throws SQLException {
        if (clienteDao.buscarPorRut(cliente.getRut()) == null) {
            throw new IllegalArgumentException(
                    "No se encontró un cliente con el RUT " + cliente.getRut() + "."
            );
        }
        return clienteDao.actualizar(cliente);
    }

    public boolean eliminar(String rut) throws SQLException {
        return clienteDao.eliminar(rut);
    }
}