package chat_guard.logic;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Zentrale Spiellogik von Chat-Guard (ohne Swing-Abhängigkeiten).
 */
public class ChatGameEngine {

    private static final int INITIAL_BAROMETER = 50;
    private static final int SHERIFF_BOOST = 40;
    private static final int TIMEOUT_PENALTY = 15;

    private int score;
    private int barometerValue;
    private int level;
    private boolean running;
    private boolean paused;
    private boolean sheriffUnlocked;
    private boolean sheriffUsed;

    private List<ChatRoom> activeRooms;
    private int currentRoomPointer;
    private final Map<String, ChatMessage> pendingMessages;
    private final Map<String, Integer> remainingTimeMs;
    private final Map<String, Integer> totalTimeMs;
    private final List<ChatGameEventListener> listeners;

    private final SecurityEvaluator evaluator;
    private final HighscoreManager highscoreManager;
    private final ScenarioLoader scenarioLoader;

    public ChatGameEngine() {
        this(new SecurityEvaluator(), new HighscoreManager(), new ScenarioLoader());
    }

    public ChatGameEngine(SecurityEvaluator evaluator,
                          HighscoreManager highscoreManager,
                          ScenarioLoader scenarioLoader) {
        this.evaluator = evaluator;
        this.highscoreManager = highscoreManager;
        this.scenarioLoader = scenarioLoader;
        this.activeRooms = new ArrayList<>();
        this.pendingMessages = new LinkedHashMap<>();
        this.remainingTimeMs = new LinkedHashMap<>();
        this.totalTimeMs = new LinkedHashMap<>();
        this.listeners = new ArrayList<>();
    }

