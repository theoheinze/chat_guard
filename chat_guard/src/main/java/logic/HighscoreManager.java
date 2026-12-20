package chat_guard.logic;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Verwaltet den eigenen, lokal gespeicherten Highscore von Chat-Guard.
 * Dateifehler werden abgefangen, damit das Spiel niemals abstuerzt (NFA5).
 */
public class HighscoreManager {

    private final Path highscoreFile;

    /**
     * Erstellt einen HighscoreManager mit der Standarddatei {@code chat_guard_highscore.txt}.
     */
    public HighscoreManager() {
        this(Paths.get("chat_guard_highscore.txt"));
    }

    /**
     * Erstellt einen HighscoreManager fuer einen benutzerdefinierten Dateipfad
     * (hilfreich fuer isolierte JUnit-Tests).
     *
     * @param highscoreFile Pfad zur Highscore-Datei
     */
    public HighscoreManager(Path highscoreFile) {
        this.highscoreFile = highscoreFile;
    }

    /**
     * Liest den aktuell gespeicherten persoenlichen Highscore aus der lokalen Datei.
     * Falls die Datei fehlt oder beschaedigt ist, wird sicher {@code 0} zurueckgegeben.
     *
     * @return Gespeicherter Highscore oder {@code 0}
     */
    public int getHighscore() {
        if (!Files.exists(highscoreFile)) {
            return 0;
        }
        try {
            String content = Files.readString(highscoreFile, StandardCharsets.UTF_8).trim();
            if (content.isEmpty()) {
                return 0;
            }
            return Math.max(0, Integer.parseInt(content));
        } catch (IOException | NumberFormatException e) {
            // Fehlende oder defekte Datei darf das Spiel nicht zum Absturz bringen
            return 0;
        }
    }

    /**
     * Speichert einen neuen Punktestand, falls er den bisherigen persoenlichen Highscore uebertrifft.
     *
     * @param score Erreichter Punktestand am Ende der Runde
     * @return {@code true}, wenn ein neuer Rekord aufgestellt und gespeichert wurde
     */
    public boolean saveHighscore(int score) {
        int currentBest = getHighscore();
        if (score > currentBest) {
            try {
                Files.writeString(highscoreFile, String.valueOf(score), StandardCharsets.UTF_8);
                return true;
            } catch (IOException e) {
                return false;
            }
        }
        return false;
    }
}
