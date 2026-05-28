package com.maze.level;

import com.maze.model.Tile;
import com.maze.model.TileType;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Класс уровня. Загружает и хранит карту лабиринта.
 */
public class Level {
    private Tile[][] tiles;
    private int width;
    private int height;
    private String name;
    private double playerStartX;
    private double playerStartY;

    /**
     * Загружает уровень из файла ресурсов.
     * @param resourceName имя файла в resources/levels/
     * @throws IOException если файл не найден или некорректен
     */
    public void loadFromResource(String resourceName) throws IOException {
        InputStream inputStream = getClass().getResourceAsStream("/levels/" + resourceName);
        if (inputStream == null) {
            throw new IOException("Level file not found: " + resourceName);
        }

        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty() && !line.startsWith("//")) {
                    lines.add(line.trim());
                }
            }
        }

        if (lines.isEmpty()) {
            throw new IOException("Empty level file");
        }

        this.name = resourceName;
        this.height = lines.size();
        this.width = lines.get(0).length();
        this.tiles = new Tile[height][width];

        parseLevel(lines);
    }

    /**
     * Парсит строки уровня в массив тайлов.
     * @param lines строки уровня
     */
    private void parseLevel(List<String> lines) {
        for (int y = 0; y < height; y++) {
            String line = lines.get(y);
            // Дополняем пробелами если строка короче
            while (line.length() < width) {
                line += " ";
            }
            for (int x = 0; x < width; x++) {
                char symbol = line.charAt(x);
                TileType type = TileType.fromSymbol(String.valueOf(symbol));
                tiles[y][x] = new Tile(x, y, type);

                // Установка стартовой позиции игрока
                if (type == TileType.START) {
                    playerStartX = x;
                    playerStartY = y;
                    tiles[y][x] = new Tile(x, y, TileType.FLOOR);
                }
            }
        }
    }

    /**
     * Возвращает тайл по координатам.
     * @param x координата X
     * @param y координата Y
     * @return тайл или null если за границами
     */
    public Tile getTile(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return null;
        }
        return tiles[y][x];
    }

    /**
     * Возвращает ширину уровня в клетках.
     * @return ширина
     */
    public int getWidth() {
        return width;
    }

    /**
     * Возвращает высоту уровня в клетках.
     * @return высота
     */
    public int getHeight() {
        return height;
    }

    /**
     * Возвращает имя уровня.
     * @return имя файла уровня
     */
    public String getName() {
        return name;
    }

    /**
     * Возвращает стартовую позицию X игрока.
     * @return координата X
     */
    public double getPlayerStartX() {
        return playerStartX;
    }

    /**
     * Возвращает стартовую позицию Y игрока.
     * @return координата Y
     */
    public double getPlayerStartY() {
        return playerStartY;
    }

    /**
     * Возвращает массив тайлов.
     * @return двумерный массив тайлов
     */
    public Tile[][] getTiles() {
        return tiles;
    }
}
