# Carrera de algoritmos (búsqueda y ordenamiento en paralelo)

Aplicación en Java (Swing) que ejecuta varios algoritmos al mismo tiempo sobre el mismo conjunto de datos, mide cuánto tarda cada uno y muestra cuál ganó.

## Cómo ejecutarla

Requisito: JDK 17 o superior (no hace falta Maven ni Docker).

**Opción fácil (Windows):** doble clic en `compilar_y_ejecutar.bat`.

**Desde la terminal:**

```powershell
cd carrera-algoritmos
javac -encoding UTF-8 -d out *.java
java -cp out VentanaPrincipal
```

El `-encoding UTF-8` es necesario por las tildes del código.

## Archivos

| Archivo | Qué hace |
|---|---|
| `Algoritmos.java` | Bubble Sort, Insertion Sort, Quick Sort, búsqueda secuencial y búsqueda binaria |
| `Resultado.java` | Datos medidos de cada algoritmo (horas, tiempo, memoria, índice hallado) |
| `Carrera.java` | Genera el arreglo, lanza los hilos, mide tiempos y memoria, arma el ranking |
| `VentanaPrincipal.java` | Interfaz gráfica |

## Cómo funciona la ejecución paralela

Se usa un `ExecutorService` con 6 hilos y un `CountDownLatch` como señal de largada, para que ningún algoritmo arranque antes que otro.

1. **Fase 1 (a la vez):** Bubble Sort, Insertion Sort, Quick Sort y Búsqueda Secuencial sobre el arreglo desordenado.
2. **Fase 2 (a la vez):** apenas Quick Sort termina, se lanzan la Búsqueda Binaria y una Búsqueda Secuencial sobre el arreglo ya ordenado, mientras Bubble e Insertion siguen corriendo. La binaria solo es válida sobre un arreglo ordenado, y la secuencial se repite ahí para que la comparación sea justa.

Cada algoritmo trabaja sobre **su propia copia** (`clone()`) del arreglo original. La copia no se cuenta en el tiempo medido, solo la ejecución del algoritmo.

## Qué se mide

- **Hora de inicio y de fin** (`LocalTime`, con microsegundos).
- **Tiempo total** en milisegundos y en nanosegundos (`System.nanoTime()`).
- **Memoria del heap:** antes de iniciar (después de un `System.gc()`), durante la ejecución (máximo observado, muestreado cada 5 ms) y al finalizar.
- **Memoria del hilo:** bytes asignados por cada hilo, incluyendo su copia del arreglo.

## Cosas que conviene saber (y explicar en el informe)

- **Las búsquedas tardan microsegundos**, por eso se muestran también en nanosegundos y varían entre corridas. Repite cada prueba 3 veces y usa el promedio.
- **Las dos búsquedas secuenciales no hallan el número en la misma posición**, porque una recorre el arreglo desordenado y la otra el ordenado. Por eso sus tiempos no son comparables entre sí de forma exacta. La binaria y la secuencial sobre el arreglo ordenado sí buscan en el mismo arreglo.
- **La memoria por hilo es aproximada.** La JVM cuenta lo asignado en bloques, así que valores como 0.04 MB equivalen a la copia del arreglo (4 bytes por elemento). La memoria del heap es global y no se puede repartir entre algoritmos cuando corren a la vez.
- **Bubble Sort con 50,000 elementos** tarda varios segundos, y con 100,000 o más puede tardar minutos. Con 100,000 o más la aplicación pide confirmación.
- El número a buscar se puede dejar vacío: se elige uno al azar que sí esté en el arreglo. Si escribes uno que no existe, las tres búsquedas devuelven "No encontrado".
- El número de núcleos de la PC influye. Con pocos núcleos, los hilos se turnan y los tiempos de Bubble e Insertion se alargan un poco.

## Plantilla de tabla para el informe

Corre cada tamaño 3 veces y anota el promedio en milisegundos.

| Tamaño | Bubble Sort | Insertion Sort | Quick Sort | Sec. desordenado | Sec. ordenado | Binaria |
|---|---|---|---|---|---|---|
| 1,000 | | | | | | |
| 5,000 | | | | | | |
| 10,000 | | | | | | |
| 50,000 | | | | | | |

## Preguntas para las conclusiones

- ¿Qué ordenamiento ganó siempre y por cuánto? ¿Cómo crece el tiempo de Bubble e Insertion al multiplicar el tamaño (O(n²)) frente a Quick Sort (O(n log n))?
- ¿Cuánto más rápida es la búsqueda binaria que la secuencial? ¿Compensa ordenar antes para buscar una sola vez? ¿Y para buscar muchas veces?
- ¿Cambió el consumo de memoria entre algoritmos?
- ¿Cómo influyó la ejecución en paralelo? ¿Cuánto habría tardado la carrera si los algoritmos se hubieran ejecutado uno tras otro?
