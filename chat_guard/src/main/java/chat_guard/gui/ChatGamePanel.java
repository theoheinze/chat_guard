package chat_guard.gui;

import chat_guard.gui.SoundPlayer.SoundEffect;
import chat_guard.logic.ChatGameEngine;
import chat_guard.logic.ChatGameEventListener;
import chat_guard.logic.ChatMessage;
import chat_guard.logic.ChatRoom;
import chat_guard.logic.EvaluationResult;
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
import java.util.function.IntConsumer;

public class ChatGamePanel extends JPanel implements ChatGameEventListener {

    private static final int COUNTDOWN_TICK_MS = 100;

    private static final String CENTER_PLAYING = "PLAYING";
    private static final String CENTER_PAUSED = "PAUSED";
    private static final String BOTTOM_ACTIONS = "ACTIONS";
    private static final String BOTTOM_RESULT = "RESULT";

    private final ChatGameEngine engine;
    private final SoundPlayer soundPlayer;
    private final Runnable onReturnToMenu;
    private final Runnable onReturnToLevelSelect;
    private final IntConsumer onStartLevel;

    private final StatusBarPanel statusBar = new StatusBarPanel();
    private final CardLayout centerCardLayout = new CardLayout();
    private final JPanel centerCardPanel = new JPanel(centerCardLayout);
    private final CardLayout bottomCardLayout = new CardLayout();
    private final JPanel bottomCardPanel = new JPanel(bottomCardLayout);

    private final JPanel roomListPanel = new JPanel();
    private final JPanel chatHistoryContainer = new JPanel();
    private final JScrollPane chatScrollPane;
    private final List<JButton> actionButtons = new ArrayList<>();
    private final SheriffOverlayPanel sheriffOverlay = new SheriffOverlayPanel();

    private final JPanel resultBannerPanel = new JPanel(new BorderLayout(16, 8));
    private final JLabel lblResultTitle = new JLabel("", SwingConstants.LEFT);
    private final StarRatingPanel resultStarPanel = new StarRatingPanel(22);
    private final JLabel lblResultStarsText = new JLabel("");
    private final JLabel lblResultDetail = new JLabel("");
    private final JLabel lblResultStats = new JLabel("");
    private final JButton btnNextLevel = new JButton("Nächstes Level");
    private final JButton btnReplay = new JButton("Nochmal spielen");
    private final JButton btnBackToLevelSelect = new JButton("Zur Levelauswahl");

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

