package cl.duoc.huerta.controlador;

import cl.duoc.huerta.modelo.*;
import cl.duoc.huerta.repository.LotesRepository;
import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MainController {
    private static final NumberFormat PESOS = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private ComboBox<String> cbFiltroEstado;

    @FXML private TableView<LoteProducto> tablaLotes;
    @FXML private TableColumn<LoteProducto, String> colCodigo;
    @FXML private TableColumn<LoteProducto, String> colTipo;
    @FXML private TableColumn<LoteProducto, String> colProducto;
    @FXML private TableColumn<LoteProducto, String> colProveedor;
    @FXML private TableColumn<LoteProducto, String> colPeso;
    @FXML private TableColumn<LoteProducto, String> colPrecio;
    @FXML private TableColumn<LoteProducto, String> colValor;
    @FXML private TableColumn<LoteProducto, String> colEstado;
    @FXML private TableColumn<LoteProducto, String> colCondicion;

    @FXML private TextArea txtEtiqueta;
    @FXML private TextField txtDescuento;
    @FXML private Label lblResultadoDescuento;

    @FXML private Label lblTotalLotes;
    @FXML private Label lblLotesAptos;
    @FXML private Label lblValorTotal;

    private LotesRepository repository;
    private FilteredList<LoteProducto> lotesFiltrados;

    @FXML
    public void initialize() {
        cbFiltroTipo.getItems().setAll("TODOS LOS TIPOS", "FRUTA", "HORTALIZA");
        cbFiltroTipo.setValue("TODOS LOS TIPOS");

        cbFiltroEstado.getItems().setAll("TODOS LOS ESTADOS", "RECIBIDO", "EN_EXHIBICION", "AGOTADO");
        cbFiltroEstado.setValue("TODOS LOS ESTADOS");

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() instanceof Fruta ? "Fruta" : "Hortaliza"));
        colProducto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProducto()));
        colProveedor.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getProveedor().nombre() + " (" + c.getValue().getProveedor().rut() + ")"));
        colPeso.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPesoInicialKg().toPlainString() + " kg"));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(PESOS.format(c.getValue().getPrecioKg())));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(PESOS.format(c.getValue().calcularValorLote())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().name()));
        colCondicion.setCellValueFactory(c -> {
            LoteProducto l = c.getValue();
            return new SimpleStringProperty(l.condicionVenta() + (l.esAptoParaVenta() ? " · Apto" : " · No apto"));
        });

        tablaLotes.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            txtEtiqueta.clear();
            txtDescuento.clear();
            mostrarValorBase(sel);
        });
        txtDescuento.textProperty().addListener((obs, anterior, actual) ->
                mostrarValorBase(tablaLotes.getSelectionModel().getSelectedItem()));
    }

    private void mostrarValorBase(LoteProducto lote) {
        lblResultadoDescuento.setText(lote == null
                ? "Seleccione un lote y aplique un % de rebaja."
                : "Lote " + lote.getCodigo() + " (" + lote.getProducto() + ") · Valor base: "
                + PESOS.format(lote.calcularValorLote()));
    }

    public void inicializarDatos(LotesRepository repository) {
        this.repository = repository;
        this.lotesFiltrados = new FilteredList<>(repository.getLotesObservables(), p -> true);

        txtBuscar.textProperty().addListener((obs, a, n) -> aplicarFiltros());
        cbFiltroTipo.valueProperty().addListener((obs, a, n) -> aplicarFiltros());
        cbFiltroEstado.valueProperty().addListener((obs, a, n) -> aplicarFiltros());

        SortedList<LoteProducto> ordenados = new SortedList<>(lotesFiltrados);
        ordenados.comparatorProperty().bind(tablaLotes.comparatorProperty());
        tablaLotes.setItems(ordenados);

        onRecargar();
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipo = cbFiltroTipo.getValue();
        String estado = cbFiltroEstado.getValue();

        lotesFiltrados.setPredicate(lote -> {
            boolean coincideTexto = texto.isEmpty()
                    || lote.getCodigo().toLowerCase().contains(texto)
                    || lote.getProducto().toLowerCase().contains(texto)
                    || lote.getProveedor().nombre().toLowerCase().contains(texto)
                    || lote.getProveedor().rut().toLowerCase().contains(texto);

            boolean coincideTipo = "TODOS LOS TIPOS".equals(tipo)
                    || ("FRUTA".equals(tipo) && lote instanceof Fruta)
                    || ("HORTALIZA".equals(tipo) && lote instanceof Hortaliza);

            boolean coincideEstado = "TODOS LOS ESTADOS".equals(estado)
                    || lote.getEstado().name().equals(estado);

            return coincideTexto && coincideTipo && coincideEstado;
        });
        actualizarKpis();
    }

    private void actualizarKpis() {
        int total = lotesFiltrados.size();
        long aptos = lotesFiltrados.stream().filter(LoteProducto::esAptoParaVenta).count();
        long valorTotal = lotesFiltrados.stream().mapToLong(LoteProducto::calcularValorLote).sum();

        lblTotalLotes.setText("Lotes visibles: " + total);
        lblLotesAptos.setText("Aptos para venta: " + aptos);
        lblValorTotal.setText("Valorización total: " + PESOS.format(valorTotal));
    }

    @FXML
    private void onRecargar() {
        try {
            repository.recargarTodo();
            actualizarKpis();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión",
                    "No se pudieron cargar los datos desde MySQL:\n" + e.getMessage());
        }
    }

    @FXML
    private void onNuevoLote() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarLote() {
        LoteProducto seleccionado = obtenerSeleccionado();
        if (seleccionado != null) abrirFormulario(seleccionado);
    }

    private void abrirFormulario(LoteProducto loteEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/huerta/formulario_lote.fxml"));
            Parent root = loader.load();
            FormularioLoteController ctrl = loader.getController();
            ctrl.configurar(repository, loteEditar);

            Stage modal = new Stage();
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tablaLotes.getScene().getWindow());
            modal.setTitle(loteEditar == null ? "Nuevo Lote" : "Editar Lote " + loteEditar.getCodigo());
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/cl/duoc/huerta/estilos.css").toExternalForm());
            modal.setScene(scene);
            modal.showAndWait();

            if (ctrl.isGuardadoExitoso()) {
                onRecargar();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        LoteProducto lote = obtenerSeleccionado();
        if (lote == null) return;

        try {
            boolean retiroConfirmado = false;
            if (lote.getEstado() == EstadoLote.EN_EXHIBICION) {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Confirmar retiro total");
                confirm.setHeaderText("Pasar lote " + lote.getCodigo() + " a AGOTADO");
                confirm.setContentText("¿Confirma el retiro total del lote desde exhibición?");
                var respuesta = confirm.showAndWait();
                if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) return;
                retiroConfirmado = true;
            }
            repository.avanzar(lote, retiroConfirmado);
            actualizarKpis();
        } catch (RuntimeException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Cambio de estado no permitido", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onEliminarLote() {
        LoteProducto lote = obtenerSeleccionado();
        if (lote == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar lote");
        confirm.setHeaderText("Eliminar lote " + lote.getCodigo() + " (" + lote.getProducto() + ")");
        confirm.setContentText("Esta acción eliminará el registro permanentemente de MySQL. ¿Continuar?");
        var respuesta = confirm.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) return;

        try {
            repository.eliminar(lote);
            actualizarKpis();
        } catch (RuntimeException | SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo eliminar", e.getMessage());
        }
    }

    @FXML
    private void onGenerarEtiqueta() {
        LoteProducto lote = obtenerSeleccionado();
        if (lote == null) return;

        try {
            txtEtiqueta.setText(lote.generarEtiquetaExhibicion());
        } catch (RuntimeException e) {
            txtEtiqueta.clear();
            mostrarAlerta(Alert.AlertType.WARNING, "Etiqueta bloqueada", e.getMessage());
        }
    }

    @FXML
    private void onSimularDescuento() {
        LoteProducto lote = obtenerSeleccionado();
        if (lote == null) return;

        try {
            double descuento = Double.parseDouble(txtDescuento.getText().trim().replace(",", "."));
            long valorRebajado = lote.calcularValorLote(descuento);
            lblResultadoDescuento.setText(
                    "Con " + descuento + "% de descuento: " + PESOS.format(valorRebajado)
                            + " (antes " + PESOS.format(lote.calcularValorLote()) + ")");
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato inválido", "Ingrese un porcentaje numérico (ej: 15).");
        } catch (RuntimeException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Descuento inválido", e.getMessage());
        }
    }

    private LoteProducto obtenerSeleccionado() {
        LoteProducto seleccionado = tablaLotes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Sin selección", "Seleccione primero un lote de la tabla.");
        }
        return seleccionado;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
