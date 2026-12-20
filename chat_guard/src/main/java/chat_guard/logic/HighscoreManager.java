package chat_guard.logic;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Speichert Bestpunktzahl und beste Sternenwertung pro Level (1 bis 3).
 * Der Gesamt-Highscore ist die Summe der Bestpunktzahlen aller drei Level.
 */
public class HighscoreManager {

    public static final int LEVEL_COUNT = 3;

    private final Path highscoreFile;
    private final int[] bestScores = new int[LEVEL_COUNT];
    private final int[] bestStars = new int[LEVEL_COUNT];

    public HighscoreManager() {
        this(Paths.get("chat_guard_highscore.txt"));
    }

    public HighscoreManager(Path highscoreFile) {
        this.highscoreFile = highscoreFile;
        load();
    }

    public int getBestScore(int level) {
        load();
        int idx = toIndex(level);
        return idx >= 0 ? bestScores[idx] : 0;
    }

    public int getBestStars(int level) {
        load();
        int idx = toIndex(level);
        return idx >= 0 ? bestStars[idx] : 0;
    }

    public int getTotalHighscore() {
        load();
        int sum = 0;
        for (int score : bestScores) {
            sum += score;
        }
        return sum;
    }

    public int getHighscore() {
        return getTotalHighscore();
    }

    /**
     * Aktualisiert Bestpunktzahl und Sterne für das jeweilige Level, falls verbessert.
     *
     * @return {@code true}, wenn eine neue Bestpunktzahl für dieses Level erreicht wurde
     */
    public boolean saveLevelResult(int level, int score, int stars) {
        int idx = toIndex(level);
        if (idx < 0) {
            return false;
        }
        load();

        int cleanScore = Math.max(0, score);
        int cleanStars = Math.max(0, Math.min(3, stars));

        boolean improvedScore = cleanScore > bestScores[idx];
        boolean improvedStars = cleanStars > bestStars[idx];

        if (improvedScore) {
            bestScores[idx] = cleanScore;
        }
        if (improvedStars) {
            bestStars[idx] = cleanStars;
        }

        if (improvedScore || improvedStars) {
            persist();
        }
        return improvedScore;
    }

    private void load() {
        for (int i = 0; i < LEVEL_COUNT; i++) {
            bestScores[i] = 0;
            bestStars[i] = 0;
        }
        if (!Files.exists(highscoreFile)) {
            return;
        }
        try {
            List<String> lines = Files.readAllLines(highscoreFile, StandardCharsets.UTF_8);
            for (String rawLine : lines) {
                String line = rawLine.trim();
                int sep = line.indexOf('=');
                if (sep <= 0) {
                    continue;
                }
                String key = line.substring(0, sep).trim();
                String valueText = line.substring(sep + 1).trim();
                int value = Math.max(0, Integer.parseInt(valueText));

                for (int level = 1; level <= LEVEL_COUNT; level++) {
                    if (key.equals("level" + level + ".score")) {
                        bestScores[level - 1] = value;
                    } else if (key.equals("level" + level + ".stars")) {
                        bestStars[level - 1] = Math.min(3, value);
                    }
                }
            }
        } catch (IOException | NumberFormatException ignored) {
            // Beschädigte oder alte Dateien dürfen keinen Absturz auslösen
        }
    }

    private void persist() {
        StringBuilder sb = new StringBuilder();
        for (int level = 1; level <= LEVEL_COUNT; level++) {
            sb.append("level").append(level).append(".score=").append(bestScores[level - 1]).append('\n');
            sb.append("level").append(level).append(".stars=").append(bestStars[level - 1]).append('\n');
        }
        try {
            if (highscoreFile.getParent() != null) {
                Files.createDirectories(highscoreFile.getParent());
            }
            Files.writeString(highscoreFile, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    private int toIndex(int level) {
        return (level >= 1 && level <= LEVEL_COUNT) ? level - 1 : -1;
    }
}
