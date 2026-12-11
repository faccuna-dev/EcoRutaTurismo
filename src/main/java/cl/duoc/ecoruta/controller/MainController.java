package cl.duoc.ecoruta.controller;

import cl.duoc.ecoruta.dao.ClienteDaoImpl;
import cl.duoc.ecoruta.dao.ExcursionDaoImpl;
import cl.duoc.ecoruta.dao.PersistenciaException;
import cl.duoc.ecoruta.model.Cliente;
import cl.duoc.ecoruta.model.Confirmable;
import cl.duoc.ecoruta.model.EstadoExcursion;
import cl.duoc.ecoruta.model.Excursion;
import cl.duoc.ecoruta.repository.EcoRutaRepository;
import cl.duoc.ecoruta.validacion.ValidacionException;
import javafx.application.Platform;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;


//Controlador de la vista principal de gestión de excursiones.

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Excursion> tablaExcursiones;
    @FXML private TableColumn<Excursion, String> colCodigo;
    @FXML private TableColumn<Excursion, String> colNombre;
    @FXML private TableColumn<Excursion, String> colTipo;
    @FXML private TableColumn<Excursion, String> colDestino;
    @FXML private TableColumn<Excursion, String> colCliente;
    @FXML private TableColumn<Excursion, String> colTemporada;
    @FXML private TableColumn<Excursion, Integer> colParticipantes;
    @FXML private TableColumn<Excursion, String> colEstado;
    @FXML private TableColumn<Excursion, Long> colValor;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnConfirmar;
    @FXML private Label lblEstado;
    @FXML private Label lblContador;

    private final EcoRutaRepository repositorio =
            new EcoRutaRepository(new ExcursionDaoImpl(), new ClienteDaoImpl());

    private final NumberFormat formatoPesos = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));
    private FilteredList<Excursion> excursionesFiltradas;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarTablaYBusqueda();
        configurarBotones();
        recargarDatos();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCodigo()));
        colNombre.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNombre()));
        colTipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTipo().getEtiqueta()));
        colDestino.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getDestino()));
        colCliente.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getCliente().getNombreCompleto() + " (" + c.getValue().getCliente().getRut() + ")"));
        colTemporada.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTemporada().toString()));
        colParticipantes.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getCantidadParticipantes()));
        colEstado.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getEstado().getEtiqueta()));

        colValor.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().calcularValor()));
        colValor.setCellFactory(columna -> new TableCell<Excursion, Long>() {
            @Override
            protected void updateItem(Long valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : formatoPesos.format(valor));
            }
        });
    }

    private void configurarTablaYBusqueda() {
        excursionesFiltradas = new FilteredList<>(repositorio.getExcursiones(), e -> true);

        txtBuscar.textProperty().addListener((observable, anterior, nuevo) ->
                excursionesFiltradas.setPredicate(excursion -> coincide(excursion, nuevo)));

        SortedList<Excursion> excursionesOrdenadas = new SortedList<>(excursionesFiltradas);
        excursionesOrdenadas.comparatorProperty().bind(tablaExcursiones.comparatorProperty());
        tablaExcursiones.setItems(excursionesOrdenadas);

        excursionesFiltradas.addListener((ListChangeListener<Excursion>) cambio -> actualizarContador());
    }

    private void configurarBotones() {
        BooleanBinding sinSeleccion = tablaExcursiones.getSelectionModel().selectedItemProperty().isNull();
        btnEditar.disableProperty().bind(sinSeleccion);
        btnEliminar.disableProperty().bind(sinSeleccion);
        btnConfirmar.disableProperty().bind(sinSeleccion);
    }

    private boolean coincide(Excursion excursion, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase();
        String buscadoSinPuntos = buscado.replace(".", "");
        Cliente cliente = excursion.getCliente();
        return excursion.getCodigo().toLowerCase().contains(buscado)
                || cliente.getRut().toLowerCase().contains(buscadoSinPuntos)
                || cliente.getNombreCompleto().toLowerCase().contains(buscado)
                || cliente.getTelefono().contains(buscado)
                || cliente.getCorreo().toLowerCase().contains(buscado);
    }

    @FXML
    private void onNueva() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Excursion seleccionada = tablaExcursiones.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            abrirFormulario(seleccionada);
        }
    }

    @FXML
    private void onEliminar() {
        Excursion seleccionada = tablaExcursiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar excursión " + seleccionada.getCodigo());
        confirmacion.setContentText("¿Desea eliminar \"" + seleccionada.getNombre()
                + "\"?\nEsta acción no se puede deshacer.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repositorio.eliminarExcursion(seleccionada);
                mostrarEstado("Excursión " + seleccionada.getCodigo() + " eliminada.");
            } catch (PersistenciaException ex) {
                mostrarError(ex.getMessage());
            }
        }
    }

    @FXML
    private void onConfirmar() {
        Excursion seleccionada = tablaExcursiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        if (seleccionada.getEstado() != EstadoExcursion.REGISTRADA) {
            mostrarInformacion("La excursión " + seleccionada.getCodigo() + " ya está en estado \""
                    + seleccionada.getEstado() + "\". Solo se puede confirmar la inscripción de una "
                    + "excursión en estado \"Registrada\".");
            return;
        }
        Confirmable confirmable = seleccionada;
        try {
            confirmable.confirmarInscripcion();
            seleccionada.setEstado(EstadoExcursion.CONFIRMADA);
            repositorio.actualizarExcursion(seleccionada, false);
            mostrarEstado("Inscripción de la excursión " + seleccionada.getCodigo() + " confirmada.");
        } catch (ValidacionException ex) {
            mostrarError(ex.getMessage());
        } catch (PersistenciaException ex) {
            mostrarError(ex.getMessage());
            recargarDatos();
        }
    }

    private void abrirFormulario(Excursion aEditar) {
        try {
            FXMLLoader cargador = new FXMLLoader(
                    getClass().getResource("/cl/duoc/ecoruta/view/excursion-form-view.fxml"));
            Parent raiz = cargador.load();

            ExcursionFormController formulario = cargador.getController();
            formulario.configurar(repositorio, aEditar);

            Stage ventana = new Stage();
            ventana.setTitle(aEditar == null ? "Nueva excursión" : "Editar excursión " + aEditar.getCodigo());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaExcursiones.getScene().getWindow());
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            mostrarEstado(aEditar == null ? "Listo: puede registrar otra excursión."
                    : "Edición finalizada.");
        } catch (IOException ex) {
            mostrarError("No se pudo abrir el formulario: " + ex.getMessage());
        }
    }

    private void recargarDatos() {
        try {
            repositorio.cargarDatos();
            mostrarEstado("Datos cargados desde la base de datos.");
        } catch (PersistenciaException ex) {
            lblEstado.getStyleClass().add("estado-error");
            lblEstado.setText("Sin conexión con la base de datos.");
            Platform.runLater(() -> mostrarError(ex.getMessage()));
        }
    }

    private void actualizarContador() {
        lblContador.setText("Mostrando " + excursionesFiltradas.size() + " de "
                + repositorio.getExcursiones().size() + " excursiones");
    }

    private void mostrarEstado(String mensaje) {
        lblEstado.getStyleClass().remove("estado-error");
        lblEstado.setText(mensaje);
        actualizarContador();
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText("No se pudo completar la operación");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarInformacion(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Información");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}