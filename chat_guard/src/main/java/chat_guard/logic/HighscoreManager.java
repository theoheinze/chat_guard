package chat_guard.logic;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class HighscoreManager {

    private final Path highscoreFile;

    public HighscoreManager() {
        this(Paths.get("chat_guard_highscore.txt"));
    }

    public HighscoreManager(Path highscoreFile) {
        this.highscoreFile = highscoreFile;
    }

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
            return 0;
        }
    }

    public boolean saveHighscore(int score) {
        if (score > getHighscore()) {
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
