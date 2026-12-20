package chat_guard.gui;

import chat_guard.gui.SoundPlayer.SoundEffect;
import chat_guard.logic.ChatGameEngine;
import chat_guard.logic.ChatGameEventListener;
import chat_guard.logic.ChatMessage;
import chat_guard.logic.ChatRoom;
import chat_guard.logic.LevelResult;
import chat_guard.logic.ResponseType;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Spielfeld mit Chat-Kanälen, Nachrichtenverlauf, verdeckendem Pausen-Overlay,
 * direktem Ergebnis-Banner und visuellem Sheriff-Effekt.
 */
public class ChatGamePanel extends JPanel implements ChatGameEventListener {

    private static final int COUNTDOWN_TICK_MS = 100;

    private static final String CENTER_PLAYING = "PLAYING";
    private static final String CENTER_PAUSED = "PAUSED";

    private static final String BOTTOM_ACTIONS = "ACTIONS";
    private static final String BOTTOM_RESULT = "RESULT";

    private final ChatGameEngine engine;
    private final SoundPlayer soundPlayer;
    private final GameNavigationCallback navigationCallback;

    private final StatusBarPanel statusBar;
    private final CardLayout centerCardLayout;
    private final JPanel centerCardPanel;
    private final CardLayout bottomCardLayout;
    private final JPanel bottomCardPanel;

    private final JPanel roomListPanel;
    private final JPanel chatHistoryContainer;
    private final JScrollPane chatScrollPane;
    private final List<JButton> actionButtons = new ArrayList<>();

    private final SheriffOverlayPanel sheriffOverlay;

    // Elemente des direkten Level-Ergebnis-Banners
    private final JPanel resultBannerPanel;
    private final JLabel lblResultTitle;
    private final StarRatingPanel resultStarPanel;
    private final JLabel lblResultStarsText;
    private final JLabel lblResultDetail;
    private final JLabel lblResultStats;
    private final JButton btnNextLevel;
    private final JButton btnReplay;
    private final JButton btnBackToLevelSelect;

    private final Map<String, JButton> roomButtons = new LinkedHashMap<>();
    private final Map<String, List<MessageBubblePanel>> roomBubbles = new LinkedHashMap<>();
    private final Map<String, MessageBubblePanel> bubbleByMessageId = new LinkedHashMap<>();
    private final List<MessageBubblePanel> openBubbles = new ArrayList<>();

    private String currentRoomId;
    private MessageBubblePanel selectedBubble;
    private Timer messageTimer;
    private Timer countdownTimer;
    private boolean manuallyPaused;
    private int currentLevel;

    public interface GameNavigationCallback {
        void onReturnToMenu();
        void onReturnToLevelSelect();
        void onStartLevel(int level);
    }

