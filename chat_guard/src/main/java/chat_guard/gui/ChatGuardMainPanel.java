package chat_guard.gui;

import chat_guard.logic.ChatGameEngine;
import chat_guard.logic.HighscoreManager;
import chat_guard.logic.ScenarioLoader;
import chat_guard.logic.SecurityEvaluator;

import javax.swing.JPanel;
import java.awt.CardLayout;

public class ChatGuardMainPanel extends JPanel {

    private static final String CARD_MENU = "MENU";
    private static final String CARD_LEVEL_SELECT = "LEVEL_SELECT";
    private static final String CARD_GAME = "GAME";

    private final CardLayout cardLayout = new CardLayout();
    private final HighscoreManager highscoreManager = new HighscoreManager();
    private final ChatGameEngine engine = new ChatGameEngine(new SecurityEvaluator(), highscoreManager, new ScenarioLoader());
    private final SoundPlayer soundPlayer = new SoundPlayer();
    private final Runnable onExitToDarkIT;

    private final MainMenuPanel menuPanel = new MainMenuPanel();
    private final LevelSelectPanel levelSelectPanel;
    private final ChatGamePanel gamePanel;

    public ChatGuardMainPanel() {
        this(() -> System.exit(0));
    }

    public ChatGuardMainPanel(Runnable onExitToDarkIT) {
        this.onExitToDarkIT = onExitToDarkIT != null ? onExitToDarkIT : () -> {};
        this.levelSelectPanel = new LevelSelectPanel(this::startGame);
        this.gamePanel = new ChatGamePanel(engine, soundPlayer, this::showMainMenu, this::showLevelSelect, this::startGame);

        setLayout(cardLayout);
        add(menuPanel, CARD_MENU);
        add(levelSelectPanel, CARD_LEVEL_SELECT);
        add(gamePanel, CARD_GAME);

        menuPanel.getBtnStart().addActionListener(e -> showLevelSelect());
        menuPanel.getBtnRules().addActionListener(e -> new RulesDialog(this).setVisible(true));
        menuPanel.getBtnExitToCollection().addActionListener(e -> {
            cleanup();
            this.onExitToDarkIT.run();
        });
        levelSelectPanel.getBtnBackToMenu().addActionListener(e -> showMainMenu());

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
}
