package chat_guard.logic;

import chat_guard.gui.UiTheme;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.awt.Font;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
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
    void testBundledFontLoadsFromClasspathAndSupportsGermanUmlauts() throws Exception {
        try (InputStream regular = UiTheme.class.getResourceAsStream(UiTheme.FONT_REGULAR_RESOURCE);
             InputStream bold = UiTheme.class.getResourceAsStream(UiTheme.FONT_BOLD_RESOURCE)) {
            assertNotNull(regular, "Regular-Schriftart muss im Classpath liegen");
            assertNotNull(bold, "Bold-Schriftart muss im Classpath liegen");
        }

        assertTrue(UiTheme.isCustomFontLoaded(), "Eingebundene Schriftart muss geladen worden sein");
        assertTrue(UiTheme.getFontFamilyName().toLowerCase(Locale.ROOT).contains("rubik"),
                "Geladene Schriftfamilie sollte Rubik sein, war aber: " + UiTheme.getFontFamilyName());

        Font regularFont = UiTheme.fontRegular(15f);
        Font boldFont = UiTheme.fontBold(15f);
        String sample = "ÄÖÜäöüß – Chat-Guard · Aufhören!";
        assertEquals(-1, regularFont.canDisplayUpTo(sample), "Regular-Font muss alle Umlaute darstellen können");
        assertEquals(-1, boldFont.canDisplayUpTo(sample), "Bold-Font muss alle Umlaute darstellen können");
    }

    @Test
    void testStartGameInitializesState() {
        engine.startGame(1);
        assertTrue(engine.isRunning());
        assertEquals(0, engine.getScore());
        assertEquals(ChatGameEngine.INITIAL_BAROMETER, engine.getBarometerValue());
        assertEquals(70, engine.getBarometerValue());
        assertFalse(engine.isSheriffUnlocked());
        assertFalse(engine.isSheriffUsed());
        assertEquals(1, engine.getActiveRooms().size());
        assertEquals(9, engine.getTotalMessagesInLevel());
    }

    @Test
    void testScenarioCountsChannelNamesBalanceAndNoDuplicates() {
        ScenarioLoader loader = new ScenarioLoader();
        Set<String> seenIds = new HashSet<>();
        Set<String> seenTexts = new HashSet<>();

        int[] expectedCounts = {9, 12, 16};
        int[] expectedRooms = {1, 2, 3};

        for (int level = 1; level <= 3; level++) {
            List<ChatRoom> rooms = loader.loadScenariosForLevel(level);
            assertEquals(expectedRooms[level - 1], rooms.size(), "Raumanzahl in Level " + level);

            int levelMessages = 0;
            Set<ResponseType> typesInLevel = EnumSet.noneOf(ResponseType.class);

            for (ChatRoom room : rooms) {
                assertFalse(room.getRoomName().contains("#"),
                        "Kanalname darf kein '#' enthalten: " + room.getRoomName());
                assertFalse(room.getRoomName().isBlank());
                assertFalse(room.getAllMessages().isEmpty(), "Kein Kanal darf leer sein: " + room.getRoomName());

                for (ChatMessage msg : room.getAllMessages()) {
                    levelMessages++;
                    typesInLevel.add(msg.getCorrectResponse());
                    assertTrue(seenIds.add(msg.getId()), "Doppelte Nachrichten-ID: " + msg.getId());
                    assertTrue(seenTexts.add(msg.getText()), "Doppelter Nachrichtentext: " + msg.getText());
                }
            }
            assertEquals(expectedCounts[level - 1], levelMessages, "Nachrichtenanzahl in Level " + level);
            assertEquals(EnumSet.allOf(ResponseType.class), typesInLevel,
                    "In Level " + level + " müssen alle vier Reaktionsarten vorkommen");
        }
        assertEquals(37, seenIds.size());
    }

    @Test
    void testScenarioTextSenderAndChannelUpdates() {
        ScenarioLoader loader = new ScenarioLoader();

        ChatMessage max = findMessage(loader, 1, "L1_M2");
        assertEquals("Max_99", max.getSenderName());
        assertTrue(max.getText().contains("daneben geschossen"));
        assertFalse(max.getText().contains("danebengeschossen"));

        ChatMessage timmy = findMessage(loader, 1, "L1_M5");
        assertEquals("Nerv_Timmy", timmy.getSenderName());
        assertTrue(timmy.getText().contains("Sammelkarten"));
        assertFalse(timmy.getText().contains("Sticker"));

        ChatMessage hate = findMessage(loader, 1, "L1_M12");
        assertEquals("HateAccount_1", hate.getSenderName());
        assertTrue(hate.getText().contains("machen wir dich fertig"));
        assertFalse(hate.getText().contains("passen wir dich ab"));

        List<ChatRoom> level3Rooms = loader.loadScenariosForLevel(3);
        List<String> level3RoomNames = level3Rooms.stream().map(ChatRoom::getRoomName).toList();
        assertFalse(level3RoomNames.contains("Pausen-Chat"));
        assertTrue(level3RoomNames.contains("Zocker-Chat"));

        // Gestrichene Konflikt- und Doppelantwort-Szenarien dürfen nicht mehr enthalten sein
        Set<String> removedIds = Set.of(
                "L1_M8", "L1_M9", "L1_M10",
                "L2_M6", "L2_M10", "L2_M15",
                "L3_M2", "L3_M11", "L3_M13", "L3_M17"
        );
        for (int level = 1; level <= 3; level++) {
            for (ChatRoom room : loader.loadScenariosForLevel(level)) {
                for (ChatMessage msg : room.getAllMessages()) {
                    assertFalse(removedIds.contains(msg.getId()),
                            "Gestrichene Nachricht darf nicht mehr vorkommen: " + msg.getId());
                }
            }
        }
    }

    @Test
    void testLevelTempoProgressionIsBalanced() {
        assertTrue(ScenarioLoader.LEVEL_1_TIME_LIMIT_MS > ScenarioLoader.LEVEL_2_TIME_LIMIT_MS);
        assertTrue(ScenarioLoader.LEVEL_2_TIME_LIMIT_MS > ScenarioLoader.LEVEL_3_TIME_LIMIT_MS);
        assertTrue(ScenarioLoader.LEVEL_1_TIME_LIMIT_MS >= 28_000,
                "Level 1 sollte ein sehr entspanntes Zeitlimit zum Einstieg haben");
        assertTrue(ScenarioLoader.LEVEL_2_TIME_LIMIT_MS >= 21_000,
                "Level 2 sollte fair gesteigert sein");
        assertTrue(ScenarioLoader.LEVEL_3_TIME_LIMIT_MS >= 16_000,
                "Level 3 Zeitlimit sollte fair schaffbar sein");

        engine.startGame(1);
        int delayL1 = engine.getRecommendedTimerDelayMs();
        engine.startGame(2);
        int delayL2 = engine.getRecommendedTimerDelayMs();
        engine.startGame(3);
        int delayL3 = engine.getRecommendedTimerDelayMs();

        assertTrue(delayL1 >= 6_500, "Level 1 sollte ruhig starten");
        assertTrue(delayL1 > delayL2, "Level 2 sollte etwas flotter starten als Level 1");
        assertTrue(delayL2 > delayL3, "Level 3 sollte flotter starten als Level 2");
        assertTrue(delayL3 >= 4_200, "Level 3 sollte moderat starten");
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
                if (unlocked) {
                    sheriffCallbackTriggered.set(true);
                }
            }
        });

        engine.startGame(1);
        // Level 1: Start 70 % + 3 * 12 % = 100 % (gekappt)
        for (int i = 0; i < 3; i++) {
            engine.updateGameTick();
            ChatMessage msg = received.get();
            assertNotNull(msg);
            engine.processUserAction(msg.getId(), msg.getCorrectResponse());
        }

        assertEquals(100, engine.getBarometerValue());
        assertEquals(3 * SecurityEvaluator.POINTS_CORRECT, engine.getScore());
        assertTrue(engine.isSheriffUnlocked());
        assertTrue(sheriffCallbackTriggered.get());
    }

    @Test
    void testSheriffResolvesAllOpenMessagesAcrossRoomsAndResetsBarometerTo50() {
        AtomicReference<ChatMessage> lastReceived = new AtomicReference<>();
        List<ChatMessage> resolvedBySheriff = new ArrayList<>();
        List<ChatMessage> expiredMessages = new ArrayList<>();

        engine.addEventListener(new TestListener() {
            @Override
            public void onMessageReceived(ChatMessage message) {
                lastReceived.set(message);
            }

            @Override
            public void onMessageResolvedBySheriff(ChatMessage message) {
                resolvedBySheriff.add(message);
            }

            @Override
            public void onMessageExpired(ChatMessage message) {
                expiredMessages.add(message);
            }
        });

        // Level 2 hat 2 Kanäle (Gamer-Klub und Handels-Chat) mit insgesamt 12 Nachrichten
        engine.startGame(2);
        // 3 richtige Antworten: 70 % + 3 * 11 % = 100 % -> Sheriff aktiv
        for (int i = 0; i < 3; i++) {
            engine.updateGameTick();
            ChatMessage msg = lastReceived.get();
            assertNotNull(msg);
            engine.processUserAction(msg.getId(), msg.getCorrectResponse());
        }
        assertTrue(engine.isSheriffUnlocked());
        assertEquals(100, engine.getBarometerValue());

        // 4 weitere Nachrichten über beide Kanäle spawnen
        List<ChatMessage> openBeforeSheriff = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            engine.updateGameTick();
            openBeforeSheriff.add(lastReceived.get());
        }
        Set<String> openRoomIds = new HashSet<>();
        for (ChatMessage m : openBeforeSheriff) {
            openRoomIds.add(m.getRoomId());
        }
        assertEquals(2, openRoomIds.size(), "Offene Nachrichten sollen aus beiden Kanälen stammen");

        int scoreBeforeSheriff = engine.getScore();
        int correctBeforeSheriff = engine.getCorrectMessagesCount();

        engine.triggerSheriff();

        assertEquals(4, resolvedBySheriff.size());
        assertEquals(openBeforeSheriff, resolvedBySheriff);
        assertEquals(scoreBeforeSheriff + 4 * SecurityEvaluator.POINTS_CORRECT, engine.getScore());
        assertEquals(correctBeforeSheriff + 4, engine.getCorrectMessagesCount());
        assertEquals(50, engine.getBarometerValue(), "Chat-Sicherheit muss nach Sheriff exakt 50 % betragen");
        assertFalse(engine.isSheriffUnlocked(), "Sheriff-Button muss nach dem Einsatz wieder deaktiviert sein");

        // Timer der gelösten Nachrichten dürfen nicht mehr ablaufen
        for (ChatMessage m : openBeforeSheriff) {
            assertEquals(0, engine.getRemainingTimeMs(m.getId()));
        }
        engine.advanceTimers(30_000);
        assertTrue(expiredMessages.isEmpty());

        // Erneutes Erreichen von 100 % (50 + 5 * 11 = 100) schaltet Sheriff wieder frei
        for (int i = 0; i < 5; i++) {
            engine.updateGameTick();
            ChatMessage msg = lastReceived.get();
            assertNotNull(msg);
            engine.processUserAction(msg.getId(), msg.getCorrectResponse());
        }
        assertEquals(100, engine.getBarometerValue());
        assertTrue(engine.isSheriffUnlocked(), "Sheriff muss bei erneuten 100 % wieder aktiv werden");
    }

    @Test
    void testSheriffCompletesLevelWhenResolvingLastOpenMessages() {
        ScenarioLoader miniMultiRoomLoader = new ScenarioLoader() {
            @Override
            public List<ChatRoom> loadScenariosForLevel(int level) {
                List<ChatMessage> r1 = List.of(
                        new ChatMessage("S1", "r1", "Mia", "Hallo!", ResponseType.NETT_ANTWORTEN, "Hi!", "Tipp", false, 15_000),
                        new ChatMessage("S2", "r1", "Bot", "Spam-Link", ResponseType.MELDEN, "Gemeldet.", "Tipp", true, 15_000)
                );
                List<ChatMessage> r2 = List.of(
                        new ChatMessage("S3", "r2", "Tom", "Alles gut?", ResponseType.NETT_ANTWORTEN, "Ja!", "Tipp", false, 15_000),
                        new ChatMessage("S4", "r2", "Nerv", "Antworte!", ResponseType.BLOCKIEREN, "Blockiert.", "Tipp", true, 15_000)
                );
                return List.of(
                        new ChatRoom("r1", "Klassenchat", r1),
                        new ChatRoom("r2", "Zocker-Chat", r2)
                );
            }
        };

        ChatGameEngine customEngine = new ChatGameEngine(new SecurityEvaluator(), highscoreManager, miniMultiRoomLoader);
        AtomicReference<ChatMessage> lastReceived = new AtomicReference<>();
        AtomicReference<LevelResult> completed = new AtomicReference<>();

        customEngine.addEventListener(new TestListener() {
            @Override
            public void onMessageReceived(ChatMessage message) {
                lastReceived.set(message);
            }

            @Override
            public void onLevelCompleted(LevelResult result) {
                completed.set(result);
            }
        });

        customEngine.startGame(1);
        for (int i = 0; i < 3; i++) {
            customEngine.updateGameTick();
            customEngine.processUserAction(lastReceived.get().getId(), lastReceived.get().getCorrectResponse());
        }
        assertTrue(customEngine.isSheriffUnlocked());

        customEngine.updateGameTick();
        customEngine.triggerSheriff();

        assertFalse(customEngine.isRunning());
        LevelResult result = completed.get();
        assertNotNull(result);
        assertTrue(result.isPassed());
        assertEquals(4, result.getCorrectMessages());
        assertEquals(4, result.getTotalMessages());
        assertEquals(50, result.getBarometerValue());
        assertEquals(100, result.getMaxBarometerValue());
        assertEquals(3, result.getStars());
        assertEquals(4 * SecurityEvaluator.POINTS_CORRECT, result.getScore());
    }

    @Test
    void testMaxSecurityTracksPeakAndPreventsUnfairPenaltyAfterSheriffReset() {
        ScenarioLoader eightMessageLoader = new ScenarioLoader() {
            @Override
            public List<ChatRoom> loadScenariosForLevel(int level) {
                List<ChatMessage> msgs = new ArrayList<>();
                for (int i = 1; i <= 8; i++) {
                    msgs.add(new ChatMessage("M" + i, "r1", "User" + i, "Hallo " + i,
                            ResponseType.NETT_ANTWORTEN, "Hi!", "Tipp", false, 20_000));
                }
                return List.of(new ChatRoom("r1", "Klassenchat", msgs));
            }
        };

        ChatGameEngine customEngine = new ChatGameEngine(new SecurityEvaluator(), highscoreManager, eightMessageLoader);
        AtomicReference<ChatMessage> lastReceived = new AtomicReference<>();
        AtomicReference<LevelResult> completed = new AtomicReference<>();

        customEngine.addEventListener(new TestListener() {
            @Override
            public void onMessageReceived(ChatMessage message) {
                lastReceived.set(message);
            }

            @Override
            public void onLevelCompleted(LevelResult result) {
                completed.set(result);
            }
        });

        customEngine.startGame(1);
        assertEquals(70, customEngine.getMaxBarometerValue());

        customEngine.updateGameTick();
        customEngine.processUserAction(lastReceived.get().getId(), ResponseType.BLOCKIEREN);
        customEngine.resumeGame();
        assertEquals(55, customEngine.getBarometerValue());
        assertEquals(70, customEngine.getMaxBarometerValue());

        for (int i = 0; i < 4; i++) {
            customEngine.updateGameTick();
            customEngine.processUserAction(lastReceived.get().getId(), ResponseType.NETT_ANTWORTEN);
        }
        assertEquals(100, customEngine.getBarometerValue());
        assertEquals(100, customEngine.getMaxBarometerValue());
        assertTrue(customEngine.isSheriffUnlocked());

        for (int i = 0; i < 3; i++) {
            customEngine.updateGameTick();
        }
        customEngine.triggerSheriff();

        LevelResult result = completed.get();
        assertNotNull(result);
        assertTrue(result.isPassed());
        assertEquals(50, result.getBarometerValue());
        assertEquals(100, result.getMaxBarometerValue());
        assertEquals(7, result.getCorrectMessages());
        assertEquals(8, result.getTotalMessages());
        assertEquals(3, result.getStars(),
                "1 Fehler bei 100 % Max.-Chat-Sicherheit muss trotz Sheriff-Reset 3 Sterne geben");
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
        assertEquals(ChatGameEngine.INITIAL_BAROMETER - SecurityEvaluator.LEVEL_1_BAROMETER_PENALTY,
                engine.getBarometerValue());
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
        // 5 Timeouts in Level 1: 70 - 5 * 15 = 0
        for (int i = 0; i < 5; i++) {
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
        ScenarioLoader twelveMessageLoader = new ScenarioLoader() {
            @Override
            public List<ChatRoom> loadScenariosForLevel(int level) {
                List<ChatMessage> msgs = new ArrayList<>();
                for (int i = 1; i <= 12; i++) {
                    msgs.add(new ChatMessage("T" + i, "r1", "User" + i, "Hallo " + i,
                            ResponseType.NETT_ANTWORTEN, "Hi!", "Tipp", false, 17_000));
                }
                return List.of(new ChatRoom("r1", "Test", msgs));
            }
        };

        ChatGameEngine customEngine = new ChatGameEngine(new SecurityEvaluator(), highscoreManager, twelveMessageLoader);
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

        // Level 3: 9 richtig (Barometer 100 %) + 3 Fehler (100 - 3*20 = 40 %)
        customEngine.startGame(3);
        for (int i = 0; i < 9; i++) {
            customEngine.updateGameTick();
            customEngine.processUserAction(received.get().getId(), ResponseType.NETT_ANTWORTEN);
        }
        for (int i = 0; i < 3; i++) {
            customEngine.updateGameTick();
            customEngine.processUserAction(received.get().getId(), ResponseType.BLOCKIEREN);
            if (customEngine.isPaused()) {
                customEngine.resumeGame();
            }
        }

        assertFalse(customEngine.isRunning());
        assertEquals(40, customEngine.getBarometerValue());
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

        // Level 1 (9 Nachrichten): 6 richtig (Barometer 100 %), 3 falsch (100 - 45 = 55 %) -> 67 % korrekt (< 75 %)
        engine.startGame(1);
        for (int i = 0; i < 9; i++) {
            engine.updateGameTick();
            ChatMessage msg = received.get();
            assertNotNull(msg);
            if (i < 6) {
                engine.processUserAction(msg.getId(), msg.getCorrectResponse());
            } else {
                ResponseType wrong = findWrongResponse(msg);
                engine.processUserAction(msg.getId(), wrong);
                if (engine.isPaused()) {
                    engine.resumeGame();
                }
            }
        }

        LevelResult result = resultRef.get();
        assertNotNull(result);
        assertFalse(result.isPassed());
        assertEquals(55, result.getBarometerValue());
        assertEquals(67, result.getAccuracyPercent());
        assertFalse(result.getFailureReason().isBlank());
        assertEquals(0, highscoreManager.getBestScore(1));
    }

    @Test
    void testRemainingBlockierenScenariosAndStrictMeldenAndRageKid88() {
        SecurityEvaluator evaluator = new SecurityEvaluator();
        ScenarioLoader loader = new ScenarioLoader();

        // 1. Nerv_Timmy (Level 1): BLOCKIEREN + AUFHOEREN (mit Hinweis auf Blockieren)
        ChatMessage timmy = findMessage(loader, 1, "L1_M5");
        assertEquals("Nerv_Timmy", timmy.getSenderName());
        assertTrue(evaluator.evaluateResponse(timmy, ResponseType.BLOCKIEREN, 1).isCorrect());
        assertTrue(evaluator.evaluateResponse(timmy, ResponseType.BLOCKIEREN, 1).getHint().isBlank());
        EvaluationResult timmyStop = evaluator.evaluateResponse(timmy, ResponseType.AUFHOEREN, 1);
        assertTrue(timmyStop.isCorrect());
        assertTrue(timmyStop.getHint().toLowerCase(Locale.ROOT).contains("blockieren"));
        assertFalse(evaluator.evaluateResponse(timmy, ResponseType.NETT_ANTWORTEN, 1).isCorrect());
        assertFalse(evaluator.evaluateResponse(timmy, ResponseType.MELDEN, 1).isCorrect());

        // 2. NervKunde_3 (Level 2): BLOCKIEREN + AUFHOEREN (mit Hinweis auf Blockieren)
        ChatMessage nervKunde = findMessage(loader, 2, "L2_M11");
        assertEquals("NervKunde_3", nervKunde.getSenderName());
        assertTrue(evaluator.evaluateResponse(nervKunde, ResponseType.BLOCKIEREN, 2).isCorrect());
        assertTrue(evaluator.evaluateResponse(nervKunde, ResponseType.BLOCKIEREN, 2).getHint().isBlank());
        EvaluationResult nkStop = evaluator.evaluateResponse(nervKunde, ResponseType.AUFHOEREN, 2);
        assertTrue(nkStop.isCorrect());
        assertTrue(nkStop.getHint().toLowerCase(Locale.ROOT).contains("blockieren"));
        assertFalse(evaluator.evaluateResponse(nervKunde, ResponseType.NETT_ANTWORTEN, 2).isCorrect());
        assertFalse(evaluator.evaluateResponse(nervKunde, ResponseType.MELDEN, 2).isCorrect());

        // 3. KettenNerv_3 (Level 3): BLOCKIEREN + AUFHOEREN (mit Hinweis auf Blockieren)
        ChatMessage kettenNerv = findMessage(loader, 3, "L3_M19");
        assertEquals("KettenNerv_3", kettenNerv.getSenderName());
        assertTrue(evaluator.evaluateResponse(kettenNerv, ResponseType.BLOCKIEREN, 3).isCorrect());
        assertTrue(evaluator.evaluateResponse(kettenNerv, ResponseType.BLOCKIEREN, 3).getHint().isBlank());
        EvaluationResult knStop = evaluator.evaluateResponse(kettenNerv, ResponseType.AUFHOEREN, 3);
        assertTrue(knStop.isCorrect());
        assertTrue(knStop.getHint().toLowerCase(Locale.ROOT).contains("blockieren"));
        assertFalse(evaluator.evaluateResponse(kettenNerv, ResponseType.NETT_ANTWORTEN, 3).isCorrect());
        assertFalse(evaluator.evaluateResponse(kettenNerv, ResponseType.MELDEN, 3).isCorrect());

        // 4. RageKid_88 (Level 2): bleibt strikt AUFHOEREN
        ChatMessage rageKid = findMessage(loader, 2, "L2_M3");
        assertEquals("RageKid_88", rageKid.getSenderName());
        assertTrue(evaluator.evaluateResponse(rageKid, ResponseType.AUFHOEREN, 2).isCorrect());
        assertFalse(evaluator.evaluateResponse(rageKid, ResponseType.BLOCKIEREN, 2).isCorrect());
        assertFalse(evaluator.evaluateResponse(rageKid, ResponseType.NETT_ANTWORTEN, 2).isCorrect());
        assertFalse(evaluator.evaluateResponse(rageKid, ResponseType.MELDEN, 2).isCorrect());

        // 5. Sämtliche MELDEN-Nachrichten in allen Leveln sind eindeutig ohne Doppelantwort
        for (int level = 1; level <= 3; level++) {
            for (ChatRoom room : loader.loadScenariosForLevel(level)) {
                for (ChatMessage msg : room.getAllMessages()) {
                    if (msg.getCorrectResponse() == ResponseType.MELDEN) {
                        assertFalse(msg.hasSecondaryResponse(),
                                "MELDEN-Nachricht muss eindeutig sein: " + msg.getId());
                    }
                }
            }
        }
    }

    @Test
    void testMeldenNeverShowsReportInsteadOfBlockHint() {
        SecurityEvaluator evaluator = new SecurityEvaluator();
        ScenarioLoader loader = new ScenarioLoader();

        for (int level = 1; level <= 3; level++) {
            for (ChatRoom room : loader.loadScenariosForLevel(level)) {
                for (ChatMessage msg : room.getAllMessages()) {
                    EvaluationResult res = evaluator.evaluateResponse(msg, ResponseType.MELDEN, level);
                    if (res.isCorrect()) {
                        assertFalse(res.getHint().toLowerCase(Locale.ROOT).contains("melden"),
                                "Bei MELDEN darf kein Melden-Hinweis erscheinen: " + msg.getId());
                    }
                }
            }
        }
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
        assertEquals(ChatGameEngine.INITIAL_BAROMETER, engine.getBarometerValue());

        engine.advanceTimers(ScenarioLoader.LEVEL_1_TIME_LIMIT_MS - 5_000);
        assertEquals(msg, expired.get());
        assertEquals(0, engine.getRemainingTimeMs(msg.getId()));
        assertEquals(ChatGameEngine.INITIAL_BAROMETER - SecurityEvaluator.LEVEL_1_BAROMETER_PENALTY,
                engine.getBarometerValue());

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
        engine.advanceTimers(25_000);
        assertEquals(remainingBeforePause, engine.getRemainingTimeMs(msg.getId()));
        assertNull(expired.get());

        engine.resumeGame();
        engine.advanceTimers(remainingBeforePause);
        assertEquals(msg, expired.get());
        assertEquals(ChatGameEngine.INITIAL_BAROMETER - SecurityEvaluator.LEVEL_2_BAROMETER_PENALTY,
                engine.getBarometerValue());
    }

    @Test
    void testStarCalculationThresholds() {
        assertEquals(0, ChatGameEngine.calculateStars(false, 45, 7, 9));
        assertEquals(1, ChatGameEngine.calculateStars(true, 58, 7, 9));
        assertEquals(2, ChatGameEngine.calculateStars(true, 78, 11, 12));
        assertEquals(3, ChatGameEngine.calculateStars(true, 86, 8, 9));
        assertEquals(3, ChatGameEngine.calculateStars(true, 100, 16, 16));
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

        assertFalse(highscoreManager.saveLevelResult(1, 750, 3));
        assertEquals(900, highscoreManager.getBestScore(1));
        assertEquals(3, highscoreManager.getBestStars(1));
        assertEquals(3150, highscoreManager.getTotalHighscore());

        HighscoreManager reloaded = new HighscoreManager(highscorePath);
        assertEquals(900, reloaded.getBestScore(1));
        assertEquals(3, reloaded.getBestStars(1));
        assertEquals(1200, reloaded.getBestScore(2));
        assertEquals(3, reloaded.getBestStars(2));
        assertEquals(1050, reloaded.getBestScore(3));
        assertEquals(1, reloaded.getBestStars(3));
        assertEquals(3150, reloaded.getTotalHighscore());
    }

    private static ChatMessage findMessage(ScenarioLoader loader, int level, String id) {
        return loader.loadScenariosForLevel(level).stream()
                .flatMap(room -> room.getAllMessages().stream())
                .filter(msg -> id.equals(msg.getId()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Nachricht nicht gefunden: " + id));
    }

    private static ResponseType findWrongResponse(ChatMessage msg) {
        for (ResponseType type : ResponseType.values()) {
            if (!msg.isAcceptableResponse(type)) {
                return type;
            }
        }
        throw new AssertionError("Keine falsche Option für Nachricht " + msg.getId());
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
