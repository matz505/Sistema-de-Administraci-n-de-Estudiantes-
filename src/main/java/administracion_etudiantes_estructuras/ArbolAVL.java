package administracion_etudiantes_estructuras;

import administracion_etudiantes_modelo.Estudiante;
import java.util.ArrayList;
import java.util.List;

// Árbol AVL: árbol binario 
public class ArbolAVL {
    private static class Nodo {
        Estudiante estudiante;
        Nodo izquierda, derecha;
        int altura = 1;
        Nodo(Estudiante estudiante) { this.estudiante = estudiante; }
    }

    private Nodo raiz;

    public void limpiar() { raiz = null; }

    public void insertar(Estudiante estudiante) { raiz = insertar(raiz, estudiante); }

    private Nodo insertar(Nodo nodo, Estudiante estudiante) {
        if (nodo == null) return new Nodo(estudiante);
        int cmp = estudiante.getMatricula().compareToIgnoreCase(nodo.estudiante.getMatricula());
        if (cmp < 0) nodo.izquierda = insertar(nodo.izquierda, estudiante);
        else if (cmp > 0) nodo.derecha = insertar(nodo.derecha, estudiante);
        else { nodo.estudiante = estudiante; return nodo; }

        actualizarAltura(nodo);
        int balance = balance(nodo);
        if (balance > 1 && estudiante.getMatricula().compareToIgnoreCase(nodo.izquierda.estudiante.getMatricula()) < 0)
            return rotacionDerecha(nodo);
        if (balance < -1 && estudiante.getMatricula().compareToIgnoreCase(nodo.derecha.estudiante.getMatricula()) > 0)
            return rotacionIzquierda(nodo);
        if (balance > 1 && estudiante.getMatricula().compareToIgnoreCase(nodo.izquierda.estudiante.getMatricula()) > 0) {
            nodo.izquierda = rotacionIzquierda(nodo.izquierda);
            return rotacionDerecha(nodo);
        }
        if (balance < -1 && estudiante.getMatricula().compareToIgnoreCase(nodo.derecha.estudiante.getMatricula()) < 0) {
            nodo.derecha = rotacionDerecha(nodo.derecha);
            return rotacionIzquierda(nodo);
        }
        return nodo;
    }

    public Estudiante buscar(String matricula) {
        Nodo actual = raiz;
        while (actual != null) {
            int cmp = matricula.compareToIgnoreCase(actual.estudiante.getMatricula());
            if (cmp == 0) return actual.estudiante;
            actual = cmp < 0 ? actual.izquierda : actual.derecha;
        }
        return null;
    }

    public List<Estudiante> recorridoInOrden() {
        List<Estudiante> lista = new ArrayList<>();
        inOrden(raiz, lista);
        return lista;
    }

    private void inOrden(Nodo n, List<Estudiante> lista) {
        if (n == null) return;
        inOrden(n.izquierda, lista);
        lista.add(n.estudiante);
        inOrden(n.derecha, lista);
    }

    private int altura(Nodo n) { return n == null ? 0 : n.altura; }
    private int balance(Nodo n) { return n == null ? 0 : altura(n.izquierda) - altura(n.derecha); }
    private void actualizarAltura(Nodo n) { n.altura = 1 + Math.max(altura(n.izquierda), altura(n.derecha)); }

    private Nodo rotacionDerecha(Nodo y) {
        Nodo x = y.izquierda;
        Nodo medio = x.derecha;
        x.derecha = y;
        y.izquierda = medio;
        actualizarAltura(y);
        actualizarAltura(x);
        return x;
    }

    private Nodo rotacionIzquierda(Nodo x) {
        Nodo y = x.derecha;
        Nodo medio = y.izquierda;
        y.izquierda = x;
        x.derecha = medio;
        actualizarAltura(x);
        actualizarAltura(y);
        return y;
    }
}
