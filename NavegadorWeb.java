/**
Diego Alberto Cervantes Funes
00594828
17/09/2026
**/
import java.util.Stack;
import javax.swing.*;
import java.awt.*;

/**
 * Clase que simula el funcionamiento básico del historial de un navegador web.
 * Utiliza dos pilas (Stacks) para gestionar las páginas anteriores y siguientes.
 * Versión gráfica con Swing.
 */
public class NavegadorWeb extends JFrame {
    private static final long serialVersionUID = 1L;

    // Atributos de la clase
    private Stack<String> pilaAtras;
    private Stack<String> pilaAdelante;
    private String paginaActual;

    // Componentes gráficos
    private JTextField campoUrl;
    private JButton botonAtras;
    private JButton botonAdelante;
    private JButton botonVisitar;
    private JButton botonMostrar;
    private JLabel etiquetaPagina;
    private JLabel etiquetaEstado;
    private DefaultListModel<String> modeloAtras;
    private DefaultListModel<String> modeloAdelante;

    /**
     * Constructor de la clase.
     * Inicializa las pilas, establece una página de inicio por defecto y arma la ventana.
     */
    public NavegadorWeb() {
        pilaAtras = new Stack<>();
        pilaAdelante = new Stack<>();
        paginaActual = "Acerca de : Blanco";

        construirVentana();
        actualizarVista();
    }

    /**
     * Arma todos los componentes de la ventana.
     */
    private void construirVentana() {
        setTitle("Navegador Web");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // Barra superior: atrás, adelante, URL y botón visitar
        botonAtras = new JButton("<");
        botonAdelante = new JButton(">");
        campoUrl = new JTextField();
        botonVisitar = new JButton("Visitar");

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        panelBotones.add(botonAtras);
        panelBotones.add(botonAdelante);

        JPanel barra = new JPanel(new BorderLayout(8, 0));
        barra.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        barra.add(panelBotones, BorderLayout.WEST);
        barra.add(campoUrl, BorderLayout.CENTER);
        barra.add(botonVisitar, BorderLayout.EAST);
        add(barra, BorderLayout.NORTH);

        // Centro: página actual
        etiquetaPagina = new JLabel("", SwingConstants.CENTER);
        etiquetaPagina.setFont(new Font("SansSerif", Font.BOLD, 22));
        etiquetaPagina.setBorder(BorderFactory.createTitledBorder("Página actual"));
        add(etiquetaPagina, BorderLayout.CENTER);

        // Izquierda y derecha: contenido de las pilas
        modeloAtras = new DefaultListModel<>();
        modeloAdelante = new DefaultListModel<>();

        JScrollPane scrollAtras = new JScrollPane(new JList<>(modeloAtras));
        scrollAtras.setBorder(BorderFactory.createTitledBorder("Pila atrás"));
        scrollAtras.setPreferredSize(new Dimension(190, 0));

        JScrollPane scrollAdelante = new JScrollPane(new JList<>(modeloAdelante));
        scrollAdelante.setBorder(BorderFactory.createTitledBorder("Pila adelante"));
        scrollAdelante.setPreferredSize(new Dimension(190, 0));

        add(scrollAtras, BorderLayout.WEST);
        add(scrollAdelante, BorderLayout.EAST);

        // Abajo: mostrar página actual y mensajes
        botonMostrar = new JButton("Mostrar página actual");
        etiquetaEstado = new JLabel(" ");

        JPanel panelInferior = new JPanel(new BorderLayout(8, 0));
        panelInferior.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        panelInferior.add(botonMostrar, BorderLayout.WEST);
        panelInferior.add(etiquetaEstado, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);

        // Acciones de los botones
        botonVisitar.addActionListener(e -> visitarDesdeCampo());
        campoUrl.addActionListener(e -> visitarDesdeCampo()); // Enter también visita
        botonAtras.addActionListener(e -> irAtras());
        botonAdelante.addActionListener(e -> irAdelante());
        botonMostrar.addActionListener(e -> mostrarPaginaActual());

        setSize(720, 360);
        setLocationRelativeTo(null);
    }

    /**
     * Toma la URL escrita en el campo de texto y la visita.
     */
    private void visitarDesdeCampo() {
        String url = campoUrl.getText().trim();
        if (url.isEmpty()) {
            etiquetaEstado.setText("Ingrese una URL.");
            return;
        }
        visitarPagina(url);
        campoUrl.setText("");
    }

    /**
     * Refresca la página actual, las listas de las pilas y los botones.
     */
    private void actualizarVista() {
        etiquetaPagina.setText(paginaActual);

        modeloAtras.clear();
        for (int i = pilaAtras.size() - 1; i >= 0; i--) {   // el tope se muestra primero
            modeloAtras.addElement(pilaAtras.get(i));
        }

        modeloAdelante.clear();
        for (int i = pilaAdelante.size() - 1; i >= 0; i--) {
            modeloAdelante.addElement(pilaAdelante.get(i));
        }

        botonAtras.setEnabled(!pilaAtras.isEmpty());
        botonAdelante.setEnabled(!pilaAdelante.isEmpty());
    }

    /**
     * Visita una nueva URL.
     * Guarda la página actual en la pila de atrás y borra el historial de adelante.
     * @param url La dirección web que se desea visitar.
     */
    public void visitarPagina(String url){
        pilaAtras.push(paginaActual);
        paginaActual = url;
        pilaAdelante.clear(); // Al visitar una web nueva, se pierde el historial "hacia adelante"
        etiquetaEstado.setText(" ");
        actualizarVista();
    }

    /**
     * Navega a la página anterior en el historial.
     * Guarda la página actual en la pila "adelante" antes de retroceder.
     */
    public void irAtras(){
        if(!pilaAtras.isEmpty()){
            pilaAdelante.push(paginaActual);
            paginaActual = pilaAtras.pop();
            etiquetaEstado.setText(" ");
        } else {
            etiquetaEstado.setText("No hay páginas atrás.");
        }
        actualizarVista();
    }

    /**
     * Navega a la página siguiente en el historial.
     * Guarda la página actual en la pila "atrás" antes de avanzar.
     */
    public void irAdelante(){
        if (!pilaAdelante.isEmpty()){
            pilaAtras.push(paginaActual);
            paginaActual = pilaAdelante.pop();
            etiquetaEstado.setText(" ");
        } else {
            etiquetaEstado.setText("No hay páginas adelante.");
        }
        actualizarVista();
    }

    /**
     * Muestra en pantalla la URL en la que se encuentra posicionado el navegador.
     */
    public void mostrarPaginaActual(){
        etiquetaEstado.setText("Página actual: " + paginaActual);
    }

    /**
     * Método principal que abre la ventana del navegador.
     */
    public static void main (String[] args){
        SwingUtilities.invokeLater(() -> {
            NavegadorWeb navegador = new NavegadorWeb();
            navegador.setVisible(true);
        });
    }
}
