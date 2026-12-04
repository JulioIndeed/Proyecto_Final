import java.util.*;
import java.util.List; // Evita ambiguedad con java.awt.List
import java.awt.*;
import javax.swing.*;

/**
 * Representa una carretera (arista) hacia un pueblo.
 * Guarda el pueblo destino y los kilometros que hay hasta el.
 * Tambien se usa dentro de la cola de prioridad de Dijkstra.
 */
class Arista {
    private String destino;     // Nombre del pueblo al que llega la carretera
    private double distancia;   // Distancia en kilometros

    /**
     * Constructor de la arista.
     * @param destino   nombre del pueblo destino
     * @param distancia kilometros de la carretera
     */
    public Arista(String destino, double distancia) {
        this.destino = destino;
        this.distancia = distancia;
    }

    /** @return nombre del pueblo destino de la carretera */
    public String getDestino() {
        return destino;
    }

    /** @return distancia en kilometros de la carretera */
    public double getDistancia() {
        return distancia;
    }
}

/**
 * Panel grafico que dibuja el grafo.
 * Los pueblos se dibujan como circulos, las carreteras como lineas con sus
 * kilometros, y la ruta mas corta calculada se resalta en color naranja.
 */
class PanelMapa extends JPanel {
    private Map<String, List<Arista>> listaAdyacencia;          // Grafo que se va a dibujar
    private Map<String, Point> posiciones = new HashMap<>();    // Posicion (x, y) de cada pueblo en el panel
    private List<String> ruta = new ArrayList<>();              // Ruta a resaltar (vacia si no hay)

    /**
     * Constructor del panel. Define el tamano, el fondo y la posicion de cada pueblo.
     * @param listaAdyacencia grafo (pueblos y carreteras) que se va a dibujar
     */
    public PanelMapa(Map<String, List<Arista>> listaAdyacencia) {
        this.listaAdyacencia = listaAdyacencia;
        setPreferredSize(new Dimension(640, 420));
        setBackground(Color.WHITE);

        // Posiciones aproximadas segun su ubicacion en el estado
        posiciones.put("Aguascalientes (Capital)", new Point(330, 250));
        posiciones.put("Calvillo", new Point(90, 330));
        posiciones.put("Real de Asientos", new Point(540, 100));
        posiciones.put("San Jose de Gracia", new Point(220, 80));
    }

    /**
     * Actualiza la ruta que se debe resaltar y vuelve a dibujar el panel.
     * @param ruta lista de pueblos en orden (origen -> destino)
     */
    public void setRuta(List<String> ruta) {
        this.ruta = ruta;
        repaint();
    }

    /**
     * Revisa si una carretera forma parte de la ruta resaltada.
     * @param a pueblo en un extremo de la carretera
     * @param b pueblo en el otro extremo
     * @return true si a y b son pueblos consecutivos dentro de la ruta (en cualquier sentido)
     */
    private boolean tramoEnRuta(String a, String b) {
        for (int i = 0; i < ruta.size() - 1; i++) {
            String x = ruta.get(i);
            String y = ruta.get(i + 1);
            if ((x.equals(a) && y.equals(b)) || (x.equals(b) && y.equals(a))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Dibuja el grafo completo: primero las carreteras con sus kilometros
     * y despues los pueblos encima. Swing lo llama automaticamente.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));

        // Carreteras
        for (String origen : listaAdyacencia.keySet()) {
            for (Arista arista : listaAdyacencia.get(origen)) {
                String destino = arista.getDestino();
                if (origen.compareTo(destino) > 0) continue; // dibujar cada carretera una sola vez

                Point p1 = posiciones.get(origen);
                Point p2 = posiciones.get(destino);
                boolean enRuta = tramoEnRuta(origen, destino);

                // Linea de la carretera (naranja y gruesa si esta en la ruta)
                g2.setColor(enRuta ? new Color(230, 120, 0) : Color.LIGHT_GRAY);
                g2.setStroke(new BasicStroke(enRuta ? 5f : 2f));
                g2.drawLine(p1.x, p1.y, p2.x, p2.y);

                // Etiqueta con los kilometros, centrada sobre la linea
                String texto = arista.getDistancia() + " km";
                int mx = (p1.x + p2.x) / 2;
                int my = (p1.y + p2.y) / 2;
                int ancho = g2.getFontMetrics().stringWidth(texto);
                g2.setColor(Color.WHITE);
                g2.fillRect(mx - ancho / 2 - 3, my - 13, ancho + 6, 18);
                g2.setColor(enRuta ? new Color(230, 120, 0) : Color.DARK_GRAY);
                g2.drawString(texto, mx - ancho / 2, my);
            }
        }

        // Pueblos
        for (Map.Entry<String, Point> entry : posiciones.entrySet()) {
            String pueblo = entry.getKey();
            Point p = entry.getValue();
            boolean enRuta = ruta.contains(pueblo);

            // Circulo del pueblo (naranja si esta en la ruta, azul si no)
            g2.setColor(enRuta ? new Color(230, 120, 0) : new Color(40, 110, 190));
            g2.fillOval(p.x - 16, p.y - 16, 32, 32);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(p.x - 16, p.y - 16, 32, 32);

            // Nombre del pueblo debajo del circulo
            g2.setColor(Color.BLACK);
            int ancho = g2.getFontMetrics().stringWidth(pueblo);
            g2.drawString(pueblo, p.x - ancho / 2, p.y + 34);
        }
    }
}

