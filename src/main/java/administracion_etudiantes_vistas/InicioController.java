package administracion_etudiantes_vistas;

import administracion_etudiantes_modelo.Estudiante;
import administracion_etudiantesservicio.DatosAplicacion;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class InicioController {
    @FXML private Label lblTotal;
    @FXML private Label lblPromedio;
    @FXML private Label lblGrupos;
    @FXML private Label lblUltimaAccion;

    @FXML
    public void initialize() {
        actualizarDatos();
    }

    private void actualizarDatos() {
        int total = DatosAplicacion.GESTOR.getEstudiantes().size();
        double promedio = DatosAplicacion.GESTOR.getEstudiantes().stream()
                .mapToDouble(Estudiante::getCalificacion).average().orElse(0);
        lblTotal.setText(String.valueOf(total));
        lblPromedio.setText(String.format("%.2f", promedio));
        lblGrupos.setText(String.valueOf(DatosAplicacion.GRUPOS.size()));
        lblUltimaAccion.setText(DatosAplicacion.GESTOR.getUltimaAccion());
    }
}
