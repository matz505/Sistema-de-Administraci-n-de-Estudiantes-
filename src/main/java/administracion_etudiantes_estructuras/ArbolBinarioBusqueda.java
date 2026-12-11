package administracion_etudiantes_estructuras;

import administracion_etudiantes_modelo.Estudiante;
import java.util.ArrayList;
import java.util.List;

// Árbol binario de búsqueda ordenado por matrícula.
public class ArbolBinarioBusqueda {
    private static class Nodo {
        Estudiante estudiante;
        Nodo izquierda, derecha;
        Nodo(Estudiante estudiante) { this.estudiante = estudiante; }
    }

    private Nodo raiz;

    public void limpiar() { raiz = null; }

    public void insertar(Estudiante estudiante) {
        raiz = insertar(raiz, estudiante);
    }

    private Nodo insertar(Nodo actual, Estudiante estudiante) {
        if (actual == null) return new Nodo(estudiante);
        int comparacion = estudiante.getMatricula().compareToIgnoreCase(actual.estudiante.getMatricula());
        if (comparacion < 0) actual.izquierda = insertar(actual.izquierda, estudiante);
        else if (comparacion > 0) actual.derecha = insertar(actual.derecha, estudiante);
        else actual.estudiante = estudiante;
        return actual;
    }

    public Estudiante buscar(String matricula) {
        Nodo actual = raiz;
        while (actual != null) {
            int comparacion = matricula.compareToIgnoreCase(actual.estudiante.getMatricula());
            if (comparacion == 0) return actual.estudiante;
            actual = comparacion < 0 ? actual.izquierda : actual.derecha;
        }
        return null;
    }

    public List<Estudiante> recorridoPreOrden() {
        List<Estudiante> resultado = new ArrayList<>();
        preOrden(raiz, resultado);
        return resultado;
    }

    public List<Estudiante> recorridoInOrden() {
        List<Estudiante> resultado = new ArrayList<>();
        inOrden(raiz, resultado);
        return resultado;
    }

    public List<Estudiante> recorridoPostOrden() {
        List<Estudiante> resultado = new ArrayList<>();
        postOrden(raiz, resultado);
        return resultado;
    }

    private void preOrden(Nodo nodo, List<Estudiante> resultado) {
        if (nodo == null) return;
        resultado.add(nodo.estudiante);
        preOrden(nodo.izquierda, resultado);
        preOrden(nodo.derecha, resultado);
    }

    private void inOrden(Nodo nodo, List<Estudiante> resultado) {
        if (nodo == null) return;
        inOrden(nodo.izquierda, resultado);
        resultado.add(nodo.estudiante);
        inOrden(nodo.derecha, resultado);
    }

    private void postOrden(Nodo nodo, List<Estudiante> resultado) {
        if (nodo == null) return;
        postOrden(nodo.izquierda, resultado);
        postOrden(nodo.derecha, resultado);
        resultado.add(nodo.estudiante);
    }
}
