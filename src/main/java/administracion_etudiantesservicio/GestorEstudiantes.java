package administracion_etudiantesservicio;

import administracion_etudiantes_modelo.Estudiante;
import administracion_etudiantes_estructuras.ArbolBinarioBusqueda;
import administracion_etudiantes_estructuras.ArbolAVL;
import administracion_etudiantes_estructuras.ColaRegistros;
import administracion_etudiantes_estructuras.PilaAcciones;
import administracion_etudiantes_estructuras.MonticuloMaximoEstudiantes;
import administracion_etudiantes_algoritmos.BusquedaEstudiantes;
import administracion_etudiantes_algoritmos.OrdenamientoEstudiantes;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/** Administra estudiantes, índices, historial y guardado local. */
public class GestorEstudiantes {
    private final ObservableList<Estudiante> estudiantes = FXCollections.observableArrayList();
    private final PilaAcciones<String> historial = new PilaAcciones<>();
    private final ColaRegistros<Estudiante> colaRegistros = new ColaRegistros<>();
    private final ArbolBinarioBusqueda arbolABB = new ArbolBinarioBusqueda();
    private final ArbolAVL arbolAVL = new ArbolAVL();
    private final MonticuloMaximoEstudiantes monticulo = new MonticuloMaximoEstudiantes();
    private final Path archivoDatos = Path.of(System.getProperty("user.home"),
            "SistemaAdministracionEstudiantes", "estudiantes.dat");

    public GestorEstudiantes() {
        cargar();
        reconstruirArboles();
    }

    public ObservableList<Estudiante> getEstudiantes() { return estudiantes; }
    public ArbolBinarioBusqueda getArbolABB() { return arbolABB; }
    public ArbolAVL getArbolAVL() { return arbolAVL; }
    public MonticuloMaximoEstudiantes getMonticulo() { return monticulo; }
    public Estudiante getMejorCalificado() { return monticulo.obtenerMaximo(); }
    public int getRegistrosEnCola() { return colaRegistros.tamanio(); }
    public String getUltimaAccion() {
        String accion = historial.consultarTope();
        return accion == null ? "Todavía no hay movimientos." : accion;
    }

    public boolean agregar(Estudiante estudiante) {
        if (estudiante == null || buscarPorMatricula(estudiante.getMatricula()) != null) return false;
        colaRegistros.encolar(estudiante);
        Estudiante recibido = colaRegistros.desencolar();
        estudiantes.add(recibido);
        historial.apilar("Se registró a " + recibido.getNombre() + " " + recibido.getApellido());
        reconstruirArboles();
        guardar();
        return true;
    }

    public boolean actualizar(String matriculaAnterior, Estudiante actualizado) {
        if (matriculaAnterior == null || actualizado == null) return false;
        Estudiante repetido = buscarPorMatricula(actualizado.getMatricula());
        if (repetido != null && !repetido.getMatricula().equalsIgnoreCase(matriculaAnterior)) return false;
        for (int i = 0; i < estudiantes.size(); i++) {
            if (estudiantes.get(i).getMatricula().equalsIgnoreCase(matriculaAnterior)) {
                estudiantes.set(i, actualizado);
                historial.apilar("Se actualizó el registro " + actualizado.getMatricula());
                reconstruirArboles();
                guardar();
                return true;
            }
        }
        return false;
    }

    public boolean eliminar(String matricula) {
        Estudiante encontrado = buscarPorMatricula(matricula);
        if (encontrado == null) return false;
        estudiantes.remove(encontrado);
        historial.apilar("Se eliminó el registro " + matricula);
        reconstruirArboles();
        guardar();
        return true;
    }

    public Estudiante buscarPorMatricula(String matricula) {
        if (matricula == null) return null;
        return BusquedaEstudiantes.busquedaLineal(estudiantes, matricula);
    }

    public Estudiante buscarLineal(String matricula) {
        return buscarPorMatricula(matricula);
    }

    public Estudiante buscarBinaria(String matricula) {
        List<Estudiante> ordenados = new ArrayList<>(estudiantes);
        ordenados.sort(Comparator.comparing(Estudiante::getMatricula, String.CASE_INSENSITIVE_ORDER));
        return BusquedaEstudiantes.busquedaBinaria(ordenados, matricula);
    }

    public Estudiante buscarABB(String matricula) {
        return matricula == null ? null : arbolABB.buscar(matricula.trim());
    }

    public Estudiante buscarAVL(String matricula) {
        return matricula == null ? null : arbolAVL.buscar(matricula.trim());
    }

    public Estudiante buscarPorNombre(String nombre) {
        if (nombre == null) return null;
        String criterio = nombre.trim().toLowerCase();
        if (criterio.isEmpty()) return null;
        for (Estudiante estudiante : estudiantes) {
            String completo = (estudiante.getNombre() + " " + estudiante.getApellido()).toLowerCase();
            if (completo.contains(criterio)) return estudiante;
        }
        return null;
    }

    public List<Estudiante> ordenar(Comparator<Estudiante> comparador, String algoritmo) {
        List<Estudiante> copia = new ArrayList<>(estudiantes);
        return switch (algoritmo) {
            case "Burbuja" -> OrdenamientoEstudiantes.burbuja(copia, comparador);
            case "Merge Sort" -> OrdenamientoEstudiantes.mergeSort(copia, comparador);
            default -> OrdenamientoEstudiantes.quickSort(copia, comparador);
        };
    }

    private void reconstruirArboles() {
        arbolABB.limpiar();
        arbolAVL.limpiar();
        monticulo.limpiar();
        for (Estudiante estudiante : estudiantes) {
            arbolABB.insertar(estudiante);
            arbolAVL.insertar(estudiante);
            monticulo.insertar(estudiante);
        }
    }

    @SuppressWarnings("unchecked")
    private void cargar() {
        if (!Files.exists(archivoDatos)) return;
        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(archivoDatos))) {
            Object objeto = entrada.readObject();
            if (objeto instanceof List<?> lista) {
                for (Object item : lista) {
                    if (item instanceof Estudiante estudiante) estudiantes.add(estudiante);
                }
            }
        } catch (IOException | ClassNotFoundException ex) {
            System.err.println("No se pudieron cargar los estudiantes: " + ex.getMessage());
        }
    }

    private void guardar() {
        try {
            Files.createDirectories(archivoDatos.getParent());
            try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(archivoDatos))) {
                salida.writeObject(new ArrayList<>(estudiantes));
            }
        } catch (IOException ex) {
            System.err.println("No se pudieron guardar los estudiantes: " + ex.getMessage());
        }
    }
}
