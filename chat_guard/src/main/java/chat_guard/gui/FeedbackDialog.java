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
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;

public class FeedbackDialog extends JDialog {

    public FeedbackDialog(Component parentComponent, String explanation) {
        super(resolveOwner(parentComponent), "Achtung! Sicherheits-Tipp", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(UiTheme.TINT_ORANGE);
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.WARNING_ORANGE, 3),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)
        ));

        JLabel titleLabel = new JLabel("Das war leider nicht die richtige Reaktion!");
        titleLabel.setFont(UiTheme.fontBold(19f));
        titleLabel.setForeground(UiTheme.WARNING_ORANGE);

        JTextArea explanationArea = new JTextArea(explanation);
        explanationArea.setFont(UiTheme.fontRegular(15f));
        explanationArea.setForeground(UiTheme.TEXT_DARK);
        explanationArea.setBackground(UiTheme.TINT_ORANGE);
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
        scrollPane.setPreferredSize(new Dimension(490, 120));
        scrollPane.getViewport().setBackground(UiTheme.TINT_ORANGE);

        JLabel ruleHint = new JLabel("<html><div style='width:460px;'>"
                + "<b>Merke:</b> <b>Melden</b> schützt auch andere (z. B. Phishing-Links, Betrug, Drohungen, Fotos). "
                + "<b>Blockieren</b> stoppt Störer, die nur dich selbst nerven.</div></html>");
        ruleHint.setFont(UiTheme.fontRegular(13f));
        ruleHint.setForeground(UiTheme.TEXT_DARK);
        ruleHint.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.WARNING_ORANGE),
                BorderFactory.createEmptyBorder(8, 0, 2, 0)
        ));

        JPanel centerPanel = new JPanel(new BorderLayout(0, 8));
        centerPanel.setOpaque(false);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(ruleHint, BorderLayout.SOUTH);

        JButton btnContinue = new JButton("Verstanden & weiter");
        btnContinue.setFont(UiTheme.fontBold(15f));
        btnContinue.setBackground(UiTheme.PRIMARY_BLUE);
        btnContinue.setForeground(UiTheme.SURFACE_WHITE);
        btnContinue.setFocusPainted(false);
        btnContinue.setPreferredSize(new Dimension(240, 44));
        btnContinue.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnContinue);

        root.add(titleLabel, BorderLayout.NORTH);
        root.add(centerPanel, BorderLayout.CENTER);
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
