package chat_guard.logic;

public class SecurityEvaluator {

    private static final int POINTS_CORRECT = 150;
    private static final int BAROMETER_GAIN = 15;
    private static final int BAROMETER_LOSS_THREAT = -25;
    private static final int BAROMETER_LOSS_HARMLESS = -15;

    public EvaluationResult evaluateResponse(ChatMessage message, ResponseType chosenResponse) {
        if (message == null || chosenResponse == null) {
            throw new IllegalArgumentException("Nachricht und Antwort dürfen nicht null sein.");
        }

        boolean isCorrect = (message.getCorrectResponse() == chosenResponse);

        // Bei schweren Bedrohungen zählen Melden und Blockieren gleichermaßen als sicher,
        // solange die Nachricht nicht gezielt ein "Aufhören!" verlangt.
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
