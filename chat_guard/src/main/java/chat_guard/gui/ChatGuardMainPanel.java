package chat_guard.gui;

import chat_guard.logic.ChatGameEngine;
import chat_guard.logic.HighscoreManager;
import chat_guard.logic.ScenarioLoader;
import chat_guard.logic.SecurityEvaluator;

import javax.swing.JPanel;
import java.awt.CardLayout;

/**
 * Zentrales Panel von Chat-Guard zur Einbindung in das Hauptfenster von darkIT.
 */
public class ChatGuardMainPanel extends JPanel {

    private static final String CARD_MENU = "MENU";
    private static final String CARD_LEVEL_SELECT = "LEVEL_SELECT";
    private static final String CARD_GAME = "GAME";

    private final CardLayout cardLayout;
    private final HighscoreManager highscoreManager;
    private final ChatGameEngine engine;
    private final SoundPlayer soundPlayer;
    private final Runnable onExitToDarkIT;

    private final MainMenuPanel menuPanel;
    private final LevelSelectPanel levelSelectPanel;
    private final ChatGamePanel gamePanel;

    public ChatGuardMainPanel() {
        this(() -> System.exit(0));
    }

    public ChatGuardMainPanel(Runnable onExitToDarkIT) {
        this.onExitToDarkIT = onExitToDarkIT != null ? onExitToDarkIT : () -> {};
        this.cardLayout = new CardLayout();
        this.highscoreManager = new HighscoreManager();
        this.engine = new ChatGameEngine(new SecurityEvaluator(), highscoreManager, new ScenarioLoader());
        this.soundPlayer = new SoundPlayer();

        setLayout(cardLayout);

        this.menuPanel = new MainMenuPanel();
        this.levelSelectPanel = new LevelSelectPanel(this::startGame);
        this.gamePanel = new ChatGamePanel(engine, soundPlayer, new ChatGamePanel.GameNavigationCallback() {
            @Override
            public void onReturnToMenu() {
                showMainMenu();
            }

            @Override
            public void onReturnToLevelSelect() {
                showLevelSelect();
            }

            @Override
            public void onStartLevel(int level) {
                startGame(level);
            }
        });

        add(menuPanel, CARD_MENU);
        add(levelSelectPanel, CARD_LEVEL_SELECT);
        add(gamePanel, CARD_GAME);

        bindNavigationEvents();
        showMainMenu();
    }

    public void showMainMenu() {
        gamePanel.stopAllTimers();
        engine.stopGame();
        menuPanel.setHighscore(highscoreManager.getTotalHighscore());
        cardLayout.show(this, CARD_MENU);
    }

    public void showLevelSelect() {
        gamePanel.stopAllTimers();
        engine.stopGame();
        levelSelectPanel.updateProgress(highscoreManager);
        cardLayout.show(this, CARD_LEVEL_SELECT);
    }

    public void startGame(int level) {
        cardLayout.show(this, CARD_GAME);
        gamePanel.startLevel(level);
    }

    public void cleanup() {
        gamePanel.stopAllTimers();
        engine.stopGame();
    }

    private void openRulesDialog() {
        boolean pausedByDialog = gamePanel.pauseForDialog();
        try {
            new RulesDialog(this).setVisible(true);
        } finally {
            if (pausedByDialog) {
                gamePanel.resumeAfterDialog();
            }
        }
    }

    private void bindNavigationEvents() {
        menuPanel.getBtnStart().addActionListener(e -> showLevelSelect());
        menuPanel.getBtnRules().addActionListener(e -> openRulesDialog());
        menuPanel.getBtnExitToCollection().addActionListener(e -> {
            cleanup();
            onExitToDarkIT.run();
        });

        levelSelectPanel.getBtnBackToMenu().addActionListener(e -> showMainMenu());
    }
}
