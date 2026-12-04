package proyectoresistencias;

/**
 * Representa una resistencia eléctrica y calcula los colores de sus tres
 * bandas principales (primer dígito, segundo dígito y multiplicador)
 * según el código de colores estándar.
 */
public class Resistencia {

    /** Valor máximo representable con dos dígitos y multiplicador hasta 10^9. */
    public static final long VALOR_MAXIMO = 99_999_999_999L;

    /** Tabla de colores compartida por todas las resistencias. */
    private static final TablaColores TABLA = new TablaColores();

    private final long valor;
    private String color1;
    private String color2;
    private String multiplicador;

    /**
     * Crea una resistencia y calcula de inmediato los colores de sus bandas.
     *
     * @param valor valor en ohmios, entero positivo (máximo {@link #VALOR_MAXIMO})
     * @throws IllegalArgumentException si el valor es menor o igual a cero o
     *                                  supera {@link #VALOR_MAXIMO}
     */
    public Resistencia(long valor) {
        if (valor <= 0 || valor > VALOR_MAXIMO) {
            throw new IllegalArgumentException(
                "El valor debe ser un entero entre 1 y " + VALOR_MAXIMO + " ohms.");
        }
        this.valor = valor;
        calcularColores();
    }

    private void calcularColores() {
        String digitos = Long.toString(valor);
        int d1;
        int d2;
        int exponente;

        if (digitos.length() >= 2) {
            d1 = digitos.charAt(0) - '0';
            d2 = digitos.charAt(1) - '0';
            exponente = digitos.length() - 2;
        } else {
            d1 = digitos.charAt(0) - '0';
            d2 = 0;
            exponente = -1;
        }

        this.color1 = TABLA.obtenerColorDigito(d1);
        this.color2 = TABLA.obtenerColorDigito(d2);
        this.multiplicador = TABLA.obtenerColorMultiplicador(exponente);
    }

    /** @return valor de la resistencia en ohmios */
    public long getValor() {
        return valor;
    }

    /** @return color de la primera banda (primer dígito) */
    public String getColor1() {
        return color1;
    }

    /** @return color de la segunda banda (segundo dígito) */
    public String getColor2() {
        return color2;
    }

    /** @return color de la banda multiplicadora */
    public String getMultiplicador() {
        return multiplicador;
    }

    /**
     * Devuelve una descripción de la resistencia con sus colores.
     *
     * @return texto con el valor en ohmios y los colores de las tres bandas
     */
    @Override
    public String toString() {
        return "Resistencia " + valor + " ohms -> Colores: "
                + color1 + ", " + color2 + ", " + multiplicador;
    }
}
