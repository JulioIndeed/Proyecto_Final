package proyectoresistencias;

import java.util.Scanner;

/**
 * Programa principal
 */
public class Main {

    private static final int OPCION_COLORES = 1;
    private static final int OPCION_SERIE = 2;
    private static final int OPCION_PARALELO = 3;
    private static final int OPCION_SALIR = 4;

    private Main() {
    }

    /**
     * @param args 
     */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        CalculadoraResistencias calc = new CalculadoraResistencias();
        int opcion;

        do {
            mostrarMenu();
            opcion = leerEntero(sc, "Selecciona una opción: ");

            try {
                switch (opcion) {
                    case OPCION_COLORES:
                        mostrarColores(sc);
                        break;
                    case OPCION_SERIE:
                        calcularSerie(sc, calc);
                        break;
                    case OPCION_PARALELO:
                        calcularParalelo(sc, calc);
                        break;
                    case OPCION_SALIR:
                        System.out.println("Programa finalizado");
                        break;
                    default:
                        System.out.println("Opción no válida.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (opcion != OPCION_SALIR);

        sc.close();
    }

    /**Opciones del menú. */
    private static void mostrarMenu() {
        System.out.println("\n=== CALCULADORA DE RESISTENCIAS ===");
        System.out.println("1. Obtener colores de una resistencia");
        System.out.println("2. Calcular resistencia total de circuito en serie");
        System.out.println("3. Calcular resistencia total de circuito en paralelo");
        System.out.println("4. Salir");
    }

    /**pide un valor en ohmios y muestra los colores de las bandas. */
    private static void mostrarColores(Scanner sc) {
        long valor = leerLong(sc, "Ingresa el valor de la resistencia en ohms: ");
        System.out.println(new Resistencia(valor));
    }

    /**genera resistencias aleatorias y muestra su suma en serie. */
    private static void calcularSerie(Scanner sc, CalculadoraResistencias calc) {
        int n = leerEntero(sc, "Ingresa la cantidad de resistencias: ");
        calc.generarResistenciasAleatorias(n);
        System.out.println("Resistencias generadas: " + calc.getListaResistencias());
        System.out.printf("Resistencia total en serie: %.2f ohms%n", calc.calcularSerie());
    }

    /**genera resistencias aleatorias y muestra su equivalente en paralelo. */
    private static void calcularParalelo(Scanner sc, CalculadoraResistencias calc) {
        int n = leerEntero(sc, "Ingresa la cantidad de resistencias: ");
        calc.generarResistenciasAleatorias(n);
        System.out.println("Resistencias generadas: " + calc.getListaResistencias());
        System.out.printf("Resistencia equivalente en paralelo: %.4f ohms%n", calc.calcularParalelo());
    }
    
    private static int leerEntero(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida: escribe un número entero.");
            }
        }
    }

    private static long leerLong(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                return Long.parseLong(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida: escribe un número entero.");
            }
        }
    }
}
