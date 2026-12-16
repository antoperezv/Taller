package taller.repository;

import java.util.*;
import taller.dao.*;
import taller.modelo.*;

/** Único punto de acceso a datos para los controladores. */
public class TallerRepository {
    private final VehiculoDao vehiculoDao;
    private final OrdenDao ordenDao;

    public TallerRepository(VehiculoDao vehiculoDao, OrdenDao ordenDao) {
        this.vehiculoDao = vehiculoDao;
        this.ordenDao = ordenDao;
    }

    public List<Vehiculo> vehiculos() { return vehiculoDao.listar(); }
    public List<Mecanico> mecanicos() { return ordenDao.listarMecanicos(); }
    public void registrar(Vehiculo v) { vehiculoDao.insertar(v); }
    public void actualizar(Vehiculo v) { vehiculoDao.actualizar(v); }
    public void eliminarVehiculo(String patente) { vehiculoDao.eliminar(patente); }

    public List<OrdenTrabajo> ordenesDe(String patente) {
        List<OrdenTrabajo> lista = ordenDao.listar(vehiculos());
        lista.removeIf(o -> !o.getVehiculo().getPatente().equals(patente));
        return lista;
    }

    public void crearOrden(String patente, Mecanico m) { ordenDao.insertar(patente, m.getId()); }

    public void agregarServicio(OrdenTrabajo o, String nombre, int precio)
            throws OrdenCerradaException {
        Servicio s = new Servicio(nombre, precio);
        o.agregarServicio(s); // primero se aplica la regla de negocio
        ordenDao.insertarServicio(o.getNumero(), s);
    }

    public void cerrar(OrdenTrabajo o) { ordenDao.cerrar(o.getNumero()); }
    public void eliminarOrden(OrdenTrabajo o) { ordenDao.eliminar(o.getNumero()); }

    public Map<String, Integer> totalPorMecanico() {
        Map<String, Integer> totales = new TreeMap<>();
        for (OrdenTrabajo o : ordenDao.listar(vehiculos())) {
            totales.merge(o.getMecanico().getNombre(), o.calcularTotal(), Integer::sum);
        }
        return totales;
    }
}