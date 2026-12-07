package cl.duoc.cumbrerent.dao;

import cl.duoc.cumbrerent.model.EquipoOutdoor;
import java.sql.SQLException;
import java.util.List;

public interface EquipoDao {
    List<EquipoOutdoor> listarTodos() throws SQLException;
    EquipoOutdoor buscarPorCodigo(String codigo) throws SQLException;
    boolean insertar(EquipoOutdoor equipo) throws SQLException;
    boolean actualizar(EquipoOutdoor equipo) throws SQLException;
    boolean eliminar(String codigo) throws SQLException;
    int contarPorCliente(String rutCliente) throws SQLException;
}
