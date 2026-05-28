package com.maze.model;

/**
 * Класс представляет один тайл (клетку) игрового поля.
 * Содержит тип тайла и его координаты.
 */
public class Tile {
    private final int x;
    private final int y;
    private TileType type;

    /**
     * Создает тайл с указанными координатами и типом.
     * @param x координата X
     * @param y координата Y
     * @param type тип тайла
     */
    public Tile(int x, int y, TileType type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public TileType getType() {
        return type;
    }

    /**
     * Изменяет тип тайла (например, при сборе ключа или открытии двери).
     * @param type новый тип тайла
     */
    public void setType(TileType type) {
        this.type = type;
    }

    /**
     * Проверяет, проходим ли этот тайл.
     * @return true если проходим
     */
    public boolean isPassable() {
        return type.isPassable();
    }

    /**
     * Проверяет, является ли тайл дверью.
     * @return true если это дверь
     */
    public boolean isDoor() {
        return type == TileType.DOOR;
    }

    /**
     * Проверяет, является ли тайл ключом.
     * @return true если это ключ
     */
    public boolean isKey() {
        return type == TileType.KEY;
    }

    /**
     * Проверяет, является ли тайл выходом.
     * @return true если это выход
     */
    public boolean isExit() {
        return type == TileType.EXIT;
    }

    /**
     * Проверяет, является ли тайл ловушкой.
     * @return true если это ловушка
     */
    public boolean isTrap() {
        return type == TileType.TRAP;
    }
}
