package chat_guard.logic;

/**
 * Unveraenderliches Wertobjekt fuer das Ergebnis einer Nachrichtenbewertung.
 */
public class EvaluationResult {

    private final boolean correct;
    private final int scoreDelta;
    private final int barometerDelta;
    private final String explanation;

    /**
     * Erstellt ein neues Bewertungsergebnis.
     *
     * @param correct        {@code true}, wenn die Wahl der Spielerin/des Spielers korrekt war
     * @param scoreDelta     Punkteaenderung (positiv oder 0)
     * @param barometerDelta Aenderung des Sicherheitsbarometers (positiv oder negativ)
     * @param explanation    Erklaerungstext fuer das Lern-Feedback bei Fehlern
     */
    public EvaluationResult(boolean correct, int scoreDelta, int barometerDelta, String explanation) {
        this.correct = correct;
        this.scoreDelta = scoreDelta;
        this.barometerDelta = barometerDelta;
        this.explanation = explanation;
    }

    /**
     * @return {@code true} bei korrekter Reaktion
     */
    public boolean isCorrect() {
        return correct;
    }

    /**
     * @return Punktedifferenz fuer diese Aktion
     */
    public int getScoreDelta() {
        return scoreDelta;
    }

    /**
     * @return Barometer-Veraenderung in Prozentpunkten
     */
    public int getBarometerDelta() {
        return barometerDelta;
    }

    /**
     * @return Kindgerechte Erklaerung
     */
    public String getExplanation() {
        return explanation;
    }
}
