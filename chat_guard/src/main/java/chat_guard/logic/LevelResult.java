package chat_guard.logic;

public class LevelResult {

    private final int level;
    private final boolean passed;
    private final int score;
    private final int barometerValue;
    private final int maxBarometerValue;
    private final int correctMessages;
    private final int totalMessages;
    private final int stars;
    private final boolean newHighscore;
    private final String failureReason;

    public LevelResult(int level,
                       boolean passed,
                       int score,
                       int barometerValue,
                       int correctMessages,
                       int totalMessages,
                       int stars,
                       boolean newHighscore,
                       String failureReason) {
        this(level, passed, score, barometerValue, barometerValue,
                correctMessages, totalMessages, stars, newHighscore, failureReason);
    }

    public LevelResult(int level,
                       boolean passed,
                       int score,
                       int barometerValue,
                       int maxBarometerValue,
                       int correctMessages,
                       int totalMessages,
                       int stars,
                       boolean newHighscore,
                       String failureReason) {
        this.level = level;
        this.passed = passed;
        this.score = score;
        this.barometerValue = barometerValue;
        this.maxBarometerValue = Math.max(barometerValue, maxBarometerValue);
        this.correctMessages = correctMessages;
        this.totalMessages = totalMessages;
        this.stars = stars;
        this.newHighscore = newHighscore;
        this.failureReason = failureReason != null ? failureReason : "";
    }

    public int getLevel() {
        return level;
    }

    public boolean isPassed() {
        return passed;
    }

    public int getScore() {
        return score;
    }

    public int getBarometerValue() {
        return barometerValue;
    }

    public int getMaxBarometerValue() {
        return maxBarometerValue;
    }

    public int getCorrectMessages() {
        return correctMessages;
    }

    public int getTotalMessages() {
        return totalMessages;
    }

    public double getAccuracy() {
        return totalMessages > 0 ? (double) correctMessages / totalMessages : 0.0;
    }

    public int getAccuracyPercent() {
        return (int) Math.round(getAccuracy() * 100.0);
    }

    public int getStars() {
        return stars;
    }

    public boolean isNewHighscore() {
        return newHighscore;
    }

    public String getFailureReason() {
        return failureReason;
    }
}
