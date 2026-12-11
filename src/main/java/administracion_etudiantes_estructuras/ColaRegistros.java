package administracion_etudiantes_estructuras;

import java.util.ArrayDeque;
import java.util.Queue;

// Cola: el primero que entra es el primero que sale (FIFO).
public class ColaRegistros<T> {
    private final Queue<T> elementos = new ArrayDeque<>();

    public void encolar(T elemento) { elementos.offer(elemento); }
    public T desencolar() { return elementos.poll(); }
    public T consultarPrimero() { return elementos.peek(); }
    public boolean estaVacia() { return elementos.isEmpty(); }
    public int tamanio() { return elementos.size(); }
}
