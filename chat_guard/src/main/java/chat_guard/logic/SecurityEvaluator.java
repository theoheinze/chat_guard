package chat_guard.logic;

import java.util.Locale;

public class SecurityEvaluator {

    public static final int POINTS_CORRECT = 150;

    public static final int LEVEL_1_BAROMETER_GAIN = 12;
    public static final int LEVEL_2_BAROMETER_GAIN = 11;
    public static final int LEVEL_3_BAROMETER_GAIN = 10;

    public static final int LEVEL_1_BAROMETER_PENALTY = 15;
    public static final int LEVEL_2_BAROMETER_PENALTY = 18;
    public static final int LEVEL_3_BAROMETER_PENALTY = 20;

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

    public EvaluationResult evaluateResponse(ChatMessage message, ResponseType chosenResponse, int level) {
        if (message == null || chosenResponse == null) {
            throw new IllegalArgumentException("Nachricht und Antwort dürfen nicht null sein.");
        }

        String correctAnswerLabel = message.formatAcceptedResponses();
        ChatMessage.ResponseOption option = message.getAcceptedResponse(chosenResponse);
        if (option != null) {
            String hint = option.hint();
            if (chosenResponse == ResponseType.MELDEN && hint.toLowerCase(Locale.ROOT).contains("melden")) {
                hint = "";
            }
            return new EvaluationResult(true, POINTS_CORRECT, getBarometerGainForLevel(level), "", hint, correctAnswerLabel);
        }

        return new EvaluationResult(false, 0, -getBarometerPenaltyForLevel(level), message.getExplanation(), "", correctAnswerLabel);
    }
}
