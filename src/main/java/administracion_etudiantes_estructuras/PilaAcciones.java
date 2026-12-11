package administracion_etudiantes_estructuras;

import java.util.ArrayDeque;
import java.util.Deque;

// Pila: el último elemento que entra es el primero que sale (LIFO).
public class PilaAcciones<T> {
    private final Deque<T> elementos = new ArrayDeque<>();

    public void apilar(T elemento) { elementos.push(elemento); }
    public T desapilar() { return elementos.poll(); }
    public T consultarTope() { return elementos.peek(); }
    public boolean estaVacia() { return elementos.isEmpty(); }
    public int tamanio() { return elementos.size(); }
}
