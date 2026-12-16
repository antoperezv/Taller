package taller.controlador;

import javafx.scene.control.Alert;

final class Alertas {
    private Alertas() { }

    static void mostrar(String mensaje) {
        new Alert(Alert.AlertType.INFORMATION, mensaje).showAndWait();
    }
}