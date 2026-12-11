package administracion_etudiantes_estructuras;

import java.util.*;

// Grafo no dirigido: representa relaciones entre matrículas de estudiantes.
public class GrafoEstudiantes {
    private final Map<String, Set<String>> adyacencias = new LinkedHashMap<>();

    public void limpiar() { adyacencias.clear(); }

    public void eliminarEstudiante(String matricula) {
        adyacencias.remove(matricula);
        adyacencias.values().forEach(vecinos -> vecinos.remove(matricula));
    }

    public void agregarEstudiante(String matricula) {
        adyacencias.putIfAbsent(matricula, new LinkedHashSet<>());
    }

    public void conectar(String matricula1, String matricula2) {
        if (matricula1 == null || matricula2 == null || matricula1.equals(matricula2)) return;
        agregarEstudiante(matricula1);
        agregarEstudiante(matricula2);
        adyacencias.get(matricula1).add(matricula2);
        adyacencias.get(matricula2).add(matricula1);
    }

    public List<String> recorridoBFS(String inicio) {
        List<String> recorrido = new ArrayList<>();
        if (!adyacencias.containsKey(inicio)) return recorrido;
        Set<String> visitados = new HashSet<>();
        Queue<String> cola = new ArrayDeque<>();
        cola.offer(inicio);
        visitados.add(inicio);
        while (!cola.isEmpty()) {
            String actual = cola.poll();
            recorrido.add(actual);
            for (String vecino : adyacencias.getOrDefault(actual, Set.of())) {
                if (visitados.add(vecino)) cola.offer(vecino);
            }
        }
        return recorrido;
    }

    public List<String> recorridoDFS(String inicio) {
        List<String> recorrido = new ArrayList<>();
        if (!adyacencias.containsKey(inicio)) return recorrido;
        Set<String> visitados = new HashSet<>();
        dfs(inicio, visitados, recorrido);
        return recorrido;
    }

    private void dfs(String actual, Set<String> visitados, List<String> recorrido) {
        visitados.add(actual);
        recorrido.add(actual);
        for (String vecino : adyacencias.getOrDefault(actual, Set.of())) {
            if (!visitados.contains(vecino)) dfs(vecino, visitados, recorrido);
        }
    }


    // Obtiene los grupos conectados del grafo usando BFS.
    public List<List<String>> componentesConexas() {
        List<List<String>> componentes = new ArrayList<>();
        Set<String> visitados = new HashSet<>();
        for (String inicio : adyacencias.keySet()) {
            if (visitados.contains(inicio)) continue;
            List<String> componente = new ArrayList<>();
            Queue<String> cola = new ArrayDeque<>();
            cola.offer(inicio);
            visitados.add(inicio);
            while (!cola.isEmpty()) {
                String actual = cola.poll();
                componente.add(actual);
                for (String vecino : adyacencias.getOrDefault(actual, Set.of())) {
                    if (visitados.add(vecino)) cola.offer(vecino);
                }
            }
            componentes.add(componente);
        }
        return componentes;
    }

    public Map<String, Set<String>> obtenerAdyacencias() {
        Map<String, Set<String>> copia = new LinkedHashMap<>();
        adyacencias.forEach((k, v) -> copia.put(k, new LinkedHashSet<>(v)));
        return Collections.unmodifiableMap(copia);
    }
}
