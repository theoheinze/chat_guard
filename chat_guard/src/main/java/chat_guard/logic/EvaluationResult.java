package chat_guard.logic;

public class EvaluationResult {

    private final boolean correct;
    private final int scoreDelta;
    private final int barometerDelta;
    private final String explanation;
    private final String hint;
    private final String correctAnswerLabel;

    public EvaluationResult(boolean correct,
                            int scoreDelta,
                            int barometerDelta,
                            String explanation,
                            String hint,
                            String correctAnswerLabel) {
        this.correct = correct;
        this.scoreDelta = scoreDelta;
        this.barometerDelta = barometerDelta;
        this.explanation = explanation != null ? explanation : "";
        this.hint = hint != null ? hint : "";
        this.correctAnswerLabel = correctAnswerLabel != null ? correctAnswerLabel : "";
    }

    public boolean isCorrect() {
        return correct;
    }

    public int getScoreDelta() {
        return scoreDelta;
    }

    public int getBarometerDelta() {
        return barometerDelta;
    }

    public String getExplanation() {
        return explanation;
    }

    public String getHint() {
        return hint;
    }

    public String getCorrectAnswerLabel() {
        return correctAnswerLabel;
    }
}
