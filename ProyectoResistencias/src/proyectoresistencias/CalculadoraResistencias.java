package proyectoresistencias;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;


public class CalculadoraResistencias {

    /** Valor mínimo*/
    public static final long RESISTENCIA_MINIMA = 10L;

    /** Valor máximo  */
    public static final long RESISTENCIA_MAXIMA = 1_000_000_000L;

    private final ArrayList<Long> listaResistencias = new ArrayList<>();

    /** Crea una calculadora con la lista de resistencias vacía. */
    public CalculadoraResistencias() {
    }

    /**
     * Reemplaza la lista actual por {@code n} resistencias aleatorias entre
     * {@link #RESISTENCIA_MINIMA} y {@link #RESISTENCIA_MAXIMA}, ambos incluidos.
     *
     * @param n cantidad de resistencias a generar, mayor que cero
     * @throws IllegalArgumentException si {@code n} es menor o igual a cero
     */
    public void generarResistenciasAleatorias(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        listaResistencias.clear();
        ThreadLocalRandom rand = ThreadLocalRandom.current();
        for (int i = 0; i < n; i++) {
            listaResistencias.add(rand.nextLong(RESISTENCIA_MINIMA, RESISTENCIA_MAXIMA + 1));
        }
    }

    /**
     * resistencia total en serie
     * @return resistencia total en ohmios
     * @throws IllegalStateException si todavía no hay resistencias generadas
     */
    public double calcularSerie() {
        validarListaNoVacia();
        double total = 0;
        for (long r : listaResistencias) {
            total += r;
        }
        return total;
    }
    /**
     * resistencia equivalente en paralelo
     * @return resistencia equivalente en ohmios
     * @throws IllegalStateException si todavía no hay resistencias generadas
     */
    public double calcularParalelo() {
        validarListaNoVacia();
        double sumaInversos = 0;
        for (long r : listaResistencias) {
            sumaInversos += 1.0 / r;
        }
        return 1.0 / sumaInversos;
    }

    /**
     * Devuelve las resistencias generadas
     * @return vista de solo lectura de la lista; no se puede modificar desde fuera
     */
    public List<Long> getListaResistencias() {
        return Collections.unmodifiableList(listaResistencias);
    }

    /** Ve si existe al menos una resistencia  */
    private void validarListaNoVacia() {
        if (listaResistencias.isEmpty()) {
            throw new IllegalStateException("Primero se deben generar las resistencias.");
        }
    }
}