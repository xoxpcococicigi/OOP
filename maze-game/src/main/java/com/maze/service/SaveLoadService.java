package com.maze.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.maze.entity.Enemy;
import com.maze.entity.Player;
import com.maze.model.GameState;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Сервис сохранения и загрузки состояния игры.
 */
public class SaveLoadService {
    private static final String SAVE_DIR = "userdata/saves";
    private static final String SAVE_FILE = SAVE_DIR + "/last_save.json";
    private final Gson gson;

    /**
     * Создает сервис с настроенным Gson.
     */
    public SaveLoadService() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        ensureSaveDirectoryExists();
    }

    /**
     * Гарантирует существование директории для сохранений.
     */
    private void ensureSaveDirectoryExists() {
        try {
            Path path = Paths.get(SAVE_DIR);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            System.err.println("Failed to create save directory: " + e.getMessage());
        }
    }

    /**
     * Сохраняет состояние игры в файл.
     * @param gameState состояние для сохранения
     * @return true если успешно
     */
    public boolean saveGame(GameState gameState) {
        try {
            String json = gson.toJson(gameState);
            FileWriter writer = new FileWriter(SAVE_FILE);
            writer.write(json);
            writer.close();
            return true;
        } catch (IOException e) {
            System.err.println("Failed to save game: " + e.getMessage());
            return false;
        }
    }

    /**
     * Загружает состояние игры из файла.
     * @return состояние или null если файл не найден
     */
    public GameState loadGame() {
        File file = new File(SAVE_FILE);
        if (!file.exists()) {
            return null;
        }

        try {
            FileReader reader = new FileReader(file);
            GameState state = gson.fromJson(reader, GameState.class);
            reader.close();
            return state;
        } catch (IOException e) {
            System.err.println("Failed to load game: " + e.getMessage());
            return null;
        }
    }

    /**
     * Проверяет наличие сохранения.
     * @return true если файл сохранения существует
     */
    public boolean hasSaveFile() {
        return new File(SAVE_FILE).exists();
    }

    /**
     * Удаляет файл сохранения.
     */
    public void deleteSaveFile() {
        File file = new File(SAVE_FILE);
        if (file.exists()) {
            file.delete();
        }
    }

    /**
     * Создает GameState из текущих параметров игры.
     * @param levelName имя уровня
     * @param player игрок
     * @param enemies список врагов
     * @param score очки
     * @param time время в секундах
     * @return новое состояние
     */
    public GameState createGameState(String levelName, Player player, List<Enemy> enemies, int score, double time) {
        List<String> enemyData = new ArrayList<>();
        for (Enemy enemy : enemies) {
            enemyData.add(enemy.getSaveData());
        }

        return new GameState(
            levelName,
            player.getSaveData(),
            enemyData,
            score,
            time,
            System.currentTimeMillis()
        );
    }
}
