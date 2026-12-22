package chat_guard.logic;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Zentrale Spiellogik von Chat-Guard (ohne Swing-Abhängigkeiten).
 */
public class ChatGameEngine {

    public static final int INITIAL_BAROMETER = 70;
    public static final int SHERIFF_RESET_BAROMETER = 50;

    public static final int MIN_PASS_BAROMETER = 50;
    public static final double MIN_PASS_ACCURACY = 0.75;

    public static final int TWO_STARS_MIN_BAROMETER = 70;
    public static final double TWO_STARS_MIN_ACCURACY = 0.85;
    public static final int THREE_STARS_MIN_BAROMETER = 85;
    public static final int THREE_STARS_MAX_ERRORS = 1;

    private int score;
    private int barometerValue;
    private int maxBarometerValue;
    private int level;
    private int totalMessagesInLevel;
    private int correctMessagesCount;
    private boolean running;
    private boolean paused;
    private boolean sheriffUnlocked;
    private boolean sheriffUsed;
    private LevelResult lastLevelResult;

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
        this.maxBarometerValue = INITIAL_BAROMETER;
        this.correctMessagesCount = 0;
        this.running = true;
        this.paused = false;
        this.sheriffUnlocked = false;
        this.sheriffUsed = false;
        this.lastLevelResult = null;
        this.currentRoomPointer = 0;
        this.pendingMessages.clear();
        this.remainingTimeMs.clear();
        this.totalTimeMs.clear();

