package proyectoresistencias;


public class TablaColores {

    /** Colores en orden: la posición del arreglo es el dígito o el exponente. */
    private static final String[] COLORES = {
        "Negro", "Marrón", "Rojo", "Naranja", "Amarillo",
        "Verde", "Azul", "Violeta", "Gris", "Blanco"
    };

    /** Color del multiplicador dorado */
    public static final String COLOR_DORADO = "Dorado";

    /** Color del multiplicador plateado */
    public static final String COLOR_PLATEADO = "Plateado";

    /*lo que sale cuando el valor no es valido */
    public static final String COLOR_DESCONOCIDO = "Desconocido";

    public TablaColores() {
    }

    /**
     * @param digito 
     * @return  {@link #COLOR_DESCONOCIDO} 
     */
    public String obtenerColorDigito(int digito) {
        if (digito >= 0 && digito < COLORES.length) {
            return COLORES[digito];
        }
        return COLOR_DESCONOCIDO;
    }

    /**
     * @param exponente 
     * @return {@link #COLOR_DESCONOCIDO} 
     */
    public String obtenerColorMultiplicador(int exponente) {
        if (exponente == -1) {
            return COLOR_DORADO;
        }
        if (exponente == -2) {
            return COLOR_PLATEADO;
        }
        if (exponente >= 0 && exponente < COLORES.length) {
            return COLORES[exponente];
        }
        return COLOR_DESCONOCIDO;
    }
}
