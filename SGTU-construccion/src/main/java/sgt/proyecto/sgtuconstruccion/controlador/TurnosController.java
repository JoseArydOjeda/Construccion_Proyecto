package sgt.proyecto.sgtuconstruccion.controlador;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import sgt.proyecto.sgtuconstruccion.modelo.EstadoTurno;
import sgt.proyecto.sgtuconstruccion.modelo.Turno;
import sgt.proyecto.sgtuconstruccion.modelo.Ventanilla;
import sgt.proyecto.sgtuconstruccion.servicios.ServicioTurnos;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Optional;

public class TurnosController {

    @FXML private Label lblEstadoV1;
    @FXML private Label lblEstadoV2;
    @FXML private Label lblEstadoV3;
    @FXML private Label lblTurnoV1;
    @FXML private Label lblTurnoV2;
    @FXML private Label lblTurnoV3;

    @FXML private RadioButton rbV1;
    @FXML private RadioButton rbV2;
    @FXML private RadioButton rbV3;
    @FXML private ToggleGroup grpVentanillas;

    @FXML private TableView<Turno> tblEspera;
    @FXML private TableColumn<Turno, String> colIdEspera;
    @FXML private TableColumn<Turno, LocalDateTime> colFechaEspera;
    @FXML private TableColumn<Turno, Long> colSecuencia;
    @FXML private TableColumn<Turno, EstadoTurno> colEstadoEspera;

    @FXML private TableView<Turno> tblHistorial;
    @FXML private TableColumn<Turno, String> colIdHistorial;
    @FXML private TableColumn<Turno, LocalDateTime> colFechaHistorial;
    @FXML private TableColumn<Turno, EstadoTurno> colEstadoHistorial;
    @FXML private TableColumn<Turno, String> colVentanilla;

    @FXML private Button btnRegistrarTurno;
    @FXML private Button btnAsignar;
    @FXML private Button btnFinalizar;
    @FXML private Button btnCancelar;

    @FXML private TextArea txtMensajes;

    private ServicioTurnos servicio;
    private final ObservableList<Turno> esperaData = FXCollections.observableArrayList();
    private final ObservableList<Turno> historialData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarColumnas();
        tblEspera.setItems(esperaData);
        tblHistorial.setItems(historialData);

        try {
            servicio = new ServicioTurnos(Paths.get("data"));
        } catch (IOException e) {
            mensaje("No se pudo inicializar la persistencia: " + e.getMessage());
            deshabilitarAcciones();
            return;
        }

        grpVentanillas.selectedToggleProperty().addListener((obs, anterior, nuevo) -> actualizarUI());

        servicio.agregarListener(() -> Platform.runLater(this::actualizarUI));