        this.activeRooms = scenarioLoader.loadScenariosForLevel(this.level);
        this.totalMessagesInLevel = activeRooms.stream()
                .mapToInt(room -> room.getAllMessages().size())
                .sum();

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
            evaluateLevelEnd();
        }
    }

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

    public EvaluationResult evaluateResponse(ChatMessage message, ResponseType response) {
        return evaluator.evaluateResponse(message, response, level);
    }

    public boolean isCorrectResponse(ChatMessage message, ResponseType response) {
        return evaluateResponse(message, response).isCorrect();
    }

    public static String formatSuccessReply(ChatMessage message,
                                            ResponseType responseType,
                                            EvaluationResult evaluationResult) {
        String prepared = message.getPreparedReplyFor(responseType);
        String base = switch (responseType) {
            case NETT_ANTWORTEN, AUFHOEREN -> "Du: " + prepared;
            case BLOCKIEREN -> "Blockiert: " + prepared;
            case MELDEN -> "Gemeldet: " + prepared;
        };
        if (evaluationResult != null && !evaluationResult.getHint().isBlank()) {
            return base + " (" + evaluationResult.getHint() + ")";
        }
        return base;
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

        EvaluationResult result = evaluator.evaluateResponse(msg, response, level);

        if (result.isCorrect()) {
            correctMessagesCount++;
            score += result.getScoreDelta();
            barometerValue = Math.min(100, barometerValue + result.getBarometerDelta());
            if (barometerValue > maxBarometerValue) {
                maxBarometerValue = barometerValue;
            }

            if (barometerValue == 100 && !sheriffUnlocked) {
                sheriffUnlocked = true;
                notifySheriffStatusChanged();
            }

            notifyScoreUpdated();
            checkLevelCompletion();
        } else {
            barometerValue = Math.max(0, barometerValue + result.getBarometerDelta());
            notifyScoreUpdated();

            if (barometerValue <= 0) {
                triggerGameOver("Das Sicherheitsbarometer ist auf 0 % gefallen.");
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
            int penalty = SecurityEvaluator.getBarometerPenaltyForLevel(level);
            barometerValue = Math.max(0, barometerValue - penalty);
            notifyMessageExpired(expired);
            notifyScoreUpdated();
            if (barometerValue <= 0) {
                triggerGameOver("Das Sicherheitsbarometer ist auf 0 % gefallen.");
            } else {
                checkLevelCompletion();
            }
        }
    }

    public void triggerSheriff() {
        if (!running || paused || !sheriffUnlocked) {
            return;
        }

        sheriffUnlocked = false;
        sheriffUsed = true;

        // Alle aktuell offenen Nachrichten über sämtliche Kanäle korrekt auflösen
        List<ChatMessage> clearedMessages = new ArrayList<>(pendingMessages.values());
        pendingMessages.clear();
        remainingTimeMs.clear();
        totalTimeMs.clear();

        for (ChatMessage msg : clearedMessages) {
            correctMessagesCount++;
            score += SecurityEvaluator.POINTS_CORRECT;
            notifyMessageResolvedBySheriff(msg);
        }

        // Nach dem Einsatz startet die Chat-Sicherheit wieder bei 50 %
        barometerValue = SHERIFF_RESET_BAROMETER;

        notifySheriffStatusChanged();
        notifyScoreUpdated();
        checkLevelCompletion();
    }

    public void pauseGame() {
        this.paused = true;
    }

    public void resumeGame() {
        if (running) {
            this.paused = false;
            checkLevelCompletion();
        }
    }

    public void stopGame() {
        this.running = false;
        this.paused = false;
    }

    public int getRecommendedTimerDelayMs() {
        int baseDelay = switch (level) {
            case 1 -> 5600;
            case 2 -> 4600;
            default -> 3900;
        };
        int minDelay = switch (level) {
            case 1 -> 4000;
            case 2 -> 3100;
            default -> 2600;
        };
        int stepPer300Points = switch (level) {
            case 1 -> 200;
            case 2 -> 180;
            default -> 150;
        };
        int maxSpeedUp = baseDelay - minDelay;
        int speedUp = Math.min(maxSpeedUp, (score / 300) * stepPer300Points);
        return Math.max(minDelay, baseDelay - speedUp);
    }

    public int getMessageTimeLimitMs(int targetLevel) {
        return ScenarioLoader.getTimeLimitMsForLevel(targetLevel);
    }

    public int getRemainingTimeMs(String messageId) {
        return remainingTimeMs.getOrDefault(messageId, 0);
    }

    public static int calculateStars(boolean passed, int barometer, int correctCount, int totalCount) {
        if (!passed) {
            return 0;
        }
        int errors = Math.max(0, totalCount - correctCount);
        double accuracy = totalCount > 0 ? (double) correctCount / totalCount : 0.0;

        if (errors == 0 || (errors <= THREE_STARS_MAX_ERRORS && barometer >= THREE_STARS_MIN_BAROMETER)) {
            return 3;
        }
        if (accuracy >= TWO_STARS_MIN_ACCURACY && barometer >= TWO_STARS_MIN_BAROMETER) {
            return 2;
        }
        return 1;
    }

    public int getLevel() {
        return level;
    }

    public int getScore() {
        return score;
    }

    public int getBarometerValue() {
        return barometerValue;
    }

    public int getMaxBarometerValue() {
        return maxBarometerValue;
    }

    public int getCorrectMessagesCount() {
        return correctMessagesCount;
    }

    public int getTotalMessagesInLevel() {
        return totalMessagesInLevel;
    }

    public LevelResult getLastLevelResult() {
        return lastLevelResult;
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

    private void checkLevelCompletion() {
        boolean anyMessagesLeftInRooms = activeRooms.stream().anyMatch(ChatRoom::hasMoreMessages);
        if (!anyMessagesLeftInRooms && pendingMessages.isEmpty() && running) {
            evaluateLevelEnd();
        }
    }

    private void evaluateLevelEnd() {
        running = false;
        paused = false;

        double accuracy = totalMessagesInLevel > 0
                ? (double) correctMessagesCount / totalMessagesInLevel
                : 0.0;
        int accuracyPercent = (int) Math.round(accuracy * 100.0);

        // Nach einem Sheriff-Einsatz zählt der erreichte Höchstwert, damit der Reset auf 50 % nicht unfair bestraft
        int securityForEvaluation = sheriffUsed
                ? Math.max(barometerValue, maxBarometerValue)
                : barometerValue;

        boolean enoughSecurity = securityForEvaluation >= MIN_PASS_BAROMETER;
        boolean enoughAccuracy = accuracy >= MIN_PASS_ACCURACY;
        boolean passed = enoughSecurity && enoughAccuracy;

        if (passed) {
            int stars = calculateStars(true, securityForEvaluation, correctMessagesCount, totalMessagesInLevel);
            boolean isNewHighscore = highscoreManager.saveLevelResult(level, score, stars);
            LevelResult result = new LevelResult(
                    level, true, score, barometerValue, maxBarometerValue,
                    correctMessagesCount, totalMessagesInLevel,
                    stars, isNewHighscore, ""
            );
            this.lastLevelResult = result;
            notifyLevelCompleted(result);
            for (ChatGameEventListener listener : new ArrayList<>(listeners)) {
                listener.onVictory(score, isNewHighscore);
            }
        } else {
            String reason;
            if (!enoughSecurity && !enoughAccuracy) {
                reason = "Chat-Sicherheit unter " + MIN_PASS_BAROMETER + " % (" + barometerValue
                        + " %) und zu viele Fehler (" + accuracyPercent + " % korrekt, mindestens 75 % nötig).";
            } else if (!enoughSecurity) {
                reason = "Chat-Sicherheit am Level-Ende unter " + MIN_PASS_BAROMETER + " % (" + barometerValue + " %).";
            } else {
                reason = "Zu viele Fehler: " + accuracyPercent + " % korrekt moderiert (mindestens 75 % nötig).";
            }
            finishWithFailure(reason);
        }
    }

    private void triggerGameOver(String reason) {
        running = false;
        paused = false;
        finishWithFailure(reason);
    }

    private void finishWithFailure(String reason) {
        LevelResult result = new LevelResult(
                level, false, score, barometerValue, maxBarometerValue,
                correctMessagesCount, totalMessagesInLevel,
                0, false, reason
        );
        this.lastLevelResult = result;
        notifyLevelCompleted(result);
        for (ChatGameEventListener listener : new ArrayList<>(listeners)) {
            listener.onGameOver(score);
        }
    }

    private void notifyLevelCompleted(LevelResult result) {
        for (ChatGameEventListener listener : new ArrayList<>(listeners)) {
            listener.onLevelCompleted(result);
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

    private void notifyMessageResolvedBySheriff(ChatMessage message) {
        for (ChatGameEventListener listener : new ArrayList<>(listeners)) {
            listener.onMessageResolvedBySheriff(message);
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
