package taller.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Conexion {
    // Se leen del sistema para no subir claves a Git
    private static final String URL =
            System.getenv().getOrDefault("TALLER_DB_URL", "jdbc:oracle:thin:@localhost:1521/XEPDB1");
    private static final String USUARIO = System.getenv().getOrDefault("TALLER_DB_USER", "taller");
    private static final String CLAVE = System.getenv().getOrDefault("TALLER_DB_PASSWORD", "");

    private Conexion() { }

    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void cerrar(Connection con) {
        if (con != null) {
            try {
                con.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }
}