package chat_guard.gui;

import chat_guard.logic.ChatGameEngine;
import chat_guard.logic.ChatGameEventListener;
import chat_guard.logic.ChatMessage;
import chat_guard.logic.ChatRoom;
import chat_guard.logic.ResponseType;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Spielfeld mit Chat-Kanälen, Nachrichtenverlauf, Countdown-Timer und vier Maus-Buttons.
 */
public class ChatGamePanel extends JPanel implements ChatGameEventListener {

    private static final int COUNTDOWN_TICK_MS = 100;

    private final ChatGameEngine engine;
    private final SoundPlayer soundPlayer;
    private final GameNavigationCallback navigationCallback;

    private final StatusBarPanel statusBar;
    private final JPanel roomListPanel;
    private final JPanel chatHistoryContainer;
    private final JScrollPane chatScrollPane;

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
        void onShowGameOver(int finalScore);
        void onShowVictory(int level, int finalScore, int barometer, boolean isNewHighscore);
    }

    public ChatGamePanel(ChatGameEngine engine,
                         SoundPlayer soundPlayer,
                         GameNavigationCallback navigationCallback) {
        this.engine = engine;
        this.soundPlayer = soundPlayer;
        this.navigationCallback = navigationCallback;

        setLayout(new BorderLayout(0, 0));
        setBackground(Color.WHITE);

        this.statusBar = new StatusBarPanel();
        add(statusBar, BorderLayout.NORTH);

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
        add(westWrapper, BorderLayout.WEST);

        this.chatHistoryContainer = new JPanel();
        this.chatHistoryContainer.setLayout(new BoxLayout(chatHistoryContainer, BoxLayout.Y_AXIS));
        this.chatHistoryContainer.setBackground(Color.WHITE);
        this.chatHistoryContainer.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        this.chatScrollPane = new JScrollPane(chatHistoryContainer);
        this.chatScrollPane.setBorder(null);
        this.chatScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(chatScrollPane, BorderLayout.CENTER);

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

        add(actionPanel, BorderLayout.SOUTH);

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
        statusBar.getBtnPause().setText("Pause");
        statusBar.getBtnMute().setText(soundPlayer.isMuted() ? "Ton: Aus" : "Ton: An");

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

        // Erste Nachricht direkt ausspielen, danach per Timer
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
        if (messageTimer != null) {
            messageTimer.stop();
            messageTimer = null;
        }
        if (countdownTimer != null) {
            countdownTimer.stop();
            countdownTimer = null;
        }
    }

    /**
     * Pausiert Spiel und Timer für einen geöffneten Dialog, falls die Runde aktiv läuft.
     *
     * @return {@code true}, wenn dieser Aufruf die Pause ausgelöst hat
     */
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

    private JButton createActionButton(Color bgColor, ResponseType responseType) {
        JButton btn = new JButton(responseType.getLabel());
        btn.setFont(new Font("SansSerif", Font.BOLD, 15));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(160, 52));
        btn.addActionListener(e -> handleResponseClick(responseType));
        return btn;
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
        if (engine.isPaused()) {
            manuallyPaused = false;
            engine.resumeGame();
            startActiveTimers();
            statusBar.getBtnPause().setText("Pause");
        } else {
            manuallyPaused = true;
            engine.pauseGame();
            pauseActiveTimers();
            statusBar.getBtnPause().setText("Weiter");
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
            soundPlayer.playSound("success.wav");
        } else {
            target.markResolved("Falsch reagiert (" + responseType.getLabel() + ")", false);
            soundPlayer.playSound("warning.wav");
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
        if (prepared == null || prepared.isBlank()) {
            return "Sicher moderiert (" + responseType.getLabel() + ")";
        }
        if (responseType == ResponseType.NETT_ANTWORTEN || responseType == ResponseType.AUFHOEREN) {
            return "Du: " + prepared;
        }
        return responseType.getLabel() + ": " + prepared;
    }

    private void handleSheriffClick() {
        if (!engine.isRunning() || engine.isPaused() || !engine.isSheriffUnlocked() || engine.isSheriffUsed()) {
            return;
        }
        soundPlayer.playSound("sheriff_fanfare.wav");

        List<MessageBubblePanel> toRemove = new ArrayList<>();
        for (MessageBubblePanel bubble : openBubbles) {
            if (bubble.getMessage().isPhishingOrMobbing()) {
                bubble.markResolved("Vom Internet-Sheriff gesperrt!", true);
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
            soundPlayer.playSound("warning.wav");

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
            startActiveTimers();
        }
    }

    @Override
    public void onSheriffStatusChanged(boolean unlocked, boolean used) {
        statusBar.setSheriffStatus(unlocked, used);
    }

    @Override
    public void onGameOver(int finalScore) {
        stopAllTimers();
        soundPlayer.playSound("game_over.wav");
        navigationCallback.onShowGameOver(finalScore);
    }

    @Override
    public void onVictory(int finalScore, boolean isNewHighscore) {
        stopAllTimers();
        soundPlayer.playSound("victory.wav");
        navigationCallback.onShowVictory(currentLevel, finalScore, engine.getBarometerValue(), isNewHighscore);
    }
}
