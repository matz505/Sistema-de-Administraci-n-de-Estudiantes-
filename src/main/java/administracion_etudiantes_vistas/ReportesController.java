package administracion_etudiantes_vistas;

import administracion_etudiantes_modelo.Estudiante;
import administracion_etudiantesservicio.DatosAplicacion;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ReportesController {
    @FXML private Label lblTotal;
    @FXML private Label lblPromedio;
    @FXML private Label lblAprobados;
    @FXML private Label lblReprobados;
    @FXML private Label lblMejor;
    @FXML private Label lblGrupos;
    @FXML private Label lblUltimaAccion;
    @FXML private Label lblPreorden;
    @FXML private Label lblInorden;
    @FXML private Label lblPostorden;

    @FXML
    public void initialize() {
        actualizarReporte();
    }

    @FXML
    private void actualizarReporte() {
        var estudiantes = DatosAplicacion.GESTOR.getEstudiantes();
        int total = estudiantes.size();
        double promedio = estudiantes.stream().mapToDouble(Estudiante::getCalificacion).average().orElse(0);
        long aprobados = estudiantes.stream().filter(e -> e.getCalificacion() >= 70).count();
        long reprobados = total - aprobados;
        Estudiante mejor = DatosAplicacion.GESTOR.getMejorCalificado();

        lblTotal.setText(String.valueOf(total));
        lblPromedio.setText(String.format("%.2f", promedio));
        lblAprobados.setText("Aprobados (70 o más): " + aprobados);
        lblReprobados.setText("Menores de 70: " + reprobados);
        lblMejor.setText(mejor == null ? "Mejor calificación: Sin datos"
                : String.format("Mejor calificación: %s %s (%.2f)",
                        mejor.getNombre(), mejor.getApellido(), mejor.getCalificacion()));
        lblGrupos.setText("Grupos creados: " + DatosAplicacion.GRUPOS.size());
        lblUltimaAccion.setText("Último movimiento: " + DatosAplicacion.GESTOR.getUltimaAccion());
        var arbol = DatosAplicacion.GESTOR.getArbolABB();
        lblPreorden.setText("Preorden: " + formatoRecorrido(arbol.recorridoPreOrden()));
        lblInorden.setText("Inorden: " + formatoRecorrido(arbol.recorridoInOrden()));
        lblPostorden.setText("Postorden: " + formatoRecorrido(arbol.recorridoPostOrden()));
    }

    private String formatoRecorrido(java.util.List<Estudiante> lista) {
        if (lista.isEmpty()) return "Sin estudiantes";
        return lista.stream().map(Estudiante::getMatricula).collect(java.util.stream.Collectors.joining(" → "));
    }
}
