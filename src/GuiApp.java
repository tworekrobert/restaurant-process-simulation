import javax.swing.*;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.io.BufferedReader;
import java.io.PrintWriter;
import java.net.Socket;

public class GuiApp {
    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Usage: java GuiApp <port> <modeName>");
            return;
        }
        int port = Integer.parseInt(args[0]);
        String modeName = args[1];

        configureLookAndFeel();
        RestaurantPanel panel = new RestaurantPanel(modeName);

        // UI tworzymy na EDT
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Restaurant Process Simulation - " + modeName);
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(panel);
            f.pack();
            // nie większe niż ekran (np. laptop 1366x768), panel i tak skaluje salę do okna
            Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            f.setSize(Math.min(f.getWidth(), screen.width), Math.min(f.getHeight(), screen.height));
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });

        // Czytanie SNAPSHOT w wątku sieciowym; aktualizacja GUI przez EDT
        try (Socket s = new Socket("127.0.0.1", port)) {
            s.setTcpNoDelay(true);
            BufferedReader in = Protocol.in(s);
            PrintWriter out = Protocol.out(s);

            Protocol.send(out, "SUBSCRIBE", "GUI");
            in.readLine();

            String line;
            while ((line = in.readLine()) != null) {
                final String snap = line;
                SwingUtilities.invokeLater(() -> panel.applySnapshot(snap));
            }
        }
    }

    private static void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fallback to the default Swing look and feel.
        }
    }
}
