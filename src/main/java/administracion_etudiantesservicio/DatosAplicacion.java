package administracion_etudiantesservicio;

import administracion_etudiantes_estructuras.GrafoEstudiantes;
import administracion_etudiantes_modelo.Estudiante;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/** Datos compartidos por todas las pantallas. */
public final class DatosAplicacion {
    public static final GestorEstudiantes GESTOR = new GestorEstudiantes();
    public static final ObservableList<String> GRUPOS = FXCollections.observableArrayList();
    // Cada asignación se guarda como: nombre del grupo|matrícula.
    public static final ObservableList<String> ASIGNACIONES = FXCollections.observableArrayList();
    public static final GrafoEstudiantes GRAFO = new GrafoEstudiantes();
    private static final Path ARCHIVO_GRUPOS = Path.of(System.getProperty("user.home"),
            "SistemaAdministracionEstudiantes", "grupos.dat");

    static {
        cargarGrupos();
        reconstruirGrafo();
    }

    private DatosAplicacion() { }

    public static void guardarGrupos() {
        try {
            Files.createDirectories(ARCHIVO_GRUPOS.getParent());
            try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(ARCHIVO_GRUPOS))) {
                salida.writeObject(new ArrayList<>(GRUPOS));
                salida.writeObject(new ArrayList<>(ASIGNACIONES));
            }
        } catch (IOException ex) {
            System.err.println("No se pudieron guardar los grupos: " + ex.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private static void cargarGrupos() {
        if (!Files.exists(ARCHIVO_GRUPOS)) return;
        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(ARCHIVO_GRUPOS))) {
            Object grupos = entrada.readObject();
            Object asignaciones = entrada.readObject();
            if (grupos instanceof List<?> listaGrupos) {
                for (Object item : listaGrupos) if (item instanceof String texto) GRUPOS.add(texto);
            }
            if (asignaciones instanceof List<?> listaAsignaciones) {
                for (Object item : listaAsignaciones) if (item instanceof String texto) ASIGNACIONES.add(texto);
            }
        } catch (IOException | ClassNotFoundException ex) {
            System.err.println("No se pudieron cargar los grupos: " + ex.getMessage());
        }
    }

    public static void quitarEstudianteDeGrupos(String matricula) {
        ASIGNACIONES.removeIf(asignacion -> {
            String[] partes = asignacion.split("\\|", 2);
            return partes.length == 2 && partes[1].equalsIgnoreCase(matricula);
        });
        reconstruirGrafo();
        guardarGrupos();
    }

    public static void reconstruirGrafo() {
        GRAFO.limpiar();
        Map<String, List<String>> integrantesPorGrupo = new LinkedHashMap<>();
        for (String asignacion : ASIGNACIONES) {
            String[] partes = asignacion.split("\\|", 2);
            if (partes.length != 2) continue;
            String grupo = partes[0];
            String matricula = partes[1];
            Estudiante estudiante = GESTOR.buscarPorMatricula(matricula);
            if (estudiante != null) {
                GRAFO.agregarEstudiante(matricula);
                integrantesPorGrupo.computeIfAbsent(grupo, llave -> new ArrayList<>()).add(matricula);
            }
        }
        // En el grafo, los estudiantes del mismo grupo se conectan entre sí.
        for (List<String> integrantes : integrantesPorGrupo.values()) {
            for (int i = 0; i < integrantes.size(); i++) {
                for (int j = i + 1; j < integrantes.size(); j++) {
                    GRAFO.conectar(integrantes.get(i), integrantes.get(j));
                }
            }
        }
    }
}
