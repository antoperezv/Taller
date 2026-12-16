package taller.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import taller.controlador.PrincipalController;
import taller.dao.OrdenDaoJdbc;
import taller.dao.VehiculoDaoJdbc;
import taller.repository.TallerRepository;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        stage.setTitle("Taller Mecánico");
        // Aquí se arman las dependencias: el resto solo conoce las interfaces
        TallerRepository repo = new TallerRepository(new VehiculoDaoJdbc(), new OrdenDaoJdbc());
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/taller/vista/principal.fxml"));
        stage.setScene(new Scene(loader.load()));
        PrincipalController controlador = loader.getController();
        controlador.iniciar(repo);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}