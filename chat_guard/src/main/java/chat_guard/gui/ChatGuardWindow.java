package chat_guard.gui;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Eigenstaendiges Test- und Startfenster ({@link JFrame}) fuer die lokale
 * Entwicklung und Ausfuehrung von Chat-Guard.
 */
public class ChatGuardWindow extends JFrame {

    private final ChatGuardMainPanel mainPanel;

    /**
     * Erstellt das Hauptfenster und bindet das {@link ChatGuardMainPanel} ein.
     */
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

    /**
     * Einstiegspunkt zum direkten Starten von Chat-Guard.
     *
     * @param args Kommandozeilenargumente (nicht verwendet)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ChatGuardWindow window = new ChatGuardWindow();
            window.setVisible(true);
        });
    }
}
