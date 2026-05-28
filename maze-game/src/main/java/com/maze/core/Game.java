package com.maze.core;

import com.maze.entity.Enemy;
import com.maze.entity.Player;
import com.maze.level.Level;
import com.maze.model.GameState;
import com.maze.model.Tile;
import com.maze.service.HighScoreService;
import com.maze.service.ResourceManager;
import com.maze.service.SaveLoadService;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Основной класс игры. Управляет игровым циклом и состояниями.
 */
public class Game {
    public enum GameStateEnum {
        MENU, PLAYING, PAUSED, WON, LOST
    }

    private GameStateEnum currentState;
    private final Canvas canvas;
    private final GraphicsContext gc;
    private final ResourceManager resourceManager;
    private final SaveLoadService saveLoadService;
    private final HighScoreService highScoreService;

    private Level level;
    private Player player;
    private List<Enemy> enemies;
    private int tileSize;
    private double gameTime;
    private int score;
    private long lastFrameTime;

    private Runnable onGameWon;
    private Runnable onGameLost;
    private Runnable onShowMenu;

    /**
     * Создает игру с указанным канвасом.
     * @param canvas холст для отрисовки
     * @param tileSize размер тайла в пикселях
     */
    public Game(Canvas canvas, int tileSize) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
        this.tileSize = tileSize;
        this.resourceManager = new ResourceManager();
        this.saveLoadService = new SaveLoadService();
        this.highScoreService = new HighScoreService();
        this.currentState = GameStateEnum.MENU;
        this.enemies = new ArrayList<>();
        this.gameTime = 0;
        this.score = 0;
    }

    /**
     * Инициализирует новую игру с указанным уровнем.
     * @param levelName имя файла уровня
     */
    public void initGame(String levelName) {
        try {
            level = new Level();
            level.loadFromResource(levelName);

            player = new Player(level.getPlayerStartX(), level.getPlayerStartY(), tileSize);
            enemies = createEnemiesForLevel(levelName);

            // Загрузка спрайтов
            loadSprites();

            gameTime = 0;
            score = 0;
            currentState = GameStateEnum.PLAYING;
            lastFrameTime = System.nanoTime();
        } catch (IOException e) {
            System.err.println("Failed to load level: " + e.getMessage());
            currentState = GameStateEnum.MENU;
        }
    }

    /**
     * Загружает спрайты для сущностей.
     */
    private void loadSprites() {
        // TODO: Загрузить реальные текстуры
        // Сейчас используем программную отрисовку
    }

    /**
     * Создает врагов для уровня (заглушка).
     * @param levelName имя уровня
     * @return список врагов
     */
    private List<Enemy> createEnemiesForLevel(String levelName) {
        List<Enemy> enemies = new ArrayList<>();
        // TODO: Парсинг врагов из файла уровня
        // Для примера создадим одного врага
        if (level != null && level.getWidth() > 5 && level.getHeight() > 5) {
            enemies.add(new Enemy(5, 5, tileSize, new int[]{5, 10}, new int[]{5, 5}, "basic"));
        }
        return enemies;
    }

    /**
     * Загружает сохраненную игру.
     * @return true если загрузка успешна
     */
    public boolean loadGame() {
        GameState state = saveLoadService.loadGame();
        if (state == null) {
            return false;
        }

        try {
            level = new Level();
            level.loadFromResource(state.getLevelName());

            player = new Player(0, 0, tileSize);
            player.loadFromData(state.getPlayerData());

            enemies = new ArrayList<>();
            for (String enemyData : state.getEnemiesData()) {
                String[] parts = enemyData.split(",");
                if (parts.length >= 3) {
                    double x = Double.parseDouble(parts[0]);
                    double y = Double.parseDouble(parts[1]);
                    String type = parts[2];
                    enemies.add(new Enemy(x, y, tileSize, new int[]{(int)x}, new int[]{(int)y}, type));
                }
            }

            loadSprites();
            gameTime = state.getTime();
            score = state.getScore();
            currentState = GameStateEnum.PLAYING;
            lastFrameTime = System.nanoTime();
            return true;
        } catch (IOException e) {
            System.err.println("Failed to load game: " + e.getMessage());
            return false;
        }
    }

    /**
     * Сохраняет текущую игру.
     * @return true если сохранение успешно
     */
    public boolean saveGame() {
        if (currentState != GameStateEnum.PLAYING && currentState != GameStateEnum.PAUSED) {
            return false;
        }

        GameState state = saveLoadService.createGameState(
            level.getName(), player, enemies, score, gameTime
        );
        return saveLoadService.saveGame(state);
    }

    /**
     * Обрабатывает нажатие клавиши.
     * @param code код клавиши
     */
    public void handleKeyPress(KeyCode code) {
        switch (currentState) {
            case PLAYING -> {
                if (code == KeyCode.ESCAPE) {
                    currentState = GameStateEnum.PAUSED;
                } else {
                    player.handleInput(code, level.getWidth(), level.getHeight(), level.getTiles());
                }
            }
            case PAUSED -> {
                if (code == KeyCode.ESCAPE) {
                    currentState = GameStateEnum.PLAYING;
                }
            }
            case MENU, WON, LOST -> {
                // Обработка в UI
            }
        }
    }

    /**
     * Обновляет игру.
     */
    public void update() {
        if (currentState != GameStateEnum.PLAYING) {
            return;
        }

        long currentTime = System.nanoTime();
        double deltaTime = (currentTime - lastFrameTime) / 1_000_000_000.0;
        lastFrameTime = currentTime;

        gameTime += deltaTime;
        score = (int) (gameTime * 10);

        // Обновление сущностей
        player.update(deltaTime);
        for (Enemy enemy : enemies) {
            enemy.update(deltaTime);
        }

        // Проверка коллизий с врагами
        for (Enemy enemy : enemies) {
            if (enemy.collidesWith(player)) {
                player.setDead(true);
                currentState = GameStateEnum.LOST;
                if (onGameLost != null) onGameLost.run();
                return;
            }
        }

        // Проверка победы (достижение выхода)
        Tile currentTile = level.getTile(player.getTileX(), player.getTileY());
        if (currentTile != null && currentTile.isExit()) {
            player.setWon(true);
            currentState = GameStateEnum.WON;
            if (onGameWon != null) onGameWon.run();
        }

        // Проверка ловушек
        if (currentTile != null && currentTile.isTrap()) {
            player.setDead(true);
            currentState = GameStateEnum.LOST;
            if (onGameLost != null) onGameLost.run();
        }
    }

    /**
     * Отрисовывает игру.
     */
    public void render() {
        // Очистка
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        if (level == null) {
            return;
        }

        // Отрисовка уровня
        renderLevel();

        // Отрисовка сущностей
        if (player != null) {
            renderEntity(player, Color.BLUE);
        }
        for (Enemy enemy : enemies) {
            renderEntity(enemy, Color.RED);
        }

        // Отрисовка HUD
        renderHUD();
    }

    /**
     * Отрисовывает уровень.
     */
    private void renderLevel() {
        Tile[][] tiles = level.getTiles();
        for (int y = 0; y < tiles.length; y++) {
            for (int x = 0; x < tiles[y].length; x++) {
                Tile tile = tiles[y][x];
                Color color = getColorForTile(tile.getType().name().toLowerCase());
                gc.setFill(color);
                gc.fillRect(x * tileSize, y * tileSize, tileSize, tileSize);

                // Рамка для разделения клеток
                gc.setStroke(Color.BLACK);
                gc.strokeRect(x * tileSize, y * tileSize, tileSize, tileSize);
            }
        }
    }

    /**
     * Возвращает цвет для типа тайла.
     * @param typeName имя типа
     * @return цвет
     */
    private Color getColorForTile(String typeName) {
        return switch (typeName) {
            case "wall" -> Color.web("#444444");
            case "floor" -> Color.web("#888888");
            case "start" -> Color.web("#4CAF50");
            case "exit" -> Color.web("#FFD700");
            case "trap" -> Color.web("#F44336");
            case "key" -> Color.web("#FF9800");
            case "door" -> Color.web("#9C27B0");
            default -> Color.GRAY;
        };
    }

    /**
     * Отрисовывает сущность.
     * @param entity сущность
     * @param color цвет
     */
    private void renderEntity(Entity entity, Color color) {
        gc.setFill(color);
        double size = tileSize * 0.8;
        double offset = tileSize * 0.1;
        gc.fillOval(
            entity.getX() * tileSize + offset,
            entity.getY() * tileSize + offset,
            size, size
        );
    }

    /**
     * Отрисовывает HUD.
     */
    private void renderHUD() {
        gc.setFill(Color.WHITE);
        gc.setFont(new Font(16));
        gc.setTextAlign(TextAlignment.LEFT);
        gc.fillText("Score: " + score, 10, 20);
        gc.fillText("Time: " + String.format("%.1f", gameTime) + "s", 10, 40);
        gc.fillText("Keys: " + player.getKeysCollected(), 10, 60);

        gc.setTextAlign(TextAlignment.RIGHT);
        gc.fillText("WASD/Arrows - Move | ESC - Pause", canvas.getWidth() - 10, 20);
    }

    /**
     * Возвращает текущее состояние игры.
     * @return состояние
     */
    public GameStateEnum getCurrentState() {
        return currentState;
    }

    /**
     * Устанавливает состояние игры.
     * @param state новое состояние
     */
    public void setCurrentState(GameStateEnum state) {
        this.currentState = state;
    }

    /**
     * Возвращает сервис рекордов.
     * @return HighScoreService
     */
    public HighScoreService getHighScoreService() {
        return highScoreService;
    }

    /**
     * Возвращает сервис сохранений.
     * @return SaveLoadService
     */
    public SaveLoadService getSaveLoadService() {
        return saveLoadService;
    }

    /**
     * Возвращает счет.
     * @return очки
     */
    public int getScore() {
        return score;
    }

    /**
     * Возвращает время игры.
     * @return время в секундах
     */
    public double getGameTime() {
        return gameTime;
    }

    /**
     * Устанавливает обработчик победы.
     * @param runnable обработчик
     */
    public void setOnGameWon(Runnable runnable) {
        this.onGameWon = runnable;
    }

    /**
     * Устанавливает обработчик поражения.
     * @param runnable обработчик
     */
    public void setOnGameLost(Runnable runnable) {
        this.onGameLost = runnable;
    }

    /**
     * Устанавливает обработчик возврата в меню.
     * @param runnable обработчик
     */
    public void setOnShowMenu(Runnable runnable) {
        this.onShowMenu = runnable;
    }

    /**
     * Проверяет наличие сохранения.
     * @return true если есть сохранение
     */
    public boolean hasSaveFile() {
        return saveLoadService.hasSaveFile();
    }
}
