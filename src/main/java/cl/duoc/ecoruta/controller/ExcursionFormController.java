package cl.duoc.ecoruta.controller;

import cl.duoc.ecoruta.dao.PersistenciaException;
import cl.duoc.ecoruta.model.*;
import cl.duoc.ecoruta.repository.EcoRutaRepository;
import cl.duoc.ecoruta.validacion.ValidacionException;
import cl.duoc.ecoruta.validacion.Validador;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;


// Controlador del formulario modal para registrar o editar una excursión.

public class ExcursionFormController {

    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<TipoExcursion> cmbTipo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtDestino;
    @FXML private TextField txtDuracion;
    @FXML private TextField txtParticipantes;
    @FXML private ComboBox<Temporada> cmbTemporada;
    @FXML private ComboBox<EstadoExcursion> cmbEstado;

    @FXML private GridPane panelSenderismo;
    @FXML private ComboBox<Dificultad> cmbDificultad;
    @FXML private TextField txtDesnivel;
    @FXML private GridPane panelKayak;
    @FXML private ComboBox<Modalidad> cmbModalidad;
    @FXML private TextField txtProfundidad;
    @FXML private GridPane panelAstronomia;
    @FXML private TextField txtTelescopios;
    @FXML private ComboBox<TipoObservacion> cmbTipoObservacion;

    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private CheckBox chkClienteNuevo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;

    @FXML private Label lblError;
    @FXML private Button btnGuardar;

