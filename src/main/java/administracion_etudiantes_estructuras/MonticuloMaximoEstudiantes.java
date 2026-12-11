package administracion_etudiantes_estructuras;

import administracion_etudiantes_modelo.Estudiante;
import java.util.ArrayList;
import java.util.List;

/** Montículo máximo: el estudiante con mayor calificación queda en la raíz. */
public class MonticuloMaximoEstudiantes {
    private final List<Estudiante> elementos = new ArrayList<>();

    public void limpiar() {
        elementos.clear();
    }

    public void insertar(Estudiante estudiante) {
        elementos.add(estudiante);
        subir(elementos.size() - 1);
    }

    public Estudiante obtenerMaximo() {
        return elementos.isEmpty() ? null : elementos.get(0);
    }

    public int tamanio() {
        return elementos.size();
    }

    private void subir(int indice) {
        while (indice > 0) {
            int padre = (indice - 1) / 2;
            if (elementos.get(indice).getCalificacion() <= elementos.get(padre).getCalificacion()) break;
            intercambiar(indice, padre);
            indice = padre;
        }
    }

    private void intercambiar(int a, int b) {
        Estudiante temporal = elementos.get(a);
        elementos.set(a, elementos.get(b));
        elementos.set(b, temporal);
    }
}
