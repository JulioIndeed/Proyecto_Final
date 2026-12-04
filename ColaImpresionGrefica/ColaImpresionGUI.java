/**
Edwin Ulises Pedrero Chavez
20/09/2026
**/
import java.awt.*;
import java.util.Random;
import javax.swing.*;

/**
 * Clase que simula el funcionamiento de una cola de impresión compartida.
 * Utiliza un arreglo circular para representar la estructura FIFO.
 */
public class ColaImpresionGUI extends JFrame {

    // Atributos de la clase
    private String[] cola;
    private int frente;
    private int fin;
    private int cantidad;
    private final int CAPACIDAD;

    private static final String[] COMPUTADORAS = {"PC1", "PC2", "PC3", "PC4", "PC5"};

    /**
     * Constructor de la clase.
     * Inicializa el arreglo y define la capacidad máxima de la cola.
     * @param capacidad Número máximo de trabajos que la cola puede contener.
     */
    public ColaImpresionGUI(int capacidad) {
        super("Cola de impresión");
        this.CAPACIDAD = capacidad;
        this.cola = new String[capacidad];
        this.frente = 0;
        this.fin = -1;
        this.cantidad = 0;
        construirInterfaz();
    }

    /**
     * Verifica si la cola alcanzó su capacidad máxima.
     */
    public boolean estaLlena() {
        return cantidad == CAPACIDAD;
    }

    /**
     * Verifica si la cola no tiene trabajos pendientes.
     */
    public boolean estaVacia() {
        return cantidad == 0;
    }

    /**
     * Selecciona al azar una PC (PC1 a PC5) y agrega su trabajo al final de la cola.
     * Si la cola está llena, muestra un mensaje de error en vez de agregar.
     */
    public void agregarTrabajo() {
        if (estaLlena()) {
            avisar("La cola de impresión está LLENA");
            return;
        }

        Random rand = new Random();
        String pc = COMPUTADORAS[rand.nextInt(COMPUTADORAS.length)];

        fin = (fin + 1) % CAPACIDAD;
        cola[fin] = pc;
        cantidad++;

        registrar(pc + " envió un trabajo a imprimir.");
        mostrarCola();
    }

    /**
     * Elimina el primer elemento de la cola (el más antiguo) y muestra
     * qué PC está siendo atendida. Si la cola está vacía, muestra un mensaje de error.
     */
    public void imprimirDocumento() {
        if (estaVacia()) {
            avisar("La cola de impresión está VACÍA");
            return;
        }

        String pc = cola[frente];
        frente = (frente + 1) % CAPACIDAD;
        cantidad--;

        registrar("Impresión " + pc);
        actualizarCasillas();
    }

    /**
     * Muestra todos los trabajos pendientes, en orden de atención.
     */
    public void mostrarCola() {
        actualizarCasillas();
        if (estaVacia()) {
            avisar("La cola de impresión está VACÍA");
            return;
        }
        StringBuilder texto = new StringBuilder("Cola actual: ");
        for (int i = 0; i < cantidad; i++) {
            int indice = (frente + i) % CAPACIDAD;
            texto.append(cola[indice]).append(" ");
        }
        registrar(texto.toString());
    }

    // ---------- Interfaz gráfica ----------

    private JLabel[] casillas;
    private JLabel contador;
    private JTextArea historial;

    private void construirInterfaz() {
        JPanel principal = new JPanel(new BorderLayout(0, 15));
        principal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titulo = new JLabel("Cola de impresión compartida", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        contador = new JLabel("", SwingConstants.CENTER);
        JPanel encabezado = new JPanel(new GridLayout(2, 1, 0, 5));
        encabezado.add(titulo);
        encabezado.add(contador);

        JPanel panelCola = new JPanel(new GridLayout(1, CAPACIDAD, 8, 0));
        panelCola.setBorder(BorderFactory.createTitledBorder("Frente  \u2192  Final"));
        casillas = new JLabel[CAPACIDAD];
        for (int i = 0; i < CAPACIDAD; i++) {
            casillas[i] = new JLabel("", SwingConstants.CENTER);
            casillas[i].setOpaque(true);
            casillas[i].setPreferredSize(new Dimension(80, 80));
            casillas[i].setBorder(BorderFactory.createLineBorder(Color.GRAY));
            casillas[i].setFont(new Font("SansSerif", Font.BOLD, 16));
            panelCola.add(casillas[i]);
        }

        JPanel centro = new JPanel(new BorderLayout(0, 15));
        centro.add(panelCola, BorderLayout.NORTH);
        historial = new JTextArea(8, 40);
        historial.setEditable(false);
        JScrollPane desplazamiento = new JScrollPane(historial);
        desplazamiento.setBorder(BorderFactory.createTitledBorder("Historial"));
        centro.add(desplazamiento, BorderLayout.CENTER);

        JPanel botones = new JPanel(new GridLayout(1, 4, 8, 0));
        botones.add(crearBoton("Agregar trabajo", this::agregarTrabajo));
        botones.add(crearBoton("Imprimir", this::imprimirDocumento));
        botones.add(crearBoton("Mostrar cola", this::mostrarCola));
        botones.add(crearBoton("Salir", this::dispose));

        principal.add(encabezado, BorderLayout.NORTH);
        principal.add(centro, BorderLayout.CENTER);
        principal.add(botones, BorderLayout.SOUTH);

        add(principal);
        actualizarCasillas();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private JButton crearBoton(String texto, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.addActionListener(e -> accion.run());
        return boton;
    }

    /** Redibuja las casillas en orden de atención. */
    private void actualizarCasillas() {
        for (int i = 0; i < CAPACIDAD; i++) {
            boolean ocupada = i < cantidad;
            casillas[i].setText(ocupada ? cola[(frente + i) % CAPACIDAD] : "Libre");
            Color color = new Color(235, 235, 235);
            if (ocupada) {
                color = i == 0 ? new Color(165, 220, 165) : new Color(175, 205, 245);
            }
            casillas[i].setBackground(color);
            casillas[i].setForeground(ocupada ? Color.BLACK : Color.GRAY);
        }
        contador.setText("Trabajos pendientes: " + cantidad + " de " + CAPACIDAD);
    }

    private void registrar(String mensaje) {
        historial.append(mensaje + "\n");
        historial.setCaretPosition(historial.getDocument().getLength());
    }

    private void avisar(String mensaje) {
        registrar(mensaje);
        JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Método principal que abre la ventana.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ColaImpresionGUI(6).setVisible(true));
    }
}
