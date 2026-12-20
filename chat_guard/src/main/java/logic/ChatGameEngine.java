package chat_guard.logic;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Zentraler Controller der Spiellogik von Chat-Guard (2-Schichten-Architektur).
 * Verwaltet Spielzustand, Punktestand, Sicherheitsbarometer, Rettungsanker ("Internet-Sheriff")
 * und benachrichtigt registrierte {@link ChatGameEventListener}.
 *
 * Diese Klasse ist bewusst vollstaendig unabhaengig von Java Swing.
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
    private final List<ChatGameEventListener> listeners;

    private final SecurityEvaluator evaluator;
    private final HighscoreManager highscoreManager;
    private final ScenarioLoader scenarioLoader;

    /**
     * Erstellt eine neue Game-Engine mit Standard-Services.
     */
    public ChatGameEngine() {
        this(new SecurityEvaluator(), new HighscoreManager(), new ScenarioLoader());
    }

    /**
     * Konstruktor fuer Dependency Injection (ideal fuer JUnit-Tests).
     *
     * @param evaluator        Bewertungsservice
     * @param highscoreManager Highscore-Verwaltung
     * @param scenarioLoader   Szenario-Lader
     */
    public ChatGameEngine(SecurityEvaluator evaluator,
                          HighscoreManager highscoreManager,
                          ScenarioLoader scenarioLoader) {
        this.evaluator = evaluator;
        this.highscoreManager = highscoreManager;
        this.scenarioLoader = scenarioLoader;
        this.activeRooms = new ArrayList<>();
        this.pendingMessages = new LinkedHashMap<>();
        this.listeners = new ArrayList<>();
    }

    /**
     * Registriert einen GUI-Listener fuer Spielereignisse (Observer-Pattern).
     *
     * @param listener Zu registrierender Listener
     */
    public void addEventListener(ChatGameEventListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * Entfernt alle registrierten Listener (wichtig beim Verlassen des Panels).
     */
    public void clearEventListeners() {
        listeners.clear();
    }

    /**
     * Startet ein neues Spiel fuer die angegebene Schwierigkeitsstufe.
     *
     * @param level Schwierigkeitsstufe (1 = Leicht, 2 = Mittel, 3 = Schwer)
     */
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

        this.activeRooms = scenarioLoader.loadScenariosForLevel(this.level);

        notifyScoreUpdated();
        notifySheriffStatusChanged();
    }

    /**
     * Verarbeitet einen Timer-Tick (aufgerufen durch den {@code javax.swing.Timer} in der GUI).
     * Sendet die naechste faellige Chat-Nachricht oder prueft auf Level-Abschluss.
     */
    public void updateGameTick() {
        if (!running || paused) {
            return;
        }

        ChatMessage nextMsg = fetchNextMessageRoundRobin();
        if (nextMsg != null) {
            pendingMessages.put(nextMsg.getId(), nextMsg);
            notifyMessageReceived(nextMsg);
        } else if (pendingMessages.isEmpty()) {
            finishLevelWithVictory();
        }
    }

    /**
     * Verarbeitet eine Moderationsaktion der Spielerin oder des Spielers auf eine Nachricht.
     *
     * @param messageId ID der moderierten Nachricht
     * @param response  Gewaehlte Moderationsreaktion
     */
    public void processUserAction(String messageId, ResponseType response) {
        if (!running || paused) {
            return;
        }

        ChatMessage msg = pendingMessages.remove(messageId);
        if (msg == null) {
            // Schutz gegen doppelte Klicks auf bereits bearbeitete Nachrichten (NFA5)
            return;
        }

        EvaluationResult result = evaluator.evaluateResponse(msg, response);

        if (result.isCorrect()) {
            score += result.getScoreDelta();
            barometerValue = Math.min(100, barometerValue + result.getBarometerDelta());

            // FA7: Einmaliges Erreichen von 100% schaltet den Internet-Sheriff frei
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

    /**
     * Wird aufgerufen, wenn eine Nachricht nicht rechtzeitig beantwortet wurde.
     *
     * @param messageId ID der abgelaufenen Nachricht
     */
    public void handleMessageTimeout(String messageId) {
        if (!running || paused) {
            return;
        }
        if (pendingMessages.remove(messageId) != null) {
            barometerValue = Math.max(0, barometerValue - TIMEOUT_PENALTY);
            notifyScoreUpdated();
            if (barometerValue <= 0) {
                triggerGameOver();
            } else {
                checkVictoryCondition();
            }
        }
    }

    /**
     * Loest den einmalig freigeschalteten Rettungsanker "Internet-Sheriff" aus (UC-03 / FA7).
     * Bereinigt alle aktuell offenen Bedrohungen und stabilisiert das Sicherheitsbarometer.
     */
    public void triggerSheriff() {
        if (!running || !sheriffUnlocked || sheriffUsed) {
            return;
        }

        sheriffUsed = true;

        // Alle offenen Bedrohungen werden vom Internet-Sheriff automatisch gesperrt
        pendingMessages.entrySet().removeIf(entry -> entry.getValue().isPhishingOrMobbing());
        barometerValue = Math.min(100, barometerValue + SHERIFF_BOOST);

        notifySheriffStatusChanged();
        notifyScoreUpdated();
        checkVictoryCondition();
    }

    /**
     * Pausiert die Spiellogik (z. B. waehrend des Erklaerungs-Pop-ups oder per Pause-Button).
     */
    public void pauseGame() {
        this.paused = true;
    }

    /**
     * Setzt das pausierte Spiel fort.
     */
    public void resumeGame() {
        if (running) {
            this.paused = false;
            checkVictoryCondition();
        }
    }

    /**
     * Beendet das laufende Spiel sauber (z. B. bei Rueckkehr ins Menue).
     */
    public void stopGame() {
        this.running = false;
        this.paused = false;
    }

    /**
     * Berechnet das aktuelle Zeitintervall (in Millisekunden) fuer den Swing-Timer
     * abhaengig vom Level und vom bisherigen Punktestand (dynamische Temposteuerung FA6).
     *
     * @return Timer-Delay in Millisekunden
     */
    public int getRecommendedTimerDelayMs() {
        int baseDelay = switch (level) {
            case 1 -> 4500;
            case 2 -> 3500;
            default -> 2800;
        };
        int speedUp = Math.min(1500, (score / 300) * 200);
        return Math.max(1200, baseDelay - speedUp);
    }

    /**
     * @return Aktueller Punktestand
     */
    public int getScore() {
        return score;
    }

    /**
     * @return Aktueller Barometerwert (0 bis 100)
     */
    public int getBarometerValue() {
        return barometerValue;
    }

    /**
     * @return {@code true}, wenn der Internet-Sheriff bereits freigeschaltet wurde
     */
    public boolean isSheriffUnlocked() {
        return sheriffUnlocked;
    }

    /**
     * @return {@code true}, wenn der Internet-Sheriff in diesem Level bereits eingesetzt wurde
     */
    public boolean isSheriffUsed() {
        return sheriffUsed;
    }

    /**
     * @return {@code true}, wenn aktuell ein Spiel laeuft
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * @return {@code true}, wenn das Spiel aktuell pausiert ist
     */
    public boolean isPaused() {
        return paused;
    }

    /**
     * @return Liste der aktiven Chat-Raeume des laufenden Levels
     */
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
