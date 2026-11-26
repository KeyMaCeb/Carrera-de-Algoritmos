import java.time.LocalTime;

public class Resultado {

    public enum Tipo {
        ORDENAMIENTO, BUSQUEDA
    }

    public final int id;
    public final String nombre;
    public final Tipo tipo;

    public LocalTime inicio;
    public LocalTime fin;
    /** Duración del algoritmo en nanosegundos (no incluye la copia del arreglo). */
    public long nanos;
    /** Bytes asignados por el hilo (incluye la copia del arreglo). -1 si no se pudo medir. */
    public long bytesHilo = -1;
    /** Índice encontrado (búsquedas). -1 si no se encontró o no aplica. */
    public int indice = -1;
    /** Arreglo ordenado resultante (solo se guarda en Quick Sort, para la búsqueda binaria). */
    public int[] datosOrdenados;

    public Resultado(int id, String nombre, Tipo tipo) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
    }

    public double milisegundos() {
        return nanos / 1_000_000.0;
    }
}
