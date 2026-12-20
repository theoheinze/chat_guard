package chat_guard.logic;

public class SecurityEvaluator {

    public static final int POINTS_CORRECT = 150;

    public static final int LEVEL_1_BAROMETER_GAIN = 8;
    public static final int LEVEL_2_BAROMETER_GAIN = 7;
    public static final int LEVEL_3_BAROMETER_GAIN = 6;

    public static final int LEVEL_1_BAROMETER_PENALTY = 20;
    public static final int LEVEL_2_BAROMETER_PENALTY = 22;
    public static final int LEVEL_3_BAROMETER_PENALTY = 24;

    public static int getBarometerGainForLevel(int level) {
        return switch (level) {
            case 1 -> LEVEL_1_BAROMETER_GAIN;
            case 2 -> LEVEL_2_BAROMETER_GAIN;
            default -> LEVEL_3_BAROMETER_GAIN;
        };
    }

    public static int getBarometerPenaltyForLevel(int level) {
        return switch (level) {
            case 1 -> LEVEL_1_BAROMETER_PENALTY;
            case 2 -> LEVEL_2_BAROMETER_PENALTY;
            default -> LEVEL_3_BAROMETER_PENALTY;
        };
    }

    public EvaluationResult evaluateResponse(ChatMessage message, ResponseType chosenResponse) {
        return evaluateResponse(message, chosenResponse, 1);
    }

    public EvaluationResult evaluateResponse(ChatMessage message, ResponseType chosenResponse, int level) {
        if (message == null || chosenResponse == null) {
            throw new IllegalArgumentException("Nachricht und Antwort dürfen nicht null sein.");
        }

        // Strikte Prüfung ohne Überschneidung zwischen Blockieren und Melden
        boolean isCorrect = (message.getCorrectResponse() == chosenResponse);

        if (isCorrect) {
            return new EvaluationResult(true, POINTS_CORRECT, getBarometerGainForLevel(level), "");
        }

        int penalty = -getBarometerPenaltyForLevel(level);
        return new EvaluationResult(false, 0, penalty, message.getExplanation());
    }
}
