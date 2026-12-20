package chat_guard.gui;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Eigenständiges Startfenster für die lokale Ausführung von Chat-Guard.
 */
public class ChatGuardWindow extends JFrame {

    private final ChatGuardMainPanel mainPanel;

    public ChatGuardWindow() {
        super("Chat-Guard (darkIT)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 768));
        setPreferredSize(new Dimension(1024, 768));

        this.mainPanel = new ChatGuardMainPanel(this::dispose);
        setContentPane(mainPanel);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                mainPanel.cleanup();
            }
        });

        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ChatGuardWindow window = new ChatGuardWindow();
            window.setVisible(true);
        });
    }
}
