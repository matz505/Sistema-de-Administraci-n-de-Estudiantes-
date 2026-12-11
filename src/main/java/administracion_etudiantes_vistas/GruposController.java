package administracion_etudiantes_vistas;

import administracion_etudiantes_modelo.Estudiante;
import administracion_etudiantesservicio.DatosAplicacion;
import java.util.List;
import java.util.stream.Collectors;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class GruposController {
    @FXML private TextField txtNombreGrupo;
    @FXML private ComboBox<String> cmbGrupos;
    @FXML private ComboBox<Estudiante> cmbEstudiantes;
    @FXML private ComboBox<Estudiante> cmbInicioRecorrido;
    @FXML private ListView<String> listaAsignaciones;
    @FXML private Label lblMensaje;
    @FXML private Label lblRecorrido;

    @FXML
    public void initialize() {
        cmbGrupos.setItems(DatosAplicacion.GRUPOS);
        cmbEstudiantes.setItems(DatosAplicacion.GESTOR.getEstudiantes());
        cmbInicioRecorrido.setItems(DatosAplicacion.GESTOR.getEstudiantes());
        listaAsignaciones.setItems(DatosAplicacion.ASIGNACIONES);
        configurarCombos();
        listaAsignaciones.setCellFactory(lista -> new ListCell<>() {
            @Override
            protected void updateItem(String dato, boolean vacio) {
                super.updateItem(dato, vacio);
                if (vacio || dato == null) {
                    setText(null);
                } else {
                    String[] partes = dato.split("\\|", 2);
                    Estudiante estudiante = partes.length == 2
                            ? DatosAplicacion.GESTOR.buscarPorMatricula(partes[1]) : null;
                    setText(partes[0] + " - " + (estudiante == null ? "Estudiante no disponible" : estudiante.toString()));
                }
            }
        });
    }

    private void configurarCombos() {
        cmbEstudiantes.setCellFactory(combo -> celdaEstudiante());
        cmbEstudiantes.setButtonCell(celdaEstudiante());
        cmbInicioRecorrido.setCellFactory(combo -> celdaEstudiante());
        cmbInicioRecorrido.setButtonCell(celdaEstudiante());
    }

    private ListCell<Estudiante> celdaEstudiante() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Estudiante estudiante, boolean vacio) {
                super.updateItem(estudiante, vacio);
                setText(vacio || estudiante == null ? null : estudiante.toString());
            }
        };
    }

    @FXML
    private void crearGrupo() {
        String nombre = txtNombreGrupo.getText().trim();
        if (nombre.isEmpty()) {
            lblMensaje.setText("Escribe el nombre del grupo.");
            return;
        }
        boolean existe = DatosAplicacion.GRUPOS.stream().anyMatch(g -> g.equalsIgnoreCase(nombre));
        if (existe) {
            lblMensaje.setText("Ese grupo ya existe.");
            return;
        }
        DatosAplicacion.GRUPOS.add(nombre);
        DatosAplicacion.guardarGrupos();
        cmbGrupos.getSelectionModel().select(nombre);
        txtNombreGrupo.clear();
        lblMensaje.setText("Grupo creado correctamente.");
    }

    @FXML
    private void asignarEstudiante() {
        String grupo = cmbGrupos.getValue();
        Estudiante estudiante = cmbEstudiantes.getValue();
        if (grupo == null || estudiante == null) {
            lblMensaje.setText("Selecciona un grupo y un estudiante.");
            return;
        }
        String asignacion = grupo + "|" + estudiante.getMatricula();
        if (DatosAplicacion.ASIGNACIONES.contains(asignacion)) {
            lblMensaje.setText("Ese estudiante ya está asignado a ese grupo.");
            return;
        }
        DatosAplicacion.ASIGNACIONES.add(asignacion);
        DatosAplicacion.reconstruirGrafo();
        DatosAplicacion.guardarGrupos();
        lblMensaje.setText("Estudiante asignado correctamente.");
    }

    @FXML
    private void recorrerBFS() {
        recorrer(true);
    }

    @FXML
    private void recorrerDFS() {
        recorrer(false);
    }

    @FXML
    private void mostrarComponentes() {
        var componentes = DatosAplicacion.GRAFO.componentesConexas();
        if (componentes.isEmpty()) {
            lblRecorrido.setText("Todavía no hay relaciones para mostrar.");
            return;
        }
        String texto = componentes.stream().map(componente -> componente.stream()
                .map(DatosAplicacion.GESTOR::buscarPorMatricula)
                .filter(estudiante -> estudiante != null)
                .map(Estudiante::toString)
                .collect(Collectors.joining(", ")))
                .collect(Collectors.joining(" | "));
        lblRecorrido.setText("Componentes conectadas: " + texto);
    }

    private void recorrer(boolean bfs) {
        Estudiante inicio = cmbInicioRecorrido.getValue();
        if (inicio == null) {
            lblRecorrido.setText("Selecciona un estudiante para iniciar el recorrido.");
            return;
        }
        List<String> matriculas = bfs
                ? DatosAplicacion.GRAFO.recorridoBFS(inicio.getMatricula())
                : DatosAplicacion.GRAFO.recorridoDFS(inicio.getMatricula());
        if (matriculas.isEmpty()) {
            lblRecorrido.setText("Ese estudiante todavía no tiene relaciones en el grafo.");
            return;
        }
        String nombres = matriculas.stream()
                .map(DatosAplicacion.GESTOR::buscarPorMatricula)
                .filter(estudiante -> estudiante != null)
                .map(Estudiante::toString)
                .collect(Collectors.joining(" → "));
        lblRecorrido.setText((bfs ? "Recorrido BFS: " : "Recorrido DFS: ") + nombres);
    }
}
