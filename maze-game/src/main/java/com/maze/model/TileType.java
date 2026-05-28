package com.maze.model;

/**
 * Перечисление типов тайлов в лабиринте.
 * Каждый тип имеет свойства проходимости и визуальное представление.
 */
public enum TileType {
    WALL("#", false),      // Стена - непроходимый тайл
    FLOOR(".", true),      // Пол - проходимый тайл
    START("S", true),      // Стартовая позиция игрока
    EXIT("E", true),       // Выход с уровня
    TRAP("^", true),       // Ловушка - наносит урон при наступании
    KEY("K", true),        // Ключ - собираемый предмет
    DOOR("D", false);      // Дверь - открывается ключом

    private final String symbol;
    private final boolean passable;

    TileType(String symbol, boolean passable) {
        this.symbol = symbol;
        this.passable = passable;
    }

    public String getSymbol() {
        return symbol;
    }

    public boolean isPassable() {
        return passable;
    }

    /**
     * Парсинг символа в тип тайла.
     * @param symbol символ из файла уровня
     * @return соответствующий TileType или FLOOR по умолчанию
     */
    public static TileType fromSymbol(String symbol) {
        for (TileType type : values()) {
            if (type.symbol.equals(symbol)) {
                return type;
            }
        }
        return FLOOR;
    }
}
