package taller.modelo;

public class OrdenCerradaException extends Exception {
    public OrdenCerradaException(int numero) {
        super("La orden " + numero + " está cerrada.");
    }
}