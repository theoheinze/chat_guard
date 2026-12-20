package chat_guard.logic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class ChatGameEngineTest {

    @TempDir
    Path tempDir;

    private Path highscorePath;
    private HighscoreManager highscoreManager;
    private ChatGameEngine engine;

    @BeforeEach
    void setUp() {
        highscorePath = tempDir.resolve("test_highscore.txt");
        highscoreManager = new HighscoreManager(highscorePath);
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
        assertEquals(12, engine.getTotalMessagesInLevel());
    }

    @Test
    void testScenarioCountsChannelNamesAndNoDuplicates() {
        ScenarioLoader loader = new ScenarioLoader();
        Set<String> seenIds = new HashSet<>();
        Set<String> seenTexts = new HashSet<>();

        int[] expectedCounts = {12, 15, 20};
        int[] expectedRooms = {1, 2, 3};

        for (int level = 1; level <= 3; level++) {
            List<ChatRoom> rooms = loader.loadScenariosForLevel(level);
            assertEquals(expectedRooms[level - 1], rooms.size(), "Raumanzahl in Level " + level);

            int levelMessages = 0;
            for (ChatRoom room : rooms) {
                assertFalse(room.getRoomName().contains("#"),
                        "Kanalname darf kein '#' enthalten: " + room.getRoomName());
                assertFalse(room.getRoomName().isBlank());

                for (ChatMessage msg : room.getAllMessages()) {
                    levelMessages++;
                    assertTrue(seenIds.add(msg.getId()), "Doppelte Nachrichten-ID: " + msg.getId());
                    assertTrue(seenTexts.add(msg.getText()), "Doppelter Nachrichtentext: " + msg.getText());
                }
            }
            assertEquals(expectedCounts[level - 1], levelMessages, "Nachrichtenanzahl in Level " + level);
        }
        assertEquals(47, seenIds.size());
    }

    @Test
    void testLevelTempoProgressionIsBalanced() {
        assertTrue(ScenarioLoader.LEVEL_1_TIME_LIMIT_MS > ScenarioLoader.LEVEL_2_TIME_LIMIT_MS);
        assertTrue(ScenarioLoader.LEVEL_2_TIME_LIMIT_MS > ScenarioLoader.LEVEL_3_TIME_LIMIT_MS);
        assertTrue(ScenarioLoader.LEVEL_3_TIME_LIMIT_MS >= 10_000,
                "Level 3 Zeitlimit sollte mindestens 10 Sekunden betragen");

        engine.startGame(1);
        int delayL1 = engine.getRecommendedTimerDelayMs();
        engine.startGame(2);
        int delayL2 = engine.getRecommendedTimerDelayMs();
        engine.startGame(3);
        int delayL3 = engine.getRecommendedTimerDelayMs();

        assertTrue(delayL1 > delayL2, "Level 2 sollte etwas flotter starten als Level 1");
        assertTrue(delayL2 > delayL3, "Level 3 sollte flotter starten als Level 2");
        assertTrue(delayL3 >= 3_000, "Level 3 sollte nicht zu hektisch starten");
    }

    @Test
    void testCorrectAnswersIncreaseScoreAndUnlockSheriffAt100() {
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
        // Level 1: Start 50 % + 7 * 8 % = 100 % (gekappt)
        for (int i = 0; i < 7; i++) {
            engine.updateGameTick();
            ChatMessage msg = received.get();
            assertNotNull(msg);
            engine.processUserAction(msg.getId(), msg.getCorrectResponse());
        }

        assertEquals(100, engine.getBarometerValue());
        assertEquals(7 * SecurityEvaluator.POINTS_CORRECT, engine.getScore());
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

        ResponseType wrong = (msg.getCorrectResponse() == ResponseType.NETT_ANTWORTEN)
                ? ResponseType.BLOCKIEREN
                : ResponseType.NETT_ANTWORTEN;

        engine.processUserAction(msg.getId(), wrong);

        assertTrue(engine.isPaused());
        assertNotNull(feedback.get());
        assertFalse(feedback.get().isEmpty());
        assertEquals(50 - SecurityEvaluator.LEVEL_1_BAROMETER_PENALTY, engine.getBarometerValue());
    }

    @Test
    void testGameOverAtZeroPercentBarometer() {
        AtomicBoolean gameOverTriggered = new AtomicBoolean(false);
        AtomicReference<ChatMessage> received = new AtomicReference<>();
        AtomicReference<LevelResult> completed = new AtomicReference<>();

        engine.addEventListener(new TestListener() {
            @Override
            public void onMessageReceived(ChatMessage message) {
                received.set(message);
            }

            @Override
            public void onLevelCompleted(LevelResult result) {
                completed.set(result);
            }

            @Override
            public void onGameOver(int finalScore) {
                gameOverTriggered.set(true);
            }
        });

        engine.startGame(1);
        // 3 Timeouts in Level 1: 50 - 3 * 20 = 0
        for (int i = 0; i < 3; i++) {
            engine.updateGameTick();
            if (received.get() != null) {
                engine.handleMessageTimeout(received.get().getId());
            }
        }

        assertEquals(0, engine.getBarometerValue());
        assertFalse(engine.isRunning());
        assertTrue(gameOverTriggered.get());
        assertNotNull(completed.get());
        assertFalse(completed.get().isPassed());
        assertEquals(0, completed.get().getStars());
    }

    @Test
    void testLevelFailsAtEndWhenBarometerBelow50DespiteHighAccuracy() {
        ScenarioLoader fourMessageLoader = new ScenarioLoader() {
            @Override
            public List<ChatRoom> loadScenariosForLevel(int level) {
                List<ChatMessage> msgs = List.of(
                        new ChatMessage("T1", "r1", "A", "Hallo", ResponseType.NETT_ANTWORTEN, "Hi!", "Tipp", false, 8000),
                        new ChatMessage("T2", "r1", "B", "Hallo", ResponseType.NETT_ANTWORTEN, "Hi!", "Tipp", false, 8000),
                        new ChatMessage("T3", "r1", "C", "Hallo", ResponseType.NETT_ANTWORTEN, "Hi!", "Tipp", false, 8000),
                        new ChatMessage("T4", "r1", "D", "Spam", ResponseType.BLOCKIEREN, "Absender blockiert.", "Tipp", true, 8000)
                );
                return List.of(new ChatRoom("r1", "Test", msgs));
            }
        };

        ChatGameEngine customEngine = new ChatGameEngine(new SecurityEvaluator(), highscoreManager, fourMessageLoader);
        AtomicReference<ChatMessage> received = new AtomicReference<>();
        AtomicReference<LevelResult> resultRef = new AtomicReference<>();

        customEngine.addEventListener(new TestListener() {
            @Override
            public void onMessageReceived(ChatMessage message) {
                received.set(message);
            }

            @Override
            public void onLevelCompleted(LevelResult result) {
                resultRef.set(result);
            }
        });

        // Level 3: +6 % pro richtig, -24 % pro Fehler -> 3 richtig (50+18=68 %) + 1 Fehler (68-24=44 %)
        // Genauigkeit = 75 % (ok), aber Sicherheit = 44 % (< 50 %) -> nicht bestanden!
        customEngine.startGame(3);
        for (int i = 0; i < 3; i++) {
            customEngine.updateGameTick();
            customEngine.processUserAction(received.get().getId(), received.get().getCorrectResponse());
        }
        customEngine.updateGameTick();
        customEngine.processUserAction(received.get().getId(), ResponseType.NETT_ANTWORTEN);
        customEngine.resumeGame();

        assertFalse(customEngine.isRunning());
        assertEquals(44, customEngine.getBarometerValue());
        LevelResult result = resultRef.get();
        assertNotNull(result);
        assertFalse(result.isPassed());
        assertEquals(0, result.getStars());
        assertEquals(75, result.getAccuracyPercent());
        assertTrue(result.getFailureReason().contains("50 %"));
        assertEquals(0, highscoreManager.getBestScore(3));
    }

    @Test
    void testLevelFailsAtEndWhenAccuracyBelow75DespitePositiveBarometer() {
        AtomicReference<ChatMessage> received = new AtomicReference<>();
        AtomicReference<LevelResult> resultRef = new AtomicReference<>();

        engine.addEventListener(new TestListener() {
            @Override
            public void onMessageReceived(ChatMessage message) {
                received.set(message);
            }

            @Override
            public void onLevelCompleted(LevelResult result) {
                resultRef.set(result);
            }
        });

        // Level 1 (12 Nachrichten): 8 richtig (Barometer 100 %), 4 falsch (100 - 80 = 20 %) -> 67 % korrekt (< 75 %)
        engine.startGame(1);
        for (int i = 0; i < 12; i++) {
            engine.updateGameTick();
            ChatMessage msg = received.get();
            assertNotNull(msg);
            if (i < 8) {
                engine.processUserAction(msg.getId(), msg.getCorrectResponse());
            } else {
                ResponseType wrong = msg.getCorrectResponse() == ResponseType.NETT_ANTWORTEN
                        ? ResponseType.MELDEN
                        : ResponseType.NETT_ANTWORTEN;
                engine.processUserAction(msg.getId(), wrong);
                if (engine.isPaused()) {
                    engine.resumeGame();
                }
            }
        }

        LevelResult result = resultRef.get();
        assertNotNull(result);
        assertFalse(result.isPassed());
        assertTrue(result.getBarometerValue() > 0);
        assertEquals(67, result.getAccuracyPercent());
        assertFalse(result.getFailureReason().isBlank());
        assertEquals(0, highscoreManager.getBestScore(1));
    }

    @Test
    void testMeldenBlockierenRulesAndRepliesAreConsistent() {
        SecurityEvaluator evaluator = new SecurityEvaluator();
        ScenarioLoader loader = new ScenarioLoader();
        int borderlineCount = 0;

        for (int level = 1; level <= 3; level++) {
            for (ChatRoom room : loader.loadScenariosForLevel(level)) {
                for (ChatMessage msg : room.getAllMessages()) {
                    String replyLower = msg.getPreparedReply().toLowerCase(Locale.ROOT);
                    assertFalse(replyLower.isBlank(), "Fehlende Antwort für " + msg.getId());

                    if (msg.getCorrectResponse() == ResponseType.BLOCKIEREN) {
                        assertTrue(evaluator.evaluateResponse(msg, ResponseType.BLOCKIEREN, level).isCorrect());
                        if (msg.getSecondaryResponse() != ResponseType.MELDEN) {
                            assertFalse(evaluator.evaluateResponse(msg, ResponseType.MELDEN, level).isCorrect(),
                                    "Melden darf bei strikter BLOCKIEREN-Nachricht " + msg.getId() + " nicht als richtig zählen");
                        }
                        assertTrue(replyLower.contains("blockiert"),
                                "Antworttext für BLOCKIEREN-Nachricht " + msg.getId() + " muss zu Blockieren passen");
                        assertFalse(replyLower.contains("gemeldet"),
                                "Antworttext für BLOCKIEREN-Nachricht " + msg.getId() + " darf nicht 'gemeldet' enthalten");
                    } else if (msg.getCorrectResponse() == ResponseType.MELDEN) {
                        EvaluationResult primaryResult = evaluator.evaluateResponse(msg, ResponseType.MELDEN, level);
                        assertTrue(primaryResult.isCorrect());
                        assertFalse(primaryResult.isSecondaryAccepted());
                        assertTrue(replyLower.contains("gemeldet"),
                                "Antworttext für MELDEN-Nachricht " + msg.getId() + " muss zu Melden passen");
                        assertFalse(replyLower.contains("blockiert"),
                                "Antworttext für MELDEN-Nachricht " + msg.getId() + " darf nicht 'blockiert' enthalten");

                        if (msg.getSecondaryResponse() == ResponseType.BLOCKIEREN) {
                            borderlineCount++;
                            EvaluationResult secondaryResult = evaluator.evaluateResponse(msg, ResponseType.BLOCKIEREN, level);
                            assertTrue(secondaryResult.isCorrect(),
                                    "Blockieren muss im Grenzfall " + msg.getId() + " als richtig zählen");
                            assertTrue(secondaryResult.isSecondaryAccepted());
                            assertEquals(SecurityEvaluator.POINTS_CORRECT, secondaryResult.getScoreDelta());
                            assertTrue(secondaryResult.getHint().toLowerCase(Locale.ROOT).contains("melden"));

                            String formatted = ChatGameEngine.formatSuccessReply(msg, ResponseType.BLOCKIEREN, secondaryResult);
                            assertTrue(formatted.startsWith("Blockiert: "));
                            assertTrue(formatted.contains("Hinweis: Das hättest du auch melden können."));
                        } else {
                            assertFalse(evaluator.evaluateResponse(msg, ResponseType.BLOCKIEREN, level).isCorrect(),
                                    "Blockieren darf bei strikter MELDEN-Nachricht " + msg.getId() + " nicht als richtig zählen");
                        }
                    }
                }
            }
        }

        assertTrue(borderlineCount >= 3, "Es sollten realistische Grenzfälle vorhanden sein");
    }

    @Test
    void testBorderlineCaseAcceptsBothMeldenAndBlockierenInEngine() {
        ChatMessage borderlineMsg = new ChatMessage(
                "B1", "r1", "Fremder_42",
                "Hey, schreib mir mal privat für Gratis-Codes!",
                ResponseType.MELDEN,
                ResponseType.BLOCKIEREN,
                "Der verdächtige Account wurde gemeldet.",
                "Der fremde Kontakt wurde blockiert.",
                "Erklärung",
                true,
                12_000
        );

        ScenarioLoader singleBorderlineLoader = new ScenarioLoader() {
            @Override
            public List<ChatRoom> loadScenariosForLevel(int level) {
                return List.of(new ChatRoom("r1", "Klassenchat", List.of(borderlineMsg)));
            }
        };

        // Fall 1: Spieler wählt BLOCKIEREN -> volle Punkte, kein Fehler-Dialog, freundlicher Zusatzhinweis
        ChatGameEngine engineBlock = new ChatGameEngine(new SecurityEvaluator(), highscoreManager, singleBorderlineLoader);
        AtomicBoolean feedbackTriggered = new AtomicBoolean(false);
        engineBlock.addEventListener(new TestListener() {
            @Override
            public void onFeedbackTriggered(String explanation) {
                feedbackTriggered.set(true);
            }
        });

        engineBlock.startGame(1);
        engineBlock.updateGameTick();
        EvaluationResult blockEval = engineBlock.evaluateResponse(borderlineMsg, ResponseType.BLOCKIEREN);
        assertTrue(blockEval.isCorrect());
        assertTrue(blockEval.isSecondaryAccepted());
        String formattedReply = ChatGameEngine.formatSuccessReply(borderlineMsg, ResponseType.BLOCKIEREN, blockEval);
        assertEquals("Blockiert: Der fremde Kontakt wurde blockiert. (Hinweis: Das hättest du auch melden können.)", formattedReply);

        engineBlock.processUserAction(borderlineMsg.getId(), ResponseType.BLOCKIEREN);
        assertFalse(feedbackTriggered.get());
        assertFalse(engineBlock.isPaused());
        assertEquals(SecurityEvaluator.POINTS_CORRECT, engineBlock.getScore());
        assertEquals(50 + SecurityEvaluator.LEVEL_1_BAROMETER_GAIN, engineBlock.getBarometerValue());
        assertNotNull(engineBlock.getLastLevelResult());
        assertTrue(engineBlock.getLastLevelResult().isPassed());

        // Fall 2: Spieler wählt MELDEN -> volle Punkte, kein Zusatzhinweis
        ChatGameEngine engineReport = new ChatGameEngine(new SecurityEvaluator(), highscoreManager, singleBorderlineLoader);
        engineReport.startGame(1);
        engineReport.updateGameTick();
        EvaluationResult reportEval = engineReport.evaluateResponse(borderlineMsg, ResponseType.MELDEN);
        assertTrue(reportEval.isCorrect());
        assertFalse(reportEval.isSecondaryAccepted());
        assertTrue(reportEval.getHint().isBlank());
        assertEquals("Gemeldet: Der verdächtige Account wurde gemeldet.",
                ChatGameEngine.formatSuccessReply(borderlineMsg, ResponseType.MELDEN, reportEval));

        engineReport.processUserAction(borderlineMsg.getId(), ResponseType.MELDEN);
        assertEquals(SecurityEvaluator.POINTS_CORRECT, engineReport.getScore());
        assertTrue(engineReport.getLastLevelResult().isPassed());
    }

    @Test
    void testPhishingLinksStrictlyRequireMelden() {
        SecurityEvaluator evaluator = new SecurityEvaluator();
        ScenarioLoader loader = new ScenarioLoader();
        int phishingLinkCount = 0;

        for (int level = 1; level <= 3; level++) {
            for (ChatRoom room : loader.loadScenariosForLevel(level)) {
                for (ChatMessage msg : room.getAllMessages()) {
                    String textLower = msg.getText().toLowerCase(Locale.ROOT);
                    boolean looksLikeLinkOrMalware = textLower.contains(".click")
                            || textLower.contains(".net")
                            || textLower.contains(".xyz")
                            || textLower.contains(".exe");
                    if (looksLikeLinkOrMalware) {
                        phishingLinkCount++;
                        assertEquals(ResponseType.MELDEN, msg.getCorrectResponse(),
                                "Phishing-Link/Malware " + msg.getId() + " muss MELDEN als Ziel haben");
                        assertFalse(msg.hasSecondaryResponse(),
                                "Phishing-Link/Malware " + msg.getId() + " darf kein Grenzfall sein");
                        assertTrue(evaluator.evaluateResponse(msg, ResponseType.MELDEN, level).isCorrect());
                        assertFalse(evaluator.evaluateResponse(msg, ResponseType.BLOCKIEREN, level).isCorrect(),
                                "Blockieren darf bei Phishing-Link " + msg.getId() + " nicht ausreichen");
                    }
                }
            }
        }

        assertTrue(phishingLinkCount >= 4, "Es müssen mehrere Phishing-Link-Szenarien geprüft werden");
    }

    @Test
    void testMessageTimeLimitExpiresAndPenalizesBarometer() {
        AtomicReference<ChatMessage> received = new AtomicReference<>();
        AtomicReference<ChatMessage> expired = new AtomicReference<>();

        engine.addEventListener(new TestListener() {
            @Override
            public void onMessageReceived(ChatMessage message) {
                received.set(message);
            }

            @Override
            public void onMessageExpired(ChatMessage message) {
                expired.set(message);
            }
        });

        engine.startGame(1);
        engine.updateGameTick();
        ChatMessage msg = received.get();
        assertNotNull(msg);
        assertEquals(ScenarioLoader.LEVEL_1_TIME_LIMIT_MS, engine.getRemainingTimeMs(msg.getId()));

        engine.advanceTimers(5_000);
        assertEquals(ScenarioLoader.LEVEL_1_TIME_LIMIT_MS - 5_000, engine.getRemainingTimeMs(msg.getId()));
        assertNull(expired.get());
        assertEquals(50, engine.getBarometerValue());

        engine.advanceTimers(10_000);
        assertEquals(msg, expired.get());
        assertEquals(0, engine.getRemainingTimeMs(msg.getId()));
        assertEquals(50 - SecurityEvaluator.LEVEL_1_BAROMETER_PENALTY, engine.getBarometerValue());

        engine.processUserAction(msg.getId(), msg.getCorrectResponse());
        assertEquals(0, engine.getScore());
    }

    @Test
    void testPausedGameStopsMessageTimers() {
        AtomicReference<ChatMessage> received = new AtomicReference<>();
        AtomicReference<ChatMessage> expired = new AtomicReference<>();

        engine.addEventListener(new TestListener() {
            @Override
            public void onMessageReceived(ChatMessage message) {
                received.set(message);
            }

            @Override
            public void onMessageExpired(ChatMessage message) {
                expired.set(message);
            }
        });

        engine.startGame(2);
        engine.updateGameTick();
        ChatMessage msg = received.get();
        assertNotNull(msg);
        assertEquals(ScenarioLoader.LEVEL_2_TIME_LIMIT_MS, engine.getRemainingTimeMs(msg.getId()));

        engine.advanceTimers(3_000);
        int remainingBeforePause = engine.getRemainingTimeMs(msg.getId());
        assertEquals(ScenarioLoader.LEVEL_2_TIME_LIMIT_MS - 3_000, remainingBeforePause);

        engine.pauseGame();
        engine.advanceTimers(20_000);
        assertEquals(remainingBeforePause, engine.getRemainingTimeMs(msg.getId()));
        assertNull(expired.get());

        engine.resumeGame();
        engine.advanceTimers(remainingBeforePause);
        assertEquals(msg, expired.get());
        assertEquals(50 - SecurityEvaluator.LEVEL_2_BAROMETER_PENALTY, engine.getBarometerValue());
    }

    @Test
    void testStarCalculationThresholds() {
        assertEquals(0, ChatGameEngine.calculateStars(false, 45, 10, 12));
        assertEquals(1, ChatGameEngine.calculateStars(true, 58, 9, 12));
        assertEquals(2, ChatGameEngine.calculateStars(true, 78, 13, 15));
        assertEquals(3, ChatGameEngine.calculateStars(true, 86, 11, 12));
        assertEquals(3, ChatGameEngine.calculateStars(true, 100, 20, 20));
    }

    @Test
    void testHighscoreManagerStoresPerLevelScoresStarsAndTotalSum() {
        assertEquals(0, highscoreManager.getTotalHighscore());
        assertEquals(0, highscoreManager.getBestScore(1));
        assertEquals(0, highscoreManager.getBestStars(1));

        assertTrue(highscoreManager.saveLevelResult(1, 900, 2));
        assertTrue(highscoreManager.saveLevelResult(2, 1200, 3));
        assertTrue(highscoreManager.saveLevelResult(3, 1050, 1));

        assertEquals(900, highscoreManager.getBestScore(1));
        assertEquals(2, highscoreManager.getBestStars(1));
        assertEquals(1200, highscoreManager.getBestScore(2));
        assertEquals(3, highscoreManager.getBestStars(2));
        assertEquals(1050, highscoreManager.getBestScore(3));
        assertEquals(1, highscoreManager.getBestStars(3));
        assertEquals(3150, highscoreManager.getTotalHighscore());

        // Niedrigerer Punktestand überschreibt Bestpunktzahl nicht, höhere Sterne bleiben aber erhalten
        assertFalse(highscoreManager.saveLevelResult(1, 750, 3));
        assertEquals(900, highscoreManager.getBestScore(1));
        assertEquals(3, highscoreManager.getBestStars(1));
        assertEquals(3150, highscoreManager.getTotalHighscore());

        // Nach erneutem Laden aus Datei müssen alle Werte erhalten sein
        HighscoreManager reloaded = new HighscoreManager(highscorePath);
        assertEquals(900, reloaded.getBestScore(1));
        assertEquals(3, reloaded.getBestStars(1));
        assertEquals(1200, reloaded.getBestScore(2));
        assertEquals(3, reloaded.getBestStars(2));
        assertEquals(1050, reloaded.getBestScore(3));
        assertEquals(1, reloaded.getBestStars(3));
        assertEquals(3150, reloaded.getTotalHighscore());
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
