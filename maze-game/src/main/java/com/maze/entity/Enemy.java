package com.maze.entity;

import com.maze.model.Tile;
import javafx.scene.canvas.GraphicsContext;

/**
 * Класс врага. Реализует патрулирование между точками.
 */
public class Enemy extends Entity {
    private int[] patrolPointsX;
    private int[] patrolPointsY;
    private int currentPointIndex;
    private double targetX;
    private double targetY;
    private String type;

    /**
     * Создает врага с указанными координатами и паттерном патруля.
     * @param x начальная координата X
     * @param y начальная координата Y
     * @param tileSize размер тайла в пикселях
     * @param patrolPointsX массив X координат точек патруля
     * @param patrolPointsY массив Y координат точек патруля
     * @param type тип врага (для отображения)
     */
    public Enemy(double x, double y, int tileSize, int[] patrolPointsX, int[] patrolPointsY, String type) {
        super(x, y, tileSize);
        this.patrolPointsX = patrolPointsX != null ? patrolPointsX : new int[]{(int)x};
        this.patrolPointsY = patrolPointsY != null ? patrolPointsY : new int[]{(int)y};
        this.currentPointIndex = 0;
        this.targetX = this.patrolPointsX[0];
        this.targetY = this.patrolPointsY[0];
        this.type = type != null ? type : "basic";
        this.speed = 0.08;
    }

    @Override
    public void update(double deltaTime) {
        if (!active) return;

        double dx = targetX - x;
        double dy = targetY - y;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance < 0.01) {
            x = targetX;
            y = targetY;
            // Переход к следующей точке патруля
            currentPointIndex = (currentPointIndex + 1) % patrolPointsX.length;
            targetX = patrolPointsX[currentPointIndex];
            targetY = patrolPointsY[currentPointIndex];
        } else {
            double moveSpeed = speed * deltaTime * 60;
            x += (dx / distance) * moveSpeed;
            y += (dy / distance) * moveSpeed;
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        if (sprite != null && active) {
            // Отрисовка с небольшим смещением для отличия от игрока
            gc.drawImage(sprite, x * width, y * height, width, height);
        }
    }

    /**
     * Проверяет столкновение с игроком.
     * @param player игрок для проверки
     * @return true если произошло столкновение
     */
    public boolean collidesWith(Player player) {
        if (!active) return false;
        double dx = x - player.getX();
        double dy = y - player.getY();
        return Math.sqrt(dx * dx + dy * dy) < 0.5;
    }

    /**
     * Возвращает данные врага для сохранения.
     * @return строка формата "x,y,type"
     */
    public String getSaveData() {
        return String.format("%.2f,%.2f,%s", x, y, type);
    }

    /**
     * Загружает данные врага из строки сохранения.
     * @param data строка формата "x,y,type"
     */
    public void loadFromData(String data) {
        String[] parts = data.split(",");
        if (parts.length >= 3) {
            this.x = Double.parseDouble(parts[0]);
            this.y = Double.parseDouble(parts[1]);
            this.targetX = x;
            this.targetY = y;
            this.type = parts[2];
        }
    }

    public int[] getPatrolPointsX() {
        return patrolPointsX;
    }

    public int[] getPatrolPointsY() {
        return patrolPointsY;
    }

    public String getType() {
        return type;
    }
}
