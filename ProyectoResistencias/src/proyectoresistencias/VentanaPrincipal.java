package proyectoresistencias;

import javax.swing.*;
import java.awt.*;

/**
 * Interfaz gráfica (Swing) de la calculadora de resistencias.
 */
public class VentanaPrincipal extends JFrame {

    private final CalculadoraResistencias calc = new CalculadoraResistencias();

    public VentanaPrincipal() {
        super("Calculadora de Resistencias");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(560, 420);
        setLocationRelativeTo(null);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Colores", crearPanelColores());
        pestanas.addTab("Serie", crearPanelCalculo(true));
        pestanas.addTab("Paralelo", crearPanelCalculo(false));
        add(pestanas);
    }

    /** Pestaña 1*/
    private JPanel crearPanelColores() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTextField campoValor = new JTextField(15);
        JButton boton = new JButton("Obtener colores");
        JLabel resultado = new JLabel(" ");
        resultado.setFont(resultado.getFont().deriveFont(Font.BOLD, 14f));

        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(new JLabel("Valor en ohms:"));
        arriba.add(campoValor);
        arriba.add(boton);

        Runnable accion = () -> {
            try {
                long valor = Long.parseLong(campoValor.getText().trim());
                resultado.setText(new Resistencia(valor).toString());
            } catch (NumberFormatException ex) {
                mostrarError("Escribe un número entero válido.");
            } catch (IllegalArgumentException ex) {
                mostrarError(ex.getMessage());
            }
        };
        boton.addActionListener(e -> accion.run());
        campoValor.addActionListener(e -> accion.run());

        panel.add(arriba, BorderLayout.NORTH);
        panel.add(resultado, BorderLayout.CENTER);
        return panel;
    }

    /** Pestañas 2 y 3, pestaña calculo en serie y paralelo*/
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
}