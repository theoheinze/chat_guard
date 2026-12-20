package chat_guard.logic;

/**
 * Listener-Schnittstelle für Spielereignisse zwischen Logikschicht und Swing-GUI.
 */
public interface ChatGameEventListener {

    void onMessageReceived(ChatMessage message);

    default void onMessageTimerUpdated(String messageId, int remainingMs, int totalMs) {
    }

    default void onMessageExpired(ChatMessage message) {
    }

    default void onMessageResolvedBySheriff(ChatMessage message) {
    }

    void onScoreUpdated(int score, int barometerValue);

    void onFeedbackTriggered(String explanation);

    void onSheriffStatusChanged(boolean unlocked, boolean used);

    default void onLevelCompleted(LevelResult result) {
    }

    void onGameOver(int finalScore);

    void onVictory(int finalScore, boolean isNewHighscore);
}
