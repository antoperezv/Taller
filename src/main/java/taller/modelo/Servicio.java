package taller.modelo;

public class Servicio {
    private final String nombre;
    private final int precio;

    public Servicio(String nombre, int precio) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El servicio necesita un nombre.");
        }
        if (precio <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero.");
        }
        this.nombre = nombre.trim();
        this.precio = precio;
    }

    public String getNombre() { return nombre; }
    public int getPrecio() { return precio; }
}