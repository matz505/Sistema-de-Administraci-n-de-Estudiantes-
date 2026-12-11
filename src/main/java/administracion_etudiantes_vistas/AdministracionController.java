package administracion_etudiantes_vistas;

import administracion_etudiantes_modelo.Estudiante;
import administracion_etudiantesservicio.DatosAplicacion;
import java.util.Comparator;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.layout.GridPane;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class AdministracionController {
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbMetodoBusqueda;
    @FXML private ComboBox<String> cmbOrdenarPor;
    @FXML private ComboBox<String> cmbAlgoritmo;
    @FXML private TableView<Estudiante> tablaEstudiantes;
    @FXML private TableColumn<Estudiante, String> colMatricula;
    @FXML private TableColumn<Estudiante, String> colNombre;
    @FXML private TableColumn<Estudiante, String> colApellido;
    @FXML private TableColumn<Estudiante, String> colCarrera;
    @FXML private TableColumn<Estudiante, Double> colCalificacion;
    @FXML private Label lblMensaje;

    @FXML
    public void initialize() {
        colMatricula.setCellValueFactory(new PropertyValueFactory<>("matricula"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellido.setCellValueFactory(new PropertyValueFactory<>("apellido"));
        colCarrera.setCellValueFactory(new PropertyValueFactory<>("carrera"));
        colCalificacion.setCellValueFactory(new PropertyValueFactory<>("calificacion"));
        cmbMetodoBusqueda.setItems(FXCollections.observableArrayList(
                "Lineal por matrícula", "Binaria por matrícula", "Árbol ABB", "Árbol AVL", "Nombre"));
        cmbMetodoBusqueda.getSelectionModel().selectFirst();
        cmbOrdenarPor.setItems(FXCollections.observableArrayList("Matrícula", "Nombre", "Apellido", "Calificación"));
        cmbOrdenarPor.getSelectionModel().selectFirst();
        cmbAlgoritmo.setItems(FXCollections.observableArrayList("QuickSort", "Burbuja", "Merge Sort"));
        cmbAlgoritmo.getSelectionModel().selectFirst();
        mostrarTodos();
    }

    @FXML
    private void buscarEstudiantes() {
        String criterio = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim();
        if (criterio.isEmpty()) {
            mostrarTodos();
            return;
        }
        String metodo = cmbMetodoBusqueda.getValue();
        Estudiante encontrado;
        if ("Binaria por matrícula".equals(metodo)) {
            encontrado = DatosAplicacion.GESTOR.buscarBinaria(criterio);
        } else if ("Árbol ABB".equals(metodo)) {
            encontrado = DatosAplicacion.GESTOR.buscarABB(criterio);
        } else if ("Árbol AVL".equals(metodo)) {
            encontrado = DatosAplicacion.GESTOR.buscarAVL(criterio);
        } else if ("Nombre".equals(metodo)) {
            encontrado = DatosAplicacion.GESTOR.buscarPorNombre(criterio);
        } else {
            encontrado = DatosAplicacion.GESTOR.buscarLineal(criterio);
        }
        if (encontrado == null) {
            tablaEstudiantes.setItems(FXCollections.observableArrayList());
            lblMensaje.setText("No se encontró ningún estudiante con ese dato.");
        } else {
            tablaEstudiantes.setItems(FXCollections.observableArrayList(encontrado));
            lblMensaje.setText("Estudiante encontrado usando: " + metodo + ".");
        }
    }

    @FXML
    private void mostrarTodos() {
        tablaEstudiantes.setItems(DatosAplicacion.GESTOR.getEstudiantes());
        lblMensaje.setText("Total de estudiantes: " + DatosAplicacion.GESTOR.getEstudiantes().size());
    }

    @FXML
    private void ordenarEstudiantes() {
        String campo = cmbOrdenarPor.getValue();
        String algoritmo = cmbAlgoritmo.getValue();
        Comparator<Estudiante> comparador = switch (campo) {
            case "Nombre" -> Comparator.comparing(Estudiante::getNombre, String.CASE_INSENSITIVE_ORDER);
            case "Apellido" -> Comparator.comparing(Estudiante::getApellido, String.CASE_INSENSITIVE_ORDER);
            case "Calificación" -> Comparator.comparingDouble(Estudiante::getCalificacion);
            default -> Comparator.comparing(Estudiante::getMatricula, String.CASE_INSENSITIVE_ORDER);
        };
        var resultado = DatosAplicacion.GESTOR.ordenar(comparador, algoritmo);
        tablaEstudiantes.setItems(FXCollections.observableArrayList(resultado));
        lblMensaje.setText("Lista ordenada por " + campo + " usando " + algoritmo + ".");
    }

    @FXML
    private void eliminarSeleccionado() {
        Estudiante seleccionado = tablaEstudiantes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selecciona un estudiante de la tabla.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar estudiante");
        confirmacion.setHeaderText("¿Eliminar a " + seleccionado.getNombre() + " " + seleccionado.getApellido() + "?");
        confirmacion.setContentText("También se quitará de los grupos donde esté asignado.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            DatosAplicacion.GESTOR.eliminar(seleccionado.getMatricula());
            DatosAplicacion.quitarEstudianteDeGrupos(seleccionado.getMatricula());
            mostrarTodos();
            lblMensaje.setText("Registro eliminado correctamente.");
        }
    }

    @FXML
    private void editarSeleccionado() {
        Estudiante seleccionado = tablaEstudiantes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selecciona un estudiante de la tabla.");
            return;
        }

        TextField matricula = new TextField(seleccionado.getMatricula());
        TextField nombre = new TextField(seleccionado.getNombre());
        TextField apellido = new TextField(seleccionado.getApellido());
        TextField carrera = new TextField(seleccionado.getCarrera());
        TextField calificacion = new TextField(String.valueOf(seleccionado.getCalificacion()));

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(9);
        formulario.setPadding(new Insets(12));
        formulario.addRow(0, new Label("Matrícula:"), matricula);
        formulario.addRow(1, new Label("Nombre:"), nombre);
        formulario.addRow(2, new Label("Apellido:"), apellido);
        formulario.addRow(3, new Label("Carrera:"), carrera);
        formulario.addRow(4, new Label("Calificación (0-100):"), calificacion);

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Editar estudiante");
        dialogo.setHeaderText("Modifica los datos del estudiante");
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialogo.getDialogPane().setContent(formulario);
        Optional<ButtonType> respuesta = dialogo.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                double nota = Double.parseDouble(calificacion.getText().trim());
                if (matricula.getText().isBlank() || nombre.getText().isBlank()
                        || apellido.getText().isBlank() || carrera.getText().isBlank()
                        || nota < 0 || nota > 100) {
                    mostrarAlerta("Completa todos los campos. La calificación debe estar entre 0 y 100.");
                    return;
                }
                Estudiante actualizado = new Estudiante(matricula.getText().trim(), nombre.getText().trim(),
                        apellido.getText().trim(), carrera.getText().trim(), nota);
                boolean correcto = DatosAplicacion.GESTOR.actualizar(seleccionado.getMatricula(), actualizado);
                if (!correcto) {
                    mostrarAlerta("No se pudo actualizar. Comprueba que la matrícula no esté repetida.");
                    return;
                }
                if (!seleccionado.getMatricula().equalsIgnoreCase(actualizado.getMatricula())) {
                    DatosAplicacion.quitarEstudianteDeGrupos(seleccionado.getMatricula());
                }
                mostrarTodos();
                lblMensaje.setText("Datos actualizados correctamente.");
            } catch (NumberFormatException ex) {
                mostrarAlerta("La calificación debe ser un número.");
            }
        }
    }

    private void mostrarAlerta(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Administración de estudiantes");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
