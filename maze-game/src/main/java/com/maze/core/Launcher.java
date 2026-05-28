package com.maze.core;

import com.maze.core.Game.GameStateEnum;
import com.maze.ui.HighScoresView;
import com.maze.ui.MenuView;
import com.maze.ui.ResultView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

/**
 * Точка входа приложения. Запускает JavaFX и создает главное окно.
 */
public class Launcher extends Application {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int TILE_SIZE = 32;

    private Game game;
    private MenuView menuView;
    private ResultView resultView;
    private HighScoresView highScoresView;
    private GameStateEnum uiState;
    private boolean waitingForNameInput;

    @Override
    public void start(Stage primaryStage) {
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        Pane root = new Pane(canvas);

        Scene scene = new Scene(root, WIDTH, HEIGHT);
        
        // Инициализация компонентов
        game = new Game(canvas, TILE_SIZE);
        menuView = new MenuView(canvas);
        resultView = new ResultView(canvas);
        highScoresView = new HighScoresView(canvas, game.getHighScoreService());
        uiState = GameStateEnum.MENU;
        waitingForNameInput = false;

        // Обработчики событий игры
        game.setOnGameWon(() -> {
            resultView.setResult(true, game.getScore(), game.getGameTime(), true);
            uiState = GameStateEnum.WON;
            waitingForNameInput = true;
        });

        game.setOnGameLost(() -> {
            resultView.setResult(false, game.getScore(), game.getGameTime(), false);
            uiState = GameStateEnum.LOST;
        });

        // Обработка ввода
        scene.setOnKeyPressed(e -> handleKeyPress(e.getCode()));

        primaryStage.setTitle("Maze Game");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        // Игровой цикл
        javafx.animation.AnimationTimer timer = new javafx.animation.AnimationTimer() {
            @Override
            public void handle(long now) {
                game.update();
                render();
            }
        };
        timer.start();
    }

    /**
     * Обрабатывает нажатие клавиши в зависимости от состояния UI.
     * @param code код клавиши
     */
    private void handleKeyPress(KeyCode code) {
        if (waitingForNameInput) {
            handleNameInput(code);
            return;
        }

        switch (uiState) {
            case MENU -> handleMenuInput(code);
            case PLAYING, PAUSED -> game.handleKeyPress(code);
            case WON, LOST -> handleResultInput(code);
        }
    }

    /**
     * Обрабатывает ввод имени для рекорда.
     * @param code код клавиши
     */
    private void handleNameInput(KeyCode code) {
        if (code == KeyCode.ENTER) {
            String name = resultView.getPlayerName();
            if (!name.isEmpty()) {
                game.getHighScoreService().addScore(name, game.getScore(), game.getGameTime());
            }
            waitingForNameInput = false;
            resultView.reset();
        } else if (code == KeyCode.BACK_SPACE) {
            resultView.removeNameChar();
        } else if (code.toString().length() == 1 && Character.isLetterOrDigit(code.toString().charAt(0))) {
            resultView.addNameChar(code.toString().toUpperCase().charAt(0));
        }
    }

    /**
     * Обрабатывает ввод в меню.
     * @param code код клавиши
     */
    private void handleMenuInput(KeyCode code) {
        switch (code) {
            case W, UP -> menuView.moveUp();
            case S, DOWN -> menuView.moveDown();
            case ENTER -> handleMenuSelection();
            case ESCAPE -> System.exit(0);
        }
    }

    /**
     * Обрабатывает выбор в меню.
     */
    private void handleMenuSelection() {
        String selected = menuView.getSelectedText();
        switch (selected) {
            case "New Game" -> {
                game.initGame("level1.txt");
                uiState = GameStateEnum.PLAYING;
            }
            case "Continue" -> {
                if (game.loadGame()) {
                    uiState = GameStateEnum.PLAYING;
                }
            }
            case "High Scores" -> uiState = GameStateEnum.PAUSED; // Используем PAUSED для отображения
            case "Exit" -> System.exit(0);
        }
    }

    /**
     * Обрабатывает ввод на экране результата.
     * @param code код клавиши
     */
    private void handleResultInput(KeyCode code) {
        if (code == KeyCode.ENTER || code == KeyCode.ESCAPE) {
            uiState = GameStateEnum.MENU;
            game.setCurrentState(GameStateEnum.MENU);
        }
    }

    /**
     * Отрисовывает текущее состояние.
     */
    private void render() {
        switch (uiState) {
            case MENU -> menuView.render(game);
            case PLAYING, PAUSED -> {
                game.render();
                if (uiState == GameStateEnum.PAUSED && game.getCurrentState() != GameStateEnum.PAUSED) {
                    // Показываем таблицу рекордов из меню
                    highScoresView.render();
                }
            }
            case WON, LOST -> resultView.render();
        }
    }

    /**
     * Точка входа приложения.
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        launch(args);
    }
}
