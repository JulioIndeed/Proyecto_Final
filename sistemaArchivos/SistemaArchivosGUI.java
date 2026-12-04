import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Rectangle2D;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.List;
import java.util.function.BooleanSupplier;
import javax.swing.*;

/** Versión gráfica del sistema de archivos (ABB). Usa Nodo y ArbolArchivos. */
public class SistemaArchivosGUI extends JFrame {

    private final ArbolArchivos arbol;
    private final JTextField campoNombre = new JTextField(15);
    private final JTextField campoExtension = new JTextField(15);
    private final JTextField campoTamano = new JTextField(15);
    private final JTextArea salida = new JTextArea(9, 60);
    private final PanelArbol dibujo = new PanelArbol();
    private Nodo seleccionado;

    public SistemaArchivosGUI(ArbolArchivos arbol) {
        super("Sistema de archivos (ABB)");
        this.arbol = arbol;

        JPanel formulario = new JPanel(new GridLayout(0, 1, 0, 5));
        formulario.add(new JLabel("Nombre:"));
        formulario.add(campoNombre);
        formulario.add(new JLabel("Extensión (solo archivos):"));
        formulario.add(campoExtension);
        formulario.add(new JLabel("Tamaño en bytes (solo archivos):"));
        formulario.add(campoTamano);
        formulario.add(boton("Crear directorio", this::crearDirectorio));
        formulario.add(boton("Insertar archivo", this::insertarArchivo));
        formulario.add(boton("Buscar / ver información", this::buscar));
        formulario.add(boton("Eliminar", this::eliminar));
        formulario.add(boton("Validar reglas", this::validarReglas));
        JPanel lateral = new JPanel(new BorderLayout());
        lateral.add(formulario, BorderLayout.NORTH);

        JPanel recorridos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        recorridos.add(new JLabel("Recorridos:"));
        recorridos.add(boton("Inorden", () -> recorrido("INORDEN", arbol.inorden())));
        recorridos.add(boton("Preorden", () -> recorrido("PREORDEN", arbol.preorden())));
        recorridos.add(boton("Postorden", () -> recorrido("POSTORDEN", arbol.postorden())));
        salida.setEditable(false);
        JPanel inferior = new JPanel(new BorderLayout());
        inferior.add(recorridos, BorderLayout.NORTH);
        inferior.add(new JScrollPane(salida), BorderLayout.CENTER);

        JScrollPane vista = new JScrollPane(dibujo);
        vista.setBorder(BorderFactory.createTitledBorder("Árbol (clic en un nodo para ver su información)"));
        vista.setPreferredSize(new Dimension(650, 380));

        JPanel principal = new JPanel(new BorderLayout(10, 10));
        principal.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        principal.add(lateral, BorderLayout.WEST);
        principal.add(vista, BorderLayout.CENTER);
        principal.add(inferior, BorderLayout.SOUTH);
        setContentPane(principal);

        dibujo.actualizar();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private JButton boton(String texto, Runnable accion) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> accion.run());
        return b;
    }

    // ---------- Acciones ----------

    void crearDirectorio() {
        String nombre = campoNombre.getText();
        modificar(() -> arbol.insertar(Nodo.directorio(nombre)),
                "Directorio '" + nombre.trim() + "' creado.");
    }

    void insertarArchivo() {
        long tamano;
        try {
            tamano = Long.parseLong(campoTamano.getText().trim());
        } catch (NumberFormatException e) {
            error("ERROR: El tamaño debe ser un número entero.");
            return;
        }
        String nombre = campoNombre.getText();
        String extension = campoExtension.getText();
        modificar(() -> arbol.insertar(Nodo.archivo(nombre, extension, tamano)),
                "Archivo '" + nombre.trim() + "' insertado.");
    }

    void eliminar() {
        String nombre = campoNombre.getText();
        modificar(() -> arbol.eliminar(nombre), null);
    }

    /** Ejecuta una operación del árbol y muestra en la ventana lo que imprime. */
    private void modificar(BooleanSupplier operacion, String exito) {
        PrintStream original = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        boolean correcto;
        try {
            System.setOut(new PrintStream(bytes, true, StandardCharsets.UTF_8));
            correcto = operacion.getAsBoolean();
        } finally {
            System.setOut(original);
        }
        String mensaje = bytes.toString(StandardCharsets.UTF_8).trim();
        if (!correcto) {
            error(mensaje);
            return;
        }
        salida.setText(exito != null ? exito : mensaje);
        seleccionado = null;
        campoNombre.setText("");
        campoExtension.setText("");
        campoTamano.setText("");
        dibujo.actualizar();
    }

    void buscar() {
        Nodo n = arbol.buscar(campoNombre.getText());
        if (n == null) {
            seleccionado = null;
            dibujo.repaint();
            error("El elemento no existe en el sistema de archivos.");
        } else {
            mostrar(n);
        }
    }

    private void mostrar(Nodo n) {
        seleccionado = n;
        salida.setText(n.informacion()
                + "\nHijo izquierdo: " + (n.getIzquierdo() == null ? "-" : n.getIzquierdo().getNombre())
                + "\nHijo derecho: " + (n.getDerecho() == null ? "-" : n.getDerecho().getNombre())
                + (n == arbol.getRaiz() ? "\n(Es el directorio raíz)" : ""));
        salida.setCaretPosition(0);
        dibujo.repaint();
    }

    private void recorrido(String titulo, List<Nodo> lista) {
        StringBuilder texto = new StringBuilder("--- Recorrido " + titulo + " ---\n");
        for (Nodo n : lista) {
            texto.append(n).append('\n');
        }
        salida.setText(texto.toString());
        salida.setCaretPosition(0);
    }

    private void validarReglas() {
        List<String> problemas = arbol.validarSistema();
        salida.setText(problemas.isEmpty()
                ? "El sistema de archivos cumple todas las reglas:\n"
                  + "- La raíz es un directorio.\n"
                  + "- Los archivos son hojas del árbol.\n"
                  + "- No hay nombres duplicados y se respeta el orden del ABB.\n"
                  + "- Todos los elementos tienen datos válidos."
                : "Se encontraron problemas:\n- " + String.join("\n- ", problemas));
    }

    private void error(String mensaje) {
        salida.setText(mensaje);
        JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    // ---------- Dibujo del árbol ----------

    private class PanelArbol extends JPanel {
        private static final int ANCHO = 100, ALTO = 40, NIVEL = 75, MARGEN = 20;
        private final Map<Nodo, Rectangle> cajas = new LinkedHashMap<>();

        PanelArbol() {
            setBackground(Color.WHITE);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    for (Map.Entry<Nodo, Rectangle> c : cajas.entrySet()) {
                        if (c.getValue().contains(e.getPoint())) {
                            campoNombre.setText(c.getKey().getNombre());
                            mostrar(c.getKey());
                            return;
                        }
                    }
                }
            });
        }

        /** Columna según el recorrido inorden, fila según la profundidad. */
        void actualizar() {
            cajas.clear();
            int columna = 0, ancho = 0, alto = 0;
            for (Nodo n : arbol.inorden()) {
                Rectangle r = new Rectangle(MARGEN + columna++ * (ANCHO + 10),
                        MARGEN + profundidad(n) * NIVEL, ANCHO, ALTO);
                cajas.put(n, r);
                ancho = Math.max(ancho, r.x + ANCHO + MARGEN);
                alto = Math.max(alto, r.y + ALTO + MARGEN);
            }
            setPreferredSize(new Dimension(ancho, alto));
            revalidate();
            repaint();
        }

        private int profundidad(Nodo buscado) {
            Nodo actual = arbol.getRaiz();
            int nivel = 0;
            while (actual != buscado) {
                actual = buscado.getNombre().compareToIgnoreCase(actual.getNombre()) < 0
                        ? actual.getIzquierdo() : actual.getDerecho();
                nivel++;
            }
            return nivel;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.GRAY);
            for (Map.Entry<Nodo, Rectangle> c : cajas.entrySet()) {
                for (Nodo hijo : new Nodo[] {c.getKey().getIzquierdo(), c.getKey().getDerecho()}) {
                    if (hijo != null) {
                        Rectangle a = c.getValue(), b = cajas.get(hijo);
                        g2.drawLine((int) a.getCenterX(), a.y + a.height, (int) b.getCenterX(), b.y);
                    }
                }
            }
            for (Map.Entry<Nodo, Rectangle> c : cajas.entrySet()) {
                Nodo n = c.getKey();
                Rectangle r = c.getValue();
                g2.setColor(n.esDirectorio() ? new Color(255, 220, 130) : new Color(175, 205, 245));
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
                g2.setColor(n == seleccionado ? Color.RED : Color.DARK_GRAY);
                g2.setStroke(new BasicStroke(n == seleccionado ? 3 : 1));
                g2.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);
                g2.setColor(Color.BLACK);
                String texto = n.esArchivo() ? n.getNombre() + "." + n.getExtension() : n.getNombre();
                FontMetrics fm = g2.getFontMetrics();
                while (texto.length() > 2 && fm.stringWidth(texto) > r.width - 8) {
                    texto = texto.substring(0, texto.length() - 2) + "…";
                }
                Rectangle2D t = fm.getStringBounds(texto, g2);
                g2.drawString(texto, (int) (r.getCenterX() - t.getWidth() / 2), (int) r.getCenterY() + 4);
            }
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            while (true) {
                String nombre = JOptionPane.showInputDialog(null, "Nombre del directorio raíz:",
                        "Sistema de archivos", JOptionPane.QUESTION_MESSAGE);
                if (nombre == null) {
                    return;
                }
                try {
                    new SistemaArchivosGUI(new ArbolArchivos(nombre)).setVisible(true);
                    return;
                } catch (IllegalArgumentException e) {
                    JOptionPane.showMessageDialog(null, "ERROR: " + e.getMessage());
                }
            }
        });
    }
}
