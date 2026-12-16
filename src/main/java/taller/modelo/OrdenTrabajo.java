package taller.modelo;

import java.util.ArrayList;
import java.util.List;

public class OrdenTrabajo implements Facturable {
    private final int numero;
    private final Vehiculo vehiculo;
    private final Mecanico mecanico;
    private final List<Servicio> servicios = new ArrayList<>();
    private boolean cerrada;

    public OrdenTrabajo(int numero, Vehiculo vehiculo, Mecanico mecanico) {
        this.numero = numero;
        this.vehiculo = vehiculo;
        this.mecanico = mecanico;
    }

    public void agregarServicio(Servicio servicio) throws OrdenCerradaException {
        if (cerrada) {
            throw new OrdenCerradaException(numero);
        }
        servicios.add(servicio);
    }

    // Sobrecarga: mismo nombre, distintos parámetros
    public void agregarServicio(String nombre, int precio) throws OrdenCerradaException {
        agregarServicio(new Servicio(nombre, precio));
    }

    @Override
    public int calcularTotal() {
        int total = vehiculo.calcularCostoRevision(); // polimorfismo
        for (Servicio s : servicios) {
            total += s.getPrecio();
        }
        return total;
    }

    public List<Servicio> getServicios() { return new ArrayList<>(servicios); }
    public void cerrar() { cerrada = true; }
    public int getNumero() { return numero; }
    public Vehiculo getVehiculo() { return vehiculo; }
    public Mecanico getMecanico() { return mecanico; }
    public boolean isCerrada() { return cerrada; }

    @Override
    public String toString() {
        return "Orden " + numero + " - " + vehiculo.getPatente();
    }
}