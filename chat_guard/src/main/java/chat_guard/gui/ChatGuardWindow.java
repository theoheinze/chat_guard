package chat_guard.gui;

import javax.swing.JFrame;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class ChatGuardWindow extends JFrame {

    private final ChatGuardMainPanel mainPanel;
    private final Runnable onExit;
    private boolean exited;

    public ChatGuardWindow() {
        this(null);
    }

    public ChatGuardWindow(Runnable onExit) {
        super("Chat-Guard (darkIT)");
        this.onExit = onExit;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 768));
        setPreferredSize(new Dimension(1024, 768));

        this.mainPanel = new ChatGuardMainPanel(this::handleExit);
        setContentPane(mainPanel);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleExit();
            }
        });

        pack();
        setLocationRelativeTo(null);
    }

    private void handleExit() {
        if (exited) {
            return;
        }
        exited = true;
        mainPanel.cleanup();
        dispose();
        if (onExit != null) {
            onExit.run();
        }
    }
}
