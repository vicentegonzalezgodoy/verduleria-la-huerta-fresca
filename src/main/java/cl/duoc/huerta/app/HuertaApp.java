package cl.duoc.huerta.app;

import cl.duoc.huerta.dao.LoteJdbcDAO;
import cl.duoc.huerta.modelo.*;
import cl.duoc.huerta.repository.LotesRepository;
import java.sql.SQLException;
import java.util.function.Function;
import javafx.application.Application;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public final class HuertaApp extends Application {
    private final LotesRepository repositorio = new LotesRepository(new LoteJdbcDAO());
    private final TableView<LoteProducto> tabla = new TableView<>();
    private final Label mensaje = new Label();
    private final Button avanzar = new Button("Pasar a exhibición");
    private final Button etiqueta = new Button("Ver etiqueta");

    @Override
    public void start(Stage ventana) {
        columna("Código", LoteProducto::getCodigo);
        columna("Tipo", lote -> lote instanceof Fruta ? "Fruta" : "Hortaliza");
        columna("Producto", LoteProducto::getProducto);
        columna("Proveedor", lote -> lote.getProveedor().nombre());
        columna("Peso inicial (kg)", lote -> lote.getPesoInicialKg().stripTrailingZeros().toPlainString());
        columna("Estado", lote -> lote.getEstado().name());
        columna("Condición", LoteProducto::condicionVenta);
        columna("Valor (CLP)", lote -> "$" + lote.calcularValorLote());
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.setPlaceholder(new Label("Sin lotes para mostrar."));
        var actualizar = new Button("Actualizar");
        actualizar.setOnAction(e -> cargar());
        avanzar.setOnAction(e -> avanzarSeleccion());
        etiqueta.setOnAction(e -> mostrarEtiqueta());
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, antes, ahora) -> {
            mensaje.setText("");
            botones(ahora);
        });
        var raiz = new VBox(12,new Label("La Huerta Fresca · Inventario por lote"),tabla,
                new HBox(10,actualizar,avanzar,etiqueta),mensaje);
        raiz.setPadding(new Insets(18));
        VBox.setVgrow(tabla,Priority.ALWAYS);
        ventana.setScene(new Scene(raiz,1020,540));
        ventana.setTitle("La Huerta Fresca");
        ventana.show();
        cargar();
    }

    private void columna(String titulo, Function<LoteProducto,String> lectura) {
        var columna = new TableColumn<LoteProducto,String>(titulo);
        columna.setCellValueFactory(fila -> new ReadOnlyStringWrapper(lectura.apply(fila.getValue())));
        tabla.getColumns().add(columna);
    }
    private void botones(LoteProducto lote) {
        avanzar.setDisable(lote == null || lote.getEstado() == EstadoLote.AGOTADO);
        avanzar.setText(lote != null && lote.getEstado() == EstadoLote.EN_EXHIBICION
                ? "Marcar agotado" : "Pasar a exhibición");
        etiqueta.setDisable(lote == null || !lote.esAptoParaVenta());
    }
    private void cargar() {
        try {
            tabla.getItems().setAll(repositorio.listar());
            mensaje.setText("Lotes registrados: " + tabla.getItems().size());
        } catch (SQLException | IllegalArgumentException e) {
            tabla.getItems().clear();
            mensaje.setText("No se pudo cargar el inventario. Revise XAMPP, las tablas y los datos.");
        }
        botones(tabla.getSelectionModel().getSelectedItem());
    }
    private void avanzarSeleccion() {
        var lote = tabla.getSelectionModel().getSelectedItem();
        if (lote == null) return;
        boolean cierre = lote.getEstado() == EstadoLote.EN_EXHIBICION;
        if (cierre) {
            var aviso = new Alert(Alert.AlertType.CONFIRMATION,
                    "¿Confirma que se vendió o retiró por completo el lote " + lote.getCodigo() + "?",
                    ButtonType.YES,ButtonType.NO);
            if (aviso.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;
        }
        try {
            repositorio.avanzar(lote,cierre);
            cargar();
        } catch (SQLException e) {
            mensaje.setText("No se pudo confirmar el cambio. Actualice la tabla para verificar el estado.");
        } catch (ValidacionNegocioException e) {
            mensaje.setText(e.getMessage());
        }
    }
    private void mostrarEtiqueta() {
        var lote = tabla.getSelectionModel().getSelectedItem();
        if (lote == null) return;
        try {
            mensaje.setText(lote.generarEtiquetaExhibicion());
        } catch (ValidacionNegocioException e) {
            mensaje.setText(e.getMessage());
            tabla.refresh();
            botones(lote);
        }
    }
    public static void main(String[] args) { launch(args); }
}
