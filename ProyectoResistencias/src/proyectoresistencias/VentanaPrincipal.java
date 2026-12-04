package proyectoresistencias;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Interfaz gráfica (Swing) de la calculadora de resistencias.
 * La pestaña "Colores" dibuja la resistencia con sus bandas de color.
 * Reutiliza las clases Resistencia y CalculadoraResistencias.
 */
public class VentanaPrincipal extends JFrame {

    /** Tolerancias disponibles: el color de la banda y el porcentaje que representa. */
    private enum Tolerancia {
        DORADO("Dorado", 5),
        PLATEADO("Plateado", 10),
        NINGUNO("Ninguno", 20);

        private final String color;
        private final int porcentaje;

        Tolerancia(String color, int porcentaje) {
            this.color = color;
            this.porcentaje = porcentaje;
        }

        @Override
        public String toString() {
            return color + " (± " + porcentaje + " %)";
        }
    }

    private final CalculadoraResistencias calc = new CalculadoraResistencias();

    public VentanaPrincipal() {
        super("Calculadora de Resistencias");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Colores", crearPanelColores());
        pestanas.addTab("Serie", crearPanelCalculo(true));
        pestanas.addTab("Paralelo", crearPanelCalculo(false));
        add(pestanas);
    }

    /** Pestaña 1: valor en ohms -> dibujo de la resistencia con sus bandas. */
    private JPanel crearPanelColores() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTextField campoValor = new JTextField(10);
        JComboBox<Tolerancia> comboTolerancia = new JComboBox<>(Tolerancia.values());
        JButton boton = new JButton("Obtener colores");
        PanelResistencia dibujo = new PanelResistencia();
        JLabel resumen = new JLabel(" ");
        resumen.setFont(resumen.getFont().deriveFont(Font.PLAIN, 14f));

        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(new JLabel("Valor en ohms:"));
        arriba.add(campoValor);
        arriba.add(new JLabel("Tolerancia:"));
        arriba.add(comboTolerancia);
        arriba.add(boton);

        Runnable accion = () -> {
            try {
                long valor = Long.parseLong(campoValor.getText().trim());
                Resistencia resistencia = new Resistencia(valor);
                Tolerancia tolerancia = (Tolerancia) comboTolerancia.getSelectedItem();

                dibujo.mostrar(resistencia, tolerancia);

                double margen = valor * tolerancia.porcentaje / 100.0;
                resumen.setText(String.format(Locale.US,
                        "<html><b>Valor:</b> %d Ω<br>"
                        + "<b>Colores:</b> %s → %s → %s<br>"
                        + "<b>Tolerancia:</b> %s<br>"
                        + "<b>Rango real:</b> %.1f Ω a %.1f Ω</html>",
                        valor,
                        resistencia.getColor1(), resistencia.getColor2(), resistencia.getMultiplicador(),
                        tolerancia, valor - margen, valor + margen));
            } catch (NumberFormatException ex) {
                mostrarError("Escribe un número entero válido.");
            } catch (IllegalArgumentException ex) {
                mostrarError(ex.getMessage());
            }
        };
        boton.addActionListener(e -> accion.run());
        campoValor.addActionListener(e -> accion.run());