/**
 * Clase principal. Modela el mapa de Pueblos Magicos de Aguascalientes como un
 * grafo no dirigido con lista de adyacencia y calcula el camino mas corto
 * entre dos pueblos usando el algoritmo de Dijkstra. Incluye la interfaz grafica.
 */
public class GrafoRutaMagica {
    private Map<String, List<Arista>> listaAdyacencia;  // Para cada pueblo, sus carreteras
    private Map<String, Double> distancias;             // Distancia minima conocida desde el origen a cada pueblo
    private Map<String, String> previos;                // Pueblo anterior en el camino mas corto (para reconstruir la ruta)

    /** Constructor: inicializa las estructuras de datos vacias. */
    public GrafoRutaMagica() {
        this.listaAdyacencia = new HashMap<>();
        this.distancias = new HashMap<>();
        this.previos = new HashMap<>();
    }

    /** @return la lista de adyacencia del grafo (usada por PanelMapa para dibujar) */
    public Map<String, List<Arista>> getListaAdyacencia() {
        return listaAdyacencia;
    }

    /**
     * Agrega un pueblo (vertice) al grafo si todavia no existe.
     * @param nombre nombre del pueblo
     */
    public void agregarPueblo(String nombre) {
        listaAdyacencia.putIfAbsent(nombre, new ArrayList<>());
    }

    /**
     * Agrega una carretera de doble sentido entre dos pueblos ya registrados.
     * @param origen     pueblo en un extremo
     * @param destino    pueblo en el otro extremo
     * @param kilometros distancia de la carretera
     */
    public void agregarCarretera(String origen, String destino, double kilometros) {
        listaAdyacencia.get(origen).add(new Arista(destino, kilometros));
        listaAdyacencia.get(destino).add(new Arista(origen, kilometros));
    }

    /**
     * Algoritmo de Dijkstra: calcula la distancia minima desde el pueblo origen
     * hacia todos los demas. Guarda los resultados en distancias y previos.
     * @param origen pueblo desde donde se calcula
     */
    public void calcularDijkstra(String origen) {
        distancias.clear();
        previos.clear();
        // Cola de prioridad: siempre sale primero la arista con menor distancia acumulada
        PriorityQueue<Arista> colaPrioridad = new PriorityQueue<>(Comparator.comparingDouble(Arista::getDistancia));
        
        // Inicialmente todos estan a distancia "infinita" y sin pueblo previo
        for (String pueblo : listaAdyacencia.keySet()) {
            distancias.put(pueblo, Double.MAX_VALUE);
            previos.put(pueblo, null);
        }
        
        // El origen esta a distancia 0 de si mismo
        distancias.put(origen, 0.0);
        colaPrioridad.add(new Arista(origen, 0.0));

        while (!colaPrioridad.isEmpty()) {
            Arista actual = colaPrioridad.poll();
            String puebloActual = actual.getDestino();

            // Revisar cada vecino del pueblo actual
            for (Arista vecino : listaAdyacencia.getOrDefault(puebloActual, new ArrayList<>())) {
                String puebloVecino = vecino.getDestino();
                double nuevaDistancia = distancias.get(puebloActual) + vecino.getDistancia();

                // Si pasando por el pueblo actual el camino es mas corto, se actualiza
                if (nuevaDistancia < distancias.get(puebloVecino)) {
                    distancias.put(puebloVecino, nuevaDistancia);
                    previos.put(puebloVecino, puebloActual);
                    colaPrioridad.add(new Arista(puebloVecino, nuevaDistancia));
                }
            }
        }
    }

    /**
     * Reconstruye la ruta mas corta hacia el destino, recorriendo los pueblos
     * previos desde el destino hasta el origen. Se debe llamar despues de calcularDijkstra.
     * @param destino pueblo al que se quiere llegar
     * @return lista de pueblos en orden (origen -> destino); si no hay camino solo contiene el destino
     */
    public List<String> obtenerRutaMasCorta(String destino) {
        List<String> ruta = new ArrayList<>();
        for (String at = destino; at != null; at = previos.get(at)) {
            ruta.add(at);
        }
        Collections.reverse(ruta); // Se construyo al reves (destino -> origen)
        return ruta;
    }

    /**
     * Busca la distancia de la carretera directa entre dos pueblos vecinos.
     * @param origen  pueblo de salida
     * @param destino pueblo de llegada
     * @return kilometros de la carretera, o 0.0 si no estan conectados directamente
     */
    public double obtenerDistanciaEntre(String origen, String destino) {
        for (Arista arista : listaAdyacencia.getOrDefault(origen, new ArrayList<>())) {
            if (arista.getDestino().equals(destino)) {
                return arista.getDistancia();
            }
        }
        return 0.0;
    }

