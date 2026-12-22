package chat_guard.logic;

public interface ChatGameEventListener {

    default void onMessageReceived(ChatMessage message) {
    }

    default void onMessageTimerUpdated(String messageId, int remainingMs, int totalMs) {
    }

    default void onMessageExpired(ChatMessage message) {
    }

    default void onMessageResolvedBySheriff(ChatMessage message) {
    }

    default void onScoreUpdated(int score, int barometerValue) {
    }

    default void onFeedbackTriggered(String explanation, String correctAnswerLabel) {
    }

    default void onSheriffStatusChanged(boolean unlocked) {
    }

    default void onLevelCompleted(LevelResult result) {
    }

    default void onGameOver(int finalScore) {
    }

    default void onVictory(int finalScore, boolean isNewHighscore) {
    }
}
