package cl.hardsofttech.controller;

import cl.hardsofttech.exception.AccesoDatosException;
import cl.hardsofttech.exception.ValidacionException;
import cl.hardsofttech.model.Dispositivo;
import cl.hardsofttech.model.enums.Estado;
import cl.hardsofttech.repository.DispositivoRepository;
import cl.hardsofttech.util.Alertas;
import cl.hardsofttech.util.Formato;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class PrincipalController {

    private static final String VISTA_FORMULARIO = "/cl/hardsofttech/view/formulario.fxml";
    private static final String HOJA_ESTILOS = "/cl/hardsofttech/css/estilos.css";

    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView<Dispositivo> tablaDispositivos;
    @FXML
    private TableColumn<Dispositivo, String> colCodigo;
    @FXML
    private TableColumn<Dispositivo, String> colTipo;
    @FXML
    private TableColumn<Dispositivo, String> colModelo;
    @FXML
    private TableColumn<Dispositivo, Integer> colAnio;
    @FXML
    private TableColumn<Dispositivo, String> colFalla;
    @FXML
    private TableColumn<Dispositivo, String> colDetalle;
    @FXML
    private TableColumn<Dispositivo, String> colEstado;
    @FXML
    private TableColumn<Dispositivo, String> colPropietario;
    @FXML
    private TableColumn<Dispositivo, Integer> colCosto;
    @FXML
    private TableColumn<Dispositivo, Integer> colTiempo;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnAvanzar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Label lblResumen;

    private DispositivoRepository repository;
    private FilteredList<Dispositivo> filtrados;

    @FXML
    private void initialize() {
        configurarColumnas();

        BooleanBinding sinSeleccion = tablaDispositivos.getSelectionModel().selectedItemProperty().isNull();
        btnEditar.disableProperty().bind(sinSeleccion);
        btnAvanzar.disableProperty().bind(sinSeleccion);
        btnEliminar.disableProperty().bind(sinSeleccion);

        tablaDispositivos.setPlaceholder(new Label("No hay dispositivos para mostrar."));
        tablaDispositivos.setRowFactory(tabla -> new TableRow<>() {
            @Override
            protected void updateItem(Dispositivo dispositivo, boolean vacia) {
                super.updateItem(dispositivo, vacia);
                getStyleClass().remove("fila-entregado");
                if (!vacia && dispositivo != null && dispositivo.getEstado() == Estado.ENTREGADO) {
                    getStyleClass().add("fila-entregado");
                }
            }
        });
    }

    public void setRepository(DispositivoRepository repository) {
        this.repository = repository;

        filtrados = new FilteredList<>(repository.getDispositivos(), d -> true);
        filtrados.addListener((ListChangeListener<Dispositivo>) cambio -> actualizarResumen());
        SortedList<Dispositivo> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaDispositivos.comparatorProperty());
        tablaDispositivos.setItems(ordenados);

        txtBuscar.textProperty().addListener((obs, anterior, texto) ->
                filtrados.setPredicate(dispositivo -> coincide(dispositivo, texto)));

        cargarDatos();
    }

    @FXML
    private void onRegistrar() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Dispositivo seleccionado = tablaDispositivos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            abrirFormulario(seleccionado);
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Dispositivo seleccionado = tablaDispositivos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        try {
            repository.avanzarEstado(seleccionado);
        } catch (ValidacionException e) {
            Alertas.advertencia("No se puede avanzar el estado", e.getMessage());
        } catch (AccesoDatosException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Dispositivo seleccionado = tablaDispositivos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        boolean confirmado = Alertas.confirmar("Eliminar orden",
                "¿Seguro que deseas eliminar la orden " + seleccionado.getCodigo() + " ("
                        + seleccionado.getModelo() + ")? Esta acción no se puede deshacer.");
        if (!confirmado) {
            return;
        }
        try {
            repository.eliminar(seleccionado);
        } catch (AccesoDatosException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onRecargar() {
        cargarDatos();
    }
    
    private void cargarDatos() {
        try {
            repository.cargarDesdeBD();
        } catch (AccesoDatosException e) {
            Alertas.error("No se pudo cargar la información", e.getMessage());
        }
        actualizarResumen();
    }

    private void abrirFormulario(Dispositivo aEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_FORMULARIO));
            Parent raiz = loader.load();
            FormularioController controlador = loader.getController();
            controlador.configurar(repository, aEditar);

            Stage ventana = new Stage();
            ventana.setTitle(aEditar == null ? "Registrar dispositivo" : "Editar orden " + aEditar.getCodigo());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaDispositivos.getScene().getWindow());
            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(getClass().getResource(HOJA_ESTILOS).toExternalForm());
            ventana.setScene(escena);
            ventana.setResizable(false);
            ventana.showAndWait();

            if (controlador.isGuardado()) {
                actualizarResumen();
            }
        } catch (IOException e) {
            Alertas.error("No se pudo abrir el formulario", e.getMessage());
        }
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colModelo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModelo()));
        colAnio.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getAnioFabricacion()).asObject());
        colFalla.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategoriaFalla().getEtiqueta()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));
        colPropietario.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getPropietario().getNombreCompleto()));

        colCosto.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().calcularCosto()).asObject());
        colCosto.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Integer monto, boolean vacia) {
                super.updateItem(monto, vacia);
                setText(vacia || monto == null ? null : Formato.clp(monto));
            }
        });
        colTiempo.setCellValueFactory(c ->
                new SimpleIntegerProperty(c.getValue().calcularTiempoEstimadoHoras()).asObject());
        colTiempo.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Integer horas, boolean vacia) {
                super.updateItem(horas, vacia);
                setText(vacia || horas == null ? null : horas + " h");
            }
        });
    }
    
    private boolean coincide(Dispositivo d, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String criterio = texto.trim().toLowerCase();
        return contiene(d.getCodigo(), criterio)
                || contiene(d.getTipo(), criterio)
                || contiene(d.getModelo(), criterio)
                || contiene(d.getCategoriaFalla().getEtiqueta(), criterio)
                || contiene(d.getEstado().getEtiqueta(), criterio)
                || contiene(d.getPropietario().getNombreCompleto(), criterio)
                || contiene(d.getPropietario().getRut(), criterio);
    }

    private boolean contiene(String campo, String criterio) {
        return campo.toLowerCase().contains(criterio);
    }

    private void actualizarResumen() {
        int costoTotal = 0;
        for (Dispositivo d : filtrados) {
            costoTotal += d.calcularCosto();
        }
        lblResumen.setText(filtrados.size() + " de " + repository.getDispositivos().size()
                + " dispositivo(s)   ·   Costo estimado de lo mostrado: " + Formato.clp(costoTotal));
    }
}
