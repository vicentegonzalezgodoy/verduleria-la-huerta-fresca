package cl.duoc.huerta.controlador;

import cl.duoc.huerta.modelo.*;
import cl.duoc.huerta.repository.LotesRepository;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javafx.util.StringConverter;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class FormularioLoteController {
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtProducto;
    @FXML private TextField txtPeso;
    @FXML private TextField txtPrecio;

    @FXML private Label lblMadurez;
    @FXML private ComboBox<Fruta.Madurez> cbMadurez;
    @FXML private Label lblRefrigerada;
    @FXML private CheckBox chkRefrigerada;

    @FXML private Label lblCultivo;
    @FXML private ComboBox<Hortaliza.Cultivo> cbCultivo;
    @FXML private Label lblFechaRecepcion;
    @FXML private DatePicker dpFechaRecepcion;
    @FXML private Label lblVidaUtil;
    @FXML private TextField txtVidaUtil;

    @FXML private CheckBox chkNuevoProveedor;
    @FXML private ComboBox<Proveedor> cbProveedor;
    @FXML private GridPane gridNuevoProveedor;
    @FXML private TextField txtRutProveedor;
    @FXML private TextField txtNombreProveedor;
    @FXML private TextField txtTelefonoProveedor;
    @FXML private TextField txtZonaProveedor;

    private LotesRepository repository;
    private LoteProducto loteEnEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cbTipo.getItems().setAll("FRUTA", "HORTALIZA");
        cbTipo.setValue("FRUTA");
        cbMadurez.getItems().setAll(Fruta.Madurez.values());
        if (!cbMadurez.getItems().isEmpty()) cbMadurez.setValue(cbMadurez.getItems().get(0));
        cbCultivo.getItems().setAll(Hortaliza.Cultivo.values());
        if (!cbCultivo.getItems().isEmpty()) cbCultivo.setValue(cbCultivo.getItems().get(0));
        dpFechaRecepcion.setPromptText("DD/MM/AAAA");
        dpFechaRecepcion.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate fecha) {
                return fecha == null ? "" : FECHA.format(fecha);
            }

            @Override
            public LocalDate fromString(String texto) {
                if (texto == null || texto.isBlank()) return null;
                try {
                    return LocalDate.parse(texto.strip(), FECHA);
                } catch (DateTimeParseException e) {
                    // Evita reutilizar la fecha anterior si se escribió una fecha inválida.
                    return null;
                }
            }
        });

        cbTipo.valueProperty().addListener((obs, ant, nuevo) -> actualizarCamposPorTipo());
        chkNuevoProveedor.selectedProperty().addListener((obs, ant, nuevo) -> actualizarModoProveedor());

        actualizarCamposPorTipo();
        actualizarModoProveedor();
    }

    public void configurar(LotesRepository repository, LoteProducto loteEditar) {
        this.repository = repository;
        this.loteEnEdicion = loteEditar;
        cbProveedor.setItems(repository.getProveedoresObservables());

        if (loteEditar != null) {
            lblTituloFormulario.setText("Editar Lote: " + loteEditar.getCodigo());
            txtCodigo.setText(loteEditar.getCodigo());
            txtCodigo.setDisable(true);
            txtProducto.setText(loteEditar.getProducto());
            txtPeso.setText(loteEditar.getPesoInicialKg().toPlainString());
            txtPrecio.setText(String.valueOf(loteEditar.getPrecioKg()));

            if (loteEditar instanceof Fruta f) {
                cbTipo.setValue("FRUTA");
                cbMadurez.setValue(f.getMadurez());
                chkRefrigerada.setSelected(f.isRefrigerada());
            } else if (loteEditar instanceof Hortaliza h) {
                cbTipo.setValue("HORTALIZA");
                cbCultivo.setValue(h.getCultivo());
                dpFechaRecepcion.setValue(h.getRecepcion());
                txtVidaUtil.setText(String.valueOf(h.getVidaUtil()));
            }
            cbTipo.setDisable(true);

            for (Proveedor p : cbProveedor.getItems()) {
                if (p.rut().equals(loteEditar.getProveedor().rut())) {
                    cbProveedor.setValue(p);
                    break;
                }
            }
        } else if (!cbProveedor.getItems().isEmpty()) {
            cbProveedor.setValue(cbProveedor.getItems().get(0));
        }
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void actualizarCamposPorTipo() {
        boolean esFruta = "FRUTA".equals(cbTipo.getValue());

        cbMadurez.setDisable(!esFruta);
        chkRefrigerada.setDisable(!esFruta);
        cbCultivo.setDisable(esFruta);
        dpFechaRecepcion.setDisable(esFruta);
        txtVidaUtil.setDisable(esFruta);
        if (esFruta) {
            cbCultivo.setValue(null);
            dpFechaRecepcion.setValue(null);
            dpFechaRecepcion.getEditor().clear();
            txtVidaUtil.clear();
        } else {
            cbMadurez.setValue(null);
            chkRefrigerada.setSelected(false);
        }

        lblMadurez.setVisible(esFruta);
        lblMadurez.setManaged(esFruta);
        cbMadurez.setVisible(esFruta);
        cbMadurez.setManaged(esFruta);
        lblRefrigerada.setVisible(esFruta);
        lblRefrigerada.setManaged(esFruta);
        chkRefrigerada.setVisible(esFruta);
        chkRefrigerada.setManaged(esFruta);

        lblCultivo.setVisible(!esFruta);
        lblCultivo.setManaged(!esFruta);
        cbCultivo.setVisible(!esFruta);
        cbCultivo.setManaged(!esFruta);
        lblFechaRecepcion.setVisible(!esFruta);
        lblFechaRecepcion.setManaged(!esFruta);
        dpFechaRecepcion.setVisible(!esFruta);
        dpFechaRecepcion.setManaged(!esFruta);
        lblVidaUtil.setVisible(!esFruta);
        lblVidaUtil.setManaged(!esFruta);
        txtVidaUtil.setVisible(!esFruta);
        txtVidaUtil.setManaged(!esFruta);
    }

    private void actualizarModoProveedor() {
        boolean nuevo = chkNuevoProveedor.isSelected();
        cbProveedor.setDisable(nuevo);
        gridNuevoProveedor.setVisible(nuevo);
        gridNuevoProveedor.setManaged(nuevo);
    }

    @FXML
    private void onGuardar() {
        try {
            Proveedor proveedor = obtenerProveedorFormulario();
            String codigo = txtCodigo.getText().trim().toUpperCase();
            String producto = txtProducto.getText().trim();
            BigDecimal peso = new BigDecimal(txtPeso.getText().trim().replace(",", "."));
            int precio = Integer.parseInt(txtPrecio.getText().trim());

            LoteProducto lote;
            if ("FRUTA".equals(cbTipo.getValue())) {
                lote = new Fruta(codigo, producto, peso, precio, proveedor,
                        cbMadurez.getValue(), chkRefrigerada.isSelected());
            } else {
                String fechaTexto = dpFechaRecepcion.getEditor().getText().strip();
                if (fechaTexto.isEmpty()) {
                    throw new ValidacionNegocioException("Seleccione o escriba una fecha válida en formato DD/MM/AAAA.");
                }
                int vidaUtil = Integer.parseInt(txtVidaUtil.getText().trim());
                lote = new Hortaliza(codigo, producto, peso, precio, proveedor,
                        cbCultivo.getValue(), fechaTexto, vidaUtil);
            }

            repository.guardar(lote, loteEnEdicion == null, chkNuevoProveedor.isSelected());
            guardadoExitoso = true;
            cerrarVentana();
        } catch (NumberFormatException e) {
            mostrarError("Formato numérico inválido", "Verifique que peso, precio y días de vida útil sean números válidos.");
        } catch (RuntimeException e) {
            mostrarError("Validación de negocio", e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error de base de datos", e.getMessage());
        }
    }

    private Proveedor obtenerProveedorFormulario() {
        if (chkNuevoProveedor.isSelected()) {
            return new Proveedor(
                    txtRutProveedor.getText().trim(),
                    txtNombreProveedor.getText().trim(),
                    txtTelefonoProveedor.getText().trim(),
                    txtZonaProveedor.getText().trim()
            );
        }
        Proveedor seleccionado = cbProveedor.getValue();
        if (seleccionado == null) {
            throw new ValidacionNegocioException("Seleccione un proveedor o marque la opción para ingresar uno nuevo.");
        }
        return seleccionado;
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
