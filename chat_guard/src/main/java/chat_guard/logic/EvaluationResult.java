package chat_guard.logic;

public class EvaluationResult {

    private final boolean correct;
    private final boolean secondaryAccepted;
    private final int scoreDelta;
    private final int barometerDelta;
    private final String explanation;
    private final String hint;

    public EvaluationResult(boolean correct, int scoreDelta, int barometerDelta, String explanation) {
        this(correct, false, scoreDelta, barometerDelta, explanation, "");
    }

    public EvaluationResult(boolean correct,
                            boolean secondaryAccepted,
                            int scoreDelta,
                            int barometerDelta,
                            String explanation,
                            String hint) {
        this.correct = correct;
        this.secondaryAccepted = secondaryAccepted;
        this.scoreDelta = scoreDelta;
        this.barometerDelta = barometerDelta;
        this.explanation = explanation != null ? explanation : "";
        this.hint = hint != null ? hint : "";
    }

    public boolean isCorrect() {
        return correct;
    }

    public boolean isSecondaryAccepted() {
        return secondaryAccepted;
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
}