        actualizarUI();
    }

    private void configurarColumnas() {
        colIdEspera.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFechaEspera.setCellValueFactory(new PropertyValueFactory<>("fechaRegistro"));
        colSecuencia.setCellValueFactory(new PropertyValueFactory<>("secuencia"));
        colEstadoEspera.setCellValueFactory(new PropertyValueFactory<>("estado"));

        colIdHistorial.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFechaHistorial.setCellValueFactory(new PropertyValueFactory<>("fechaRegistro"));
        colEstadoHistorial.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colVentanilla.setCellValueFactory(new PropertyValueFactory<>("ventanilla"));

        colFechaEspera.setCellFactory(fechaCellFactory());
        colFechaHistorial.setCellFactory(fechaCellFactory());
        colVentanilla.setCellFactory(col -> new TableCell<Turno, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else {
                    setText(item == null ? "-" : item);
                }
            }
        });
    }

    private Callback<TableColumn<Turno, LocalDateTime>, TableCell<Turno, LocalDateTime>> fechaCellFactory() {
        return col -> new TableCell<Turno, LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                }
            }
        };
    }

    private void deshabilitarAcciones() {
        btnRegistrarTurno.setDisable(true);
        btnAsignar.setDisable(true);
        btnFinalizar.setDisable(true);
        btnCancelar.setDisable(true);
    }

    @FXML
    public void registrarTurno() {
        if (servicio == null) return;
        try {
            Turno t = servicio.registrarTurno();
            mensaje("Turno registrado: " + t.getId());
        } catch (Exception e) {
            mensaje("Error al registrar turno: " + e.getMessage());
        }
        actualizarUI();
    }

    @FXML
    public void solicitarTurno() {
        if (servicio == null) return;
        String v = ventanillaSeleccionada();
        if (v == null) {
            mensaje("Seleccione una ventanilla.");
            return;
        }
        try {
            Turno t = servicio.asignarTurno(v);
            if (t == null) {
                mensaje("No hay turnos en espera.");
            } else {
                mensaje("Turno " + t.getId() + " asignado a " + v + ".");
            }
        } catch (Exception e) {
            mensaje("No se pudo asignar: " + e.getMessage());
        }
        actualizarUI();
    }

    @FXML
    public void finalizarAtencion() {
        if (servicio == null) return;
        String v = ventanillaSeleccionada();
        if (v == null) {
            mensaje("Seleccione una ventanilla.");
            return;
        }
        try {
            Turno t = servicio.finalizarAtencion(v);
            if (t == null) {
                mensaje("La ventanilla " + v + " no tiene atención activa.");
            } else {
                mensaje("Atención finalizada en " + v + " (turno " + t.getId() + ").");
            }
        } catch (Exception e) {
            mensaje("Error al finalizar atención: " + e.getMessage());
        }
        actualizarUI();
    }

    @FXML
    public void cancelarTurno() {
        if (servicio == null) return;
        Turno seleccionado = tblEspera.getSelectionModel().getSelectedItem();
        String id = (seleccionado != null) ? seleccionado.getId() : null;

        if (id == null) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Cancelar turno");
            dialog.setHeaderText("Ingrese el ID del turno a cancelar");
            Optional<String> res = dialog.showAndWait();
            if (res.isEmpty()) return;
            id = res.get().trim();
        }
        if (id.isEmpty()) {
            mensaje("ID inválido.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Cancelar el turno " + id + "?", ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> r = confirm.showAndWait();
        if (r.isEmpty() || r.get() != ButtonType.OK) return;

        try {
            boolean ok = servicio.cancelarTurnoPorId(id);
            if (ok) {
                mensaje("Turno " + id + " cancelado.");
            } else {
                mensaje("No se pudo cancelar: turno inexistente o no en espera.");
            }
        } catch (Exception e) {
            mensaje("Error al cancelar turno: " + e.getMessage());
        }
        actualizarUI();
    }

    private String ventanillaSeleccionada() {
        Toggle t = grpVentanillas.getSelectedToggle();
        if (t == rbV1) return "V01";
        if (t == rbV2) return "V02";
        if (t == rbV3) return "V03";
        return null;
    }

    private void actualizarUI() {
        if (servicio == null) return;
        // Ventanillas
        for (Ventanilla v : servicio.consultarVentanillas()) {
            String id = v.getId();
            String estado = "Estado: " + v.getEstado();
            String turno = "Turno: " + (v.getTurnoActual() == null ? "Ninguno" : v.getTurnoActual().getId());
            if ("V01".equals(id)) { lblEstadoV1.setText(estado); lblTurnoV1.setText(turno); }
            else if ("V02".equals(id)) { lblEstadoV2.setText(estado); lblTurnoV2.setText(turno); }
            else if ("V03".equals(id)) { lblEstadoV3.setText(estado); lblTurnoV3.setText(turno); }
        }

        esperaData.setAll(servicio.consultarCola());
        historialData.setAll(servicio.consultarHistorial());

        // Habilitar finalizar solo si la ventanilla seleccionada está ocupada
        String v = ventanillaSeleccionada();
        boolean ocupada = false;
        if (v != null) {
            for (Ventanilla vv : servicio.consultarVentanillas()) {
                if (vv.getId().equals(v) && "OCUPADA".equals(vv.getEstado())) {
                    ocupada = true;
                }
            }
        }
        btnFinalizar.setDisable(!ocupada);
    }

    private void mensaje(String texto) {
        if (txtMensajes == null) return;
        String actual = txtMensajes.getText();
        if (actual == null || actual.isBlank()) {
            txtMensajes.setText(texto);
        } else {
            txtMensajes.setText(actual + "\n" + texto);
        }
    }
}
