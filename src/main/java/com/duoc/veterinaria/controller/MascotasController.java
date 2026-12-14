package com.duoc.veterinaria.controller;

import com.duoc.veterinaria.dao.MascotasDaoException;
import com.duoc.veterinaria.model.Conejo;
import com.duoc.veterinaria.model.Gato;
import com.duoc.veterinaria.model.Mascota;
import com.duoc.veterinaria.model.Perro;
import com.duoc.veterinaria.repository.MascotasRepository;
import com.duoc.veterinaria.repository.MascotasRepositoryImpl;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.time.Year;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class MascotasController {
    private static final String PERRO = "Perro";
    private static final String GATO = "Gato";
    private static final String CONEJO = "Conejo";
    private static final String TODOS = "todos";
    private static final List<String> TIPOS = Arrays.asList(PERRO, GATO, CONEJO);
    private static final String CLASE_ERROR = "campo-error";

    private Mascota mascotaSeleccionada = null;
    private final MascotasRepository repo;
    private final ObservableList<Mascota> mascotas = FXCollections.observableArrayList();
    private FilteredList<Mascota> mascotasFiltradas;
    private final List<String> errores = new ArrayList<>();

    public MascotasController() {
        this.repo = new MascotasRepositoryImpl();
    }

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtAnioNacimiento;
    @FXML private TextField txtPeso;
    @FXML private Label lblOpcion;
    @FXML private ComboBox<String> cmbOpcion;
    @FXML private TextField txtRaza;
    @FXML private CheckBox chkEspecial;
    @FXML private CheckBox chkEsterilizada;
    @FXML private Label lblHorasFuera;
    @FXML private TextField txtHorasFuera;
    @FXML private Label lblLargoOrejas;
    @FXML private TextField txtLargoOrejas;
    @FXML private TextField txtBuscarId;
    @FXML private Label lblModo;
    @FXML private Button btnGuardar;
    @FXML private Button btnActualizar;
    @FXML private Button btnConsultar;
    @FXML private Button btnEliminar;
    @FXML private TextField txtFiltro;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private Label lblConteo;

    @FXML private TableView<Mascota> tableMascotas;
    @FXML private TableColumn<Mascota, Long> colId;
    @FXML private TableColumn<Mascota, String> colTipo;
    @FXML private TableColumn<Mascota, String> colDescripcion;
    @FXML private TableColumn<Mascota, Integer> colAnio;
    @FXML private TableColumn<Mascota, Double> colPeso;
    @FXML private TableColumn<Mascota, String> colEsterilizada;
    @FXML private TableColumn<Mascota, String> colDetalle;
    @FXML private TableColumn<Mascota, String> colEtapaVida;

    @FXML
    public void initialize() {
        configurarFormulario();
        configurarColumnas();
        configurarFiltros();
        configurarLimpiezaDeErrores();
        cargarTabla();

        tableMascotas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada != null) {
                cargarMascotaEnFormulario(seleccionada);
            }
        });
    }

    private void configurarFormulario() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPOS));
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposSegunTipo(actual));
        cmbTipo.getSelectionModel().selectFirst();
    }

    private void actualizarCamposSegunTipo(String tipo) {
        boolean esConejo = CONEJO.equals(tipo);
        mostrar(cmbOpcion, !esConejo);
        mostrar(txtRaza, esConejo);
        mostrar(lblHorasFuera, esConejo);
        mostrar(txtHorasFuera, esConejo);
        mostrar(lblLargoOrejas, esConejo);
        mostrar(txtLargoOrejas, esConejo);

        if (PERRO.equals(tipo)) {
            lblOpcion.setText("tamaño:");
            cmbOpcion.setItems(FXCollections.observableArrayList(Perro.TAMANIOS));
            chkEspecial.setText("¿es de raza?");
            cmbOpcion.setDisable(false);
            chkEspecial.setDisable(false);
        } else if (GATO.equals(tipo)) {
            lblOpcion.setText("tipo de pelaje:");
            cmbOpcion.setItems(FXCollections.observableArrayList(Gato.TIPOS_PELAJE));
            chkEspecial.setText("¿es de interior?");
            cmbOpcion.setDisable(false);
            chkEspecial.setDisable(false);
        } else if (esConejo) {
            lblOpcion.setText("raza:");
            cmbOpcion.getItems().clear();
            chkEspecial.setText("¿orejas caídas?");
            chkEspecial.setDisable(false);
        } else {
            lblOpcion.setText("opción:");
            cmbOpcion.getItems().clear();
            chkEspecial.setText("atributo especial");
            cmbOpcion.setDisable(true);
            chkEspecial.setDisable(true);
        }
        cmbOpcion.getSelectionModel().clearSelection();
        chkEspecial.setSelected(false);
        txtRaza.clear();
        txtHorasFuera.clear();
        txtLargoOrejas.clear();
        limpiarErrores();
    }

    private void mostrar(Node nodo, boolean visible) {
        nodo.setVisible(visible);
        nodo.setManaged(visible);
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colAnio.setCellValueFactory(new PropertyValueFactory<>("anioNacimiento"));
        colPeso.setCellValueFactory(new PropertyValueFactory<>("pesoKg"));

        colTipo.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTipo()));

        colEsterilizada.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEsterilizada() ? "sí" : "no"));

        colDetalle.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDetalle()));

        colEtapaVida.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEtapaVida()));

        tableMascotas.setPlaceholder(new Label("no hay mascotas para mostrar"));
    }

    private void configurarFiltros() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList(TODOS, PERRO, GATO, CONEJO));
        cmbFiltroTipo.getSelectionModel().selectFirst();

        mascotasFiltradas = new FilteredList<>(mascotas, m -> true);
        SortedList<Mascota> mascotasOrdenadas = new SortedList<>(mascotasFiltradas);
        mascotasOrdenadas.comparatorProperty().bind(tableMascotas.comparatorProperty());
        tableMascotas.setItems(mascotasOrdenadas);

        txtFiltro.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        mascotasFiltradas.addListener((ListChangeListener<Mascota>) cambio -> actualizarConteo());
        actualizarConteo();
    }

    private void aplicarFiltro() {
        String texto = txtFiltro.getText() == null ? "" : txtFiltro.getText().trim().toLowerCase();
        String tipo = cmbFiltroTipo.getValue();
        mascotasFiltradas.setPredicate(m -> coincideTipo(m, tipo) && coincideTexto(m, texto));
        actualizarConteo();
    }

    private boolean coincideTipo(Mascota mascota, String tipo) {
        return tipo == null || TODOS.equals(tipo) || tipo.equals(mascota.getTipo());
    }

    private boolean coincideTexto(Mascota mascota, String texto) {
        if (texto.isEmpty()) {
            return true;
        }
        return mascota.getDescripcion().toLowerCase().contains(texto)
                || mascota.getDetalle().toLowerCase().contains(texto)
                || mascota.getEtapaVida().toLowerCase().contains(texto)
                || String.valueOf(mascota.getId()).equals(texto);
    }

    private void actualizarConteo() {
        lblConteo.setText("mostrando " + mascotasFiltradas.size() + " de " + mascotas.size() + " mascotas");
    }

    @FXML
    public void quitarFiltro() {
        txtFiltro.clear();
        cmbFiltroTipo.getSelectionModel().selectFirst();
    }

    private void configurarLimpiezaDeErrores() {
        for (TextField campo : Arrays.asList(txtDescripcion, txtAnioNacimiento, txtPeso, txtRaza,
                txtHorasFuera, txtLargoOrejas, txtBuscarId)) {
            campo.textProperty().addListener((obs, anterior, actual) -> quitarError(campo));
        }
        cmbOpcion.valueProperty().addListener((obs, anterior, actual) -> quitarError(cmbOpcion));
    }

    private void cargarMascotaEnFormulario(Mascota mascota) {
        this.mascotaSeleccionada = mascota;

        txtDescripcion.setText(mascota.getDescripcion());
        txtAnioNacimiento.setText(String.valueOf(mascota.getAnioNacimiento()));
        txtPeso.setText(String.valueOf(mascota.getPesoKg()));
        chkEsterilizada.setSelected(mascota.getEsterilizada());

        if (mascota instanceof Perro) {
            Perro p = (Perro) mascota;
            cmbTipo.setValue(PERRO);
            cmbOpcion.setValue(p.getTamanio());
            chkEspecial.setSelected(p.getEsDeRaza());
        } else if (mascota instanceof Gato) {
            Gato g = (Gato) mascota;
            cmbTipo.setValue(GATO);
            cmbOpcion.setValue(g.getTipoPelaje());
            chkEspecial.setSelected(g.getEsDeInterior());
        } else if (mascota instanceof Conejo) {
            Conejo c = (Conejo) mascota;
            cmbTipo.setValue(CONEJO);
            txtRaza.setText(c.getRaza());
            chkEspecial.setSelected(c.getOrejasCaidas());
            txtHorasFuera.setText(String.valueOf(c.getHorasFueraJaula()));
            txtLargoOrejas.setText(String.valueOf(c.getLargoOrejasCm()));
        }

        limpiarErrores();
        cmbTipo.setDisable(true);
        lblModo.setText("modo: editando ID #" + mascota.getId());
        btnGuardar.setDisable(true);
        btnActualizar.setDisable(false);
        btnConsultar.setDisable(false);
        btnEliminar.setDisable(false);
    }

    @FXML
    public void guardarMascota() {
        if (!formularioValido()) {
            return;
        }
        try {
            Mascota nueva = construirMascotaDesdeFormulario(0L);
            repo.crearMascota(nueva);
            mostrarAlerta(Alert.AlertType.INFORMATION, "listo", "mascota guardada correctamente.");
            limpiarFormulario();
            cargarTabla();
        } catch (IllegalArgumentException ex) {
            mostrarAlerta(Alert.AlertType.WARNING, "datos inválidos", ex.getMessage());
        } catch (MascotasDaoException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "error de base de datos", ex.getMessage());
        }
    }

    @FXML
    public void actualizarMascota() {
        if (mascotaSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "sin selección", "selecciona una mascota de la tabla.");
            return;
        }
        if (!formularioValido()) {
            return;
        }
        try {
            Long id = mascotaSeleccionada.getId();
            Mascota editada = construirMascotaDesdeFormulario(id);

            boolean confirmado = confirmar("confirmar actualización",
                    "¿guardar los cambios de la mascota ID #" + id + "?");
            if (confirmado) {
                repo.actualizarMascota(id, editada);
                mostrarAlerta(Alert.AlertType.INFORMATION, "listo", "mascota actualizada correctamente.");
                limpiarFormulario();
                cargarTabla();
            }
        } catch (IllegalArgumentException ex) {
            mostrarAlerta(Alert.AlertType.WARNING, "datos inválidos", ex.getMessage());
        } catch (MascotasDaoException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "error de base de datos", ex.getMessage());
        }
    }

    @FXML
    public void eliminarMascota() {
        if (mascotaSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "sin selección", "selecciona una mascota de la tabla.");
            return;
        }
        boolean confirmado = confirmar("confirmar eliminación",
                "¿segura que quieres eliminar a '" + mascotaSeleccionada.getDescripcion()
                        + "' (ID #" + mascotaSeleccionada.getId() + ")?\nesta acción no se puede deshacer.");
        if (confirmado) {
            try {
                repo.eliminarMascotaPorId(mascotaSeleccionada.getId());
                limpiarFormulario();
                cargarTabla();
            } catch (MascotasDaoException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "error de base de datos", ex.getMessage());
            }
        }
    }

    @FXML
    public void consultarMascotaSeleccionada() {
        if (mascotaSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "sin selección", "selecciona una mascota de la tabla.");
            return;
        }
        Long id = mascotaSeleccionada.getId();
        try {
            Mascota desdeBaseDeDatos = repo.obtenerMascotaPorId(id);
            if (desdeBaseDeDatos == null) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "sin resultados",
                        "la mascota con ID #" + id + " ya no existe en la base de datos.");
                limpiarFormulario();
                cargarTabla();
                return;
            }
            mostrarFicha(desdeBaseDeDatos);
        } catch (MascotasDaoException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "error de base de datos", ex.getMessage());
        }
    }

    @FXML
    public void buscarPorId() {
        quitarError(txtBuscarId);
        Long id;
        try {
            id = Long.parseLong(txtBuscarId.getText().trim());
            if (id <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            errores.clear();
            marcarError(txtBuscarId, "el ID debe ser un número entero positivo (ej: 1).");
            mostrarAlerta(Alert.AlertType.WARNING, "ID inválido", "el ID debe ser un número entero positivo (ej: 1).");
            return;
        }
        try {
            Mascota encontrada = repo.obtenerMascotaPorId(id);
            if (encontrada == null) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "sin resultados", "no existe una mascota con ID #" + id + ".");
                return;
            }
            for (Mascota m : tableMascotas.getItems()) {
                if (m.getId().equals(encontrada.getId())) {
                    tableMascotas.getSelectionModel().select(m);
                    tableMascotas.scrollTo(m);
                    return;
                }
            }
            cargarMascotaEnFormulario(encontrada);
        } catch (MascotasDaoException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "error de base de datos", ex.getMessage());
        }
    }

    @FXML
    public void limpiarFormulario() {
        mascotaSeleccionada = null;
        txtDescripcion.clear();
        txtAnioNacimiento.clear();
        txtPeso.clear();
        txtBuscarId.clear();
        chkEsterilizada.setSelected(false);

        cmbTipo.setDisable(false);
        cmbTipo.getSelectionModel().clearSelection();
        cmbTipo.getSelectionModel().selectFirst();
        tableMascotas.getSelectionModel().clearSelection();
        limpiarErrores();

        lblModo.setText("modo: nueva mascota");
        btnGuardar.setDisable(false);
        btnActualizar.setDisable(true);
        btnConsultar.setDisable(true);
        btnEliminar.setDisable(true);
    }

    private void cargarTabla() {
        try {
            List<Mascota> lista = repo.obtenerMascotas();
            mascotas.setAll(lista);
            actualizarConteo();
        } catch (MascotasDaoException ex) {
            Platform.runLater(() -> mostrarAlerta(Alert.AlertType.ERROR, "error de base de datos",
                    "no se pudo cargar la tabla, ¿está levantada la base de datos?\n" + ex.getMessage()));
        }
    }

    private Mascota construirMascotaDesdeFormulario(Long id) {
        String tipo = cmbTipo.getValue();
        String descripcion = txtDescripcion.getText().trim();
        Integer anio = Integer.parseInt(txtAnioNacimiento.getText().trim());
        Double peso = leerDecimal(txtPeso);
        Boolean esterilizada = chkEsterilizada.isSelected();
        Boolean especial = chkEspecial.isSelected();
        String opcion = cmbOpcion.getValue();

        if (PERRO.equals(tipo)) {
            return new Perro(id, esterilizada, descripcion, anio, peso, especial, opcion);
        } else if (GATO.equals(tipo)) {
            return new Gato(id, esterilizada, descripcion, anio, peso, especial, opcion);
        } else if (CONEJO.equals(tipo)) {
            return new Conejo(id, esterilizada, descripcion, anio, peso,
                    txtRaza.getText().trim(), especial, leerEntero(txtHorasFuera), leerDecimal(txtLargoOrejas));
        }
        throw new IllegalArgumentException("tipo de mascota no soportado.");
    }

    private boolean formularioValido() {
        limpiarErrores();

        String tipo = cmbTipo.getValue();
        if (tipo == null || !TIPOS.contains(tipo)) {
            marcarError(cmbTipo, "debes seleccionar el tipo de mascota (perro, gato o conejo).");
        }

        String descripcion = txtDescripcion.getText().trim();
        if (descripcion.isEmpty()) {
            marcarError(txtDescripcion, "la descripción no puede estar vacía.");
        } else if (descripcion.length() > Mascota.LARGO_MAX_DESCRIPCION) {
            marcarError(txtDescripcion, "la descripción no puede superar " + Mascota.LARGO_MAX_DESCRIPCION + " caracteres.");
        }

        int anioActual = Year.now().getValue();
        Integer anio = leerEntero(txtAnioNacimiento);
        if (anio == null || anio < Mascota.ANIO_MINIMO || anio > anioActual) {
            marcarError(txtAnioNacimiento, "el año de nacimiento debe ser un número entre " + Mascota.ANIO_MINIMO + " y " + anioActual + ".");
        }

        Double peso = leerDecimal(txtPeso);
        if (peso == null || peso <= 0 || peso > Mascota.PESO_MAXIMO) {
            marcarError(txtPeso, "el peso debe ser un número mayor a 0 y máximo " + Mascota.PESO_MAXIMO + " kg (ej: 12.5).");
        } else if (CONEJO.equals(tipo) && peso > Conejo.PESO_MAXIMO_CONEJO) {
            marcarError(txtPeso, "un conejo no puede pesar más de " + Conejo.PESO_MAXIMO_CONEJO + " kg.");
        }

        String opcion = cmbOpcion.getValue();
        if (PERRO.equals(tipo) && (opcion == null || !Perro.TAMANIOS.contains(opcion))) {
            marcarError(cmbOpcion, "debes seleccionar un tamaño válido " + Perro.TAMANIOS + ".");
        } else if (GATO.equals(tipo) && (opcion == null || !Gato.TIPOS_PELAJE.contains(opcion))) {
            marcarError(cmbOpcion, "debes seleccionar un tipo de pelaje válido " + Gato.TIPOS_PELAJE + ".");
        }

        if (CONEJO.equals(tipo)) {
            validarCamposConejo();
        }

        if (!errores.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "datos inválidos",
                    "revisa los campos marcados en rojo:\n\n" + String.join("\n", errores));
            return false;
        }
        return true;
    }

    private void validarCamposConejo() {
        String raza = txtRaza.getText().trim();
        if (raza.isEmpty()) {
            marcarError(txtRaza, "la raza del conejo no puede estar vacía.");
        } else if (raza.length() < Conejo.LARGO_MIN_RAZA || raza.length() > Conejo.LARGO_MAX_RAZA) {
            marcarError(txtRaza, "la raza debe tener entre " + Conejo.LARGO_MIN_RAZA + " y " + Conejo.LARGO_MAX_RAZA + " caracteres.");
        } else if (!raza.matches(Conejo.PATRON_RAZA)) {
            marcarError(txtRaza, "la raza solo puede tener letras, espacios o guiones.");
        }

        Integer horas = leerEntero(txtHorasFuera);
        if (horas == null || horas < 0 || horas > Conejo.HORAS_MAX_FUERA_JAULA) {
            marcarError(txtHorasFuera, "las horas fuera de la jaula deben ser un número entero entre 0 y " + Conejo.HORAS_MAX_FUERA_JAULA + ".");
        }

        Double largo = leerDecimal(txtLargoOrejas);
        if (largo == null || largo < Conejo.LARGO_OREJAS_MIN || largo > Conejo.LARGO_OREJAS_MAX) {
            marcarError(txtLargoOrejas, "el largo de las orejas debe estar entre " + Conejo.LARGO_OREJAS_MIN + " y " + Conejo.LARGO_OREJAS_MAX + " cm (ej: 9.5).");
        }
    }

    private Integer leerEntero(TextField campo) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private Double leerDecimal(TextField campo) {
        try {
            return Double.parseDouble(campo.getText().trim().replace(",", "."));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void marcarError(Control control, String mensaje) {
        if (!control.getStyleClass().contains(CLASE_ERROR)) {
            control.getStyleClass().add(CLASE_ERROR);
        }
        control.setTooltip(new Tooltip(mensaje));
        errores.add("- " + mensaje);
    }

    private void quitarError(Control control) {
        control.getStyleClass().remove(CLASE_ERROR);
        control.setTooltip(null);
    }

    private void limpiarErrores() {
        errores.clear();
        for (Control control : Arrays.asList(cmbTipo, txtDescripcion, txtAnioNacimiento, txtPeso,
                cmbOpcion, txtRaza, txtHorasFuera, txtLargoOrejas, txtBuscarId)) {
            quitarError(control);
        }
    }

    private void mostrarFicha(Mascota mascota) {
        GridPane ficha = new GridPane();
        ficha.setHgap(14);
        ficha.setVgap(6);
        ficha.getStyleClass().add("ficha");

        int fila = 0;
        fila = agregarFilaFicha(ficha, fila, "tipo", mascota.getTipo());
        fila = agregarFilaFicha(ficha, fila, "descripción", mascota.getDescripcion());
        fila = agregarFilaFicha(ficha, fila, "año de nacimiento", String.valueOf(mascota.getAnioNacimiento()));
        fila = agregarFilaFicha(ficha, fila, "edad", mascota.getEdad() + " años");
        fila = agregarFilaFicha(ficha, fila, "etapa de vida", mascota.getEtapaVida());
        fila = agregarFilaFicha(ficha, fila, "peso", mascota.getPesoKg() + " kg");
        fila = agregarFilaFicha(ficha, fila, "esterilizada", mascota.getEsterilizada() ? "sí" : "no");

        if (mascota instanceof Perro) {
            Perro p = (Perro) mascota;
            fila = agregarFilaFicha(ficha, fila, "tamaño", p.getTamanio());
            agregarFilaFicha(ficha, fila, "es de raza", p.getEsDeRaza() ? "sí" : "no");
        } else if (mascota instanceof Gato) {
            Gato g = (Gato) mascota;
            fila = agregarFilaFicha(ficha, fila, "tipo de pelaje", g.getTipoPelaje());
            agregarFilaFicha(ficha, fila, "es de interior", g.getEsDeInterior() ? "sí" : "no");
        } else if (mascota instanceof Conejo) {
            Conejo c = (Conejo) mascota;
            fila = agregarFilaFicha(ficha, fila, "raza", c.getRaza());
            fila = agregarFilaFicha(ficha, fila, "orejas caídas", c.getOrejasCaidas() ? "sí" : "no");
            fila = agregarFilaFicha(ficha, fila, "horas fuera de jaula", String.valueOf(c.getHorasFueraJaula()));
            agregarFilaFicha(ficha, fila, "largo de orejas", c.getLargoOrejasCm() + " cm");
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("ficha de la mascota");
        alert.setHeaderText("ID #" + mascota.getId() + " · datos obtenidos desde la base de datos");
        alert.getDialogPane().setContent(ficha);
        aplicarEstilos(alert);
        alert.showAndWait();
    }

    private int agregarFilaFicha(GridPane ficha, int fila, String clave, String valor) {
        Label lblClave = new Label(clave + ":");
        lblClave.getStyleClass().add("ficha-clave");
        Label lblValor = new Label(valor);
        lblValor.setWrapText(true);
        ficha.add(lblClave, 0, fila);
        ficha.add(lblValor, 1, fila);
        return fila + 1;
    }

    private void aplicarEstilos(Alert alert) {
        if (tableMascotas.getScene() != null) {
            alert.getDialogPane().getStylesheets().addAll(tableMascotas.getScene().getStylesheets());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        aplicarEstilos(alert);
        alert.showAndWait();
    }

    private boolean confirmar(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        aplicarEstilos(alert);
        Optional<ButtonType> resultado = alert.showAndWait();
        return resultado.isPresent() && resultado.get() == ButtonType.OK;
    }
}
