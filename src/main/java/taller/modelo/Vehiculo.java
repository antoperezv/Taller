package taller.modelo;

public abstract class Vehiculo {
    private final String patente;
    private final String marca;
    private final Cliente duenio;

    public Vehiculo(String patente, String marca, Cliente duenio) {
        this.patente = patente;
        this.marca = marca;
        this.duenio = duenio;
    }

    public abstract int calcularCostoRevision();
    public abstract String getTipo();

    public String getPatente() { return patente; }
    public String getMarca() { return marca; }
    public Cliente getDuenio() { return duenio; }
}