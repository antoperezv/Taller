package taller.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import taller.modelo.*;

public class VehiculoDaoJdbc implements VehiculoDao {
    @Override
    public List<Vehiculo> listar() {
        String sql = "SELECT v.patente, v.tipo, v.marca, c.rut, c.nombre "
                + "FROM vehiculo v JOIN cliente c ON c.rut = v.rut ORDER BY v.patente";
        List<Vehiculo> lista = new ArrayList<>();
        try (Connection con = Conexion.obtener();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente c = new Cliente(rs.getString("rut"), rs.getString("nombre"));
                String patente = rs.getString("patente");
                String marca = rs.getString("marca");
                lista.add("Moto".equals(rs.getString("tipo"))
                        ? new Moto(patente, marca, c) : new Auto(patente, marca, c));
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudieron leer los vehículos. " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void insertar(Vehiculo v) {
        Connection con = null;
        try {
            con = Conexion.obtener();
            con.setAutoCommit(false); // cliente y vehículo: o se guardan ambos o ninguno
            String nombreActual = buscarNombreCliente(con, v.getDuenio().getRut());
            if (nombreActual == null) {
                Sql.ejecutar(con, "INSERT INTO cliente (rut, nombre) VALUES (?, ?)",
                        v.getDuenio().getRut(), v.getDuenio().getNombre());
            } else if (!nombreActual.equalsIgnoreCase(v.getDuenio().getNombre())) {
                throw new DatosException("Ese RUT ya está registrado a nombre de "
                        + nombreActual + ".", null);
            }
            Sql.ejecutar(con, "INSERT INTO vehiculo (patente, tipo, marca, rut) VALUES (?, ?, ?, ?)",
                    v.getPatente(), v.getTipo(), v.getMarca(), v.getDuenio().getRut());
            con.commit();
        } catch (SQLIntegrityConstraintViolationException e) {
            deshacer(con);
            throw new DatosException("La patente ya está registrada.", e);
        } catch (SQLException e) {
            deshacer(con);
            throw new DatosException("No se pudo registrar: " + e.getMessage(), e);
        } finally {
            Conexion.cerrar(con); // cerrar sin commit descarta los cambios
        }
    }

    private void deshacer(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException e) {
                System.err.println("No se pudo deshacer: " + e.getMessage());
            }
        }
    }

    private String buscarNombreCliente(Connection con, String rut) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT nombre FROM cliente WHERE rut = ?")) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("nombre") : null;
            }
        }
    }

    @Override
    public void actualizar(Vehiculo v) {
        Connection con = null;
        try {
            con = Conexion.obtener();
            con.setAutoCommit(false); // Oracle no permite UPDATE con JOIN: son dos sentencias
            Sql.ejecutar(con, "UPDATE vehiculo SET marca = ? WHERE patente = ?",
                    v.getMarca(), v.getPatente());
            Sql.ejecutar(con, "UPDATE cliente SET nombre = ? WHERE rut = ?",
                    v.getDuenio().getNombre(), v.getDuenio().getRut());
            con.commit();
        } catch (SQLException e) {
            deshacer(con);
            throw new DatosException("No se pudo actualizar: " + e.getMessage(), e);
        } finally {
            Conexion.cerrar(con);
        }
    }

    @Override
    public void eliminar(String patente) {
        Sql.ejecutar("DELETE FROM vehiculo WHERE patente = ?", patente);
    }
}