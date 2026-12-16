package taller.controlador;

import java.io.IOException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import taller.modelo.*;
import taller.repository.TallerRepository;

public class PrincipalController {
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtPatente, txtMarca, txtRut, txtNombre, txtBuscar;
    @FXML private TableView<Vehiculo> tabla;
    @FXML private TableColumn<Vehiculo, String> colPatente, colTipo, colMarca, colDuenio;

    private TallerRepository repo;
    private final ObservableList<Vehiculo> datos = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        cmbTipo.getItems().addAll("Auto", "Moto");
        colPatente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatente()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colDuenio.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getDuenio().getNombre()));

        FilteredList<Vehiculo> filtrados = new FilteredList<>(datos);
        txtBuscar.textProperty().addListener((obs, antes, texto) -> {
            String t = texto.trim().toLowerCase();
            filtrados.setPredicate(v -> v.getPatente().toLowerCase().contains(t)
                    || v.getMarca().toLowerCase().contains(t)
                    || v.getDuenio().getNombre().toLowerCase().contains(t));
        });
        tabla.setItems(filtrados);
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, antes, v) -> cargar(v));
    }

    public void iniciar(TallerRepository repo) {
        this.repo = repo;
        refrescar();
    }

    private void cargar(Vehiculo v) {
        boolean hay = v != null;
        txtPatente.setText(hay ? v.getPatente() : "");
        txtMarca.setText(hay ? v.getMarca() : "");
        txtRut.setText(hay ? v.getDuenio().getRut() : "");
        txtNombre.setText(hay ? v.getDuenio().getNombre() : "");
        cmbTipo.setValue(hay ? v.getTipo() : null);
        txtPatente.setDisable(hay);
        txtRut.setDisable(hay);
        cmbTipo.setDisable(hay);
    }

    @FXML
    private void limpiar() {
        tabla.getSelectionModel().clearSelection();
        cargar(null);
    }

    @FXML
    private void guardar() {
        if (tabla.getSelectionModel().getSelectedItem() != null) {
            Alertas.mostrar("Para registrar uno nuevo, pulsa Limpiar.");
            return;
        }
        ejecutar(() -> repo.registrar(leerFormulario()));
    }

    @FXML
    private void actualizar() {
        if (seleccionado() != null) {
            ejecutar(() -> repo.actualizar(leerFormulario()));
        }
    }

    @FXML
    private void eliminar() {
        Vehiculo v = seleccionado();
        if (v != null) {
            ejecutar(() -> repo.eliminarVehiculo(v.getPatente()));
        }
    }

    @FXML
    private void abrirOrdenes() throws IOException {
        Vehiculo v = seleccionado();
        if (v == null) {
            return;
        }
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/taller/vista/ordenes.fxml"));
        Stage ventana = new Stage();
        ventana.setScene(new Scene(loader.load()));
        OrdenesController controlador = loader.getController();
        controlador.iniciar(repo, v); // transferencia de datos entre controladores
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.showAndWait();
    }

    @FXML
    private void reporte() {
        try {
            StringBuilder texto = new StringBuilder("Total por mecánico\n");
            repo.totalPorMecanico().forEach((nombre, total) ->
                    texto.append(nombre).append(": $").append(total).append('\n'));
            Alertas.mostrar(texto.toString());
        } catch (DatosException e) {
            Alertas.mostrar(e.getMessage());
        }
    }

    private Vehiculo seleccionado() {
        Vehiculo v = tabla.getSelectionModel().getSelectedItem();
        if (v == null) {
            Alertas.mostrar("Selecciona un vehículo.");
        }
        return v;
    }

    private Vehiculo leerFormulario() {
        String patente = txtPatente.getText().trim().toUpperCase();
        String marca = txtMarca.getText().trim();
        String rut = txtRut.getText().trim();
        String nombre = txtNombre.getText().trim();
        if (cmbTipo.getValue() == null || marca.isEmpty() || nombre.isEmpty()) {
            throw new IllegalArgumentException("Completa todos los campos.");
        }
        if (!patente.matches("[A-Z0-9]{5,8}")) {
            throw new IllegalArgumentException("Patente: 5 a 8 letras o números, sin guiones.");
        }
        if (!rut.matches("\\d{7,8}-[\\dkK]")) {
            throw new IllegalArgumentException("RUT con formato 12345678-9.");
        }
        Cliente c = new Cliente(rut, nombre);
        return "Moto".equals(cmbTipo.getValue())
                ? new Moto(patente, marca, c) : new Auto(patente, marca, c);
    }

    private void ejecutar(Runnable accion) {
        try {
            accion.run();
            limpiar();
            refrescar();
        } catch (IllegalArgumentException | DatosException e) {
            Alertas.mostrar(e.getMessage());
        }
    }

    private void refrescar() {
        try {
            datos.setAll(repo.vehiculos());
        } catch (DatosException e) {
            Alertas.mostrar(e.getMessage());
        }
    }
}