package com.maze.model;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * DTO для сохранения состояния игры.
 */
public class GameState {
    private String levelName;
    private String playerData;
    private java.util.List<String> enemiesData;
    private int score;
    private double time;
    private long timestamp;

    /**
     * Конструктор по умолчанию для Gson.
     */
    public GameState() {
    }

    /**
     * Создает состояние игры с указанными параметрами.
     * @param levelName имя уровня
     * @param playerData данные игрока "x,y,keys"
     * @param enemiesData список данных врагов
     * @param score очки
     * @param time время в секундах
     * @param timestamp временная метка
     */
    public GameState(String levelName, String playerData, java.util.List<String> enemiesData, 
                     int score, double time, long timestamp) {
        this.levelName = levelName;
        this.playerData = playerData;
        this.enemiesData = enemiesData;
        this.score = score;
        this.time = time;
        this.timestamp = timestamp;
    }

    public String getLevelName() {
        return levelName;
    }

    public void setLevelName(String levelName) {
        this.levelName = levelName;
    }

    public String getPlayerData() {
        return playerData;
    }

    public void setPlayerData(String playerData) {
        this.playerData = playerData;
    }

    public java.util.List<String> getEnemiesData() {
        return enemiesData;
    }

    public void setEnemiesData(java.util.List<String> enemiesData) {
        this.enemiesData = enemiesData;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public double getTime() {
        return time;
    }

    public void setTime(double time) {
        this.time = time;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Возвращает отформатированную дату сохранения.
     * @return строка даты
     */
    public String getFormattedDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
        return sdf.format(new Date(timestamp));
    }
}