    private EcoRutaRepository repositorio;
    private Excursion excursionEditada;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TipoExcursion.values()));
        cmbTemporada.setItems(FXCollections.observableArrayList(Temporada.values()));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoExcursion.values()));
        cmbDificultad.setItems(FXCollections.observableArrayList(Dificultad.values()));
        cmbModalidad.setItems(FXCollections.observableArrayList(Modalidad.values()));
        cmbTipoObservacion.setItems(FXCollections.observableArrayList(TipoObservacion.values()));

        cmbEstado.setValue(EstadoExcursion.REGISTRADA);
        cmbEstado.setDisable(true);

        cmbTipo.valueProperty().addListener((observable, anterior, nuevo) -> habilitarSegunTipo(nuevo));
        chkClienteNuevo.selectedProperty().addListener((observable, anterior, marcado) ->
                habilitarModoCliente(marcado));

        habilitarSegunTipo(null);
        habilitarModoCliente(false);
    }

    public void configurar(EcoRutaRepository repositorio, Excursion excursion) {
        this.repositorio = repositorio;
        this.excursionEditada = excursion;
        cmbCliente.setItems(repositorio.getClientes());
        if (excursion != null) {
            cargarDatosEnFormulario(excursion);
        }
    }

    private void habilitarSegunTipo(TipoExcursion tipo) {
        panelSenderismo.setDisable(tipo != TipoExcursion.SENDERISMO);
        panelKayak.setDisable(tipo != TipoExcursion.KAYAK);
        panelAstronomia.setDisable(tipo != TipoExcursion.OBSERVACION_ASTRONOMICA);
    }

    private void habilitarModoCliente(boolean clienteNuevo) {
        cmbCliente.setDisable(clienteNuevo);
        txtRut.setDisable(!clienteNuevo);
        txtNombreCliente.setDisable(!clienteNuevo);
        txtTelefono.setDisable(!clienteNuevo);
        txtCorreo.setDisable(!clienteNuevo);
    }

    private void cargarDatosEnFormulario(Excursion e) {
        lblTitulo.setText("Editar excursión " + e.getCodigo());

        txtCodigo.setText(e.getCodigo());
        txtCodigo.setDisable(true);
        cmbTipo.setValue(e.getTipo());
        cmbTipo.setDisable(true);
        txtNombre.setText(e.getNombre());
        txtDestino.setText(e.getDestino());
        txtDuracion.setText(String.valueOf(e.getDuracionHoras()));
        txtParticipantes.setText(String.valueOf(e.getCantidadParticipantes()));
        cmbTemporada.setValue(e.getTemporada());
        cmbEstado.setValue(e.getEstado());
        cmbEstado.setDisable(false);

        switch (e.getTipo()) {
            case SENDERISMO -> {
                Senderismo s = (Senderismo) e;
                cmbDificultad.setValue(s.getDificultad());
                txtDesnivel.setText(String.valueOf(s.getDesnivelPositivo()));
            }
            case KAYAK -> {
                Kayak k = (Kayak) e;
                cmbModalidad.setValue(k.getModalidad());
                txtProfundidad.setText(String.valueOf(k.getProfundidadMaxima()));
            }
            case OBSERVACION_ASTRONOMICA -> {
                ObservacionAstronomica o = (ObservacionAstronomica) e;
                txtTelescopios.setText(String.valueOf(o.getCantidadTelescopios()));
                cmbTipoObservacion.setValue(o.getTipoObservacion());
            }
        }

        for (Cliente cliente : repositorio.getClientes()) {
            if (cliente.getRut().equals(e.getCliente().getRut())) {
                cmbCliente.setValue(cliente);
            }
        }
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            Cliente cliente = leerCliente();
            Excursion excursion = construirExcursion(cliente);
            boolean clienteNuevo = chkClienteNuevo.isSelected();

            if (excursionEditada == null) {
                repositorio.registrarExcursion(excursion, clienteNuevo);
            } else {
                repositorio.actualizarExcursion(excursion, clienteNuevo);
            }
            cerrarVentana();
        } catch (ValidacionException ex) {
            lblError.setText(ex.getMessage());
        } catch (PersistenciaException ex) {
            lblError.setText("Error de base de datos: " + ex.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private Cliente leerCliente() throws ValidacionException {
        if (chkClienteNuevo.isSelected()) {
            return new Cliente(txtRut.getText(), txtNombreCliente.getText(),
                    txtTelefono.getText(), txtCorreo.getText());
        }
        Cliente seleccionado = cmbCliente.getValue();
        if (seleccionado == null) {
            throw new ValidacionException("Debe seleccionar un cliente de la lista o registrar uno nuevo.");
        }
        return seleccionado;
    }

    private Excursion construirExcursion(Cliente cliente) throws ValidacionException {
        TipoExcursion tipo = Validador.validarSeleccion(cmbTipo.getValue(), "el tipo de excursión");
        String codigo = (excursionEditada == null) ? txtCodigo.getText() : excursionEditada.getCodigo();
        String nombre = txtNombre.getText();
        String destino = txtDestino.getText();
        int duracion = leerEntero(txtDuracion, "duración (horas)");
        int participantes = leerEntero(txtParticipantes, "cantidad de participantes");
        Temporada temporada = Validador.validarSeleccion(cmbTemporada.getValue(), "la temporada");
        EstadoExcursion estado = Validador.validarSeleccion(cmbEstado.getValue(), "el estado");

        return switch (tipo) {
            case SENDERISMO -> new Senderismo(codigo, nombre, destino, duracion, participantes,
                    temporada, estado, cliente,
                    Validador.validarSeleccion(cmbDificultad.getValue(), "la dificultad"),
                    leerEntero(txtDesnivel, "desnivel positivo (m)"));
            case KAYAK -> new Kayak(codigo, nombre, destino, duracion, participantes,
                    temporada, estado, cliente,
                    Validador.validarSeleccion(cmbModalidad.getValue(), "la modalidad"),
                    leerEntero(txtProfundidad, "profundidad máxima (m)"));
            case OBSERVACION_ASTRONOMICA -> new ObservacionAstronomica(codigo, nombre, destino,
                    duracion, participantes, temporada, estado, cliente,
                    leerEntero(txtTelescopios, "cantidad de telescopios"),
                    Validador.validarSeleccion(cmbTipoObservacion.getValue(), "el tipo de observación"));
        };
    }

    private int leerEntero(TextField campo, String nombreCampo) throws ValidacionException {
        String texto = Validador.validarTexto(campo.getText(), nombreCampo);
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException ex) {
            throw new ValidacionException("El campo " + nombreCampo + " debe ser un número entero.");
        }
    }

    private void cerrarVentana() {
        ((Stage) btnGuardar.getScene().getWindow()).close();
    }
}