    public void addEventListener(ChatGameEventListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void clearEventListeners() {
        listeners.clear();
    }

    public void startGame(int level) {
        this.level = Math.max(1, Math.min(3, level));
        this.score = 0;
        this.barometerValue = INITIAL_BAROMETER;
        this.running = true;
        this.paused = false;
        this.sheriffUnlocked = false;
        this.sheriffUsed = false;
        this.currentRoomPointer = 0;
        this.pendingMessages.clear();
        this.remainingTimeMs.clear();
        this.totalTimeMs.clear();

        this.activeRooms = scenarioLoader.loadScenariosForLevel(this.level);

        notifyScoreUpdated();
        notifySheriffStatusChanged();
    }

    public void updateGameTick() {
        if (!running || paused) {
            return;
        }

        ChatMessage nextMsg = fetchNextMessageRoundRobin();
        if (nextMsg != null) {
            int limitMs = nextMsg.getTimeLimitMs() > 0
                    ? nextMsg.getTimeLimitMs()
                    : getMessageTimeLimitMs(level);
            pendingMessages.put(nextMsg.getId(), nextMsg);
            remainingTimeMs.put(nextMsg.getId(), limitMs);
            totalTimeMs.put(nextMsg.getId(), limitMs);
            notifyMessageReceived(nextMsg);
            notifyMessageTimerUpdated(nextMsg.getId(), limitMs, limitMs);
        } else if (pendingMessages.isEmpty()) {
            finishLevelWithVictory();
        }
    }

    /**
     * Zählt die offenen Nachrichten-Timer herunter. Bei Pause oder gestopptem Spiel
     * passiert nichts, sodass Dialoge und Pausen keine Zeit kosten.
     */
    public void advanceTimers(int elapsedMs) {
        if (!running || paused || elapsedMs <= 0) {
            return;
        }

        for (String messageId : new ArrayList<>(remainingTimeMs.keySet())) {
            if (!running || paused) {
                break;
            }
            Integer current = remainingTimeMs.get(messageId);
            if (current == null) {
                continue;
            }

            int updated = Math.max(0, current - elapsedMs);
            if (updated <= 0) {
                handleMessageTimeout(messageId);
            } else {
                remainingTimeMs.put(messageId, updated);
                int total = totalTimeMs.getOrDefault(messageId, updated);
                notifyMessageTimerUpdated(messageId, updated, total);
            }
        }
    }

    public boolean isCorrectResponse(ChatMessage message, ResponseType response) {
        return evaluator.evaluateResponse(message, response).isCorrect();
    }

    public void processUserAction(String messageId, ResponseType response) {
        if (!running || paused) {
            return;
        }

        ChatMessage msg = pendingMessages.remove(messageId);
        remainingTimeMs.remove(messageId);
        totalTimeMs.remove(messageId);
        if (msg == null) {
            return;
        }

        EvaluationResult result = evaluator.evaluateResponse(msg, response);

        if (result.isCorrect()) {
            score += result.getScoreDelta();
            barometerValue = Math.min(100, barometerValue + result.getBarometerDelta());

            if (barometerValue == 100 && !sheriffUnlocked && !sheriffUsed) {
                sheriffUnlocked = true;
                notifySheriffStatusChanged();
            }

            notifyScoreUpdated();
            checkVictoryCondition();
        } else {
            barometerValue = Math.max(0, barometerValue + result.getBarometerDelta());
            notifyScoreUpdated();

            if (barometerValue <= 0) {
                triggerGameOver();
            } else {
                paused = true;
                notifyFeedbackTriggered(result.getExplanation());
            }
        }
    }

    public void handleMessageTimeout(String messageId) {
        if (!running || paused) {
            return;
        }
        ChatMessage expired = pendingMessages.remove(messageId);
        remainingTimeMs.remove(messageId);
        totalTimeMs.remove(messageId);
        if (expired != null) {
            barometerValue = Math.max(0, barometerValue - TIMEOUT_PENALTY);
            notifyMessageExpired(expired);
            notifyScoreUpdated();
            if (barometerValue <= 0) {
                triggerGameOver();
            } else {
                checkVictoryCondition();
            }
        }
    }

    public void triggerSheriff() {
        if (!running || !sheriffUnlocked || sheriffUsed) {
            return;
        }

        sheriffUsed = true;

        List<String> clearedIds = new ArrayList<>();
        for (Map.Entry<String, ChatMessage> entry : pendingMessages.entrySet()) {
            if (entry.getValue().isPhishingOrMobbing()) {
                clearedIds.add(entry.getKey());
            }
        }
        for (String id : clearedIds) {
            pendingMessages.remove(id);
            remainingTimeMs.remove(id);
            totalTimeMs.remove(id);
        }

        barometerValue = Math.min(100, barometerValue + SHERIFF_BOOST);

        notifySheriffStatusChanged();
        notifyScoreUpdated();
        checkVictoryCondition();
    }

    public void pauseGame() {
        this.paused = true;
    }

    public void resumeGame() {
        if (running) {
            this.paused = false;
            checkVictoryCondition();
        }
    }

    public void stopGame() {
        this.running = false;
        this.paused = false;
    }

    public int getRecommendedTimerDelayMs() {
        int baseDelay = switch (level) {
            case 1 -> 4500;
            case 2 -> 3500;
            default -> 2800;
        };
        int speedUp = Math.min(1500, (score / 300) * 200);
        return Math.max(1200, baseDelay - speedUp);
    }

    public int getMessageTimeLimitMs(int targetLevel) {
        return ScenarioLoader.getTimeLimitMsForLevel(targetLevel);
    }

    public int getRemainingTimeMs(String messageId) {
        return remainingTimeMs.getOrDefault(messageId, 0);
    }

    public int getScore() {
        return score;
    }

    public int getBarometerValue() {
        return barometerValue;
    }

    public boolean isSheriffUnlocked() {
        return sheriffUnlocked;
    }

    public boolean isSheriffUsed() {
        return sheriffUsed;
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isPaused() {
        return paused;
    }

    public List<ChatRoom> getActiveRooms() {
        return activeRooms;
    }

    private ChatMessage fetchNextMessageRoundRobin() {
        if (activeRooms.isEmpty()) {
            return null;
        }
        int checked = 0;
        while (checked < activeRooms.size()) {
            ChatRoom room = activeRooms.get(currentRoomPointer);
            currentRoomPointer = (currentRoomPointer + 1) % activeRooms.size();
            if (room.hasMoreMessages()) {
                return room.getNextMessage();
            }
            checked++;
        }
        return null;
    }

    private void checkVictoryCondition() {
        boolean anyMessagesLeftInRooms = activeRooms.stream().anyMatch(ChatRoom::hasMoreMessages);
        if (!anyMessagesLeftInRooms && pendingMessages.isEmpty() && running) {
            finishLevelWithVictory();
        }
    }

    private void finishLevelWithVictory() {
        running = false;
        boolean isNewHighscore = highscoreManager.saveHighscore(score);
        for (ChatGameEventListener listener : new ArrayList<>(listeners)) {
            listener.onVictory(score, isNewHighscore);
        }
    }

    private void triggerGameOver() {
        running = false;
        for (ChatGameEventListener listener : new ArrayList<>(listeners)) {
            listener.onGameOver(score);
        }
    }

    private void notifyMessageReceived(ChatMessage msg) {
        for (ChatGameEventListener listener : new ArrayList<>(listeners)) {
            listener.onMessageReceived(msg);
        }
    }

    private void notifyMessageTimerUpdated(String messageId, int remainingMs, int totalMs) {
        for (ChatGameEventListener listener : new ArrayList<>(listeners)) {
            listener.onMessageTimerUpdated(messageId, remainingMs, totalMs);
        }
    }

    private void notifyMessageExpired(ChatMessage message) {
        for (ChatGameEventListener listener : new ArrayList<>(listeners)) {
            listener.onMessageExpired(message);
        }
    }

    private void notifyScoreUpdated() {
        for (ChatGameEventListener listener : new ArrayList<>(listeners)) {
            listener.onScoreUpdated(score, barometerValue);
        }
    }

    private void notifyFeedbackTriggered(String explanation) {
        for (ChatGameEventListener listener : new ArrayList<>(listeners)) {
            listener.onFeedbackTriggered(explanation);
        }
    }

    private void notifySheriffStatusChanged() {
        for (ChatGameEventListener listener : new ArrayList<>(listeners)) {
            listener.onSheriffStatusChanged(sheriffUnlocked, sheriffUsed);
        }
    }
}
