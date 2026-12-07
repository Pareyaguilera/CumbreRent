package cl.duoc.cumbrerent.dao;

import cl.duoc.cumbrerent.model.Carpa;
import cl.duoc.cumbrerent.model.Cliente;
import cl.duoc.cumbrerent.model.EquipoOutdoor;
import cl.duoc.cumbrerent.model.SacoDeDormir;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MySqlEquipoDao implements EquipoDao {

    private static final String SQL_BASE_SELECT = """
            SELECT e.codigo, e.tipo, e.marca, e.modelo, e.peso_kg, e.dias_arriendo, e.estado,
                   c.rut, c.nombre_completo, c.telefono,
                   cp.capacidad_personas, cp.temporada,
                   sd.temp_minima_c, sd.tipo_relleno
            FROM equipo_outdoor e
            INNER JOIN cliente c ON e.cliente_rut = c.rut
            LEFT JOIN carpa cp ON e.codigo = cp.codigo_equipo
            LEFT JOIN saco_dormir sd ON e.codigo = sd.codigo_equipo
            """;

    @Override
    public List<EquipoOutdoor> listarTodos() throws SQLException {
        String sql = SQL_BASE_SELECT + " ORDER BY e.codigo";
        List<EquipoOutdoor> equipos = new ArrayList<>();

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                equipos.add(mapearEquipo(rs));
            }
        }
        return equipos;
    }

    @Override
    public EquipoOutdoor buscarPorCodigo(String codigo) throws SQLException {
        String sql = SQL_BASE_SELECT + " WHERE e.codigo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearEquipo(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean insertar(EquipoOutdoor equipo) throws SQLException {
        String sqlEquipo = """
                INSERT INTO equipo_outdoor
                (codigo, tipo, marca, modelo, peso_kg, dias_arriendo, estado, cliente_rut)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            int filasEquipo;
            try (PreparedStatement ps = conn.prepareStatement(sqlEquipo)) {
                ps.setString(1, equipo.getCodigo());
                ps.setString(2, equipo.getTipo());
                ps.setString(3, equipo.getMarca());
                ps.setString(4, equipo.getModelo());
                ps.setDouble(5, equipo.getPesoKg());
                ps.setInt(6, equipo.getDiasArriendo());
                ps.setString(7, equipo.getEstado());
                ps.setString(8, equipo.getCliente().getRut());
                filasEquipo = ps.executeUpdate();
            }

            int filasSubtipo = insertarSubtipo(conn, equipo);

            if (filasEquipo > 0 && filasSubtipo > 0) {
                conn.commit();
                return true;
            }
            conn.rollback();
            return false;

        } catch (SQLException e) {
            hacerRollback(conn);
            throw e;
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public boolean actualizar(EquipoOutdoor equipo) throws SQLException {
        String sqlEquipo = """
                UPDATE equipo_outdoor
                SET marca = ?, modelo = ?, peso_kg = ?, dias_arriendo = ?, estado = ?, cliente_rut = ?
                WHERE codigo = ?
                """;

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            int filasEquipo;
            try (PreparedStatement ps = conn.prepareStatement(sqlEquipo)) {
                ps.setString(1, equipo.getMarca());
                ps.setString(2, equipo.getModelo());
                ps.setDouble(3, equipo.getPesoKg());
                ps.setInt(4, equipo.getDiasArriendo());
                ps.setString(5, equipo.getEstado());
                ps.setString(6, equipo.getCliente().getRut());
                ps.setString(7, equipo.getCodigo());
                filasEquipo = ps.executeUpdate();
            }

            int filasSubtipo = actualizarSubtipo(conn, equipo);

            if (filasEquipo > 0 && filasSubtipo > 0) {
                conn.commit();
                return true;
            }
            conn.rollback();
            return false;

        } catch (SQLException e) {
            hacerRollback(conn);
            throw e;
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM equipo_outdoor WHERE codigo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo.trim().toUpperCase());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public int contarPorCliente(String rutCliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM equipo_outdoor WHERE cliente_rut = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rutCliente.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    // --- Métodos auxiliares privados ---

    private int insertarSubtipo(Connection conn, EquipoOutdoor equipo) throws SQLException {
        if (equipo instanceof Carpa carpa) {
            String sql = "INSERT INTO carpa (codigo_equipo, capacidad_personas, temporada) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, carpa.getCodigo());
                ps.setInt(2, carpa.getCapacidadPersonas());
                ps.setString(3, carpa.getTemporada());
                return ps.executeUpdate();
            }
        } else if (equipo instanceof SacoDeDormir saco) {
            String sql = "INSERT INTO saco_dormir (codigo_equipo, temp_minima_c, tipo_relleno) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, saco.getCodigo());
                ps.setInt(2, saco.getTempMinimaC());
                ps.setString(3, saco.getTipoRelleno());
                return ps.executeUpdate();
            }
        }
        throw new IllegalArgumentException("Tipo de equipo no soportado: " + equipo.getTipo());
    }

    private int actualizarSubtipo(Connection conn, EquipoOutdoor equipo) throws SQLException {
        if (equipo instanceof Carpa carpa) {
            String sql = "UPDATE carpa SET capacidad_personas = ?, temporada = ? WHERE codigo_equipo = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, carpa.getCapacidadPersonas());
                ps.setString(2, carpa.getTemporada());
                ps.setString(3, carpa.getCodigo());
                return ps.executeUpdate();
            }
        } else if (equipo instanceof SacoDeDormir saco) {
            String sql = "UPDATE saco_dormir SET temp_minima_c = ?, tipo_relleno = ? WHERE codigo_equipo = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, saco.getTempMinimaC());
                ps.setString(2, saco.getTipoRelleno());
                ps.setString(3, saco.getCodigo());
                return ps.executeUpdate();
            }
        }
        throw new IllegalArgumentException("Tipo de equipo no soportado: " + equipo.getTipo());
    }

    private EquipoOutdoor mapearEquipo(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );

        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        double pesoKg = rs.getDouble("peso_kg");
        int diasArriendo = rs.getInt("dias_arriendo");
        String estado = rs.getString("estado");

        if ("Carpa".equals(tipo)) {
            return new Carpa(
                    codigo, marca, modelo, pesoKg, diasArriendo, estado, cliente,
                    rs.getInt("capacidad_personas"),
                    rs.getString("temporada")
            );
        } else if ("Saco de dormir".equals(tipo)) {
            return new SacoDeDormir(
                    codigo, marca, modelo, pesoKg, diasArriendo, estado, cliente,
                    rs.getInt("temp_minima_c"),
                    rs.getString("tipo_relleno")
            );
        }
        throw new SQLException("Tipo de equipo desconocido en BD: " + tipo);
    }

    private void hacerRollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // Se ignora si la conexión ya falló
            }
        }
    }
}