    public ChatGamePanel(ChatGameEngine engine,
                         SoundPlayer soundPlayer,
                         Runnable onReturnToMenu,
                         Runnable onReturnToLevelSelect,
                         IntConsumer onStartLevel) {
        this.engine = engine;
        this.soundPlayer = soundPlayer;
        this.onReturnToMenu = onReturnToMenu;
        this.onReturnToLevelSelect = onReturnToLevelSelect;
        this.onStartLevel = onStartLevel;

        setLayout(new BorderLayout());
        setBackground(UiTheme.SURFACE_WHITE);

        JPanel mainLayer = new JPanel(new BorderLayout());
        mainLayer.setBackground(UiTheme.SURFACE_WHITE);
        mainLayer.add(statusBar, BorderLayout.NORTH);

        JPanel gameContentPanel = new JPanel(new BorderLayout());
        gameContentPanel.setBackground(UiTheme.SURFACE_WHITE);

        JPanel westWrapper = new JPanel(new BorderLayout());
        westWrapper.setPreferredSize(new Dimension(225, 0));
        westWrapper.setBackground(UiTheme.BACKGROUND_LIGHT);
        westWrapper.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UiTheme.BORDER_NEUTRAL));

        JLabel lblRoomsHeader = new JLabel("  Chat-Kanäle");
        lblRoomsHeader.setFont(UiTheme.fontBold(15f));
        lblRoomsHeader.setForeground(UiTheme.PRIMARY_BLUE);
        lblRoomsHeader.setPreferredSize(new Dimension(225, 42));

        roomListPanel.setLayout(new BoxLayout(roomListPanel, BoxLayout.Y_AXIS));
        roomListPanel.setOpaque(false);
        roomListPanel.setBorder(BorderFactory.createEmptyBorder(6, 8, 8, 8));

        westWrapper.add(lblRoomsHeader, BorderLayout.NORTH);
        westWrapper.add(roomListPanel, BorderLayout.CENTER);
        gameContentPanel.add(westWrapper, BorderLayout.WEST);

        chatHistoryContainer.setLayout(new BoxLayout(chatHistoryContainer, BoxLayout.Y_AXIS));
        chatHistoryContainer.setBackground(UiTheme.SURFACE_WHITE);
        chatHistoryContainer.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        chatScrollPane = new JScrollPane(chatHistoryContainer);
        chatScrollPane.setBorder(null);
        chatScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        gameContentPanel.add(chatScrollPane, BorderLayout.CENTER);

        centerCardPanel.add(gameContentPanel, CENTER_PLAYING);
        centerCardPanel.add(createPauseOverlayPanel(), CENTER_PAUSED);
        mainLayer.add(centerCardPanel, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new GridLayout(1, 4, 12, 0));
        actionPanel.setBackground(UiTheme.BACKGROUND_LIGHT);
        actionPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER_NEUTRAL),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        actionPanel.add(createActionButton(UiTheme.SUCCESS_GREEN, ResponseType.NETT_ANTWORTEN));
        actionPanel.add(createActionButton(UiTheme.WARNING_ORANGE, ResponseType.AUFHOEREN));
        actionPanel.add(createActionButton(UiTheme.DANGER_RED, ResponseType.BLOCKIEREN));
        actionPanel.add(createActionButton(UiTheme.PRIMARY_BLUE, ResponseType.MELDEN));

        buildResultBannerPanel();
        bottomCardPanel.add(actionPanel, BOTTOM_ACTIONS);
        bottomCardPanel.add(resultBannerPanel, BOTTOM_RESULT);
        mainLayer.add(bottomCardPanel, BorderLayout.SOUTH);

        // LayeredPane statt GlassPane, damit das Overlay sauber in darkIT eingebettet bleibt
        JLayeredPane layeredPane = new JLayeredPane() {
            @Override
            public void doLayout() {
                for (Component comp : getComponents()) {
                    comp.setBounds(0, 0, getWidth(), getHeight());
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
        currentLevel = level;
        manuallyPaused = false;
        roomButtons.clear();
        roomBubbles.clear();
        bubbleByMessageId.clear();
        openBubbles.clear();
        selectedBubble = null;
        roomListPanel.removeAll();
        chatHistoryContainer.removeAll();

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
            roomBtn.setFont(UiTheme.fontBold(14f));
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
        overlay.setBackground(UiTheme.BACKGROUND_LIGHT);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UiTheme.SURFACE_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.PRIMARY_BLUE, 2),
                BorderFactory.createEmptyBorder(28, 42, 28, 42)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Spiel pausiert", SwingConstants.CENTER);
        title.setFont(UiTheme.fontBold(26f));
        title.setForeground(UiTheme.PRIMARY_BLUE);
        gbc.gridy = 0;
        card.add(title, gbc);

        JLabel subtitle = new JLabel("Chat und Timer sind während der Pause ausgeblendet.", SwingConstants.CENTER);
        subtitle.setFont(UiTheme.fontRegular(14f));
        subtitle.setForeground(UiTheme.TEXT_MUTED);
        gbc.gridy = 1;
        card.add(subtitle, gbc);

        JButton btnResume = styleButton(new JButton("Fortsetzen"), UiTheme.fontBold(16f),
                UiTheme.SUCCESS_GREEN, UiTheme.SURFACE_WHITE, 280, 46);
        btnResume.addActionListener(e -> resumeFromPause());
        gbc.gridy = 2;
        card.add(btnResume, gbc);

        JButton btnRules = styleButton(new JButton("Regeln"), UiTheme.fontBold(15f),
                UiTheme.PRIMARY_BLUE, UiTheme.SURFACE_WHITE, 280, 42);
        btnRules.addActionListener(e -> new RulesDialog(this).setVisible(true));
        gbc.gridy = 3;
        card.add(btnRules, gbc);

        JButton btnLevelSelect = styleButton(new JButton("Zurück zur Levelauswahl"), UiTheme.fontRegular(15f),
                UiTheme.NEUTRAL_SURFACE, UiTheme.TEXT_DARK, 280, 42);
        btnLevelSelect.addActionListener(e -> {
            stopAllTimers();
            engine.stopGame();
            onReturnToLevelSelect.run();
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

        lblResultTitle.setFont(UiTheme.fontBold(20f));
        lblResultStarsText.setFont(UiTheme.fontBold(15f));
        lblResultStarsText.setForeground(UiTheme.WARNING_ORANGE);

        titleRow.add(lblResultTitle);
        titleRow.add(resultStarPanel);
        titleRow.add(lblResultStarsText);

        lblResultDetail.setFont(UiTheme.fontBold(14f));
        lblResultDetail.setAlignmentX(LEFT_ALIGNMENT);
        lblResultDetail.setBorder(BorderFactory.createEmptyBorder(4, 10, 2, 0));

        lblResultStats.setFont(UiTheme.fontRegular(13f));
        lblResultStats.setForeground(UiTheme.TEXT_MUTED);
        lblResultStats.setAlignmentX(LEFT_ALIGNMENT);
        lblResultStats.setBorder(BorderFactory.createEmptyBorder(2, 10, 0, 0));

        leftInfo.add(titleRow);
        leftInfo.add(lblResultDetail);
        leftInfo.add(lblResultStats);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttonRow.setOpaque(false);

        styleButton(btnNextLevel, UiTheme.fontBold(14f), UiTheme.SUCCESS_GREEN, UiTheme.SURFACE_WHITE, 160, 42);
        btnNextLevel.addActionListener(e -> onStartLevel.accept(Math.min(3, currentLevel + 1)));

        styleButton(btnReplay, UiTheme.fontBold(14f), UiTheme.PRIMARY_BLUE, UiTheme.SURFACE_WHITE, 160, 42);
        btnReplay.addActionListener(e -> startLevel(currentLevel));

        styleButton(btnBackToLevelSelect, UiTheme.fontBold(14f), UiTheme.NEUTRAL_SURFACE, UiTheme.TEXT_DARK, 170, 42);
        btnBackToLevelSelect.addActionListener(e -> onReturnToLevelSelect.run());

        buttonRow.add(btnNextLevel);
        buttonRow.add(btnReplay);
        buttonRow.add(btnBackToLevelSelect);

        resultBannerPanel.add(leftInfo, BorderLayout.CENTER);
        resultBannerPanel.add(buttonRow, BorderLayout.EAST);
    }

    private JButton createActionButton(Color bgColor, ResponseType responseType) {
        JButton btn = styleButton(new JButton(responseType.getLabel()), UiTheme.fontBold(15f),
                bgColor, UiTheme.SURFACE_WHITE, 160, 52);
        btn.addActionListener(e -> handleResponseClick(responseType));
        actionButtons.add(btn);
        return btn;
    }

    private static JButton styleButton(JButton btn, Font font, Color bg, Color fg, int width, int height) {
        btn.setFont(font);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(width, height));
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
            onReturnToMenu.run();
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
        statusBar.setSheriffStatus(engine.isSheriffUnlocked());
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
        EvaluationResult evalResult = engine.evaluateResponse(message, responseType);

        openBubbles.remove(target);
        if (evalResult.isCorrect()) {
            target.markResolved(ChatGameEngine.formatSuccessReply(message, responseType, evalResult), true);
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

    private void handleSheriffClick() {
        if (!engine.isRunning() || engine.isPaused() || !engine.isSheriffUnlocked()) {
            return;
        }
        soundPlayer.play(SoundEffect.SHERIFF_FANFARE);
        sheriffOverlay.triggerEffect();

        engine.triggerSheriff();

        MessageBubblePanel sheriffMsg = new MessageBubblePanel(
                "Internet-Sheriff",
                "Rettungsanker aktiviert! Alle offenen Nachrichten wurden sicher moderiert und die Chat-Sicherheit auf 50 % zurückgesetzt."
        );
        List<MessageBubblePanel> currentList = roomBubbles.get(currentRoomId);
        if (currentList != null) {
            currentList.add(sheriffMsg);
        }
        selectNextOpenBubbleInCurrentRoom();
        renderCurrentRoomMessages();
        updateRoomButtonBadges();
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
        currentRoomId = roomId;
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

            btn.setText(room.getRoomName() + (openCount > 0 ? " (" + openCount + ")" : ""));

            if (room.getRoomId().equals(currentRoomId)) {
                btn.setBackground(UiTheme.PRIMARY_BLUE);
                btn.setForeground(UiTheme.SURFACE_WHITE);
            } else if (openCount > 0) {
                btn.setBackground(UiTheme.TINT_ORANGE);
                btn.setForeground(UiTheme.WARNING_ORANGE);
            } else {
                btn.setBackground(UiTheme.SURFACE_WHITE);
                btn.setForeground(UiTheme.TEXT_DARK);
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
                + "  ·  Max. Chat-Sicherheit: " + result.getMaxBarometerValue() + " %";

        if (result.isPassed()) {
            resultBannerPanel.setBackground(UiTheme.TINT_GREEN);
            resultBannerPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(3, 0, 0, 0, UiTheme.SUCCESS_GREEN),
                    BorderFactory.createEmptyBorder(14, 20, 14, 20)
            ));
            lblResultTitle.setText("Level " + result.getLevel() + " geschafft!");
            lblResultTitle.setForeground(UiTheme.SUCCESS_GREEN);
            resultStarPanel.setStars(result.getStars());
            resultStarPanel.setVisible(true);
            lblResultStarsText.setText(result.getStars() + " / 3 Sterne");
            lblResultStarsText.setVisible(true);
            lblResultDetail.setForeground(UiTheme.SUCCESS_GREEN);
            lblResultDetail.setText(result.isNewHighscore()
                    ? "Neuer Level-Rekord gespeichert!"
                    : "Starke Moderation – du kannst den Verlauf oben noch in Ruhe ansehen.");
            btnNextLevel.setVisible(result.getLevel() < 3);
            soundPlayer.play(SoundEffect.LEVEL_VICTORY);
        } else {
            resultBannerPanel.setBackground(UiTheme.TINT_RED);
            resultBannerPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(3, 0, 0, 0, UiTheme.DANGER_RED),
                    BorderFactory.createEmptyBorder(14, 20, 14, 20)
            ));
            lblResultTitle.setText("Level " + result.getLevel() + " nicht bestanden");
            lblResultTitle.setForeground(UiTheme.DANGER_RED);
            resultStarPanel.setStars(0);
            resultStarPanel.setVisible(false);
            lblResultStarsText.setVisible(false);
            lblResultDetail.setForeground(UiTheme.DANGER_RED);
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
    public void onMessageResolvedBySheriff(ChatMessage message) {
        MessageBubblePanel bubble = bubbleByMessageId.get(message.getId());
        if (bubble != null) {
            openBubbles.remove(bubble);
            bubble.markResolved(ChatGameEngine.formatSuccessReply(message, message.getCorrectResponse(), null), true);

            if (selectedBubble == bubble) {
                selectedBubble = null;
            }
            updateRoomButtonBadges();
        }
    }

    @Override
    public void onScoreUpdated(int score, int barometerValue) {
        statusBar.updateStats(score, barometerValue);
    }

    @Override
    public void onFeedbackTriggered(String explanation, String correctAnswerLabel) {
        pauseActiveTimers();
        new FeedbackDialog(this, explanation, correctAnswerLabel).setVisible(true);

        if (engine.isRunning() && !manuallyPaused) {
            engine.resumeGame();
            if (engine.isRunning()) {
                startActiveTimers();
            }
        }
    }

    @Override
    public void onSheriffStatusChanged(boolean unlocked) {
        if (!manuallyPaused && engine.isRunning()) {
            statusBar.setSheriffStatus(unlocked);
        }
    }

    @Override
    public void onLevelCompleted(LevelResult result) {
        showInlineLevelResult(result);
    }
}
