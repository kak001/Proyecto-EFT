package cl.hardsofttech.controller;

import cl.hardsofttech.exception.AccesoDatosException;
import cl.hardsofttech.exception.ValidacionException;
import cl.hardsofttech.model.Celular;
import cl.hardsofttech.model.Computador;
import cl.hardsofttech.model.Consola;
import cl.hardsofttech.model.Dispositivo;
import cl.hardsofttech.model.Propietario;
import cl.hardsofttech.model.enums.CategoriaFalla;
import cl.hardsofttech.model.enums.EstadoPantalla;
import cl.hardsofttech.model.enums.MarcaConsola;
import cl.hardsofttech.model.enums.SistemaOperativo;
import cl.hardsofttech.model.enums.TipoEquipo;
import cl.hardsofttech.repository.DispositivoRepository;
import cl.hardsofttech.util.Validador;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class FormularioController {

    private static final String COMPUTADOR = "Computador";
    private static final String CELULAR = "Celular";
    private static final String CONSOLA = "Consola";

    @FXML
    private Label lblTitulo;
    @FXML
    private Label lblMensaje;

    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtModelo;
    @FXML
    private TextField txtAnio;
    @FXML
    private ComboBox<CategoriaFalla> cmbFalla;
    @FXML
    private TextArea txtDescripcion;

    @FXML
    private Pane paneComputador;
    @FXML
    private ComboBox<TipoEquipo> cmbTipoEquipo;
    @FXML
    private TextField txtRam;

    @FXML
    private Pane paneCelular;
    @FXML
    private ComboBox<SistemaOperativo> cmbSistemaOperativo;
    @FXML
    private ComboBox<EstadoPantalla> cmbPantalla;

    @FXML
    private Pane paneConsola;
    @FXML
    private ComboBox<MarcaConsola> cmbMarca;
    @FXML
    private TextField txtControles;

    @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtTelefono;

    @FXML
    private Button btnGuardar;

    private DispositivoRepository repository;
    private Dispositivo dispositivoEdicion;
    private boolean guardado;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(COMPUTADOR, CELULAR, CONSOLA));
        cmbFalla.setItems(FXCollections.observableArrayList(CategoriaFalla.values()));
        cmbTipoEquipo.setItems(FXCollections.observableArrayList(TipoEquipo.values()));
        cmbSistemaOperativo.setItems(FXCollections.observableArrayList(SistemaOperativo.values()));
        cmbPantalla.setItems(FXCollections.observableArrayList(EstadoPantalla.values()));
        cmbMarca.setItems(FXCollections.observableArrayList(MarcaConsola.values()));

        cmbTipo.valueProperty().addListener((obs, anterior, tipo) -> mostrarPanelDe(tipo));
        cmbTipo.setValue(COMPUTADOR);

        txtRut.focusedProperty().addListener((obs, estabaEnfocado, estaEnfocado) -> {
            if (!estaEnfocado) {
                autocompletarPropietario();
            }
        });

        ocultarMensaje();
    }

    public void configurar(DispositivoRepository repository, Dispositivo aEditar) {
        this.repository = repository;
        this.dispositivoEdicion = aEditar;

        if (aEditar == null) {
            lblTitulo.setText("Registrar dispositivo");
            try {
                txtCodigo.setText(repository.sugerirCodigo());
            } catch (AccesoDatosException e) {
                mostrarMensaje("No se pudo sugerir un código: " + e.getMessage());
            }
        } else {
            lblTitulo.setText("Editar orden " + aEditar.getCodigo());
            cargarFormulario(aEditar);
            cmbTipo.setDisable(true);
            txtCodigo.setDisable(true);
            txtRut.setDisable(true);
            txtNombre.setDisable(true);
            txtTelefono.setDisable(true);
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void onGuardar() {
        ocultarMensaje();
        try {
            Dispositivo dispositivo = construirDispositivo();
            if (dispositivoEdicion == null) {
                repository.registrar(dispositivo);
            } else {
                repository.modificar(dispositivo);
            }
            guardado = true;
            cerrarVentana();
        } catch (ValidacionException e) {
            mostrarMensaje(e.getMessage());
        } catch (AccesoDatosException e) {
            mostrarMensaje("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private Dispositivo construirDispositivo() {
        String tipo = Validador.opcionObligatoria("Tipo de dispositivo", cmbTipo.getValue());

        Propietario propietario = (dispositivoEdicion == null)
                ? new Propietario(txtRut.getText(), txtNombre.getText(), txtTelefono.getText())
                : dispositivoEdicion.getPropietario();

        String codigo = Validador.textoObligatorio("Código de orden", txtCodigo.getText());
        String modelo = txtModelo.getText();
        int anio = Validador.entero("Año de fabricación", txtAnio.getText());
        CategoriaFalla falla = cmbFalla.getValue();
        String descripcion = txtDescripcion.getText();

        Dispositivo nuevo;
        switch (tipo) {
            case COMPUTADOR -> nuevo = new Computador(codigo, modelo, anio, falla, descripcion, propietario,
                    cmbTipoEquipo.getValue(), Validador.entero("RAM (GB)", txtRam.getText()));
            case CELULAR -> nuevo = new Celular(codigo, modelo, anio, falla, descripcion, propietario,
                    cmbSistemaOperativo.getValue(), cmbPantalla.getValue());
            case CONSOLA -> nuevo = new Consola(codigo, modelo, anio, falla, descripcion, propietario,
                    cmbMarca.getValue(), Validador.entero("Cantidad de controles", txtControles.getText()));
            default -> throw new ValidacionException("Tipo de dispositivo no reconocido.");
        }

        if (dispositivoEdicion != null) {
            nuevo.setEstado(dispositivoEdicion.getEstado());
        }
        return nuevo;
    }

    private void cargarFormulario(Dispositivo d) {
        cmbTipo.setValue(d.getTipo());
        txtCodigo.setText(d.getCodigo());
        txtModelo.setText(d.getModelo());
        txtAnio.setText(String.valueOf(d.getAnioFabricacion()));
        cmbFalla.setValue(d.getCategoriaFalla());
        txtDescripcion.setText(d.getDescripcionProblema());

        txtRut.setText(d.getPropietario().getRut());
        txtNombre.setText(d.getPropietario().getNombreCompleto());
        txtTelefono.setText(d.getPropietario().getTelefono());

        if (d instanceof Computador c) {
            cmbTipoEquipo.setValue(c.getTipoEquipo());
            txtRam.setText(String.valueOf(c.getRamGb()));
        } else if (d instanceof Celular ce) {
            cmbSistemaOperativo.setValue(ce.getSistemaOperativo());
            cmbPantalla.setValue(ce.getEstadoPantalla());
        } else if (d instanceof Consola co) {
            cmbMarca.setValue(co.getMarca());
            txtControles.setText(String.valueOf(co.getCantidadControles()));
        }
    }

    private void autocompletarPropietario() {
        if (repository == null || dispositivoEdicion != null || txtRut.getText().isBlank()) {
            return;
        }
        try {
            String rut = Validador.rut(txtRut.getText());
            txtRut.setText(rut);
            repository.buscarPropietario(rut).ifPresent(propietario -> {
                txtNombre.setText(propietario.getNombreCompleto());
                txtTelefono.setText(propietario.getTelefono());
            });
        } catch (ValidacionException e) {
            mostrarMensaje(e.getMessage());
        } catch (AccesoDatosException e) {
            mostrarMensaje("Error de base de datos: " + e.getMessage());
        }
    }

    private void mostrarPanelDe(String tipo) {
        alternar(paneComputador, COMPUTADOR.equals(tipo));
        alternar(paneCelular, CELULAR.equals(tipo));
        alternar(paneConsola, CONSOLA.equals(tipo));
    }

    private void alternar(Pane panel, boolean visible) {
        panel.setVisible(visible);
        panel.setManaged(visible);
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.setVisible(true);
        lblMensaje.setManaged(true);
    }

    private void ocultarMensaje() {
        lblMensaje.setText("");
        lblMensaje.setVisible(false);
        lblMensaje.setManaged(false);
    }

    private void cerrarVentana() {
        ((Stage) btnGuardar.getScene().getWindow()).close();
    }
}
