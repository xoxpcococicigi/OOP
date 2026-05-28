package com.maze.entity;

import javafx.scene.input.KeyCode;
import java.util.HashSet;
import java.util.Set;

/**
 * Класс игрока. Управляет движением и состоянием игрока.
 */
public class Player extends Entity {
    private int keysCollected;
    private boolean hasWon;
    private boolean isDead;
    private final Set<KeyCode> pressedKeys;
    private double targetX;
    private double targetY;
    private boolean isMoving;

    /**
     * Создает игрока с указанными координатами.
     * @param x начальная координата X
     * @param y начальная координата Y
     * @param tileSize размер тайла в пикселях
     */
    public Player(double x, double y, int tileSize) {
        super(x, y, tileSize);
        this.keysCollected = 0;
        this.hasWon = false;
        this.isDead = false;
        this.pressedKeys = new HashSet<>();
        this.targetX = x;
        this.targetY = y;
        this.isMoving = false;
    }

    @Override
    public void update(double deltaTime) {
        if (isDead || hasWon) return;

        // Плавное перемещение к целевой позиции
        if (isMoving) {
            double dx = targetX - x;
            double dy = targetY - y;
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance < 0.01) {
                x = targetX;
                y = targetY;
                isMoving = false;
            } else {
                double moveSpeed = speed * deltaTime * 60;
                x += (dx / distance) * moveSpeed;
                y += (dy / distance) * moveSpeed;
            }
        }
    }

    /**
     * Обрабатывает нажатие клавиши для движения.
     * @param code код нажатой клавиши
     * @param levelWidth ширина уровня в клетках
     * @param levelHeight высота уровня в клетках
     * @param tiles массив тайлов уровня
     * @return true если движение начато
     */
    public boolean handleInput(KeyCode code, int levelWidth, int levelHeight, Tile[][] tiles) {
        if (isMoving || isDead || hasWon) return false;

        int newX = getTileX();
        int newY = getTileY();

        switch (code) {
            case W, UP -> newY--;
            case S, DOWN -> newY++;
            case A, LEFT -> newX--;
            case D, RIGHT -> newX++;
            default -> {
                return false;
            }
        }

        // Проверка границ
        if (newX < 0 || newX >= levelWidth || newY < 0 || newY >= levelHeight) {
            return false;
        }

        // Проверка проходимости
        Tile targetTile = tiles[newY][newX];
        if (!targetTile.isPassable()) {
            // Проверка двери
            if (targetTile.isDoor() && keysCollected > 0) {
                targetTile.setType(TileType.FLOOR);
                keysCollected--;
                targetX = newX;
                targetY = newY;
                isMoving = true;
                return true;
            }
            return false;
        }

        targetX = newX;
        targetY = newY;
        isMoving = true;
        return true;
    }

    /**
     * Добавляет ключ в инвентарь.
     */
    public void collectKey() {
        keysCollected++;
    }

    /**
     * Проверяет наличие ключей.
     * @return количество ключей
     */
    public int getKeysCollected() {
        return keysCollected;
    }

    /**
     * Устанавливает состояние победы.
     * @param won true если игрок выиграл
     */
    public void setWon(boolean won) {
        hasWon = won;
    }

    /**
     * Проверяет состояние победы.
     * @return true если игрок выиграл
     */
    public boolean hasWon() {
        return hasWon;
    }

    /**
     * Устанавливает состояние смерти.
     * @param dead true если игрок мертв
     */
    public void setDead(boolean dead) {
        isDead = dead;
    }

    /**
     * Проверяет состояние смерти.
     * @return true если игрок мертв
     */
    public boolean isDead() {
        return isDead;
    }

    /**
     * Сбрасывает состояние игрока для нового уровня.
     * @param x новая координата X
     * @param y новая координата Y
     */
    public void reset(double x, double y) {
        this.x = x;
        this.y = y;
        this.targetX = x;
        this.targetY = y;
        this.isMoving = false;
        this.isDead = false;
        this.hasWon = false;
        this.keysCollected = 0;
    }

    /**
     * Возвращает данные игрока для сохранения.
     * @return строка формата "x,y,keys"
     */
    public String getSaveData() {
        return String.format("%.2f,%.2f,%d", x, y, keysCollected);
    }

    /**
     * Загружает данные игрока из строки сохранения.
     * @param data строка формата "x,y,keys"
     */
    public void loadFromData(String data) {
        String[] parts = data.split(",");
        if (parts.length >= 3) {
            this.x = Double.parseDouble(parts[0]);
            this.y = Double.parseDouble(parts[1]);
            this.targetX = x;
            this.targetY = y;
            this.keysCollected = Integer.parseInt(parts[2]);
            this.isMoving = false;
        }
    }
}
