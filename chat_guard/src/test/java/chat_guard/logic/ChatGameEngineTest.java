package chat_guard.logic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Automatisierte JUnit-5-Tests fuer die Spiellogik von Chat-Guard (AP5).
 */
class ChatGameEngineTest {

    @TempDir
    Path tempDir;

    private HighscoreManager highscoreManager;
    private ChatGameEngine engine;

    @BeforeEach
    void setUp() {
        highscoreManager = new HighscoreManager(tempDir.resolve("test_highscore.txt"));
        engine = new ChatGameEngine(new SecurityEvaluator(), highscoreManager, new ScenarioLoader());
    }

    @Test
    void testStartGameInitializesState() {
        engine.startGame(1);
        assertTrue(engine.isRunning());
        assertEquals(0, engine.getScore());
        assertEquals(50, engine.getBarometerValue());
        assertFalse(engine.isSheriffUnlocked());
        assertFalse(engine.isSheriffUsed());
        assertEquals(1, engine.getActiveRooms().size());
    }

    @Test
    void testCorrectAnswerIncreasesScoreAndUnlocksSheriffAt100() {
        AtomicBoolean sheriffCallbackTriggered = new AtomicBoolean(false);
        AtomicReference<ChatMessage> received = new AtomicReference<>();

        engine.addEventListener(new TestListener() {
            @Override
            public void onMessageReceived(ChatMessage message) {
                received.set(message);
            }

            @Override
            public void onSheriffStatusChanged(boolean unlocked, boolean used) {
                if (unlocked && !used) {
                    sheriffCallbackTriggered.set(true);
                }
            }
        });

        engine.startGame(1);
        // 4 korrekte Nachrichten nacheinander ausloesen (50 + 4 * 15 = 100 gekappt)
        for (int i = 0; i < 4; i++) {
            engine.updateGameTick();
            ChatMessage msg = received.get();
            assertNotNull(msg);
            engine.processUserAction(msg.getId(), msg.getCorrectResponse());
        }

        assertEquals(100, engine.getBarometerValue());
        assertEquals(600, engine.getScore());
        assertTrue(engine.isSheriffUnlocked());
        assertTrue(sheriffCallbackTriggered.get());
    }

    @Test
    void testWrongAnswerTriggersFeedbackPopupAndPausesGame() {
        AtomicReference<String> feedback = new AtomicReference<>();
        AtomicReference<ChatMessage> received = new AtomicReference<>();

        engine.addEventListener(new TestListener() {
            @Override
            public void onMessageReceived(ChatMessage message) {
                received.set(message);
            }

            @Override
            public void onFeedbackTriggered(String explanation) {
                feedback.set(explanation);
            }
        });

        engine.startGame(1);
        engine.updateGameTick();
        ChatMessage msg = received.get();
        assertNotNull(msg);

        // Bewusst falsche Antwort waehlen
        ResponseType wrong = (msg.getCorrectResponse() == ResponseType.NETT_ANTWORTEN)
                ? ResponseType.BLOCKIEREN
                : ResponseType.NETT_ANTWORTEN;

        engine.processUserAction(msg.getId(), wrong);

        assertTrue(engine.isPaused());
        assertNotNull(feedback.get());
        assertFalse(feedback.get().isEmpty());
        assertTrue(engine.getBarometerValue() < 50);
    }

    @Test
    void testGameOverAtZeroPercentBarometer() {
        AtomicBoolean gameOverTriggered = new AtomicBoolean(false);
        AtomicReference<ChatMessage> received = new AtomicReference<>();

        engine.addEventListener(new TestListener() {
            @Override
            public void onMessageReceived(ChatMessage message) {
                received.set(message);
            }

            @Override
            public void onGameOver(int finalScore) {
                gameOverTriggered.set(true);
            }
        });

        engine.startGame(1);
        // Durch wiederholte Timeouts Barometer auf 0 bringen
        for (int i = 0; i < 4; i++) {
            engine.updateGameTick();
            if (received.get() != null) {
                engine.handleMessageTimeout(received.get().getId());
            }
        }

        assertEquals(0, engine.getBarometerValue());
        assertFalse(engine.isRunning());
        assertTrue(gameOverTriggered.get());
    }

    @Test
    void testHighscoreManagerHandlesMissingFileAndSavesNewRecord() {
        assertEquals(0, highscoreManager.getHighscore());
        assertTrue(highscoreManager.saveHighscore(750));
        assertEquals(750, highscoreManager.getHighscore());
        assertFalse(highscoreManager.saveHighscore(500));
        assertEquals(750, highscoreManager.getHighscore());
    }

    private static class TestListener implements ChatGameEventListener {
        @Override public void onMessageReceived(ChatMessage message) {}
        @Override public void onScoreUpdated(int score, int barometerValue) {}
        @Override public void onFeedbackTriggered(String explanation) {}
        @Override public void onSheriffStatusChanged(boolean unlocked, boolean used) {}
        @Override public void onGameOver(int finalScore) {}
        @Override public void onVictory(int finalScore, boolean isNewHighscore) {}
    }
}
