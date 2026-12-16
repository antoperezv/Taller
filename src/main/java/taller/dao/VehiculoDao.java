package taller.dao;

import java.util.List;
import taller.modelo.Vehiculo;

public interface VehiculoDao {
    List<Vehiculo> listar();
    void insertar(Vehiculo vehiculo);
    void actualizar(Vehiculo vehiculo);
    void eliminar(String patente);
}