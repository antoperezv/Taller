package taller.modelo;

public class Moto extends Vehiculo {
    public Moto(String patente, String marca, Cliente duenio) {
        super(patente, marca, duenio);
    }

    @Override
    public int calcularCostoRevision() { return 18000; }

    @Override
    public String getTipo() { return "Moto"; }
}