    /**
     * Metodo principal: carga los datos del mapa, arma la ventana grafica
     * y define lo que pasa al presionar el boton "Calcular ruta".
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GrafoRutaMagica grafo = new GrafoRutaMagica();

            // Menu de pueblos disponibles (numero -> nombre)
            Map<Integer, String> menuPueblos = new LinkedHashMap<>();
            menuPueblos.put(1, "Aguascalientes (Capital)");
            menuPueblos.put(2, "Calvillo");
            menuPueblos.put(3, "Real de Asientos");
            menuPueblos.put(4, "San Jose de Gracia");

            // Registrar pueblos y carreteras en el grafo
            for (String pueblo : menuPueblos.values()) {
                grafo.agregarPueblo(pueblo);
            }
            grafo.agregarCarretera("Aguascalientes (Capital)", "Calvillo", 52.0);
            grafo.agregarCarretera("Aguascalientes (Capital)", "Real de Asientos", 59.0);
            grafo.agregarCarretera("Aguascalientes (Capital)", "San Jose de Gracia", 43.0);
            grafo.agregarCarretera("San Jose de Gracia", "Real de Asientos", 60.0);
            grafo.agregarCarretera("Calvillo", "San Jose de Gracia", 85.0);

            // ---------- Ventana ----------
            JFrame ventana = new JFrame("RUTA MAGICA - AGUASCALIENTES");
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setLayout(new BorderLayout(8, 8));

            JLabel titulo = new JLabel("Camino mas corto entre Pueblos Magicos (Dijkstra)", SwingConstants.CENTER);
            titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
            titulo.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
            ventana.add(titulo, BorderLayout.NORTH);

            // Mapa grafico en el centro
            PanelMapa panelMapa = new PanelMapa(grafo.getListaAdyacencia());
            ventana.add(panelMapa, BorderLayout.CENTER);

            // ---------- Controles ----------
            JComboBox<String> comboOrigen = new JComboBox<>(menuPueblos.values().toArray(new String[0]));
            JComboBox<String> comboDestino = new JComboBox<>(menuPueblos.values().toArray(new String[0]));
            comboDestino.setSelectedIndex(1);
            JButton botonCalcular = new JButton("Calcular ruta");

            JPanel panelControles = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
            panelControles.add(new JLabel("ORIGEN:"));
            panelControles.add(comboOrigen);
            panelControles.add(new JLabel("DESTINO:"));
            panelControles.add(comboDestino);
            panelControles.add(botonCalcular);

            // Area de texto donde se muestra el resultado
            JTextArea areaResultado = new JTextArea(8, 40);
            areaResultado.setEditable(false);
            areaResultado.setFont(new Font("Monospaced", Font.PLAIN, 13));
            areaResultado.setText("Seleccione origen y destino, y presione \"Calcular ruta\".");

            JPanel panelSur = new JPanel(new BorderLayout());
            panelSur.add(panelControles, BorderLayout.NORTH);
            panelSur.add(new JScrollPane(areaResultado), BorderLayout.CENTER);
            ventana.add(panelSur, BorderLayout.SOUTH);

            // ---------- Accion del boton ----------
            // Calcula la ruta con Dijkstra, muestra el detalle en texto y la resalta en el mapa
            botonCalcular.addActionListener(e -> {
                String origen = (String) comboOrigen.getSelectedItem();
                String destino = (String) comboDestino.getSelectedItem();

                StringBuilder sb = new StringBuilder();
                sb.append("-> Origen: ").append(origen).append("\n");
                sb.append("-> Destino: ").append(destino).append("\n");
                sb.append("Algoritmo utilizado: Dijkstra\n\n");

                grafo.calcularDijkstra(origen);
                List<String> ruta = grafo.obtenerRutaMasCorta(destino);

                // Si la ruta solo tiene un pueblo y no es el origen, no hay camino
                if (ruta.size() == 1 && !origen.equals(destino)) {
                    sb.append("[ERROR] NO HAY RUTA DISPONIBLE");
                    panelMapa.setRuta(new ArrayList<>());
                } else {
                    sb.append("[OK] RUTA ENCONTRADA\n\n");

                    // Detalle de cada tramo con sus kilometros
                    for (int i = 0; i < ruta.size() - 1; i++) {
                        String actual = ruta.get(i);
                        String siguiente = ruta.get(i + 1);
                        double distTramo = grafo.obtenerDistanciaEntre(actual, siguiente);
                        sb.append(actual).append(" --(").append(distTramo).append(" km)--> ").append(siguiente).append("\n");
                    }

                    sb.append("\nRuta completa:\n").append(String.join(" -> ", ruta));
                    sb.append("\nDistancia total: ").append(grafo.distancias.get(destino)).append(" km");
                    panelMapa.setRuta(ruta); // Resaltar la ruta en el mapa
                }
                areaResultado.setText(sb.toString());
            });

            ventana.pack();
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);
        });
    }
}
