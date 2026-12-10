package cl.duoc.futbolproarena;

import cl.duoc.futbolproarena.controller.MainController;
import cl.duoc.futbolproarena.dao.ClienteDao;
import cl.duoc.futbolproarena.dao.MySqlClienteDao;
import cl.duoc.futbolproarena.dao.MySqlReservaDao;
import cl.duoc.futbolproarena.dao.ReservaDao;
import cl.duoc.futbolproarena.repository.ClienteRepository;
import cl.duoc.futbolproarena.repository.ReservaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        ClienteDao clienteDao = new MySqlClienteDao();
        ReservaDao reservaDao = new MySqlReservaDao();

        ClienteRepository clienteRepository = new ClienteRepository(clienteDao);
        ReservaRepository reservaRepository = new ReservaRepository(reservaDao);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/futbolproarena/view/main-view.fxml"));
        Parent root = loader.load();

        MainController controller = loader.getController();
        controller.setRepositories(clienteRepository, reservaRepository);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/cl/duoc/futbolproarena/view/estilos.css").toExternalForm());

        stage.setTitle("Futbol Pro Arena — Gestión de Reservas");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
