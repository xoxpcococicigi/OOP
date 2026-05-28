package com.maze.entity;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * Абстрактный класс для всех игровых сущностей.
 * Содержит базовые свойства: позиция, скорость, спрайт.
 */
public abstract class Entity {
    protected double x;
    protected double y;
    protected double speed;
    protected Image sprite;
    protected int width;
    protected int height;
    protected boolean active;

    /**
     * Создает сущность с указанными координатами.
     * @param x начальная координата X
     * @param y начальная координата Y
     * @param tileSize размер тайла в пикселях
     */
    public Entity(double x, double y, int tileSize) {
        this.x = x;
        this.y = y;
        this.speed = 0.15; // клетки за кадр
        this.width = tileSize;
        this.height = tileSize;
        this.active = true;
    }

    /**
     * Обновляет состояние сущности.
     * @param deltaTime время в секундах с последнего кадра
     */
    public abstract void update(double deltaTime);

    /**
     * Отрисовывает сущность на канвасе.
     * @param gc контекст графики
     */
    public void render(GraphicsContext gc) {
        if (sprite != null && active) {
            gc.drawImage(sprite, x * width, y * height, width, height);
        }
    }

    /**
     * Возвращает текущую координату X.
     * @return координата X
     */
    public double getX() {
        return x;
    }

    /**
     * Возвращает текущую координату Y.
     * @return координата Y
     */
    public double getY() {
        return y;
    }

    /**
     * Устанавливает координату X.
     * @param x новая координата X
     */
    public void setX(double x) {
        this.x = x;
    }

    /**
     * Устанавливает координату Y.
     * @param y новая координата Y
     */
    public void setY(double y) {
        this.y = y;
    }

    /**
     * Проверяет активность сущности.
     * @return true если сущность активна
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Устанавливает спрайт сущности.
     * @param sprite изображение спрайта
     */
    public void setSprite(Image sprite) {
        this.sprite = sprite;
    }

    /**
     * Возвращает размер сущности по X.
     * @return ширина в пикселях
     */
    public int getWidth() {
        return width;
    }

    /**
     * Возвращает размер сущности по Y.
     * @return высота в пикселях
     */
    public int getHeight() {
        return height;
    }

    /**
     * Получает целочисленную координату X (номер клетки).
     * @return номер клетки по X
     */
    public int getTileX() {
        return (int) Math.round(x);
    }

    /**
     * Получает целочисленную координату Y (номер клетки).
     * @return номер клетки по Y
     */
    public int getTileY() {
        return (int) Math.round(y);
    }
}