    public ChatGamePanel(ChatGameEngine engine,
                         SoundPlayer soundPlayer,
                         GameNavigationCallback navigationCallback) {
        this.engine = engine;
        this.soundPlayer = soundPlayer;
        this.navigationCallback = navigationCallback;

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JPanel mainLayer = new JPanel(new BorderLayout());
        mainLayer.setBackground(Color.WHITE);

        this.statusBar = new StatusBarPanel();
        mainLayer.add(statusBar, BorderLayout.NORTH);

        // Spielbereich (Chat-Kanäle + Verlauf)
        JPanel gameContentPanel = new JPanel(new BorderLayout());
        gameContentPanel.setBackground(Color.WHITE);

        JPanel westWrapper = new JPanel(new BorderLayout());
        westWrapper.setPreferredSize(new Dimension(210, 0));
        westWrapper.setBackground(new Color(240, 244, 248));
        westWrapper.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(210, 215, 222)));

        JLabel lblRoomsHeader = new JLabel("  Chat-Kanäle");
        lblRoomsHeader.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblRoomsHeader.setForeground(new Color(31, 78, 121));
        lblRoomsHeader.setPreferredSize(new Dimension(210, 40));

        this.roomListPanel = new JPanel();
        this.roomListPanel.setLayout(new BoxLayout(roomListPanel, BoxLayout.Y_AXIS));
        this.roomListPanel.setOpaque(false);
        this.roomListPanel.setBorder(BorderFactory.createEmptyBorder(6, 8, 8, 8));

        westWrapper.add(lblRoomsHeader, BorderLayout.NORTH);
        westWrapper.add(roomListPanel, BorderLayout.CENTER);
        gameContentPanel.add(westWrapper, BorderLayout.WEST);

        this.chatHistoryContainer = new JPanel();
        this.chatHistoryContainer.setLayout(new BoxLayout(chatHistoryContainer, BoxLayout.Y_AXIS));
        this.chatHistoryContainer.setBackground(Color.WHITE);
        this.chatHistoryContainer.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        this.chatScrollPane = new JScrollPane(chatHistoryContainer);
        this.chatScrollPane.setBorder(null);
        this.chatScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        gameContentPanel.add(chatScrollPane, BorderLayout.CENTER);

        // Deckendes Pausen-Overlay über Chat und Kanälen
        JPanel pauseOverlayPanel = createPauseOverlayPanel();

        this.centerCardLayout = new CardLayout();
        this.centerCardPanel = new JPanel(centerCardLayout);
        this.centerCardPanel.add(gameContentPanel, CENTER_PLAYING);
        this.centerCardPanel.add(pauseOverlayPanel, CENTER_PAUSED);
        mainLayer.add(centerCardPanel, BorderLayout.CENTER);

        // Unterer Bereich: Moderations-Buttons oder direktes Level-Ergebnis-Banner
        JPanel actionPanel = new JPanel(new GridLayout(1, 4, 12, 0));
        actionPanel.setBackground(new Color(245, 247, 250));
        actionPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(210, 215, 222)),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        actionPanel.add(createActionButton(new Color(46, 160, 67), ResponseType.NETT_ANTWORTEN));
        actionPanel.add(createActionButton(new Color(230, 126, 34), ResponseType.AUFHOEREN));
        actionPanel.add(createActionButton(new Color(192, 57, 43), ResponseType.BLOCKIEREN));
        actionPanel.add(createActionButton(new Color(31, 78, 121), ResponseType.MELDEN));

        this.resultBannerPanel = new JPanel(new BorderLayout(16, 8));
        this.lblResultTitle = new JLabel("", SwingConstants.LEFT);
        this.resultStarPanel = new StarRatingPanel(22);
        this.lblResultStarsText = new JLabel("");
        this.lblResultDetail = new JLabel("");
        this.lblResultStats = new JLabel("");
        this.btnNextLevel = new JButton("Nächstes Level");
        this.btnReplay = new JButton("Nochmal spielen");
        this.btnBackToLevelSelect = new JButton("Zur Levelauswahl");
        buildResultBannerPanel();

        this.bottomCardLayout = new CardLayout();
        this.bottomCardPanel = new JPanel(bottomCardLayout);
        this.bottomCardPanel.add(actionPanel, BOTTOM_ACTIONS);
        this.bottomCardPanel.add(resultBannerPanel, BOTTOM_RESULT);
        mainLayer.add(bottomCardPanel, BorderLayout.SOUTH);

        // LayeredPane für den kurzzeitigen visuellen Sheriff-Effekt ohne Konflikt mit darkIT-GlassPane
        this.sheriffOverlay = new SheriffOverlayPanel();
        JLayeredPane layeredPane = new JLayeredPane() {
            @Override
            public void doLayout() {
                int w = getWidth();
                int h = getHeight();
                for (Component comp : getComponents()) {
                    comp.setBounds(0, 0, w, h);
                }
            }
        };
        layeredPane.add(mainLayer, JLayeredPane.DEFAULT_LAYER);
        layeredPane.add(sheriffOverlay, JLayeredPane.PALETTE_LAYER);
        add(layeredPane, BorderLayout.CENTER);

        bindStatusBarListeners();
    }

    public void startLevel(int level) {
        stopAllTimers();
        this.currentLevel = level;
        this.manuallyPaused = false;
        this.roomButtons.clear();
        this.roomBubbles.clear();
        this.bubbleByMessageId.clear();
        this.openBubbles.clear();
        this.selectedBubble = null;
        this.roomListPanel.removeAll();
        this.chatHistoryContainer.removeAll();

        statusBar.setLevel(level);
        statusBar.getBtnPause().setEnabled(true);
        statusBar.getBtnPause().setText("Pause");
        statusBar.getBtnMute().setText(soundPlayer.isMuted() ? "Ton: Aus" : "Ton: An");
        setActionButtonsEnabled(true);

        centerCardLayout.show(centerCardPanel, CENTER_PLAYING);
        bottomCardLayout.show(bottomCardPanel, BOTTOM_ACTIONS);

        engine.clearEventListeners();
        engine.addEventListener(this);
        engine.startGame(level);

        List<ChatRoom> rooms = engine.getActiveRooms();
        for (int i = 0; i < rooms.size(); i++) {
            ChatRoom room = rooms.get(i);
            roomBubbles.put(room.getRoomId(), new ArrayList<>());

            JButton roomBtn = new JButton(room.getRoomName());
            roomBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
            roomBtn.setFocusPainted(false);
            roomBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            roomBtn.setAlignmentX(LEFT_ALIGNMENT);
            roomBtn.addActionListener(e -> switchRoom(room.getRoomId()));

            roomButtons.put(room.getRoomId(), roomBtn);
            roomListPanel.add(roomBtn);
            roomListPanel.add(Box.createVerticalStrut(6));

            if (i == 0) {
                currentRoomId = room.getRoomId();
            }
        }

        updateRoomButtonBadges();
        switchRoom(currentRoomId);

        engine.updateGameTick();

        messageTimer = new Timer(engine.getRecommendedTimerDelayMs(), e -> {
            engine.updateGameTick();
            if (messageTimer != null) {
                messageTimer.setDelay(engine.getRecommendedTimerDelayMs());
            }
        });
        countdownTimer = new Timer(COUNTDOWN_TICK_MS, e -> engine.advanceTimers(COUNTDOWN_TICK_MS));
        startActiveTimers();
    }

    public void stopAllTimers() {
        stopGameTimers();
        sheriffOverlay.stopEffect();
    }

    public boolean pauseForDialog() {
        if (!engine.isRunning() || engine.isPaused()) {
            return false;
        }
        engine.pauseGame();
        pauseActiveTimers();
        return true;
    }

    public void resumeAfterDialog() {
        if (engine.isRunning() && !manuallyPaused) {
            engine.resumeGame();
            startActiveTimers();
        }
    }

    private void stopGameTimers() {
        if (messageTimer != null) {
            messageTimer.stop();
            messageTimer = null;
        }
        if (countdownTimer != null) {
            countdownTimer.stop();
            countdownTimer = null;
        }
    }

    private void startActiveTimers() {
        if (messageTimer != null) {
            messageTimer.start();
        }
        if (countdownTimer != null) {
            countdownTimer.start();
        }
    }

    private void pauseActiveTimers() {
        if (messageTimer != null) {
            messageTimer.stop();
        }
        if (countdownTimer != null) {
            countdownTimer.stop();
        }
    }

    private JPanel createPauseOverlayPanel() {
        JPanel overlay = new JPanel(new GridBagLayout());
        overlay.setOpaque(true);
        overlay.setBackground(new Color(230, 237, 245));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(31, 78, 121), 2),
                BorderFactory.createEmptyBorder(28, 42, 28, 42)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Spiel pausiert", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(new Color(31, 78, 121));
        gbc.gridy = 0;
        card.add(title, gbc);

        JLabel subtitle = new JLabel("Chat und Timer sind während der Pause ausgeblendet.", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(new Color(85, 95, 105));
        gbc.gridy = 1;
        card.add(subtitle, gbc);

        JButton btnResume = new JButton("Fortsetzen");
        btnResume.setFont(new Font("SansSerif", Font.BOLD, 17));
        btnResume.setBackground(new Color(46, 160, 67));
        btnResume.setForeground(Color.WHITE);
        btnResume.setFocusPainted(false);
        btnResume.setPreferredSize(new Dimension(260, 46));
        btnResume.addActionListener(e -> resumeFromPause());
        gbc.gridy = 2;
        card.add(btnResume, gbc);

        JButton btnRules = new JButton("Regeln");
        btnRules.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnRules.setBackground(new Color(31, 78, 121));
        btnRules.setForeground(Color.WHITE);
        btnRules.setFocusPainted(false);
        btnRules.setPreferredSize(new Dimension(260, 42));
        btnRules.addActionListener(e -> {
            // Nach dem Schließen der Regeln bleibt das Spiel im Pausen-Overlay
            new RulesDialog(this).setVisible(true);
        });
        gbc.gridy = 3;
        card.add(btnRules, gbc);

        JButton btnLevelSelect = new JButton("Zurück zur Levelauswahl");
        btnLevelSelect.setFont(new Font("SansSerif", Font.PLAIN, 15));
        btnLevelSelect.setBackground(new Color(220, 226, 232));
        btnLevelSelect.setForeground(new Color(40, 40, 40));
        btnLevelSelect.setFocusPainted(false);
        btnLevelSelect.setPreferredSize(new Dimension(260, 42));
        btnLevelSelect.addActionListener(e -> {
            stopAllTimers();
            engine.stopGame();
            navigationCallback.onReturnToLevelSelect();
        });
        gbc.gridy = 4;
        card.add(btnLevelSelect, gbc);

        overlay.add(card);
        return overlay;
    }

    private void buildResultBannerPanel() {
        resultBannerPanel.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JPanel leftInfo = new JPanel();
        leftInfo.setOpaque(false);
        leftInfo.setLayout(new BoxLayout(leftInfo, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(LEFT_ALIGNMENT);

        lblResultTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblResultStarsText.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblResultStarsText.setForeground(new Color(175, 110, 12));

        titleRow.add(lblResultTitle);
        titleRow.add(resultStarPanel);
        titleRow.add(lblResultStarsText);

        lblResultDetail.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblResultDetail.setAlignmentX(LEFT_ALIGNMENT);
        lblResultDetail.setBorder(BorderFactory.createEmptyBorder(4, 10, 2, 0));

        lblResultStats.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblResultStats.setForeground(new Color(55, 65, 75));
        lblResultStats.setAlignmentX(LEFT_ALIGNMENT);
        lblResultStats.setBorder(BorderFactory.createEmptyBorder(2, 10, 0, 0));

        leftInfo.add(titleRow);
        leftInfo.add(lblResultDetail);
        leftInfo.add(lblResultStats);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        buttonRow.setOpaque(false);

        btnNextLevel.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnNextLevel.setBackground(new Color(46, 160, 67));
        btnNextLevel.setForeground(Color.WHITE);
        btnNextLevel.setFocusPainted(false);
        btnNextLevel.setPreferredSize(new Dimension(165, 42));
        btnNextLevel.addActionListener(e -> navigationCallback.onStartLevel(Math.min(3, currentLevel + 1)));

        btnReplay.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnReplay.setBackground(new Color(31, 78, 121));
        btnReplay.setForeground(Color.WHITE);
        btnReplay.setFocusPainted(false);
        btnReplay.setPreferredSize(new Dimension(155, 42));
        btnReplay.addActionListener(e -> startLevel(currentLevel));

        btnBackToLevelSelect.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnBackToLevelSelect.setBackground(new Color(220, 226, 232));
        btnBackToLevelSelect.setForeground(new Color(40, 40, 40));
        btnBackToLevelSelect.setFocusPainted(false);
        btnBackToLevelSelect.setPreferredSize(new Dimension(165, 42));
        btnBackToLevelSelect.addActionListener(e -> navigationCallback.onReturnToLevelSelect());

        buttonRow.add(btnNextLevel);
        buttonRow.add(btnReplay);
        buttonRow.add(btnBackToLevelSelect);

        resultBannerPanel.add(leftInfo, BorderLayout.CENTER);
        resultBannerPanel.add(buttonRow, BorderLayout.EAST);
    }

    private JButton createActionButton(Color bgColor, ResponseType responseType) {
        JButton btn = new JButton(responseType.getLabel());
        btn.setFont(new Font("SansSerif", Font.BOLD, 15));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(160, 52));
        btn.addActionListener(e -> handleResponseClick(responseType));
        actionButtons.add(btn);
        return btn;
    }

    private void setActionButtonsEnabled(boolean enabled) {
        for (JButton btn : actionButtons) {
            btn.setEnabled(enabled);
        }
    }

    private void bindStatusBarListeners() {
        statusBar.getBtnSheriff().addActionListener(e -> handleSheriffClick());
        statusBar.getBtnPause().addActionListener(e -> togglePause());

        statusBar.getBtnMute().addActionListener(e -> {
            boolean nextMute = !soundPlayer.isMuted();
            soundPlayer.setMuted(nextMute);
            statusBar.getBtnMute().setText(nextMute ? "Ton: Aus" : "Ton: An");
        });

        statusBar.getBtnBack().addActionListener(e -> {
            stopAllTimers();
            engine.stopGame();
            navigationCallback.onReturnToMenu();
        });
    }

    private void togglePause() {
        if (!engine.isRunning()) {
            return;
        }
        if (manuallyPaused) {
            resumeFromPause();
        } else {
            enterPause();
        }
    }

    private void enterPause() {
        manuallyPaused = true;
        engine.pauseGame();
        pauseActiveTimers();
        setActionButtonsEnabled(false);
        statusBar.getBtnSheriff().setEnabled(false);
        statusBar.getBtnPause().setText("Weiter");
        centerCardLayout.show(centerCardPanel, CENTER_PAUSED);
    }

    private void resumeFromPause() {
        if (!engine.isRunning()) {
            return;
        }
        manuallyPaused = false;
        centerCardLayout.show(centerCardPanel, CENTER_PLAYING);
        setActionButtonsEnabled(true);
        statusBar.setSheriffStatus(engine.isSheriffUnlocked(), engine.isSheriffUsed());
        statusBar.getBtnPause().setText("Pause");
        engine.resumeGame();
        if (engine.isRunning()) {
            startActiveTimers();
        }
    }

    private void handleResponseClick(ResponseType responseType) {
        if (!engine.isRunning() || engine.isPaused()) {
            return;
        }
        MessageBubblePanel target = resolveTargetBubble();
        if (target == null) {
            return;
        }

        ChatMessage message = target.getMessage();
        boolean wasCorrect = engine.isCorrectResponse(message, responseType);

        openBubbles.remove(target);
        if (wasCorrect) {
            target.markResolved(formatSuccessReply(message, responseType), true);
            soundPlayer.play(SoundEffect.CORRECT_REPLY);
        } else {
            target.markResolved("Falsch reagiert (" + responseType.getLabel() + ")", false);
            soundPlayer.play(SoundEffect.ERROR);
        }

        if (selectedBubble == target) {
            selectedBubble = null;
        }
        selectNextOpenBubbleInCurrentRoom();
        updateRoomButtonBadges();

        engine.processUserAction(message.getId(), responseType);
    }

    private String formatSuccessReply(ChatMessage message, ResponseType responseType) {
        String prepared = message.getPreparedReply();
        return switch (responseType) {
            case NETT_ANTWORTEN, AUFHOEREN -> "Du: " + prepared;
            case BLOCKIEREN -> "Blockiert: " + prepared;
            case MELDEN -> "Gemeldet: " + prepared;
        };
    }

    private void handleSheriffClick() {
        if (!engine.isRunning() || engine.isPaused() || !engine.isSheriffUnlocked() || engine.isSheriffUsed()) {
            return;
        }
        soundPlayer.play(SoundEffect.SHERIFF_FANFARE);
        sheriffOverlay.triggerEffect();

        List<MessageBubblePanel> toRemove = new ArrayList<>();
        for (MessageBubblePanel bubble : openBubbles) {
            if (bubble.getMessage().isPhishingOrMobbing()) {
                bubble.markResolved("Vom Internet-Sheriff gestoppt!", true);
                toRemove.add(bubble);
            }
        }
        openBubbles.removeAll(toRemove);
        if (toRemove.contains(selectedBubble)) {
            selectedBubble = null;
            selectNextOpenBubbleInCurrentRoom();
        }

        MessageBubblePanel sheriffMsg = new MessageBubblePanel(
                "Internet-Sheriff",
                "Rettungsanker aktiviert! Alle akuten Gefahren wurden gestoppt und das Barometer stabilisiert."
        );
        List<MessageBubblePanel> currentList = roomBubbles.get(currentRoomId);
        if (currentList != null) {
            currentList.add(sheriffMsg);
            renderCurrentRoomMessages();
        }

        updateRoomButtonBadges();
        engine.triggerSheriff();
    }

    private MessageBubblePanel resolveTargetBubble() {
        if (selectedBubble != null && openBubbles.contains(selectedBubble)) {
            return selectedBubble;
        }
        selectNextOpenBubbleInCurrentRoom();
        return selectedBubble;
    }

    private void selectNextOpenBubbleInCurrentRoom() {
        if (selectedBubble != null) {
            selectedBubble.setActiveSelection(false);
        }
        selectedBubble = null;
        List<MessageBubblePanel> bubbles = roomBubbles.get(currentRoomId);
        if (bubbles != null) {
            for (MessageBubblePanel b : bubbles) {
                if (openBubbles.contains(b)) {
                    selectedBubble = b;
                    selectedBubble.setActiveSelection(true);
                    break;
                }
            }
        }
    }

    private void switchRoom(String roomId) {
        if (roomId == null) {
            return;
        }
        this.currentRoomId = roomId;
        selectNextOpenBubbleInCurrentRoom();
        renderCurrentRoomMessages();
        updateRoomButtonBadges();
    }

    private void renderCurrentRoomMessages() {
        chatHistoryContainer.removeAll();
        List<MessageBubblePanel> bubbles = roomBubbles.get(currentRoomId);
        if (bubbles != null) {
            for (MessageBubblePanel bubble : bubbles) {
                chatHistoryContainer.add(bubble);
                chatHistoryContainer.add(Box.createVerticalStrut(10));
            }
        }
        chatHistoryContainer.revalidate();
        chatHistoryContainer.repaint();

        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = chatScrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    private void updateRoomButtonBadges() {
        for (ChatRoom room : engine.getActiveRooms()) {
            JButton btn = roomButtons.get(room.getRoomId());
            if (btn == null) {
                continue;
            }
            long openCount = roomBubbles.getOrDefault(room.getRoomId(), List.of())
                    .stream()
                    .filter(openBubbles::contains)
                    .count();

            String suffix = openCount > 0 ? " (" + openCount + ")" : "";
            btn.setText(room.getRoomName() + suffix);

            if (room.getRoomId().equals(currentRoomId)) {
                btn.setBackground(new Color(31, 78, 121));
                btn.setForeground(Color.WHITE);
            } else if (openCount > 0) {
                btn.setBackground(new Color(255, 242, 204));
                btn.setForeground(new Color(183, 65, 14));
            } else {
                btn.setBackground(Color.WHITE);
                btn.setForeground(new Color(40, 40, 40));
            }
        }
    }

    private void showInlineLevelResult(LevelResult result) {
        stopGameTimers();
        manuallyPaused = false;
        centerCardLayout.show(centerCardPanel, CENTER_PLAYING);

        setActionButtonsEnabled(false);
        statusBar.getBtnPause().setEnabled(false);
        statusBar.getBtnPause().setText("Pause");
        statusBar.getBtnSheriff().setEnabled(false);

        String statsLine = "Punkte: " + result.getScore()
                + "  ·  Korrekt: " + result.getCorrectMessages() + "/" + result.getTotalMessages()
                + " (" + result.getAccuracyPercent() + " %)"
                + "  ·  Chat-Sicherheit: " + result.getBarometerValue() + " %";

        if (result.isPassed()) {
            resultBannerPanel.setBackground(new Color(232, 245, 233));
            resultBannerPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(3, 0, 0, 0, new Color(46, 160, 67)),
                    BorderFactory.createEmptyBorder(14, 20, 14, 20)
            ));
            lblResultTitle.setText("Level " + result.getLevel() + " geschafft!");
            lblResultTitle.setForeground(new Color(38, 118, 46));
            resultStarPanel.setStars(result.getStars());
            resultStarPanel.setVisible(true);
            lblResultStarsText.setText(result.getStars() + " / 3 Sterne");
            lblResultStarsText.setVisible(true);

            lblResultDetail.setForeground(new Color(38, 118, 46));
            lblResultDetail.setText(result.isNewHighscore()
                    ? "Neuer Level-Rekord gespeichert!"
                    : "Starke Moderation – du kannst den Verlauf oben noch in Ruhe ansehen.");
            btnNextLevel.setVisible(result.getLevel() < 3);
            soundPlayer.play(SoundEffect.LEVEL_VICTORY);
        } else {
            resultBannerPanel.setBackground(new Color(253, 236, 234));
            resultBannerPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(3, 0, 0, 0, new Color(211, 47, 47)),
                    BorderFactory.createEmptyBorder(14, 20, 14, 20)
            ));
            lblResultTitle.setText("Level " + result.getLevel() + " nicht bestanden");
            lblResultTitle.setForeground(new Color(183, 28, 28));
            resultStarPanel.setStars(0);
            resultStarPanel.setVisible(false);
            lblResultStarsText.setVisible(false);

            lblResultDetail.setForeground(new Color(165, 32, 32));
            lblResultDetail.setText(result.getFailureReason());
            btnNextLevel.setVisible(false);
            soundPlayer.play(SoundEffect.LEVEL_FAILED);
        }

        lblResultStats.setText(statsLine);
        bottomCardLayout.show(bottomCardPanel, BOTTOM_RESULT);
        bottomCardPanel.revalidate();
        bottomCardPanel.repaint();
    }

    @Override
    public void onMessageReceived(ChatMessage message) {
        MessageBubblePanel bubble = new MessageBubblePanel(message);
        bubble.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (openBubbles.contains(bubble)) {
                    if (selectedBubble != null) {
                        selectedBubble.setActiveSelection(false);
                    }
                    selectedBubble = bubble;
                    selectedBubble.setActiveSelection(true);
                }
            }
        });

        bubbleByMessageId.put(message.getId(), bubble);
        openBubbles.add(bubble);
        roomBubbles.computeIfAbsent(message.getRoomId(), k -> new ArrayList<>()).add(bubble);

        soundPlayer.play(SoundEffect.MESSAGE_INCOMING);

        if (message.getRoomId().equals(currentRoomId)) {
            if (selectedBubble == null) {
                selectedBubble = bubble;
                selectedBubble.setActiveSelection(true);
            }
            renderCurrentRoomMessages();
        }
        updateRoomButtonBadges();
    }

    @Override
    public void onMessageTimerUpdated(String messageId, int remainingMs, int totalMs) {
        MessageBubblePanel bubble = bubbleByMessageId.get(messageId);
        if (bubble != null && openBubbles.contains(bubble)) {
            bubble.updateRemainingTime(remainingMs, totalMs);
        }
    }

    @Override
    public void onMessageExpired(ChatMessage message) {
        MessageBubblePanel bubble = bubbleByMessageId.get(message.getId());
        if (bubble != null) {
            openBubbles.remove(bubble);
            bubble.markExpired();
            soundPlayer.play(SoundEffect.ERROR);

            if (selectedBubble == bubble) {
                selectedBubble = null;
            }
            selectNextOpenBubbleInCurrentRoom();
            updateRoomButtonBadges();
        }
    }

    @Override
    public void onScoreUpdated(int score, int barometerValue) {
        statusBar.updateStats(score, barometerValue);
    }

    @Override
    public void onFeedbackTriggered(String explanation) {
        pauseActiveTimers();
        new FeedbackDialog(this, explanation).setVisible(true);

        if (engine.isRunning() && !manuallyPaused) {
            engine.resumeGame();
            if (engine.isRunning()) {
                startActiveTimers();
            }
        }
    }

    @Override
    public void onSheriffStatusChanged(boolean unlocked, boolean used) {
        if (!manuallyPaused && engine.isRunning()) {
            statusBar.setSheriffStatus(unlocked, used);
        }
    }

    @Override
    public void onLevelCompleted(LevelResult result) {
        showInlineLevelResult(result);
    }

    @Override
    public void onGameOver(int finalScore) {
        // Ergebnis-Banner wird zentral über onLevelCompleted angezeigt
    }

    @Override
    public void onVictory(int finalScore, boolean isNewHighscore) {
        // Ergebnis-Banner wird zentral über onLevelCompleted angezeigt
    }
}
