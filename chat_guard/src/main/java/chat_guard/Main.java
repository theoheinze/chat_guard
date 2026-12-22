package chat_guard;

import chat_guard.gui.ChatGuardWindow;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ChatGuardWindow w = new ChatGuardWindow(() -> System.exit(0));
            w.setVisible(true);
        });
    }
}
