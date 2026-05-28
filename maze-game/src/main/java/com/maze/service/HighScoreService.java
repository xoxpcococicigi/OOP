package com.maze.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.maze.model.HighScoreEntry;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Сервис управления таблицей рекордов.
 */
public class HighScoreService {
    private static final String HIGHSCORES_FILE = "userdata/highscores.json";
    private static final int MAX_ENTRIES = 10;
    private final Gson gson;
    private List<HighScoreEntry> highScores;

    /**
     * Создает сервис и загружает существующие рекорды.
     */
    public HighScoreService() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.highScores = new ArrayList<>();
        ensureDirectoryExists();
        loadHighScores();
    }

    /**
     * Гарантирует существование директории userdata.
     */
    private void ensureDirectoryExists() {
        try {
            Path path = Paths.get("userdata");
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            System.err.println("Failed to create userdata directory: " + e.getMessage());
        }
    }

    /**
     * Загружает рекорды из файла.
     */
    private void loadHighScores() {
        File file = new File(HIGHSCORES_FILE);
        if (!file.exists()) {
            return;
        }

        try {
            FileReader reader = new FileReader(file);
            Type listType = new TypeToken<ArrayList<HighScoreEntry>>(){}.getType();
            highScores = gson.fromJson(reader, listType);
            reader.close();
            if (highScores == null) {
                highScores = new ArrayList<>();
            }
        } catch (IOException e) {
            System.err.println("Failed to load high scores: " + e.getMessage());
            highScores = new ArrayList<>();
        }
    }

    /**
     * Сохраняет рекорды в файл.
     */
    private void saveHighScores() {
        try {
            String json = gson.toJson(highScores);
            FileWriter writer = new FileWriter(HIGHSCORES_FILE);
            writer.write(json);
            writer.close();
        } catch (IOException e) {
            System.err.println("Failed to save high scores: " + e.getMessage());
        }
    }

    /**
     * Добавляет новую запись рекорда.
     * @param name имя игрока
     * @param score очки
     * @param time время прохождения
     */
    public void addScore(String name, int score, double time) {
        HighScoreEntry entry = new HighScoreEntry(name, score, time, System.currentTimeMillis());
        highScores.add(entry);
        Collections.sort(highScores);
        
        // Ограничиваем количество записей
        while (highScores.size() > MAX_ENTRIES) {
            highScores.remove(highScores.size() - 1);
        }
        
        saveHighScores();
    }

    /**
     * Возвращает топ рекордов.
     * @return список записей (максимум 10)
     */
    public List<HighScoreEntry> getTopScores() {
        return new ArrayList<>(highScores);
    }

    /**
     * Проверяет, попадает ли результат в топ-10.
     * @param score очки
     * @param time время
     * @return true если результат достаточно хорош
     */
    public boolean isHighScore(int score, double time) {
        if (highScores.size() < MAX_ENTRIES) {
            return true;
        }
        
        HighScoreEntry testEntry = new HighScoreEntry("", score, time, 0);
        HighScoreEntry lastEntry = highScores.get(highScores.size() - 1);
        return testEntry.compareTo(lastEntry) < 0;
    }
}
