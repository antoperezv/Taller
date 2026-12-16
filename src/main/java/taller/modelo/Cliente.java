package taller.modelo;

public class Cliente {
    private final String rut;
    private final String nombre;

    public Cliente(String rut, String nombre) {
        this.rut = rut;
        this.nombre = nombre;
    }

    public String getRut() { return rut; }
    public String getNombre() { return nombre; }
}