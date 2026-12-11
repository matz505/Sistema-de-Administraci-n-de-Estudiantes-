package administracion_etudiantes_vistas;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;

public class PrincipalController {
    @FXML private StackPane contenedor;

    @FXML
    public void initialize() {
        mostrarInicio();
    }

    @FXML public void mostrarInicio() { cargarVista("Inicio.fxml"); }
    @FXML public void mostrarRegistro() { cargarVista("Registro.fxml"); }
    @FXML public void mostrarAdministracion() { cargarVista("Administracion.fxml"); }
    @FXML public void mostrarGrupos() { cargarVista("Grupos.fxml"); }
    @FXML public void mostrarReportes() { cargarVista("Reportes.fxml"); }

    private void cargarVista(String archivo) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource("/vistas/" + archivo));
            contenedor.getChildren().setAll(vista);
        } catch (IOException | IllegalStateException ex) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error al abrir pantalla");
            alerta.setHeaderText("No se pudo cargar " + archivo);
            alerta.setContentText(ex.getMessage());
            alerta.showAndWait();
        }
    }
}
