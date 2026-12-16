package taller.modelo;

public class Auto extends Vehiculo {
    public Auto(String patente, String marca, Cliente duenio) {
        super(patente, marca, duenio);
    }

    @Override
    public int calcularCostoRevision() { return 30000; }

    @Override
    public String getTipo() { return "Auto"; }
}