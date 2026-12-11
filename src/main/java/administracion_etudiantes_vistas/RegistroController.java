package administracion_etudiantes_vistas;

import administracion_etudiantes_modelo.Estudiante;
import administracion_etudiantesservicio.DatosAplicacion;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class RegistroController {
    @FXML private TextField txtMatricula;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtCarrera;
    @FXML private TextField txtCalificacion;
    @FXML private Label lblMensaje;

    @FXML
    private void guardarEstudiante() {
        String matricula = txtMatricula.getText().trim();
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String carrera = txtCarrera.getText().trim();
        String textoCalificacion = txtCalificacion.getText().trim();

        if (matricula.isEmpty() || nombre.isEmpty() || apellido.isEmpty()
                || carrera.isEmpty() || textoCalificacion.isEmpty()) {
            lblMensaje.setText("Completa todos los campos.");
            return;
        }

        double calificacion;
        try {
            calificacion = Double.parseDouble(textoCalificacion);
        } catch (NumberFormatException ex) {
            lblMensaje.setText("La calificación debe ser un número.");
            return;
        }
        if (calificacion < 0 || calificacion > 100) {
            lblMensaje.setText("La calificación debe estar entre 0 y 100.");
            return;
        }

        Estudiante estudiante = new Estudiante(matricula, nombre, apellido, carrera, calificacion);
        if (!DatosAplicacion.GESTOR.agregar(estudiante)) {
            lblMensaje.setText("Ya existe un estudiante con esa matrícula.");
            return;
        }
        lblMensaje.setText("Estudiante registrado correctamente.");
        limpiarFormulario();
    }

    @FXML
    private void limpiarFormulario() {
        txtMatricula.clear();
        txtNombre.clear();
        txtApellido.clear();
        txtCarrera.clear();
        txtCalificacion.clear();
    }
}
