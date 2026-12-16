package taller.dao;

import java.util.List;
import taller.modelo.*;

public interface OrdenDao {
    List<Mecanico> listarMecanicos();
    List<OrdenTrabajo> listar(List<Vehiculo> vehiculos);
    void insertar(String patente, int mecanicoId);
    void insertarServicio(int ordenId, Servicio servicio);
    void cerrar(int ordenId);
    void eliminar(int ordenId);
}   