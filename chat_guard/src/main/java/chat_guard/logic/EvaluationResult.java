package chat_guard.logic;

public class EvaluationResult {

    private final boolean correct;
    private final int scoreDelta;
    private final int barometerDelta;
    private final String explanation;

    public EvaluationResult(boolean correct, int scoreDelta, int barometerDelta, String explanation) {
        this.correct = correct;
        this.scoreDelta = scoreDelta;
        this.barometerDelta = barometerDelta;
        this.explanation = explanation;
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
}
