import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

public class Carrera {

    public static final String[] NOMBRES = {
        "Bubble Sort",
        "Insertion Sort",
        "Quick Sort",
        "Búsqueda Secuencial (desordenado)",
        "Búsqueda Secuencial (ordenado)",
        "Búsqueda Binaria (ordenado)"
    };

    public static final Resultado.Tipo[] TIPOS = {
        Resultado.Tipo.ORDENAMIENTO,
        Resultado.Tipo.ORDENAMIENTO,
        Resultado.Tipo.ORDENAMIENTO,
        Resultado.Tipo.BUSQUEDA,
        Resultado.Tipo.BUSQUEDA,
        Resultado.Tipo.BUSQUEDA
    };

    private interface Operacion {
        int ejecutar(int[] datos);
    }

    public static class Salida {
        public int tamano;
        public int buscado;
        public final Resultado[] resultados = new Resultado[NOMBRES.length];
        public long memAntes;
        public long memDurante;
        public long memDespues;
    }

    private static final ThreadMXBean MX = ManagementFactory.getThreadMXBean();

    public static int[] generar(int tamano) {
        Random rnd = new Random();
        int[] a = new int[tamano];
        for (int i = 0; i < tamano; i++) {
            a[i] = rnd.nextInt(1_000_000);
        }
        return a;
    }

    public static Salida ejecutar(int[] original, int buscado, Consumer<Resultado> alTerminar)
            throws Exception {

        Salida salida = new Salida();
        salida.tamano = original.length;
        salida.buscado = buscado;

        System.gc();
        Thread.sleep(150);
        salida.memAntes = memoriaUsada();

        AtomicLong maximo = new AtomicLong(salida.memAntes);
        AtomicBoolean activo = new AtomicBoolean(true);
        Thread muestreo = new Thread(() -> {
            while (activo.get()) {
                maximo.accumulateAndGet(memoriaUsada(), Math::max);
                try {
                    Thread.sleep(5);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }, "muestreo-memoria");
        muestreo.setDaemon(true);
        muestreo.start();

        ExecutorService pool = Executors.newFixedThreadPool(6);
        try {
            CountDownLatch largada1 = new CountDownLatch(1);
            List<Future<Resultado>> futuros = new ArrayList<>();

            Future<Resultado> bubble = pool.submit(tarea(0, original, largada1, false, alTerminar,
                    d -> { Algoritmos.bubbleSort(d); return -1; }));
            Future<Resultado> insertion = pool.submit(tarea(1, original, largada1, false, alTerminar,
                    d -> { Algoritmos.insertionSort(d); return -1; }));
            Future<Resultado> quick = pool.submit(tarea(2, original, largada1, true, alTerminar,
                    d -> { Algoritmos.quickSort(d); return -1; }));
            Future<Resultado> secDesordenado = pool.submit(tarea(3, original, largada1, false, alTerminar,
                    d -> Algoritmos.busquedaSecuencial(d, buscado)));
            futuros.add(bubble);
            futuros.add(insertion);
            futuros.add(quick);
            futuros.add(secDesordenado);

            largada1.countDown();

            Resultado rQuick = quick.get();
            int[] ordenado = rQuick.datosOrdenados;

            CountDownLatch largada2 = new CountDownLatch(1);
            Future<Resultado> secOrdenado = pool.submit(tarea(4, ordenado, largada2, false, alTerminar,
                    d -> Algoritmos.busquedaSecuencial(d, buscado)));
            Future<Resultado> binaria = pool.submit(tarea(5, ordenado, largada2, false, alTerminar,
                    d -> Algoritmos.busquedaBinaria(d, buscado)));
            futuros.add(secOrdenado);
            futuros.add(binaria);
            largada2.countDown();

            for (Future<Resultado> f : futuros) {
                Resultado r = f.get();
                salida.resultados[r.id] = r;
            }
        } finally {
            pool.shutdown();
            activo.set(false);
        }

        salida.memDespues = memoriaUsada();
        salida.memDurante = Math.max(maximo.get(), salida.memDespues);
        salida.resultados[2].datosOrdenados = null;
        return salida;
    }

    public static List<Resultado> ranking(Resultado[] resultados, Resultado.Tipo tipo) {
        List<Resultado> lista = new ArrayList<>();
        for (Resultado r : resultados) {
            if (r != null && r.tipo == tipo) {
                lista.add(r);
            }
        }
        lista.sort(Comparator.comparingLong(r -> r.nanos));
        return lista;
    }

    private static Callable<Resultado> tarea(int id, int[] fuente, CountDownLatch largada,
                                             boolean guardarDatos, Consumer<Resultado> alTerminar,
                                             Operacion op) {
        return () -> {
            Resultado r = new Resultado(id, NOMBRES[id], TIPOS[id]);

            long asignadoAntes = asignadoHilo();
            int[] datos = fuente.clone();
            largada.await();

            r.inicio = LocalTime.now();
            long t0 = System.nanoTime();
            r.indice = op.ejecutar(datos);
            r.nanos = System.nanoTime() - t0;
            r.fin = LocalTime.now();

            long asignadoDespues = asignadoHilo();
            r.bytesHilo = (asignadoAntes >= 0 && asignadoDespues >= 0) ? asignadoDespues - asignadoAntes : -1;
            if (guardarDatos) {
                r.datosOrdenados = datos;
            }
            alTerminar.accept(r);
            return r;
        };
    }

    /** Memoria usada del heap en bytes. */
    public static long memoriaUsada() {
        Runtime rt = Runtime.getRuntime();
        return rt.totalMemory() - rt.freeMemory();
    }

    /** Bytes asignados por el hilo actual, o -1 si la JVM no lo soporta. */
    private static long asignadoHilo() {
        try {
            if (MX instanceof com.sun.management.ThreadMXBean) {
                return ((com.sun.management.ThreadMXBean) MX).getCurrentThreadAllocatedBytes();
            }
        } catch (Throwable ignorado) {
            // la JVM no lo soporta
        }
        return -1;
    }
}
