import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Carrito {
    private List<List<Object>> items;

    public Carrito() {
        items = new ArrayList<>();
    }

    public void agregarProducto(int id, String nombre, double precio, int cantidad) {
        for (List<Object> item : items) {
            if ((int) item.get(0) == id) {
                int cantidadActual = (int) item.get(3);
                item.set(3, cantidadActual + cantidad);
                return;
            }
        }

        List<Object> nuevoItem = new ArrayList<>();
        nuevoItem.add(id);
        nuevoItem.add(nombre);
        nuevoItem.add(precio);
        nuevoItem.add(cantidad);
        items.add(nuevoItem);
    }

    public boolean modificarCantidad(int id, int cantidad) {
        for (List<Object> item : items) {
            if ((int) item.get(0) == id) {
                item.set(3, cantidad);
                return true;
            }
        }
        return false;
    }

    public boolean eliminarProducto(int id) {
        Iterator<List<Object>> iterator = items.iterator();

        while (iterator.hasNext()) {
            List<Object> item = iterator.next();

            if ((int) item.get(0) == id) {
                iterator.remove();
                return true;
            }
        }

        return false;
    }

    public boolean eliminarProducto(String nombre) {
        Iterator<List<Object>> iterator = items.iterator();

        while (iterator.hasNext()) {
            List<Object> item = iterator.next();

            if (((String) item.get(1)).equalsIgnoreCase(nombre)) {
                iterator.remove();
                return true;
            }
        }

        return false;
    }

    public void vaciarCarrito() {
        items.clear();
    }

    public double calcularTotal() {
        double total = 0;

        for (List<Object> item : items) {
            double precio = (double) item.get(2);
            int cantidad = (int) item.get(3);
            total += precio * cantidad;
        }

        return total;
    }

    public int cantidadTotalArticulos() {
        int total = 0;

        for (List<Object> item : items) {
            total += (int) item.get(3);
        }

        return total;
    }

    public boolean estaVacio() {
        return items.isEmpty();
    }

    public List<List<Object>> getItems() {
        return items;
    }

    public void mostrarCarrito() {
        System.out.println("\n=== CARRITO DE COMPRAS ===");

        if (items.isEmpty()) {
            System.out.println("El carrito está vacío.");
            return;
        }

        System.out.printf(
                "%-5s %-20s %-12s %-8s %-12s%n",
                "ID", "Producto", "Precio", "Cant.", "Subtotal"
        );
        System.out.println("------------------------------------------------------------");

        for (List<Object> item : items) {
            int id = (int) item.get(0);
            String nombre = (String) item.get(1);
            double precio = (double) item.get(2);
            int cantidad = (int) item.get(3);
            double subtotal = precio * cantidad;

            System.out.printf(
                    "%-5d %-20s $%-11.2f %-8d $%-11.2f%n",
                    id, nombre, precio, cantidad, subtotal
            );
        }

        System.out.println("------------------------------------------------------------");
        System.out.printf("TOTAL: $%.2f%n", calcularTotal());
    }
}