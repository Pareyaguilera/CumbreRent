package cl.duoc.cumbrerent;

import cl.duoc.cumbrerent.controller.MainController;
import cl.duoc.cumbrerent.dao.ClienteDao;
import cl.duoc.cumbrerent.dao.EquipoDao;
import cl.duoc.cumbrerent.dao.MySqlClienteDao;
import cl.duoc.cumbrerent.dao.MySqlEquipoDao;
import cl.duoc.cumbrerent.repository.ClienteRepository;
import cl.duoc.cumbrerent.repository.EquipoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // Inyección de dependencias: DAOs concretos -> Repositories -> Controller
        ClienteDao clienteDao = new MySqlClienteDao();
        EquipoDao equipoDao = new MySqlEquipoDao();

        ClienteRepository clienteRepository = new ClienteRepository(clienteDao);
        EquipoRepository equipoRepository = new EquipoRepository(equipoDao);

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/cl/duoc/cumbrerent/view/main-view.fxml")
        );
        Parent root = loader.load();

        MainController mainController = loader.getController();
        mainController.configurarRepositorios(equipoRepository, clienteRepository);

        Scene scene = new Scene(root, 960, 600);
        stage.setTitle("CumbreRent — Gestión de Arriendo Outdoor");
        stage.setMinWidth(820);
        stage.setMinHeight(500);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
