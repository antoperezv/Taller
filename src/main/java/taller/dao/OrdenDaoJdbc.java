package taller.dao;

import java.sql.*;
import java.util.*;
import taller.modelo.*;

public class OrdenDaoJdbc implements OrdenDao {
    @Override
    public List<Mecanico> listarMecanicos() {
        List<Mecanico> lista = new ArrayList<>();
        try (Connection con = Conexion.obtener();
                PreparedStatement ps = con.prepareStatement("SELECT id, nombre FROM mecanico");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Mecanico(rs.getInt("id"), rs.getString("nombre")));
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudieron leer los mecánicos.", e);
        }
        return lista;
    }

    @Override
    public List<OrdenTrabajo> listar(List<Vehiculo> vehiculos) {
        Map<String, Vehiculo> porPatente = new HashMap<>();
        vehiculos.forEach(v -> porPatente.put(v.getPatente(), v));
        Map<Integer, Mecanico> porId = new HashMap<>();
        listarMecanicos().forEach(m -> porId.put(m.getId(), m));
        List<OrdenTrabajo> lista = new ArrayList<>();
        try (Connection con = Conexion.obtener();
                PreparedStatement ps = con.prepareStatement(
                        "SELECT id, patente, mecanico_id, cerrada FROM orden ORDER BY id");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                OrdenTrabajo o = new OrdenTrabajo(rs.getInt("id"),
                        porPatente.get(rs.getString("patente")), porId.get(rs.getInt("mecanico_id")));
                cargarServicios(con, o);
                if (rs.getBoolean("cerrada")) {
                    o.cerrar();
                }
                lista.add(o);
            }
        } catch (SQLException | OrdenCerradaException e) {
            throw new DatosException("No se pudieron leer las órdenes.", e);
        }
        return lista;
    }

    private void cargarServicios(Connection con, OrdenTrabajo o)
            throws SQLException, OrdenCerradaException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT nombre, precio FROM servicio WHERE orden_id = ?")) {
            ps.setInt(1, o.getNumero());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    o.agregarServicio(rs.getString("nombre"), rs.getInt("precio"));
                }
            }
        }
    }

    @Override
    public void insertar(String patente, int mecanicoId) {
        Sql.ejecutar("INSERT INTO orden (patente, mecanico_id) VALUES (?, ?)", patente, mecanicoId);
    }

    @Override
    public void insertarServicio(int ordenId, Servicio s) {
        Sql.ejecutar("INSERT INTO servicio (orden_id, nombre, precio) VALUES (?, ?, ?)",
                ordenId, s.getNombre(), s.getPrecio());
    }

    @Override
    public void cerrar(int ordenId) {
        Sql.ejecutar("UPDATE orden SET cerrada = 1 WHERE id = ?", ordenId);
    }

    @Override
    public void eliminar(int ordenId) {
        Sql.ejecutar("DELETE FROM orden WHERE id = ?", ordenId);
    }
}