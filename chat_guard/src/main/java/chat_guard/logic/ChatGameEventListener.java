package chat_guard.logic;

/**
 * Observer-Interface zur Entkopplung von Logikschicht und Java-Swing-GUI.
 * Das {@code ChatGamePanel} implementiert dieses Interface, um auf Ereignisse
 * der {@link ChatGameEngine} zu reagieren, ohne dass die Logik Swing importiert.
 */
public interface ChatGameEventListener {

    /**
     * Wird aufgerufen, wenn eine neue Nachricht im Chat erscheint.
     *
     * @param message Die neu eingetroffene Nachricht
     */
    void onMessageReceived(ChatMessage message);

    /**
     * Wird aufgerufen, wenn sich Punktestand oder Sicherheitsbarometer aendern.
     *
     * @param score          Aktueller Punktestand
     * @param barometerValue Aktueller Barometerwert (0 bis 100)
     */
    void onScoreUpdated(int score, int barometerValue);

    /**
     * Wird bei einer Fehlentscheidung aufgerufen, um das Lern-Feedback-Pop-up anzuzeigen.
     *
     * @param explanation Kindgerechte Erklaerung des Fehlers
     */
    void onFeedbackTriggered(String explanation);

    /**
     * Wird aufgerufen, wenn sich der Status des Rettungsankers "Internet-Sheriff" aendert.
     *
     * @param unlocked {@code true}, sobald 100 % Barometer einmalig erreicht wurden
     * @param used     {@code true}, nachdem der Sheriff im Level eingesetzt wurde
     */
    void onSheriffStatusChanged(boolean unlocked, boolean used);

    /**
     * Wird aufgerufen, wenn das Sicherheitsbarometer auf 0 % faellt.
     *
     * @param finalScore Bis dahin erreichter Punktestand
     */
    void onGameOver(int finalScore);

    /**
     * Wird aufgerufen, wenn alle Nachrichten eines Levels erfolgreich moderiert wurden.
     *
     * @param finalScore     Erreichter Endpunktestand
     * @param isNewHighscore {@code true}, wenn ein neuer persoenlicher Highscore aufgestellt wurde
     */
    void onVictory(int finalScore, boolean isNewHighscore);
}
