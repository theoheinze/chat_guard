package chat_guard.gui;

import chat_guard.logic.ChatGameEngine;
import chat_guard.logic.ChatGameEventListener;
import chat_guard.logic.ChatMessage;
import chat_guard.logic.ChatRoom;
import chat_guard.logic.ResponseType;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Hauptspielfeld von Chat-Guard (Messenger-Oberflaeche).
 * Implementiert {@link ChatGameEventListener}, um Ereignisse aus der
 * {@link ChatGameEngine} sauber in Java Swing darzustellen.
 */
public class ChatGamePanel extends JPanel implements ChatGameEventListener {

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
    private int currentLevel;

    /**
     * Callback-Schnittstelle zur Navigation zwischen den Hauptscreens.
     */
    public interface GameNavigationCallback {
        void onReturnToMenu();
        void onShowGameOver(int finalScore);
        void onShowVictory(int level, int finalScore, int barometer, boolean isNewHighscore);
    }

    /**
     * Erstellt das Spielfeld mit Statusleiste, Raumauswahl, Chatverlauf und 4 Moderations-Buttons.
     *
     * @param engine             Zentrale Spiellogik-Engine
     * @param soundPlayer        Audio-Player fuer Soundeffekte
     * @param navigationCallback Callback fuer Bildschirmwechsel
     */
    public ChatGamePanel(ChatGameEngine engine,
                         SoundPlayer soundPlayer,
                         GameNavigationCallback navigationCallback) {
        this.engine = engine;
        this.soundPlayer = soundPlayer;
        this.navigationCallback = navigationCallback;

        setLayout(new BorderLayout(0, 0));
        setBackground(Color.WHITE);

        // 1. Obere Statusleiste
        this.statusBar = new StatusBarPanel();
        add(statusBar, BorderLayout.NORTH);

        // 2. Linke Seitenleiste fuer Chat-Raeume (FA9: Mehrkanal-Moderation)
        JPanel westWrapper = new JPanel(new BorderLayout());
        westWrapper.setPreferredSize(new Dimension(210, 0));
        westWrapper.setBackground(new Color(240, 244, 248));
        westWrapper.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(210, 215, 222)));

        JLabel lblRoomsHeader = new JLabel("  Chat-Kanaele");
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

        // 3. Mittlerer Chatverlauf
        this.chatHistoryContainer = new JPanel();
        this.chatHistoryContainer.setLayout(new BoxLayout(chatHistoryContainer, BoxLayout.Y_AXIS));
        this.chatHistoryContainer.setBackground(Color.WHITE);
        this.chatHistoryContainer.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        this.chatScrollPane = new JScrollPane(chatHistoryContainer);
        this.chatScrollPane.setBorder(null);
        this.chatScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(chatScrollPane, BorderLayout.CENTER);

        // 4. Untere 4 Moderations-Buttons
        JPanel actionPanel = new JPanel(new GridLayout(1, 4, 12, 0));
        actionPanel.setBackground(new Color(245, 247, 250));
        actionPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(210, 215, 222)),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        actionPanel.add(createActionButton("[1] Nett antworten", new Color(46, 160, 67), ResponseType.NETT_ANTWORTEN));
        actionPanel.add(createActionButton("[2] Aufhoeren!", new Color(230, 126, 34), ResponseType.AUFHOEREN));
        actionPanel.add(createActionButton("[3] Blockieren", new Color(192, 57, 43), ResponseType.BLOCKIEREN));
        actionPanel.add(createActionButton("[4] Melden", new Color(31, 78, 121), ResponseType.MELDEN));

        add(actionPanel, BorderLayout.SOUTH);

        bindStatusBarListeners();
        setupKeyBindings();
    }

    /**
     * Startet eine neue Runde fuer die gewaehlte Spielstufe und setzt die Oberflaeche zurueck.
     *
     * @param level Spielstufe (1 bis 3)
     */
    public void startLevel(int level) {
        stopAllTimers();
        this.currentLevel = level;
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

        // Sofort die erste Nachricht ausspielen, danach per Timer
        engine.updateGameTick();

        messageTimer = new Timer(engine.getRecommendedTimerDelayMs(), e -> {
            engine.updateGameTick();
            if (messageTimer != null) {
                messageTimer.setDelay(engine.getRecommendedTimerDelayMs());
            }
        });
        messageTimer.start();
    }

    /**
     * Stoppt alle laufenden Swing-Timer (wichtig gegen Speicherlecks beim Verlassen).
     */
    public void stopAllTimers() {
        if (messageTimer != null) {
            messageTimer.stop();
            messageTimer = null;
        }
    }

    private JButton createActionButton(String text, Color bgColor, ResponseType responseType) {
        JButton btn = new JButton(text);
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

    private void setupKeyBindings() {
        bindKey("1", "action1", () -> handleResponseClick(ResponseType.NETT_ANTWORTEN));
        bindKey("2", "action2", () -> handleResponseClick(ResponseType.AUFHOEREN));
        bindKey("3", "action3", () -> handleResponseClick(ResponseType.BLOCKIEREN));
        bindKey("4", "action4", () -> handleResponseClick(ResponseType.MELDEN));
        bindKey("S", "sheriff", this::handleSheriffClick);
        bindKey("P", "pause", this::togglePause);
    }

    private void bindKey(String key, String actionName, Runnable action) {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), actionName);
        getActionMap().put(actionName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    private void togglePause() {
        if (!engine.isRunning()) {
            return;
        }
        if (engine.isPaused()) {
            engine.resumeGame();
            if (messageTimer != null) {
                messageTimer.start();
            }
            statusBar.getBtnPause().setText("Pause");
        } else {
            engine.pauseGame();
            if (messageTimer != null) {
                messageTimer.stop();
            }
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

        String msgId = target.getMessage().getId();
        boolean wasCorrect = target.getMessage().getCorrectResponse() == responseType
                || (target.getMessage().isPhishingOrMobbing()
                && (responseType == ResponseType.MELDEN || responseType == ResponseType.BLOCKIEREN));

        openBubbles.remove(target);
        if (wasCorrect) {
            target.markResolved("Sicher moderiert (" + responseType.getLabel() + ")", true);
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

        engine.processUserAction(msgId, responseType);
    }

    private void handleSheriffClick() {
        if (!engine.isRunning() || !engine.isSheriffUnlocked() || engine.isSheriffUsed()) {
            return;
        }
        soundPlayer.playSound("sheriff_fanfare.wav");

        // Offene Bedrohungen optisch als vom Sheriff bereinigt markieren
        List<MessageBubblePanel> toRemove = new ArrayList<>();
        for (MessageBubblePanel bubble : openBubbles) {
            if (bubble.getMessage().isPhishingOrMobbing()) {
                bubble.markResolved("Vom Internet-Sheriff gesperrt!", true);
                toRemove.add(bubble);
            }
        }
        openBubbles.removeAll(toRemove);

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

    // -------------------------------------------------------------------------
    // Implementierung des ChatGameEventListener (Observer-Pattern)
    // -------------------------------------------------------------------------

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
    public void onScoreUpdated(int score, int barometerValue) {
        statusBar.updateStats(score, barometerValue);
    }

    @Override
    public void onFeedbackTriggered(String explanation) {
        if (messageTimer != null) {
            messageTimer.stop();
        }
        FeedbackDialog dialog = new FeedbackDialog(this, explanation);
        dialog.setVisible(true);

        engine.resumeGame();
        if (engine.isRunning() && messageTimer != null) {
            messageTimer.start();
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
