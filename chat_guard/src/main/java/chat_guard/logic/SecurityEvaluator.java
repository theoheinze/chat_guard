package chat_guard.logic;

/**
 * Bewertet die Moderationsentscheidung der Spielerin oder des Spielers
 * fuer eine gegebene {@link ChatMessage}.
 */
public class SecurityEvaluator {

    private static final int POINTS_CORRECT = 150;
    private static final int BAROMETER_GAIN = 15;
    private static final int BAROMETER_LOSS_THREAT = -25;
    private static final int BAROMETER_LOSS_HARMLESS = -15;

    /**
     * Vergleicht die gewaehlte Reaktion mit der erwarteten Antwort der Nachricht
     * und berechnet Punkte- sowie Barometeraenderungen.
     *
     * @param message        Die zu bewertende Chat-Nachricht
     * @param chosenResponse Die ausgewaehlte Moderationsaktion
     * @return Ein {@link EvaluationResult} mit dem Ergebnis der Pruefung
     */
    public EvaluationResult evaluateResponse(ChatMessage message, ResponseType chosenResponse) {
        if (message == null || chosenResponse == null) {
            throw new IllegalArgumentException("Nachricht und Antwort duerfen nicht null sein.");
        }

        boolean isCorrect = (message.getCorrectResponse() == chosenResponse);

        // Bei Bedrohungen (Phishing/Mobbing) werden Melden und Blockieren oft beide als sicher akzeptiert,
        // sofern die jeweilige Nachricht nicht explizit Aufhoeren! erfordert.
        if (!isCorrect && message.isPhishingOrMobbing()
                && (message.getCorrectResponse() == ResponseType.MELDEN || message.getCorrectResponse() == ResponseType.BLOCKIEREN)
                && (chosenResponse == ResponseType.MELDEN || chosenResponse == ResponseType.BLOCKIEREN)) {
            isCorrect = true;
        }

        if (isCorrect) {
            return new EvaluationResult(true, POINTS_CORRECT, BAROMETER_GAIN, "");
        }

        int penalty = message.isPhishingOrMobbing() ? BAROMETER_LOSS_THREAT : BAROMETER_LOSS_HARMLESS;
        return new EvaluationResult(false, 0, penalty, message.getExplanation());
    }
}
