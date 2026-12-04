import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Tienda {
    private List<Producto> catalogo;
    private Carrito carrito;
    private Scanner scanner;

    public Tienda() {
        catalogo = new ArrayList<>();
        carrito = new Carrito();
        scanner = new Scanner(System.in);

        cargarCatalogo();
    }

    private void cargarCatalogo() {
        agregarAlCatalogo(new Producto(1, "Teclado", "Accesorios", 450));
        agregarAlCatalogo(new Producto(2, "Mouse", "Accesorios", 250));
        agregarAlCatalogo(new Producto(3, "Monitor", "Electrónica", 3200));
        agregarAlCatalogo(new Producto(4, "Audífonos", "Audio", 800));
        agregarAlCatalogo(new Producto(5, "Memoria USB", "Almacenamiento", 180));
    }

    private void agregarAlCatalogo(Producto producto) {
        catalogo.add(producto);
    }

    public void mostrarCatalogo() {
        System.out.println("\n=== CATÁLOGO DE PRODUCTOS ===");
        System.out.printf(
                "%-5s %-20s %-20s %-12s%n",
                "ID", "Producto", "Categoría", "Precio"
        );
        System.out.println("------------------------------------------------------------");

        for (Producto producto : catalogo) {
            System.out.printf(
                    "%-5d %-20s %-20s $%-11.2f%n",
                    producto.getId(),
                    producto.getNombre(),
                    producto.getCategoria(),
                    producto.getPrecio()
            );
        }
    }

    public List<Producto> getCatalogo() {
        return Collections.unmodifiableList(catalogo);
    }

    public Carrito getCarrito() {
        return carrito;
    }

    public void buscarProducto(String criterio) {
        List<Producto> resultados = buscarProductos(criterio);
        for (Producto producto : resultados) {
            System.out.println(producto.obtenerInfo());
        }
        if (resultados.isEmpty()) {
            System.out.println("Producto no encontrado.");
        }
    }

    public List<Producto> buscarProductos(String criterio) {
        List<Producto> resultados = new ArrayList<>();
        String consulta = criterio.trim().toLowerCase();

        for (Producto producto : catalogo) {
            if (String.valueOf(producto.getId()).equals(consulta)
                    || producto.getNombre().toLowerCase().contains(consulta)) {
                resultados.add(producto);
            }
        }

        return resultados;
    }

    public void iniciarMenu() {
        boolean continuar = true;

        while (continuar) {
            mostrarMenu();
            int opcion = leerEntero("Seleccione una opción: ");

            switch (opcion) {
                case 1 -> mostrarCatalogo();
                case 2 -> buscar();
                case 3 -> agregarProducto();
                case 4 -> carrito.mostrarCarrito();
                case 5 -> modificarCantidad();
                case 6 -> eliminarProducto();
                case 7 -> vaciarCarrito();
                case 8 -> finalizarCompra();
                case 9 -> {
                    System.out.println("\nGracias por usar el programa.");
                    System.out.println("¡Hasta pronto!");
                    continuar = false;
                }
                default -> System.out.println("Opción inválida.");
            }

            if (continuar) {
                pausar();
            }
        }

        scanner.close();
    }

    private void mostrarMenu() {
        System.out.println("\n=== CARRITO DE COMPRAS ===");
        System.out.println("1. Mostrar catálogo");
        System.out.println("2. Buscar producto");
        System.out.println("3. Agregar producto al carrito");
        System.out.println("4. Ver carrito");
        System.out.println("5. Modificar cantidad");
        System.out.println("6. Eliminar producto");
        System.out.println("7. Vaciar carrito");
        System.out.println("8. Finalizar compra");
        System.out.println("9. Salir");
    }

    private void buscar() {
        String criterio = leerTexto("Ingrese el ID o nombre del producto: ");
        buscarProducto(criterio);
    }

    private void agregarProducto() {
        int id = leerEntero("ID del producto: ");
        Producto producto = obtenerProductoPorId(id);

        if (producto == null) {
            System.out.println("Producto no encontrado.");
            return;
        }

        int cantidad = leerCantidad("Cantidad: ");

        carrito.agregarProducto(
                producto.getId(),
                producto.getNombre(),
                producto.getPrecio(),
                cantidad
        );

        System.out.println("¡Producto agregado al carrito!");
    }

    private void modificarCantidad() {
        if (carrito.estaVacio()) {
            System.out.println("El carrito está vacío.");
            return;
        }

        int id = leerEntero("ID del producto a modificar: ");
        int cantidad = leerCantidad("Nueva cantidad: ");

        if (carrito.modificarCantidad(id, cantidad)) {
            System.out.println("¡Cantidad actualizada!");
        } else {
            System.out.println("El producto no está en el carrito.");
        }
    }

    private void eliminarProducto() {
        if (carrito.estaVacio()) {
            System.out.println("El carrito está vacío.");
            return;
        }

        String criterio = leerTexto("Ingrese el ID o nombre del producto: ");
        List<Object> producto = obtenerProductoDelCarrito(criterio);

        if (producto == null) {
            System.out.println("El producto no está en el carrito.");
            return;
        }

        String confirmacion = leerTexto(
                "¿Está seguro que desea eliminar este producto? (S/N): "
        );

        if (confirmacion.equalsIgnoreCase("s")) {
            carrito.eliminarProducto((int) producto.get(0));
            System.out.println("¡Producto eliminado del carrito!");
        } else {
            System.out.println("Operación cancelada.");
        }
    }

    private void vaciarCarrito() {
        if (carrito.estaVacio()) {
            System.out.println("El carrito ya está vacío.");
            return;
        }

        String confirmacion = leerTexto(
                "¿Está seguro que desea vaciar el carrito? (S/N): "
        );

        if (confirmacion.equalsIgnoreCase("s")) {
            carrito.vaciarCarrito();
            System.out.println("¡Carrito vaciado!");
        } else {
            System.out.println("Operación cancelada.");
        }
    }

    private void finalizarCompra() {
        if (carrito.estaVacio()) {
            System.out.println("\nNo hay productos en el carrito.");
            return;
        }

        System.out.println("\n=== RESUMEN DE COMPRA ===");
        carrito.mostrarCarrito();
        System.out.println("Productos: " + carrito.getItems().size());
        System.out.println(
                "Artículos: " + carrito.cantidadTotalArticulos()
        );
        System.out.printf(
                "Total a pagar: $%.2f%n",
                carrito.calcularTotal()
        );
        System.out.println("¡Gracias por su compra!");
    }

    public Producto obtenerProductoPorId(int id) {
        for (Producto producto : catalogo) {
            if (producto.getId() == id) {
                return producto;
            }
        }

        return null;
    }

    private List<Object> obtenerProductoDelCarrito(String criterio) {
        for (List<Object> item : carrito.getItems()) {
            int id = (int) item.get(0);
            String nombre = (String) item.get(1);

            if (String.valueOf(id).equals(criterio)
                    || nombre.equalsIgnoreCase(criterio)) {
                return item;
            }
        }

        return null;
    }

    private int leerEntero(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número entero válido.");
            }
        }
    }

    private int leerCantidad(String mensaje) {
        int cantidad;

        do {
            cantidad = leerEntero(mensaje);

            if (cantidad <= 0) {
                System.out.println("La cantidad debe ser mayor que cero.");
            }
        } while (cantidad <= 0);

        return cantidad;
    }

    private String leerTexto(String mensaje) {
        String texto;

        do {
            System.out.print(mensaje);
            texto = scanner.nextLine().trim();

            if (texto.isEmpty()) {
                System.out.println("La entrada no puede estar vacía.");
            }
        } while (texto.isEmpty());

        return texto;
    }

    private void pausar() {
        System.out.println("\nPresione ENTER para continuar...");
        scanner.nextLine();
    }
}