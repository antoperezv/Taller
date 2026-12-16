package taller.controlador;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import taller.modelo.*;
import taller.repository.TallerRepository;

public class OrdenesController {
    @FXML private Label lblVehiculo;
    @FXML private ComboBox<Mecanico> cmbMecanico;
    @FXML private TextField txtServicio, txtPrecio;
    @FXML private TableView<OrdenTrabajo> tabla;
    @FXML private TableColumn<OrdenTrabajo, String> colNumero, colMecanico, colEstado, colTotal;

    private TallerRepository repo;
    private Vehiculo vehiculo;

    @FXML
    private void initialize() {
        colNumero.setCellValueFactory(c -> texto(c.getValue().getNumero()));
        colMecanico.setCellValueFactory(c -> texto(c.getValue().getMecanico().getNombre()));
        colEstado.setCellValueFactory(c -> texto(c.getValue().isCerrada() ? "Cerrada" : "Abierta"));
        colTotal.setCellValueFactory(c -> texto(c.getValue().calcularTotal()));
    }

    private SimpleStringProperty texto(Object valor) {
        return new SimpleStringProperty(String.valueOf(valor));
    }

    void iniciar(TallerRepository repo, Vehiculo vehiculo) {
        this.repo = repo;
        this.vehiculo = vehiculo;
        lblVehiculo.setText("Órdenes de " + vehiculo.getPatente());
        try {
            cmbMecanico.getItems().setAll(repo.mecanicos());
            refrescar();
        } catch (DatosException e) {
            Alertas.mostrar(e.getMessage());
        }
    }

    @FXML
    private void crear() {
        if (cmbMecanico.getValue() == null) {
            Alertas.mostrar("Selecciona un mecánico.");
            return;
        }
        try {
            repo.crearOrden(vehiculo.getPatente(), cmbMecanico.getValue());
            refrescar();
        } catch (DatosException e) {
            Alertas.mostrar(e.getMessage());
        }
    }

    @FXML
    private void agregarServicio() {
        OrdenTrabajo o = seleccionada();
        if (o == null) {
            return;
        }
        try {
            int precio = Integer.parseInt(txtPrecio.getText().trim());
            repo.agregarServicio(o, txtServicio.getText(), precio);
            txtServicio.clear();
            txtPrecio.clear();
            refrescar();
        } catch (NumberFormatException e) {
            Alertas.mostrar("El precio debe ser un número entero.");
        } catch (IllegalArgumentException | OrdenCerradaException | DatosException e) {
            Alertas.mostrar(e.getMessage());
        }
    }

    @FXML
    private void cerrar() {
        OrdenTrabajo o = seleccionada();
        if (o != null) {
            try {
                repo.cerrar(o);
                refrescar();
            } catch (DatosException e) {
                Alertas.mostrar(e.getMessage());
            }
        }
    }

    @FXML
    private void eliminar() {
        OrdenTrabajo o = seleccionada();
        if (o != null) {
            try {
                repo.eliminarOrden(o);
                refrescar();
            } catch (DatosException e) {
                Alertas.mostrar(e.getMessage());
            }
        }
    }

    private OrdenTrabajo seleccionada() {
        OrdenTrabajo o = tabla.getSelectionModel().getSelectedItem();
        if (o == null) {
            Alertas.mostrar("Selecciona una orden.");
        }
        return o;
    }

    private void refrescar() {
        tabla.getItems().setAll(repo.ordenesDe(vehiculo.getPatente()));
    }
}