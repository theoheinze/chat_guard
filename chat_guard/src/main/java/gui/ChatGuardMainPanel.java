package chat_guard.gui;

import chat_guard.logic.ChatGameEngine;
import chat_guard.logic.HighscoreManager;

import javax.swing.JPanel;
import java.awt.CardLayout;

/**
 * Zentrales Container-Panel von Chat-Guard (NFA4).
 * Kapselt alle Ansichten (Hauptmenue, Spielfeld, Game Over, Victory) ueber ein
 * {@link CardLayout} in einem einzigen {@link JPanel}, sodass das Spiel nahtlos
 * in das Hauptfenster der Spielesammlung darkIT eingebunden werden kann.
 */
public class ChatGuardMainPanel extends JPanel {

    private static final String CARD_MENU = "MENU";
    private static final String CARD_GAME = "GAME";
    private static final String CARD_GAME_OVER = "GAME_OVER";
    private static final String CARD_VICTORY = "VICTORY";

    private final CardLayout cardLayout;
    private final ChatGameEngine engine;
    private final HighscoreManager highscoreManager;
    private final SoundPlayer soundPlayer;
    private final Runnable onExitToDarkIT;

    private final MainMenuPanel menuPanel;
    private final ChatGamePanel gamePanel;
    private final GameOverPanel gameOverPanel;
    private final VictoryPanel victoryPanel;

    private int currentLevel = 1;

    /**
     * Standardkonstruktor fuer den eigenstaendigen Start.
     */
    public ChatGuardMainPanel() {
        this(() -> System.exit(0));
    }

    /**
     * Konstruktor fuer die Integration in die Spielesammlung darkIT.
     *
     * @param onExitToDarkIT Callback, der beim Klick auf "Zurueck zu darkIT" aufgerufen wird
     */
    public ChatGuardMainPanel(Runnable onExitToDarkIT) {
        this.onExitToDarkIT = onExitToDarkIT != null ? onExitToDarkIT : () -> {};
        this.cardLayout = new CardLayout();
        this.engine = new ChatGameEngine();
        this.highscoreManager = new HighscoreManager();
        this.soundPlayer = new SoundPlayer();

        setLayout(cardLayout);

        this.menuPanel = new MainMenuPanel();
        this.gameOverPanel = new GameOverPanel();
        this.victoryPanel = new VictoryPanel();

        this.gamePanel = new ChatGamePanel(engine, soundPlayer, new ChatGamePanel.GameNavigationCallback() {
            @Override
            public void onReturnToMenu() {
                showMainMenu();
            }

            @Override
            public void onShowGameOver(int finalScore) {
                gameOverPanel.setScore(finalScore);
                cardLayout.show(ChatGuardMainPanel.this, CARD_GAME_OVER);
            }

            @Override
            public void onShowVictory(int level, int finalScore, int barometer, boolean isNewHighscore) {
                victoryPanel.updateResult(level, finalScore, barometer, isNewHighscore);
                cardLayout.show(ChatGuardMainPanel.this, CARD_VICTORY);
            }
        });

        add(menuPanel, CARD_MENU);
        add(gamePanel, CARD_GAME);
        add(gameOverPanel, CARD_GAME_OVER);
        add(victoryPanel, CARD_VICTORY);

        bindNavigationEvents();
        showMainMenu();
    }

    /**
     * Zeigt das Hauptmenue an und aktualisiert den gespeicherten Highscore.
     */
    public void showMainMenu() {
        gamePanel.stopAllTimers();
        engine.stopGame();
        menuPanel.setHighscore(highscoreManager.getHighscore());
        cardLayout.show(this, CARD_MENU);
    }

    /**
     * Startet das angegebene Level und wechselt in die Chat-Ansicht.
     *
     * @param level Zu startende Spielstufe (1 bis 3)
     */
    public void startGame(int level) {
        this.currentLevel = level;
        cardLayout.show(this, CARD_GAME);
        gamePanel.startLevel(level);
    }

    /**
     * Stoppt alle laufenden Timer sauber, bevor das Panel aus darkIT entfernt wird.
     */
    public void cleanup() {
        gamePanel.stopAllTimers();
        engine.stopGame();
    }

    private void bindNavigationEvents() {
        menuPanel.getBtnStart().addActionListener(e -> startGame(1));
        menuPanel.getBtnRules().addActionListener(e -> new RulesDialog(this).setVisible(true));
        menuPanel.getBtnExitToCollection().addActionListener(e -> {
            cleanup();
            onExitToDarkIT.run();
        });

        gameOverPanel.getBtnRetry().addActionListener(e -> startGame(currentLevel));
        gameOverPanel.getBtnMainMenu().addActionListener(e -> showMainMenu());

        victoryPanel.getBtnNextLevel().addActionListener(e -> startGame(Math.min(3, currentLevel + 1)));
        victoryPanel.getBtnReplay().addActionListener(e -> startGame(currentLevel));
        victoryPanel.getBtnMainMenu().addActionListener(e -> showMainMenu());
    }
}
