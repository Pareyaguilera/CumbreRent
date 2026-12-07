package cl.duoc.cumbrerent.dao;

import cl.duoc.cumbrerent.model.Cliente;
import java.sql.SQLException;
import java.util.List;

public interface ClienteDao {
    List<Cliente> listarTodos() throws SQLException;
    Cliente buscarPorRut(String rut) throws SQLException;
    boolean insertar(Cliente cliente) throws SQLException;
    boolean actualizar(Cliente cliente) throws SQLException;
    boolean eliminar(String rut) throws SQLException;
}
