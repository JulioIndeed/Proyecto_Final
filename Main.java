import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Tienda tienda = new Tienda();
        if (args.length > 0 && "--console".equalsIgnoreCase(args[0])) {
            tienda.iniciarMenu();
            return;
        }

        SwingUtilities.invokeLater(
                () -> new TiendaGUI(tienda).setVisible(true)
        );
    }
}