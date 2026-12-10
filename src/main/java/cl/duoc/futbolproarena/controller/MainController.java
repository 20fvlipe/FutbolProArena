package cl.duoc.futbolproarena.controller;

import cl.duoc.futbolproarena.exception.DatosInvalidosException;
import cl.duoc.futbolproarena.exception.PersistenciaException;
import cl.duoc.futbolproarena.exception.ReglaNegocioException;
import cl.duoc.futbolproarena.model.Reserva;
import cl.duoc.futbolproarena.repository.ClienteRepository;
import cl.duoc.futbolproarena.repository.ReservaRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class MainController {

    private static final DateTimeFormatter FECHA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private TextField txtBuscar;
    @FXML private TableView<Reserva> tblReservas;
    @FXML private TableColumn<Reserva, String> colCodigo;
    @FXML private TableColumn<Reserva, String> colModalidad;
    @FXML private TableColumn<Reserva, String> colCliente;
    @FXML private TableColumn<Reserva, String> colRut;
    @FXML private TableColumn<Reserva, String> colEquipo;
    @FXML private TableColumn<Reserva, String> colFecha;
    @FXML private TableColumn<Reserva, String> colBloque;
    @FXML private TableColumn<Reserva, Integer> colCancha;
    @FXML private TableColumn<Reserva, String> colDetalle;
    @FXML private TableColumn<Reserva, String> colEstado;
    @FXML private TableColumn<Reserva, String> colTotal;
    @FXML private Label lblDetalleSeleccion;
    @FXML private Label lblContador;
    @FXML private Label lblTotalGeneral;

    private final ObservableList<Reserva> reservasObservable = FXCollections.observableArrayList();
    private FilteredList<Reserva> reservasFiltradas;

    private ClienteRepository clienteRepository;
    private ReservaRepository reservaRepository;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltroEnTiempoReal();

        tblReservas.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel == null) {
                lblDetalleSeleccion.setText("Selecciona una reserva en la tabla para ver el detalle de cobro.");
            } else {
                boolean frecuente = reservaRepository != null
                        && reservaRepository.esClienteFrecuente(sel.getCliente().getRut(), reservasObservable);
                lblDetalleSeleccion.setText(sel.generarResumenCobro(frecuente));
            }
        });
    }

    public void setRepositories(ClienteRepository clienteRepository, ReservaRepository reservaRepository) {
        this.clienteRepository = clienteRepository;
        this.reservaRepository = reservaRepository;
        recargarDatos();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colModalidad.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipoModalidad()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCliente().getNombreCompleto()));
        colRut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCliente().getRut()));
        colEquipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreEquipo()));
        colFecha.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFechaPartido().format(FECHA_FMT)));
        colBloque.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBloqueHorarioFormateado()));
        colCancha.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getNumeroCancha()));
        colDetalle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDetalleEspecifico()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().getEtiqueta()));
        colTotal.setCellValueFactory(d -> {
            Reserva r = d.getValue();
            boolean frecuente = reservaRepository != null
                    && reservaRepository.esClienteFrecuente(r.getCliente().getRut(), reservasObservable);
            int total = r.calcularCostoFinal(frecuente);
            String texto = String.format("$%,d%s", total, frecuente ? " (-10%)" : "");
            return new SimpleStringProperty(texto);
        });
    }

    private void configurarFiltroEnTiempoReal() {
        reservasFiltradas = new FilteredList<>(reservasObservable, r -> true);
        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> {
            String filtro = (nuevo == null) ? "" : nuevo.trim().toLowerCase();
            reservasFiltradas.setPredicate(r -> {
                if (filtro.isEmpty()) return true;
                return r.getCodigo().toLowerCase().contains(filtro)
                        || r.getCliente().getNombreCompleto().toLowerCase().contains(filtro)
                        || r.getCliente().getRut().toLowerCase().contains(filtro)
                        || r.getNombreEquipo().toLowerCase().contains(filtro)
                        || r.getTipoModalidad().toLowerCase().contains(filtro)
                        || r.getEstado().getEtiqueta().toLowerCase().contains(filtro);
            });
            actualizarResumenPie();
        });

        SortedList<Reserva> ordenadas = new SortedList<>(reservasFiltradas);
        ordenadas.comparatorProperty().bind(tblReservas.comparatorProperty());
        tblReservas.setItems(ordenadas);
    }

    private void recargarDatos() {
        try {
            List<Reserva> todas = reservaRepository.obtenerTodas();
            reservasObservable.setAll(todas);
            tblReservas.refresh();
            actualizarResumenPie();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    private void actualizarResumenPie() {
        lblContador.setText("Mostrando " + reservasFiltradas.size() + " de " + reservasObservable.size() + " reservas");
        int totalGeneral = (reservaRepository != null) ? reservaRepository.calcularTotalGeneral(reservasObservable) : 0;
        lblTotalGeneral.setText(String.format("Total en reservas: $%,d", totalGeneral));
    }

    @FXML
    private void onLimpiarBusqueda() {
        txtBuscar.clear();
    }

    @FXML
    private void onNuevaReserva() {
        abrirFormularioReserva(null);
    }

    @FXML
    private void onEditarReserva() {
        Reserva seleccionada = tblReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona una reserva de la tabla para editar.");
            return;
        }
        abrirFormularioReserva(seleccionada);
    }

    @FXML
    private void onAvanzarEstado() {
        Reserva seleccionada = tblReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona una reserva para avanzar su estado.");
            return;
        }
        try {
            reservaRepository.avanzarEstado(seleccionada);
            recargarDatos();
        } catch (ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Regla de Negocio", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void onEliminarReserva() {
        Reserva seleccionada = tblReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona una reserva para eliminar.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar Eliminación");
        confirm.setHeaderText("¿Eliminar la reserva " + seleccionada.getCodigo() + "?");
        confirm.setContentText("Equipo: " + seleccionada.getNombreEquipo() + " — Cliente: " + seleccionada.getCliente().getNombreCompleto());
        Optional<ButtonType> resp = confirm.showAndWait();

        if (resp.isPresent() && resp.get() == ButtonType.OK) {
            try {
                reservaRepository.eliminarReserva(seleccionada.getCodigo());
                recargarDatos();
            } catch (DatosInvalidosException | PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al Eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormularioReserva(Reserva reservaAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/futbolproarena/view/reserva-form-view.fxml"));
            Parent root = loader.load();

            ReservaFormController formController = loader.getController();
            formController.inicializarDatos(clienteRepository, reservaRepository, reservasObservable, reservaAEditar);

            Stage modal = new Stage();
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tblReservas.getScene().getWindow());
            modal.setTitle(reservaAEditar == null ? "Nueva Reserva" : "Editar Reserva " + reservaAEditar.getCodigo());
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/cl/duoc/futbolproarena/view/estilos.css").toExternalForm());
            modal.setScene(scene);
            modal.setResizable(false);
            modal.showAndWait();

            if (formController.isGuardadoExitoso()) {
                recargarDatos();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Interfaz", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
