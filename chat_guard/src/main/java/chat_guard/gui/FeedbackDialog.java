package chat_guard.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;

public class FeedbackDialog extends JDialog {

    public FeedbackDialog(Component parentComponent, String explanation) {
        super(resolveOwner(parentComponent), "Achtung! Sicherheits-Tipp", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(new Color(255, 248, 225));
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 126, 34), 3),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JLabel titleLabel = new JLabel("Das war leider nicht sicher!");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(new Color(183, 65, 14));

        JTextArea explanationArea = new JTextArea(explanation);
        explanationArea.setFont(new Font("SansSerif", Font.PLAIN, 16));
        explanationArea.setForeground(new Color(40, 40, 40));
        explanationArea.setBackground(new Color(255, 248, 225));
        explanationArea.setLineWrap(true);
        explanationArea.setWrapStyleWord(true);
        explanationArea.setEditable(false);
        explanationArea.setFocusable(false);
        explanationArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(
                explanationArea,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollPane.setBorder(null);
        scrollPane.setPreferredSize(new Dimension(440, 120));
        scrollPane.getViewport().setBackground(new Color(255, 248, 225));

        JButton btnContinue = new JButton("Verstanden & weiter");
        btnContinue.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnContinue.setBackground(new Color(31, 78, 121));
        btnContinue.setForeground(Color.WHITE);
        btnContinue.setFocusPainted(false);
        btnContinue.setPreferredSize(new Dimension(220, 42));
        btnContinue.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnContinue);

        root.add(titleLabel, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);
        root.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setLocationRelativeTo(parentComponent);
        SwingUtilities.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(0));
    }

    private static Window resolveOwner(Component component) {
        return component == null ? null : SwingUtilities.getWindowAncestor(component);
    }
}
