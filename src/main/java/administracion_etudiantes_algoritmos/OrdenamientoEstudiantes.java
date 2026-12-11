package administracion_etudiantes_algoritmos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class OrdenamientoEstudiantes {
    private OrdenamientoEstudiantes() { }

    public static <T> List<T> burbuja(List<T> datos, Comparator<T> comparador) {
        List<T> lista = new ArrayList<>(datos);
        for (int i = 0; i < lista.size() - 1; i++) {
            for (int j = 0; j < lista.size() - 1 - i; j++) {
                if (comparador.compare(lista.get(j), lista.get(j + 1)) > 0) {
                    T temporal = lista.get(j);
                    lista.set(j, lista.get(j + 1));
                    lista.set(j + 1, temporal);
                }
            }
        }
        return lista;
    }

    public static <T> List<T> quickSort(List<T> datos, Comparator<T> comparador) {
        List<T> lista = new ArrayList<>(datos);
        quickSort(lista, 0, lista.size() - 1, comparador);
        return lista;
    }

    private static <T> void quickSort(List<T> lista, int inicio, int fin, Comparator<T> comparador) {
        if (inicio >= fin) return;
        T pivote = lista.get((inicio + fin) / 2);
        int i = inicio, j = fin;
        while (i <= j) {
            while (comparador.compare(lista.get(i), pivote) < 0) i++;
            while (comparador.compare(lista.get(j), pivote) > 0) j--;
            if (i <= j) {
                T temp = lista.get(i);
                lista.set(i, lista.get(j));
                lista.set(j, temp);
                i++; j--;
            }
        }
        if (inicio < j) quickSort(lista, inicio, j, comparador);
        if (i < fin) quickSort(lista, i, fin, comparador);
    }

    public static <T> List<T> mergeSort(List<T> datos, Comparator<T> comparador) {
        if (datos.size() <= 1) return new ArrayList<>(datos);
        int mitad = datos.size() / 2;
        List<T> izquierda = mergeSort(datos.subList(0, mitad), comparador);
        List<T> derecha = mergeSort(datos.subList(mitad, datos.size()), comparador);
        return mezclar(izquierda, derecha, comparador);
    }

    private static <T> List<T> mezclar(List<T> a, List<T> b, Comparator<T> comparador) {
        List<T> resultado = new ArrayList<>();
        int i = 0, j = 0;
        while (i < a.size() && j < b.size()) {
            if (comparador.compare(a.get(i), b.get(j)) <= 0) resultado.add(a.get(i++));
            else resultado.add(b.get(j++));
        }
        while (i < a.size()) resultado.add(a.get(i++));
        while (j < b.size()) resultado.add(b.get(j++));
        return resultado;
    }
}
