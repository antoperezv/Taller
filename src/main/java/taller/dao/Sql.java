package taller.dao;

import taller.modelo.DatosException;

import java.sql.*;

final class Sql {
    private Sql() { }

    /** Ejecuta una escritura parametrizada y verifica las filas afectadas. */
    static void ejecutar(Connection con, String sql, Object... valores) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) {
                ps.setObject(i + 1, valores[i]);
            }
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Ninguna fila afectada.");
            }
        }
    }

    static void ejecutar(String sql, Object... valores) {
        try (Connection con = Conexion.obtener()) {
            ejecutar(con, sql, valores);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DatosException("Dato duplicado o registro en uso.", e);
        } catch (SQLException e) {
            throw new DatosException("No se pudo guardar: " + e.getMessage(), e);
        }
    }
}