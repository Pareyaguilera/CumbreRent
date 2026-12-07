package cl.duoc.cumbrerent.repository;

import cl.duoc.cumbrerent.dao.EquipoDao;
import cl.duoc.cumbrerent.model.EquipoOutdoor;

import java.sql.SQLException;
import java.util.List;

public class EquipoRepository {

    private final EquipoDao equipoDao;

    public EquipoRepository(EquipoDao equipoDao) {
        this.equipoDao = equipoDao;
    }

    public List<EquipoOutdoor> listarTodos() throws SQLException {
        return equipoDao.listarTodos();
    }

    public EquipoOutdoor buscarPorCodigo(String codigo) throws SQLException {
        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }
        return equipoDao.buscarPorCodigo(codigo);
    }

    public boolean registrar(EquipoOutdoor equipo) throws SQLException {
        if (equipoDao.buscarPorCodigo(equipo.getCodigo()) != null) {
            throw new IllegalArgumentException(
                    "Ya existe un equipo registrado con el código " + equipo.getCodigo() + "."
            );
        }
        return equipoDao.insertar(equipo);
    }

    public boolean actualizar(EquipoOutdoor equipo) throws SQLException {
        if (equipoDao.buscarPorCodigo(equipo.getCodigo()) == null) {
            throw new IllegalArgumentException(
                    "No se encontró un equipo con el código " + equipo.getCodigo() + "."
            );
        }
        return equipoDao.actualizar(equipo);
    }

    public boolean eliminar(String codigo) throws SQLException {
        return equipoDao.eliminar(codigo);
    }

    public int contarPorCliente(String rutCliente) throws SQLException {
        return equipoDao.contarPorCliente(rutCliente);
    }

    // Calcula el costo final consultando a la BD (regla R4)
    public int calcularCostoFinal(EquipoOutdoor equipo) throws SQLException {
        int cantidad = equipoDao.contarPorCliente(equipo.getCliente().getRut());
        return equipo.calcularCostoFinal(cantidad);
    }

    // Sobrecarga pensada para la TableView: cuenta en la lista cargada sin hacer múltiples consultas SQL
    public int calcularCostoFinal(EquipoOutdoor equipo, List<EquipoOutdoor> equiposCargados) {
        String rut = equipo.getCliente().getRut();
        int cantidad = 0;
        for (EquipoOutdoor item : equiposCargados) {
            if (item.getCliente().getRut().equals(rut)) {
                cantidad++;
            }
        }
        return equipo.calcularCostoFinal(cantidad);
    }
}