        panel.add(arriba, BorderLayout.NORTH);
        panel.add(dibujo, BorderLayout.CENTER);
        panel.add(resumen, BorderLayout.SOUTH);
        return panel;
    }

    /** Pestañas 2 y 3: genera resistencias aleatorias y calcula serie o paralelo. */
    private JPanel crearPanelCalculo(boolean esSerie) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JSpinner cantidad = new JSpinner(new SpinnerNumberModel(5, 1, 1000, 1));
        JButton boton = new JButton("Generar y calcular");
        JTextArea lista = new JTextArea();
        lista.setEditable(false);
        lista.setLineWrap(true);
        JLabel resultado = new JLabel(" ");
        resultado.setFont(resultado.getFont().deriveFont(Font.BOLD, 14f));

        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(new JLabel("Cantidad de resistencias:"));
        arriba.add(cantidad);
        arriba.add(boton);

        boton.addActionListener(e -> {
            try {
                calc.generarResistenciasAleatorias((Integer) cantidad.getValue());
                lista.setText("Resistencias generadas (ohms):\n" + calc.getListaResistencias());
                if (esSerie) {
                    resultado.setText(String.format("Resistencia total en serie: %.2f ohms",
                            calc.calcularSerie()));
                } else {
                    resultado.setText(String.format("Resistencia equivalente en paralelo: %.4f ohms",
                            calc.calcularParalelo()));
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                mostrarError(ex.getMessage());
            }
        });

        panel.add(arriba, BorderLayout.NORTH);
        panel.add(new JScrollPane(lista), BorderLayout.CENTER);
        panel.add(resultado, BorderLayout.SOUTH);
        return panel;
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }

    /**
     * Panel que dibuja una resistencia: cuerpo, terminales y sus bandas de color,
     * con la etiqueta y el nombre del color debajo de cada banda.
     */
    private static class PanelResistencia extends JPanel {

        /** Color de pantalla de cada nombre de la tabla de colores. */
        private static final Map<String, Color> COLORES = new HashMap<>();

        static {
            COLORES.put("Negro", new Color(30, 30, 30));
            COLORES.put("Marrón", new Color(140, 70, 20));
            COLORES.put("Rojo", new Color(210, 40, 40));
            COLORES.put("Naranja", new Color(240, 130, 30));
            COLORES.put("Amarillo", new Color(240, 210, 40));
            COLORES.put("Verde", new Color(40, 150, 60));
            COLORES.put("Azul", new Color(30, 100, 200));
            COLORES.put("Violeta", new Color(130, 60, 170));
            COLORES.put("Gris", new Color(140, 140, 140));
            COLORES.put("Blanco", new Color(250, 250, 250));
            COLORES.put("Dorado", new Color(200, 165, 40));
            COLORES.put("Plateado", new Color(192, 192, 192));
        }

        private static final String[] ETIQUETAS = {"1er díg.", "2do díg.", "multip.", "toler."};

        /** Posición de cada banda sobre el cuerpo (fracción del ancho). */
        private static final double[] POSICIONES = {0.14, 0.31, 0.48, 0.80};

        private static final int ANCHO_BANDA = 24;

        private Resistencia resistencia;
        private Tolerancia tolerancia;

        PanelResistencia() {
            setPreferredSize(new Dimension(560, 190));
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        }

        /** Guarda la resistencia que se debe dibujar y repinta el panel. */
        void mostrar(Resistencia resistencia, Tolerancia tolerancia) {
            this.resistencia = resistencia;
            this.tolerancia = tolerancia;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            if (resistencia == null) {
                g2.setColor(Color.GRAY);
                centrar(g2, "Escribe un valor y presiona «Obtener colores»", getWidth() / 2, getHeight() / 2);
                g2.dispose();
                return;
            }

            int cuerpoX = getWidth() / 8;
            int cuerpoAncho = getWidth() - 2 * cuerpoX;
            int cuerpoAlto = 80;
            // centra el dibujo (cuerpo + etiquetas, unos 130 px) dentro del panel
            int cuerpoY = Math.max(10, (getHeight() - (cuerpoAlto + 50)) / 2);
            int centroY = cuerpoY + cuerpoAlto / 2;

            // terminales
            g2.setStroke(new BasicStroke(3f));
            g2.setColor(new Color(150, 150, 150));
            g2.drawLine(20, centroY, cuerpoX, centroY);
            g2.drawLine(cuerpoX + cuerpoAncho, centroY, getWidth() - 20, centroY);

            // cuerpo
            g2.setColor(new Color(232, 199, 154));
            g2.fillRoundRect(cuerpoX, cuerpoY, cuerpoAncho, cuerpoAlto, 30, 30);
            g2.setStroke(new BasicStroke(1.5f));
            g2.setColor(new Color(140, 110, 70));
            g2.drawRoundRect(cuerpoX, cuerpoY, cuerpoAncho, cuerpoAlto, 30, 30);

            // bandas: 3 principales y, si hay tolerancia, una cuarta
            String[] nombres = {
                resistencia.getColor1(), resistencia.getColor2(),
                resistencia.getMultiplicador(), tolerancia.color
            };
            int cantidad = (tolerancia == Tolerancia.NINGUNO) ? 3 : 4;

            for (int i = 0; i < cantidad; i++) {
                int x = cuerpoX + (int) (POSICIONES[i] * cuerpoAncho);
                int centroX = x + ANCHO_BANDA / 2;

                g2.setColor(COLORES.getOrDefault(nombres[i], Color.GRAY));
                g2.fillRect(x, cuerpoY, ANCHO_BANDA, cuerpoAlto);
                g2.setStroke(new BasicStroke(1f));
                g2.setColor(new Color(90, 90, 90));
                g2.drawRect(x, cuerpoY, ANCHO_BANDA, cuerpoAlto);

                // marca, etiqueta y nombre del color debajo de la banda
                int base = cuerpoY + cuerpoAlto;
                g2.setColor(new Color(150, 150, 150));
                g2.drawLine(centroX, base, centroX, base + 10);

                g2.setFont(getFont().deriveFont(Font.PLAIN, 12f));
                g2.setColor(new Color(120, 120, 120));
                centrar(g2, ETIQUETAS[i], centroX, base + 26);

                g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
                g2.setColor(Color.BLACK);
                centrar(g2, nombres[i], centroX, base + 44);
            }
            g2.dispose();
        }

        /** Escribe un texto centrado horizontalmente en la posición indicada. */
        private void centrar(Graphics2D g2, String texto, int centroX, int y) {
            int ancho = g2.getFontMetrics().stringWidth(texto);
            g2.drawString(texto, centroX - ancho / 2, y);
        }
    }
}
