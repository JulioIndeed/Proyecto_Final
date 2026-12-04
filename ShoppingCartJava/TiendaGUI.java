import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class TiendaGUI extends JFrame {
    private static final Color MORADO = new Color(112, 78, 157);
    private static final Color MORADO_OSCURO = new Color(77, 52, 111);
    private static final Color LILA = new Color(244, 239, 250);
    private static final Color ROSA = new Color(250, 233, 241);
    private static final Color TEXTO = new Color(54, 48, 62);

    private final Tienda tienda;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private final DefaultTableModel catalogModel = createTableModel(
            "ID", "Producto", "Categoría", "Precio"
    );
    private final DefaultTableModel cartModel = createTableModel(
            "ID", "Producto", "Precio unitario", "Cantidad", "Subtotal"
    );
    private final JTable catalogTable = new JTable(catalogModel);
    private final JTable cartTable = new JTable(cartModel);
    private final JTextField searchField = new JTextField();
    private final JTextField addProductId = new JTextField();
    private final JTextField addProductName = new JTextField();
    private final JTextField addProductPrice = new JTextField();
    private final JSpinner addQuantity = new JSpinner(
            new SpinnerNumberModel(1, 1, 1000, 1)
    );
    private final JTextField addQuantityField =
            ((JSpinner.DefaultEditor) addQuantity.getEditor()).getTextField();
    private final JSpinner editQuantity = new JSpinner(
            new SpinnerNumberModel(1, 1, 1000, 1)
    );
    private final JTextField editQuantityField =
            ((JSpinner.DefaultEditor) editQuantity.getEditor()).getTextField();
    private final JTextField editProductId = new JTextField();
    private final JTextField editProductName = new JTextField();
    private final JLabel editCurrentQuantity = new JLabel("-");
    private final JTextField removeProductId = new JTextField();
    private final JTextField removeProductName = new JTextField();
    private final JComboBox<String> removeConfirmation =
            new JComboBox<>(new String[]{"", "S", "N"});
    private final JComboBox<String> clearConfirmation =
            new JComboBox<>(new String[]{"", "S", "N"});
    private final JLabel editStatus = crearEstado();
    private final JLabel removeStatus = crearEstado();
    private final JLabel clearStatus = crearEstado();
    private final JLabel addStatus = new JLabel(" ");
    private final JLabel cartSummary = new JLabel();
    private final JLabel status = new JLabel("Seleccione una opción para comenzar.");

    public TiendaGUI(Tienda tienda) {
        this.tienda = tienda;
        setTitle("Carrito de compras");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(900, 620));
        setSize(1120, 740);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                salir();
            }
        });

        configurarTablas();
        content.add(crearMenu(), "menu");
        content.add(crearCatalogo(), "catalogo");
        content.add(crearAgregarProducto(), "agregar");
        content.add(crearCarrito(), "carrito");
        content.add(crearModificarCantidad(), "modificar");
        content.add(crearEliminarProducto(), "eliminar");
        content.add(crearVaciarCarrito(), "vaciar");

        add(crearEncabezado(), BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        add(crearBarraEstado(), BorderLayout.SOUTH);

        actualizarCatalogo();
        actualizarCarrito();
        mostrarMenu();
    }

    private JPanel crearEncabezado() {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(MORADO);
        encabezado.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));

        JLabel titulo = new JLabel("CARRITO DE COMPRAS");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));

        JLabel subtitulo = new JLabel("Proyecto de listas");
        subtitulo.setForeground(new Color(235, 225, 247));
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));

        encabezado.add(titulo, BorderLayout.CENTER);
        encabezado.add(subtitulo, BorderLayout.EAST);
        return encabezado;
    }

    private JPanel crearMenu() {
        JPanel menu = crearPanelPrincipal();
        menu.add(crearTituloSeccion(
                "Menú principal",
                "Seleccione una opción para continuar."
        ), BorderLayout.NORTH);

        JPanel opciones = new JPanel(new GridLayout(0, 3, 12, 12));
        opciones.setOpaque(false);
        opciones.setBorder(BorderFactory.createEmptyBorder(24, 8, 24, 8));

        agregarOpcion(opciones, "1. Mostrar catálogo", () -> mostrarCatalogo(false));
        agregarOpcion(opciones, "2. Buscar producto", () -> mostrarCatalogo(true));
        agregarOpcion(opciones, "3. Agregar al carrito", this::mostrarAgregarProducto);
        agregarOpcion(opciones, "4. Ver carrito", this::mostrarCarrito);
        agregarOpcion(opciones, "5. Modificar cantidad", this::mostrarModificarCantidad);
        agregarOpcion(opciones, "6. Eliminar producto", this::mostrarEliminarProducto);
        agregarOpcion(opciones, "7. Vaciar carrito", this::mostrarVaciarCarrito);
        agregarOpcion(opciones, "8. Finalizar compra", this::finalizarCompra);
        agregarOpcion(opciones, "9. Salir", this::salir);

        menu.add(opciones, BorderLayout.CENTER);
        return menu;
    }

    private void agregarOpcion(JPanel menu, String texto, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.setHorizontalAlignment(SwingConstants.CENTER);
        boton.setBackground(Color.WHITE);
        boton.setForeground(TEXTO);
        boton.setFocusPainted(false);
        boton.setFont(new Font("SansSerif", Font.BOLD, 14));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 221, 240)),
                BorderFactory.createEmptyBorder(14, 10, 14, 10)
        ));
        boton.addActionListener(event -> accion.run());
        menu.add(boton);
    }

    private JPanel crearCatalogo() {
        JPanel panel = crearPanelPrincipal();
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        encabezado.add(crearTituloSeccion(
                "Catálogo de productos",
                "Consulte todos los productos o busque por nombre o ID."
        ), BorderLayout.NORTH);

        searchField.setToolTipText("Escriba el nombre o ID del producto");

        panel.add(encabezado, BorderLayout.NORTH);
        panel.add(crearTarjeta(new JScrollPane(catalogTable)), BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(8, 8));
        pie.setOpaque(false);

        JPanel busqueda = new JPanel(new BorderLayout(8, 0));
        busqueda.setOpaque(false);
        busqueda.add(new JLabel("Buscar producto:"), BorderLayout.WEST);
        busqueda.add(searchField, BorderLayout.CENTER);
        JButton buscar = crearBoton("Buscar", MORADO);
        buscar.addActionListener(event -> actualizarCatalogo());
        busqueda.add(buscar, BorderLayout.EAST);
        pie.add(busqueda, BorderLayout.NORTH);
        searchField.addActionListener(event -> actualizarCatalogo());

        JPanel navegacion = new JPanel(new BorderLayout());
        navegacion.setOpaque(false);
        JButton menuBoton = crearBotonVolverAlMenu();
        JButton continuar = crearBoton("Continuar →", MORADO);
        continuar.addActionListener(event -> mostrarAgregarProducto());
        navegacion.add(menuBoton, BorderLayout.WEST);
        navegacion.add(continuar, BorderLayout.EAST);
        pie.add(navegacion, BorderLayout.SOUTH);
        panel.add(pie, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearAgregarProducto() {
        JPanel panel = crearPanelPrincipal();
        panel.add(crearTituloSeccion(
                "3. Agregar producto al carrito",
                "Seleccione un producto e indique la cantidad que desea agregar."
        ), BorderLayout.NORTH);

        configurarCampoSoloLectura(addProductName);
        configurarCampoSoloLectura(addProductPrice);
        addProductId.setToolTipText("Escriba el ID del producto");
        addProductId.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                actualizarDetalleProducto();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                actualizarDetalleProducto();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                actualizarDetalleProducto();
            }
        });

        JPanel formulario = new JPanel(new GridLayout(0, 2, 12, 12));
        formulario.setBackground(Color.WHITE);
        formulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(231, 224, 239)),
                BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));
        formulario.setPreferredSize(new Dimension(560, 250));
        addProductId.setPreferredSize(new Dimension(120, 30));
        addProductName.setPreferredSize(new Dimension(260, 30));
        addProductPrice.setPreferredSize(new Dimension(150, 30));
        addQuantity.setPreferredSize(new Dimension(120, 30));
        addQuantityField.setHorizontalAlignment(SwingConstants.LEFT);
        formulario.add(new JLabel("ID del producto:"));
        formulario.add(addProductId);
        formulario.add(new JLabel("Producto:"));
        formulario.add(addProductName);
        formulario.add(new JLabel("Precio unitario:"));
        formulario.add(addProductPrice);
        formulario.add(new JLabel("Cantidad:"));
        formulario.add(addQuantity);

        JPanel centro = new JPanel(new BorderLayout(12, 18));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(26, 50, 26, 50));
        JPanel formularioContenedor = new JPanel(new java.awt.GridBagLayout());
        formularioContenedor.setOpaque(false);
        formularioContenedor.add(formulario);
        centro.add(formularioContenedor, BorderLayout.CENTER);

        addStatus.setForeground(new Color(48, 132, 91));
        addStatus.setOpaque(true);
        addStatus.setBackground(new Color(226, 244, 235));
        addStatus.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        centro.add(addStatus, BorderLayout.SOUTH);
        panel.add(centro, BorderLayout.CENTER);

        JPanel navegacion = new JPanel(new BorderLayout());
        navegacion.setOpaque(false);
        JButton menuBoton = crearBotonVolverAlMenu();
        JButton agregar = crearBoton("Agregar al carrito", MORADO);
        agregar.addActionListener(event -> agregarProductoAlCarrito());
        JButton continuar = crearBoton("Continuar →", MORADO);
        continuar.addActionListener(event -> mostrarCarrito());
        JPanel accionesDerecha = new JPanel();
        accionesDerecha.setOpaque(false);
        accionesDerecha.add(agregar);
        accionesDerecha.add(continuar);
        navegacion.add(menuBoton, BorderLayout.WEST);
        navegacion.add(accionesDerecha, BorderLayout.EAST);
        panel.add(navegacion, BorderLayout.SOUTH);

        actualizarDetalleProducto();
        return panel;
    }

    private JPanel crearCarrito() {
        JPanel panel = crearPanelPrincipal();
        panel.add(crearTituloSeccion(
                "Carrito de compras",
                "Revise los productos, cantidades y total de su compra."
        ), BorderLayout.NORTH);
        panel.add(crearTarjeta(new JScrollPane(cartTable)), BorderLayout.CENTER);

        JPanel pie = crearNavegacion(this::mostrarModificarCantidad);
        cartSummary.setFont(new Font("SansSerif", Font.BOLD, 15));
        pie.add(cartSummary, BorderLayout.NORTH);
        panel.add(pie, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearModificarCantidad() {
        JPanel panel = crearPanelPrincipal();
        panel.add(crearTituloSeccion(
                "5. Modificar cantidad",
                "Ingrese el ID del producto y seleccione la nueva cantidad."
        ), BorderLayout.NORTH);

        configurarCampoSoloLectura(editProductName);
        editProductId.setToolTipText("Escriba el ID del producto del carrito");
        editProductId.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                actualizarDetalleProductoEnCarrito(
                        editProductId, editProductName, editCurrentQuantity
                );
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                actualizarDetalleProductoEnCarrito(
                        editProductId, editProductName, editCurrentQuantity
                );
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                actualizarDetalleProductoEnCarrito(
                        editProductId, editProductName, editCurrentQuantity
                );
            }
        });

        JPanel formulario = crearFormulario();
        formulario.add(new JLabel("ID del producto a modificar:"));
        formulario.add(editProductId);
        formulario.add(new JLabel("Producto:"));
        formulario.add(editProductName);
        formulario.add(new JLabel("Cantidad actual:"));
        formulario.add(editCurrentQuantity);
        formulario.add(new JLabel("Nueva cantidad:"));
        editQuantityField.setHorizontalAlignment(SwingConstants.LEFT);
        formulario.add(editQuantity);

        JPanel centro = crearCentroFormulario(formulario);
        centro.add(editStatus, BorderLayout.SOUTH);
        panel.add(centro, BorderLayout.CENTER);

        JPanel navegacion = crearNavegacion(
                this::mostrarEliminarProducto,
                "Actualizar cantidad",
                this::modificarCantidad
        );
        panel.add(navegacion, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearEliminarProducto() {
        JPanel panel = crearPanelPrincipal();
        panel.add(crearTituloSeccion(
                "6. Eliminar producto",
                "Ingrese el ID y confirme si desea eliminar el producto."
        ), BorderLayout.NORTH);

        configurarCampoSoloLectura(removeProductName);
        removeProductId.setToolTipText("Escriba el ID del producto del carrito");
        removeProductId.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                actualizarDetalleProductoEnCarrito(
                        removeProductId, removeProductName, null
                );
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                actualizarDetalleProductoEnCarrito(
                        removeProductId, removeProductName, null
                );
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                actualizarDetalleProductoEnCarrito(
                        removeProductId, removeProductName, null
                );
            }
        });

        JPanel formulario = crearFormulario();
        formulario.add(new JLabel("ID del producto a eliminar:"));
        formulario.add(removeProductId);
        formulario.add(new JLabel("Producto:"));
        formulario.add(removeProductName);
        formulario.add(new JLabel("¿Está seguro que desea eliminar este producto?"));
        formulario.add(removeConfirmation);

        JPanel centro = crearCentroFormulario(formulario);
        centro.add(removeStatus, BorderLayout.SOUTH);
        panel.add(centro, BorderLayout.CENTER);

        JPanel navegacion = crearNavegacion(
                this::mostrarVaciarCarrito,
                "Eliminar producto",
                this::eliminarProducto
        );
        panel.add(navegacion, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearVaciarCarrito() {
        JPanel panel = crearPanelPrincipal();
        panel.add(crearTituloSeccion(
                "7. Vaciar carrito",
                "Confirme si desea eliminar todos los productos del carrito."
        ), BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridLayout(0, 2, 12, 14));
        formulario.setBackground(Color.WHITE);
        formulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(231, 224, 239)),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)
        ));
        formulario.add(new JLabel("¿Está seguro que desea vaciar el carrito?"));
        formulario.add(clearConfirmation);

        JPanel centro = crearCentroFormulario(formulario);
        centro.add(clearStatus, BorderLayout.SOUTH);
        panel.add(centro, BorderLayout.CENTER);

        JPanel navegacion = crearNavegacion(
                this::finalizarCompra,
                "Vaciar carrito",
                this::vaciarCarrito
        );
        panel.add(navegacion, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearFormulario() {
        JPanel formulario = new JPanel(new GridLayout(0, 2, 12, 12));
        formulario.setBackground(Color.WHITE);
        formulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(231, 224, 239)),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)
        ));
        formulario.setPreferredSize(new Dimension(620, 250));
        return formulario;
    }

    private JPanel crearCentroFormulario(JPanel formulario) {
        JPanel centro = new JPanel(new BorderLayout(12, 18));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(26, 50, 26, 50));
        JPanel centrado = new JPanel(new java.awt.GridBagLayout());
        centrado.setOpaque(false);
        centrado.add(formulario);
        centro.add(centrado, BorderLayout.CENTER);
        return centro;
    }

    private JPanel crearNavegacion(Runnable siguiente) {
        return crearNavegacion(siguiente, null, null);
    }

    private JPanel crearNavegacion(
            Runnable siguiente, String accionTexto, Runnable accion
    ) {
        JPanel navegacion = new JPanel(new BorderLayout());
        navegacion.setOpaque(false);
        navegacion.add(crearBotonVolverAlMenu(), BorderLayout.WEST);

        JPanel derecha = new JPanel(new java.awt.FlowLayout(
                java.awt.FlowLayout.RIGHT, 8, 0
        ));
        derecha.setOpaque(false);
        if (accion != null) {
            JButton accionBoton = crearBoton(
                    accionTexto,
                    accionTexto.startsWith("Eliminar") || accionTexto.startsWith("Vaciar")
                            ? new Color(190, 94, 135)
                            : MORADO
            );
            accionBoton.addActionListener(event -> accion.run());
            derecha.add(accionBoton);
        }

        JButton continuar = crearBoton("Continuar →", MORADO);
        continuar.addActionListener(event -> siguiente.run());
        derecha.add(continuar);
        navegacion.add(derecha, BorderLayout.EAST);
        return navegacion;
    }

    private static JLabel crearEstado() {
        JLabel mensaje = new JLabel(" ");
        mensaje.setForeground(new Color(48, 132, 91));
        mensaje.setOpaque(true);
        mensaje.setBackground(new Color(226, 244, 235));
        mensaje.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        return mensaje;
    }

    private JPanel crearPanelPrincipal() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(new Color(250, 249, 252));
        panel.setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));
        return panel;
    }

    private JPanel crearTituloSeccion(String titulo, String descripcion) {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setOpaque(false);
        JLabel encabezado = new JLabel(titulo);
        encabezado.setFont(new Font("SansSerif", Font.BOLD, 21));
        encabezado.setForeground(MORADO_OSCURO);
        JLabel detalle = new JLabel(descripcion);
        detalle.setForeground(new Color(112, 105, 121));
        panel.add(encabezado, BorderLayout.NORTH);
        panel.add(detalle, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearTarjeta(JScrollPane contenido) {
        JPanel tarjeta = new JPanel(new BorderLayout());
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(231, 224, 239)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        contenido.setBorder(BorderFactory.createEmptyBorder());
        tarjeta.add(contenido, BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel crearBarraEstado() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(ROSA);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        status.setForeground(MORADO_OSCURO);
        panel.add(status, BorderLayout.CENTER);
        return panel;
    }

    private JButton crearBoton(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(8, 13, 8, 13));
        return boton;
    }

    private JButton crearBotonVolverAlMenu() {
        JButton boton = crearBoton("← Volver al menú", new Color(73, 157, 114));
        boton.addActionListener(event -> mostrarMenu());
        return boton;
    }

    private void configurarTablas() {
        configurarTabla(catalogTable);
        configurarTabla(cartTable);
        catalogTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        cartTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
    }

    private void configurarTabla(JTable tabla) {
        tabla.setRowHeight(30);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabla.setForeground(TEXTO);
        tabla.setGridColor(new Color(235, 230, 240));
        tabla.setSelectionBackground(new Color(232, 220, 244));
        tabla.setSelectionForeground(TEXTO);
        tabla.getTableHeader().setBackground(LILA);
        tabla.getTableHeader().setForeground(MORADO_OSCURO);
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
    }

    private static DefaultTableModel createTableModel(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void actualizarCatalogo() {
        catalogModel.setRowCount(0);
        List<Producto> productos = tienda.buscarProductos(searchField.getText());
        for (Producto producto : productos) {
            catalogModel.addRow(new Object[]{
                    producto.getId(),
                    producto.getNombre(),
                    producto.getCategoria(),
                    formatoPrecio(producto.getPrecio())
            });
        }
    }

    private void actualizarCarrito() {
        cartModel.setRowCount(0);
        for (List<Object> item : tienda.getCarrito().getItems()) {
            int id = (int) item.get(0);
            String nombre = (String) item.get(1);
            double precio = (double) item.get(2);
            int cantidad = (int) item.get(3);
            cartModel.addRow(new Object[]{
                    id,
                    nombre,
                    formatoPrecio(precio),
                    cantidad,
                    formatoPrecio(precio * cantidad)
            });
        }

        cartSummary.setText(String.format(
                "Productos: %d    Artículos: %d    TOTAL: %s",
                cartModel.getRowCount(),
                tienda.getCarrito().cantidadTotalArticulos(),
                formatoPrecio(tienda.getCarrito().calcularTotal())
        ));
    }

    private void actualizarDetalleProducto() {
        Producto producto = null;
        try {
            int id = Integer.parseInt(addProductId.getText().trim());
            producto = tienda.obtenerProductoPorId(id);
        } catch (NumberFormatException ignored) {
            // Incomplete or invalid IDs simply leave the matching fields blank.
        }

        if (producto == null) {
            addProductName.setText("");
            addProductPrice.setText("-");
            return;
        }
        addProductName.setText(producto.getNombre());
        addProductPrice.setText(formatoPrecio(producto.getPrecio()));
    }

    private void agregarProductoAlCarrito() {
        Producto producto = null;
        try {
            int id = Integer.parseInt(addProductId.getText().trim());
            producto = tienda.obtenerProductoPorId(id);
        } catch (NumberFormatException ignored) {
            // Report the invalid ID below.
        }
        if (producto == null) {
            mostrarError("Ingrese un ID válido que exista en el catálogo.");
            return;
        }

        tienda.getCarrito().agregarProducto(
                producto.getId(),
                producto.getNombre(),
                producto.getPrecio(),
                (int) addQuantity.getValue()
        );
        actualizarCarrito();
        addStatus.setText("✓  " + producto.getNombre() + " agregado al carrito.");
        status.setText(producto.getNombre() + " agregado al carrito.");
    }

    private void actualizarDetalleProductoEnCarrito(
            JTextField idCampo, JTextField nombreCampo, JLabel cantidadActual
    ) {
        List<Object> item = buscarItemCarrito(idCampo.getText());
        if (item == null) {
            nombreCampo.setText("");
            if (cantidadActual != null) {
                cantidadActual.setText("-");
            }
            return;
        }

        nombreCampo.setText((String) item.get(1));
        if (cantidadActual != null) {
            cantidadActual.setText(String.valueOf(item.get(3)));
        }
    }

    private List<Object> buscarItemCarrito(String idTexto) {
        try {
            int id = Integer.parseInt(idTexto.trim());
            for (List<Object> item : tienda.getCarrito().getItems()) {
                if ((int) item.get(0) == id) {
                    return item;
                }
            }
        } catch (NumberFormatException ignored) {
            // An incomplete ID has no matching cart item.
        }
        return null;
    }

    private void modificarCantidad() {
        List<Object> item = buscarItemCarrito(editProductId.getText());
        if (item == null) {
            editStatus.setText("Ingrese un ID válido que esté en el carrito.");
            return;
        }

        int id = (int) item.get(0);
        tienda.getCarrito().modificarCantidad(id, (int) editQuantity.getValue());
        actualizarCarrito();
        actualizarDetalleProductoEnCarrito(
                editProductId, editProductName, editCurrentQuantity
        );
        editStatus.setText("✓  ¡Cantidad actualizada!");
        status.setText("Cantidad actualizada.");
    }

    private void eliminarProducto() {
        List<Object> item = buscarItemCarrito(removeProductId.getText());
        if (item == null) {
            removeStatus.setText("Ingrese un ID válido que esté en el carrito.");
            return;
        }

        String confirmacion = (String) removeConfirmation.getSelectedItem();
        if ("S".equalsIgnoreCase(confirmacion)) {
            tienda.getCarrito().eliminarProducto((int) item.get(0));
            actualizarCarrito();
            removeProductName.setText("");
            removeStatus.setText("✓  ¡Producto eliminado del carrito!");
            status.setText("Producto eliminado del carrito.");
        } else if ("N".equalsIgnoreCase(confirmacion)) {
            removeStatus.setText("Operación cancelada.");
        } else {
            removeStatus.setText("Seleccione S o N para confirmar.");
        }
    }

    private void vaciarCarrito() {
        String confirmacion = (String) clearConfirmation.getSelectedItem();
        if ("S".equalsIgnoreCase(confirmacion)) {
            tienda.getCarrito().vaciarCarrito();
            actualizarCarrito();
            clearStatus.setText("✓  ¡Carrito vaciado!");
            status.setText("Carrito vaciado.");
        } else if ("N".equalsIgnoreCase(confirmacion)) {
            clearStatus.setText("Operación cancelada.");
        } else {
            clearStatus.setText("Seleccione S o N para confirmar.");
        }
    }

    private void finalizarCompra() {
        if (tienda.getCarrito().estaVacio()) {
            mostrarError("No hay productos en el carrito.");
            return;
        }

        StringBuilder resumen = new StringBuilder("RESUMEN DE COMPRA\n\n");
        for (List<Object> item : tienda.getCarrito().getItems()) {
            resumen.append(String.format(
                    "%s  x%d  =  %s%n",
                    item.get(1),
                    item.get(3),
                    formatoPrecio((double) item.get(2) * (int) item.get(3))
            ));
        }
        resumen.append(String.format(
                "%nProductos: %d%nArtículos: %d%nTotal a pagar: %s%n%n¡Gracias por su compra!",
                tienda.getCarrito().getItems().size(),
                tienda.getCarrito().cantidadTotalArticulos(),
                formatoPrecio(tienda.getCarrito().calcularTotal())
        ));

        JOptionPane.showMessageDialog(
                this,
                resumen.toString(),
                "Finalizar compra",
                JOptionPane.INFORMATION_MESSAGE
        );
        status.setText("Compra finalizada. El carrito se conserva hasta que lo vacíe.");
    }

    private void mostrarCatalogo(boolean buscar) {
        if (!buscar) {
            searchField.setText("");
            actualizarCatalogo();
        }
        cardLayout.show(content, "catalogo");
        if (buscar) {
            searchField.requestFocusInWindow();
        }
    }

    private void mostrarAgregarProducto() {
        cardLayout.show(content, "agregar");
    }

    private void configurarCampoSoloLectura(JTextField campo) {
        campo.setEditable(false);
        campo.setBackground(new Color(247, 245, 249));
    }

    private void mostrarCarrito() {
        actualizarCarrito();
        cardLayout.show(content, "carrito");
    }

    private void mostrarModificarCantidad() {
        editStatus.setText(" ");
        actualizarDetalleProductoEnCarrito(
                editProductId, editProductName, editCurrentQuantity
        );
        cardLayout.show(content, "modificar");
    }

    private void mostrarEliminarProducto() {
        removeStatus.setText(" ");
        actualizarDetalleProductoEnCarrito(
                removeProductId, removeProductName, null
        );
        cardLayout.show(content, "eliminar");
    }

    private void mostrarVaciarCarrito() {
        clearStatus.setText(" ");
        cardLayout.show(content, "vaciar");
    }

    private void mostrarMenu() {
        cardLayout.show(content, "menu");
    }

    private void salir() {
        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Desea salir del programa?",
                "Salir",
                JOptionPane.YES_NO_OPTION
        );
        if (respuesta == JOptionPane.YES_OPTION) {
            dispose();
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Atención",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private String formatoPrecio(double precio) {
        return String.format("$%.2f", precio);
    }
}
