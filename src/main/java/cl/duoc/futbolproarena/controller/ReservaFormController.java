package cl.duoc.futbolproarena.controller;

import cl.duoc.futbolproarena.exception.DatosInvalidosException;
import cl.duoc.futbolproarena.exception.PersistenciaException;
import cl.duoc.futbolproarena.exception.ReglaNegocioException;
import cl.duoc.futbolproarena.model.CategoriaFutbol11;
import cl.duoc.futbolproarena.model.Cliente;
import cl.duoc.futbolproarena.model.EstadoReserva;
import cl.duoc.futbolproarena.model.Reserva;
import cl.duoc.futbolproarena.model.ReservaFutbol11;
import cl.duoc.futbolproarena.model.ReservaFutbolito;
import cl.duoc.futbolproarena.model.TipoHorario;
import cl.duoc.futbolproarena.model.TipoSuperficie;
import cl.duoc.futbolproarena.repository.ClienteRepository;
import cl.duoc.futbolproarena.repository.ReservaRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReservaFormController {

    @FXML private Label lblTituloFormulario;
    @FXML private CheckBox chkNuevoCliente;
    @FXML private ComboBox<Cliente> cmbClientes;
    @FXML private Button btnEliminarCliente;
    @FXML private TextField txtRutCliente;
    @FXML private TextField txtTelefonoCliente;
    @FXML private TextField txtNombreCliente;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtEquipo;
    @FXML private DatePicker dpFechaPartido;
    @FXML private ComboBox<LocalTime> cmbHoraInicio;
    @FXML private Spinner<Integer> spnCancha;
    @FXML private ComboBox<TipoHorario> cmbHorario;
    @FXML private ComboBox<EstadoReserva> cmbEstado;
    @FXML private Label lblDuracionResumen;

    @FXML private RadioButton rbFutbolito;
    @FXML private RadioButton rbFutbol11;
    @FXML private VBox panelFutbolito;
    @FXML private ComboBox<Integer> cmbDuracionFutbolito;
    @FXML private Spinner<Integer> spnPetos;

    @FXML private VBox panelFutbol11;
    @FXML private ComboBox<CategoriaFutbol11> cmbCategoriaF11;
    @FXML private ComboBox<TipoSuperficie> cmbSuperficieF11;
    @FXML private Spinner<Integer> spnCamarines;
    @FXML private CheckBox chkArbitro;

    @FXML private Label lblVistaPreviaCosto;

    private ClienteRepository clienteRepository;
    private ReservaRepository reservaRepository;
    private List<Reserva> reservasExistentes = List.of();
    private Reserva reservaEnEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        spnCancha.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 8, 1));
        spnPetos.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 14, 0));
        spnCamarines.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 2, 0));

        cmbHorario.setItems(FXCollections.observableArrayList(TipoHorario.values()));
        cmbHorario.getSelectionModel().select(TipoHorario.DIURNO);

        cmbEstado.setItems(FXCollections.observableArrayList(EstadoReserva.values()));
        cmbEstado.getSelectionModel().select(EstadoReserva.PENDIENTE);

        cmbDuracionFutbolito.setItems(FXCollections.observableArrayList(60, 80));
        cmbDuracionFutbolito.getSelectionModel().select(Integer.valueOf(60));

        cmbCategoriaF11.setItems(FXCollections.observableArrayList(CategoriaFutbol11.values()));
        cmbCategoriaF11.getSelectionModel().select(CategoriaFutbol11.ADULTA);

        cmbSuperficieF11.setItems(FXCollections.observableArrayList(TipoSuperficie.values()));
        cmbSuperficieF11.getSelectionModel().select(TipoSuperficie.PASTO_SINTETICO);

        List<LocalTime> horas = new ArrayList<>();
        for (int h = 8; h <= 22; h++) {
            horas.add(LocalTime.of(h, 0));
            if (h < 22) horas.add(LocalTime.of(h, 30));
        }
        cmbHoraInicio.setItems(FXCollections.observableArrayList(horas));
        cmbHoraInicio.getSelectionModel().select(LocalTime.of(16, 0));

        dpFechaPartido.setValue(LocalDate.now().plusDays(1));

        cmbClientes.valueProperty().addListener((obs, ant, sel) -> {
            if (sel != null && !chkNuevoCliente.isSelected()) {
                txtRutCliente.setText(sel.getRut());
                txtNombreCliente.setText(sel.getNombreCompleto());
                txtTelefonoCliente.setText(sel.getTelefono());
            }
            actualizarVistaPrevia();
        });

        cmbHoraInicio.valueProperty().addListener((obs, a, b) -> {
            if (b != null) {
                cmbHorario.getSelectionModel().select(b.getHour() >= 18 ? TipoHorario.NOCTURNO : TipoHorario.DIURNO);
            }
            actualizarVistaPrevia();
        });

        cmbHorario.valueProperty().addListener((obs, a, b) -> actualizarVistaPrevia());
        cmbDuracionFutbolito.valueProperty().addListener((obs, a, b) -> actualizarVistaPrevia());
        spnPetos.valueProperty().addListener((obs, a, b) -> actualizarVistaPrevia());
        cmbCategoriaF11.valueProperty().addListener((obs, a, b) -> actualizarVistaPrevia());
        cmbSuperficieF11.valueProperty().addListener((obs, a, b) -> actualizarVistaPrevia());
        spnCamarines.valueProperty().addListener((obs, a, b) -> actualizarVistaPrevia());
        chkArbitro.selectedProperty().addListener((obs, a, b) -> actualizarVistaPrevia());

        actualizarEstadoPanelesModalidad();
    }

    public void inicializarDatos(ClienteRepository clienteRepo, ReservaRepository reservaRepo,
                                 List<Reserva> existentes, Reserva reservaEditar) {
        this.clienteRepository = clienteRepo;
        this.reservaRepository = reservaRepo;
        this.reservasExistentes = existentes;
        this.reservaEnEdicion = reservaEditar;

        cargarClientesCombo(null);

        if (reservaEditar == null) {
            lblTituloFormulario.setText("Nueva Reserva de Cancha");
            txtCodigo.setText(reservaRepo.generarSiguienteCodigo(existentes));
            txtCodigo.setDisable(false);
            chkNuevoCliente.setSelected(false);
            onToggleNuevoCliente();
        } else {
            lblTituloFormulario.setText("Editar Reserva " + reservaEditar.getCodigo());
            txtCodigo.setText(reservaEditar.getCodigo());
            txtCodigo.setDisable(true);
            chkNuevoCliente.setSelected(false);
            onToggleNuevoCliente();

            cmbClientes.getSelectionModel().select(reservaEditar.getCliente());
            txtEquipo.setText(reservaEditar.getNombreEquipo());
            dpFechaPartido.setValue(reservaEditar.getFechaPartido());
            cmbHoraInicio.getSelectionModel().select(reservaEditar.getHoraInicio());
            spnCancha.getValueFactory().setValue(reservaEditar.getNumeroCancha());
            cmbHorario.getSelectionModel().select(reservaEditar.getHorario());
            cmbEstado.getSelectionModel().select(reservaEditar.getEstado());

            if (reservaEditar instanceof ReservaFutbolito rf) {
                rbFutbolito.setSelected(true);
                cmbDuracionFutbolito.getSelectionModel().select(Integer.valueOf(rf.getDuracionMinutos()));
                spnPetos.getValueFactory().setValue(rf.getCantidadPetos());
            } else if (reservaEditar instanceof ReservaFutbol11 r11) {
                rbFutbol11.setSelected(true);
                cmbCategoriaF11.getSelectionModel().select(r11.getCategoria());
                cmbSuperficieF11.getSelectionModel().select(r11.getTipoSuperficie());
                spnCamarines.getValueFactory().setValue(r11.getCantidadCamarines());
                chkArbitro.setSelected(r11.isIncluyeArbitro());
            }
            actualizarEstadoPanelesModalidad();
        }
        actualizarVistaPrevia();
    }

    private void cargarClientesCombo(String rutASeleccionar) {
        try {
            List<Cliente> clientes = clienteRepository.obtenerTodos();
            cmbClientes.setItems(FXCollections.observableArrayList(clientes));
            if (rutASeleccionar != null) {
                clientes.stream()
                        .filter(c -> c.getRut().equalsIgnoreCase(rutASeleccionar))
                        .findFirst()
                        .ifPresent(c -> cmbClientes.getSelectionModel().select(c));
            } else if (!clientes.isEmpty()) {
                cmbClientes.getSelectionModel().selectFirst();
            }
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void onToggleNuevoCliente() {
        boolean esNuevo = chkNuevoCliente.isSelected();
        cmbClientes.setDisable(esNuevo);
        btnEliminarCliente.setDisable(esNuevo);
        txtRutCliente.setDisable(!esNuevo);
        txtNombreCliente.setDisable(!esNuevo);
        txtTelefonoCliente.setDisable(!esNuevo);

        if (esNuevo) {
            txtRutCliente.clear();
            txtNombreCliente.clear();
            txtTelefonoCliente.clear();
        } else if (cmbClientes.getValue() != null) {
            Cliente sel = cmbClientes.getValue();
            txtRutCliente.setText(sel.getRut());
            txtNombreCliente.setText(sel.getNombreCompleto());
            txtTelefonoCliente.setText(sel.getTelefono());
        }
        actualizarVistaPrevia();
    }

    @FXML
    private void onEliminarCliente() {
        Cliente seleccionado = cmbClientes.getValue();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un cliente de la lista para eliminar.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar Cliente");
        confirm.setHeaderText("¿Eliminar a " + seleccionado.getNombreCompleto() + "?");
        confirm.setContentText("Se eliminarán también todas sus reservas asociadas.");
        Optional<ButtonType> resp = confirm.showAndWait();

        if (resp.isPresent() && resp.get() == ButtonType.OK) {
            try {
                clienteRepository.eliminarCliente(seleccionado.getRut());
                guardadoExitoso = true;
                cargarClientesCombo(null);
            } catch (DatosInvalidosException | PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al Eliminar Cliente", e.getMessage());
            }
        }
    }

    @FXML
    private void onCambiarModalidad() {
        actualizarEstadoPanelesModalidad();
        actualizarVistaPrevia();
    }

    private void actualizarEstadoPanelesModalidad() {
        boolean esFutbolito = rbFutbolito.isSelected();
        panelFutbolito.setDisable(!esFutbolito);
        panelFutbol11.setDisable(esFutbolito);
    }

    private void actualizarVistaPrevia() {
        if (dpFechaPartido.getValue() == null || cmbHoraInicio.getValue() == null
                || cmbHorario.getValue() == null || cmbEstado.getValue() == null
                || spnCancha.getValue() == null) {
            return;
        }
        if (rbFutbolito.isSelected() && (cmbDuracionFutbolito.getValue() == null || spnPetos.getValue() == null)) {
            return;
        }
        if (rbFutbol11.isSelected() && (cmbCategoriaF11.getValue() == null
                || cmbSuperficieF11.getValue() == null || spnCamarines.getValue() == null)) {
            return;
        }

        Cliente dummy = new Cliente("11111111-1", "Cliente", "999999999");
        Reserva preview = construirReservaDesdeFormulario(dummy);
        lblDuracionResumen.setText(preview.getDuracionMinutos() + " minutos (" + preview.getBloqueHorarioFormateado() + ")");

        String rutActual = chkNuevoCliente.isSelected()
                ? txtRutCliente.getText().trim()
                : (cmbClientes.getValue() != null ? cmbClientes.getValue().getRut() : "");
        boolean frecuente = reservaRepository != null
                && reservaRepository.esClienteFrecuente(rutActual, reservasExistentes);

        int costo = preview.calcularCostoFinal(frecuente);
        String nota = frecuente ? "Incluye 10% dcto. cliente frecuente" : "Tarifa normal";
        lblVistaPreviaCosto.setText(String.format("Costo estimado: $%,d (%s)", costo, nota));
    }

    @FXML
    private void onGuardar() {
        try {
            Cliente clienteFinal;
            boolean esClienteNuevo = chkNuevoCliente.isSelected();

            if (esClienteNuevo) {
                clienteFinal = new Cliente(
                        txtRutCliente.getText().trim().toUpperCase(),
                        txtNombreCliente.getText().trim(),
                        txtTelefonoCliente.getText().trim()
                );
            } else {
                clienteFinal = cmbClientes.getValue();
                if (clienteFinal == null) {
                    throw new DatosInvalidosException("Debes seleccionar un cliente registrado o marcar 'Registrar cliente nuevo'.");
                }
            }

            Reserva reserva = construirReservaDesdeFormulario(clienteFinal);
            reservaRepository.validarReservaPrevia(reserva, reservaEnEdicion == null);

            if (esClienteNuevo) {
                clienteRepository.registrarCliente(clienteFinal);
            }

            if (reservaEnEdicion == null) {
                reservaRepository.registrarReserva(reserva);
            } else {
                reservaRepository.actualizarReserva(reserva);
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (DatosInvalidosException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos Inválidos", e.getMessage());
        } catch (ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Regla de Negocio", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Persistencia", e.getMessage());
        }
    }

    private Reserva construirReservaDesdeFormulario(Cliente cliente) {
        String codigo = txtCodigo.getText().trim().toUpperCase();
        String equipo = txtEquipo.getText().trim();
        LocalDate fecha = dpFechaPartido.getValue();
        LocalTime hora = cmbHoraInicio.getValue();
        TipoHorario horario = cmbHorario.getValue();
        int cancha = spnCancha.getValue();
        EstadoReserva estado = cmbEstado.getValue();

        if (rbFutbolito.isSelected()) {
            int duracion = cmbDuracionFutbolito.getValue();
            int petos = spnPetos.getValue();
            return new ReservaFutbolito(codigo, cliente, equipo, fecha, hora, horario, cancha, estado, duracion, petos);
        } else {
            CategoriaFutbol11 cat = cmbCategoriaF11.getValue();
            TipoSuperficie sup = cmbSuperficieF11.getValue();
            int camarines = spnCamarines.getValue();
            boolean arbitro = chkArbitro.isSelected();
            return new ReservaFutbol11(codigo, cliente, equipo, fecha, hora, horario, cancha, estado,
                    cat, sup, arbitro, camarines);
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
