package cl.duoc.huerta.app;

import cl.duoc.huerta.controlador.MainController;
import cl.duoc.huerta.dao.LoteJdbcDAO;
import cl.duoc.huerta.dao.ProveedorJdbcDAO;
import cl.duoc.huerta.repository.LotesRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HuertaApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        var repository = new LotesRepository(new LoteJdbcDAO(), new ProveedorJdbcDAO());

        var loader = new FXMLLoader(HuertaApp.class.getResource("/cl/duoc/huerta/vista_principal.fxml"));
        Parent root = loader.load();

        MainController controller = loader.getController();
        controller.inicializarDatos(repository);

        var scene = new Scene(root);
        scene.getStylesheets().add(HuertaApp.class.getResource("/cl/duoc/huerta/estilos.css").toExternalForm());

        stage.setTitle("Verdulería La Huerta Fresca · Gestión de Inventario");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}