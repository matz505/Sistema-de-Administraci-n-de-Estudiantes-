package administracion_etudiantes_algoritmos;

import administracion_etudiantes_modelo.Estudiante;
import java.util.Comparator;
import java.util.List;

public class BusquedaEstudiantes {
    private BusquedaEstudiantes() { }

    public static Estudiante busquedaLineal(List<Estudiante> estudiantes, String matricula) {
        for (Estudiante estudiante : estudiantes) {
            if (estudiante.getMatricula().equalsIgnoreCase(matricula.trim())) return estudiante;
        }
        return null;
    }

    // La lista debe estar ordenada por matrícula antes de llamar este método.
    public static Estudiante busquedaBinaria(List<Estudiante> estudiantesOrdenados, String matricula) {
        int inicio = 0;
        int fin = estudiantesOrdenados.size() - 1;
        while (inicio <= fin) {
            int medio = (inicio + fin) / 2;
            Estudiante actual = estudiantesOrdenados.get(medio);
            int cmp = actual.getMatricula().compareToIgnoreCase(matricula.trim());
            if (cmp == 0) return actual;
            if (cmp < 0) inicio = medio + 1;
            else fin = medio - 1;
        }
        return null;
    }

    public static List<Estudiante> ordenarPorMatricula(List<Estudiante> estudiantes) {
        return estudiantes.stream()
                .sorted(Comparator.comparing(Estudiante::getMatricula, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
}
